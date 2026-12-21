package com.example.homephonevoicebridge

import android.app.Activity
import android.app.role.RoleManager
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import java.text.DateFormat
import java.util.Date

class MainActivity : Activity() {
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 48, 32, 32)
        }
        root.addView(TextView(this).apply {
            text = "Home Phone Voice Bridge\nCall detection test"
            textSize = 24f
        })
        root.addView(TextView(this).apply {
            text = "This version checks whether an outgoing call from Cell2Jack reaches the app. It does not yet send calls through Google Voice."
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
            text = "Check test results"
            setOnClickListener { refreshStatus() }
        })
        setContentView(root)
        refreshStatus()
    }

    override fun onResume() {
        super.onResume()
        refreshStatus()
    }

    private fun requestRedirectionRole() {
        val roleManager = getSystemService(RoleManager::class.java)
        if (!roleManager.isRoleAvailable(RoleManager.ROLE_CALL_REDIRECTION)) {
            status.text = "Call-redirection role is unavailable on this phone."
            return
        }
        if (roleManager.isRoleHeld(RoleManager.ROLE_CALL_REDIRECTION)) {
            status.text = "Permission: enabled.\n\n" + callTestResult()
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

    private fun callTestResult(): String {
        val prefs = getSharedPreferences("bridge_test", MODE_PRIVATE)
        val time = prefs.getLong("last_callback_time", 0L)
        val lastFour = prefs.getString("last_four", "").orEmpty()
        return if (time == 0L) {
            "Cell2Jack test: No call has reached the app yet. Make one test call from the home phone, then check again."
        } else {
            val whenText = DateFormat.getDateTimeInstance().format(Date(time))
            val numberText = if (lastFour.isNotEmpty()) " (ending in $lastFour)" else ""
            "Cell2Jack test: A call reached the app$numberText.\nLast detected: $whenText"
        }
    }

    private fun refreshStatus() {
        val rm = getSystemService(RoleManager::class.java)
        val permission = when {
            !rm.isRoleAvailable(RoleManager.ROLE_CALL_REDIRECTION) -> "Permission: unavailable on this phone."
            rm.isRoleHeld(RoleManager.ROLE_CALL_REDIRECTION) -> "Permission: call-redirection enabled."
            else -> "Permission: not enabled. Tap the button above."
        }
        status.text = permission + "\n\n" + callTestResult()
    }
}
