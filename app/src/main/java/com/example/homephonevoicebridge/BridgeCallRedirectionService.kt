package com.example.homephonevoicebridge

import android.net.Uri
import android.telecom.CallRedirectionService
import android.telecom.PhoneAccountHandle
import android.util.Log

class BridgeCallRedirectionService : CallRedirectionService() {
    override fun onPlaceCall(
        handle: Uri,
        initialPhoneAccount: PhoneAccountHandle,
        allowInteractiveResponse: Boolean
    ) {
        Log.i("HomePhoneVoiceBridge", "Call-redirection callback received; leaving call unchanged.")
        placeCallUnmodified()
    }
}
