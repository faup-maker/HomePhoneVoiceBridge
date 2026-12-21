package com.example.homephonevoicebridge

import android.app.Activity
import android.app.role.RoleManager
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var status: TextView
    private var pendingNumber: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 2001)

        pendingNumber = intent.getStringExtra(EXTRA_NUMBER)
            ?: getSharedPreferences("bridge", MODE_PRIVATE).getString("pending_number", "").orEmpty()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 48, 36, 32)
        }
        root.addView(TextView(this).apply {
            text = "Home Phone Voice Bridge"
            textSize = 24f
        })
        status = TextView(this).apply {
            textSize = 16f
            setPadding(0, 24, 0, 24)
        }
        root.addView(status)
        root.addView(Button(this).apply {
            text = "Make this app catch home-phone calls"
            setOnClickListener { requestCallRedirectionRole() }
        })
        root.addView(Button(this).apply {
            text = "Turn on automatic green-button pressing"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        })
        root.addView(Button(this).apply {
            text = "Open Android call redirecting settings"
            setOnClickListener { startActivity(Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS)) }
        })
        root.addView(Button(this).apply {
            text = "Open number in Google Voice"
            setOnClickListener { openGoogleVoiceDialer() }
        })
        root.addView(Button(this).apply {
            text = "Open Google Voice"
            setOnClickListener {
                packageManager.getLaunchIntentForPackage(VOICE_PACKAGE)?.let { startActivity(it) }
            }
        })
        setContentView(root)
        refreshStatus()
    }

    override fun onResume() {
        super.onResume()
        if (::status.isInitialized) refreshStatus()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        pendingNumber = intent.getStringExtra(EXTRA_NUMBER).orEmpty()
        refreshStatus()
    }

    private fun requestCallRedirectionRole() {
        val manager = getSystemService(RoleManager::class.java)
        if (manager == null || !manager.isRoleAvailable(RoleManager.ROLE_CALL_REDIRECTION)) {
            status.text = "This Android version does not offer the call-redirection role."
            return
        }
        if (manager.isRoleHeld(RoleManager.ROLE_CALL_REDIRECTION)) {
            status.text = "Call capture is already enabled."
            return
        }
        startActivityForResult(manager.createRequestRoleIntent(RoleManager.ROLE_CALL_REDIRECTION), 1001)
    }

    @Deprecated("Handled for Android role request result")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1001) refreshStatus()
    }

    private fun refreshStatus() {
        val manager = getSystemService(RoleManager::class.java)
        val active = manager?.isRoleHeld(RoleManager.ROLE_CALL_REDIRECTION) == true
        val saved = getSharedPreferences("bridge", MODE_PRIVATE).getString("pending_number", "").orEmpty()
        if (pendingNumber.isBlank()) pendingNumber = saved
        status.text = buildString {
            append(if (active) "Call capture is ON." else "Call capture is OFF. Tap the first button and allow this app.")
            append("\n\nNext, enable Home Phone Voice Bridge under Android Accessibility settings. It will look for Google Voice's green Call button and tap it after your home-phone number appears.")
            if (pendingNumber.isNotBlank()) append("\n\nLast home-phone number: $pendingNumber")
        }
    }

    private fun openGoogleVoiceDialer() {
        val number = pendingNumber.ifBlank {
            getSharedPreferences("bridge", MODE_PRIVATE).getString("pending_number", "").orEmpty()
        }
        if (number.isBlank()) {
            status.text = "No captured number yet. Dial a number from the home phone first."
            return
        }
        try {
            startActivity(Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", number, null)).setPackage(VOICE_PACKAGE))
        } catch (_: Exception) {
            packageManager.getLaunchIntentForPackage(VOICE_PACKAGE)?.let { startActivity(it) }
        }
    }

    companion object {
        const val EXTRA_NUMBER = "captured_number"
        const val VOICE_PACKAGE = "com.google.android.apps.googlevoice"
    }
}