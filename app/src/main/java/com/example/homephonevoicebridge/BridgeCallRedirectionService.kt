package com.example.homephonevoicebridge

import android.net.Uri
import android.telecom.CallRedirectionService
import android.telecom.PhoneAccountHandle

class BridgeCallRedirectionService : CallRedirectionService() {
    override fun onPlaceCall(
        handle: Uri,
        initialPhoneAccount: PhoneAccountHandle,
        allowInteractiveResponse: Boolean
    ) {
        val digits = handle.schemeSpecificPart.orEmpty().filter { it.isDigit() }
        val lastFour = if (digits.length >= 4) digits.takeLast(4) else ""
        getSharedPreferences("bridge_test", MODE_PRIVATE).edit()
            .putLong("last_callback_time", System.currentTimeMillis())
            .putString("last_four", lastFour)
            .apply()

        // Record the callback locally, then leave the call unchanged.
        // This diagnostic version does not redirect or place calls.
        placeCallUnmodified()
    }
}
