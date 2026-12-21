package com.example.homephonevoicebridge

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.telecom.CallRedirectionService
import android.telecom.PhoneAccountHandle

class BridgeCallRedirectionService : CallRedirectionService() {
    override fun onPlaceCall(
        handle: Uri,
        initialPhoneAccount: PhoneAccountHandle,
        allowInteractiveResponse: Boolean
    ) {
        val number = handle.schemeSpecificPart.orEmpty()
        val digits = number.filter { it.isDigit() }

        getSharedPreferences("bridge", MODE_PRIVATE).edit()
            .putLong("last_callback_time", System.currentTimeMillis())
            .putString("pending_number", number)
            .putString("last_four", digits.takeLast(4))
            .apply()

        // Stop Android from sending this call to Samsung Phone.
        cancelCall()

        // Try handing the dialed number directly to Google Voice.
        val dialIntent = Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", number, null)).apply {
            setPackage(MainActivity.VOICE_PACKAGE)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            startActivity(dialIntent)
        } catch (_: Exception) {
            // The notification provides a user-tap fallback if Android blocks the launch
            // or Google Voice does not expose an external dial activity.
        }

        showFallbackNotification(number)
    }

    private fun showFallbackNotification(number: String) {
        val channelId = "captured_calls"
        val manager = getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(
                NotificationChannel(channelId, "Home phone calls", NotificationManager.IMPORTANCE_HIGH)
            )
        }
        val open = Intent(this, MainActivity::class.java).apply {
            putExtra(MainActivity.EXTRA_NUMBER, number)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        val pending = PendingIntent.getActivity(
            this, 1, open,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = if (Build.VERSION.SDK_INT >= 26) {
            Notification.Builder(this, channelId)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }.setSmallIcon(android.R.drawable.sym_action_call)
            .setContentTitle("Home-phone call captured")
            .setContentText("Tap to continue this call in Google Voice: $number")
            .setContentIntent(pending)
            .setAutoCancel(true)
            .build()
        manager.notify(1001, notification)
    }
}