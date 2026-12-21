package com.example.homephonevoicebridge

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 48, 32, 32)
        }
        root.addView(TextView(this).apply {
            text = "Home Phone Voice Bridge"
            textSize = 24f
        })
        root.addView(TextView(this).apply {
            text = "Google Voice must handle call redirection. The previous test version took that role and sent calls back to Samsung Phone. This version no longer registers as a call-redirection app, so it cannot block Google Voice.\n\nSet Google Voice as the call redirecting app, then make sure Google Voice is set to use your account for calls started from the phone app."
            textSize = 16f
            setPadding(0, 24, 0, 24)
        })
        root.addView(Button(this).apply {
            text = "Open Android call redirecting settings"
            setOnClickListener {
                try {
                    startActivity(Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS))
                } catch (_: Exception) {
                    startActivity(Intent(Settings.ACTION_SETTINGS))
                }
            }
        })
        root.addView(Button(this).apply {
            text = "Open Google Voice"
            setOnClickListener {
                val launch = packageManager.getLaunchIntentForPackage("com.google.android.apps.googlevoice")
                if (launch != null) startActivity(launch)
                else startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://voice.google.com/")))
            }
        })
        setContentView(root)
    }
}
