package com.example.homephonevoicebridge

import android.app.Activity
import android.app.role.RoleManager
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 48, 32, 32)
        }
        root.addView(TextView(this).apply {
            text = "Home Phone Voice Bridge\nDiagnostic prototype"
            textSize = 24f
        })
        root.addView(TextView(this).apply {
            text = "This test checks whether Android sends Cell2Jack outgoing calls to a call-redirection service. It does not yet place calls through Google Voice."
            textSize = 16f
            setPadding(0, 24, 0, 24)
        })
        status = TextView(this).apply { textSize = 16f }
        root.addView(status)
        root.addView(Button(this).apply {
            text = "Enable call-redirection test"
            setOnClickListener { requestRedirectionRole() }
        })
        root.addView(Button(this).apply {
            text = "Check permission status"
            setOnClickListener { refreshStatus() }
        })
        setContentView(root)
        refreshStatus()
    }

    private fun requestRedirectionRole() {
        val roleManager = getSystemService(RoleManager::class.java)
        if (!roleManager.isRoleAvailable(RoleManager.ROLE_CALL_REDIRECTION)) {
            status.text = "This Android build does not offer the call-redirection role."
            return
        }
        if (roleManager.isRoleHeld(RoleManager.ROLE_CALL_REDIRECTION)) {
            status.text = "Call-redirection role is already enabled."
            return
        }
        @Suppress("DEPRECATION")
        startActivityForResult(roleManager.createRequestRoleIntent(RoleManager.ROLE_CALL_REDIRECTION), 41)
    }

    @Deprecated("Used for compatibility with the role request result")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 41) refreshStatus()
    }

    private fun refreshStatus() {
        val rm = getSystemService(RoleManager::class.java)
        status.text = when {
            !rm.isRoleAvailable(RoleManager.ROLE_CALL_REDIRECTION) -> "Status: call-redirection role unavailable on this phone."
            rm.isRoleHeld(RoleManager.ROLE_CALL_REDIRECTION) -> "Status: diagnostic call-redirection role enabled."
            else -> "Status: not enabled yet. Tap the button above."
        }
    }
}
