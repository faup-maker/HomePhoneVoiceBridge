package com.example.homephonevoicebridge

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class VoiceAutoTapAccessibilityService : AccessibilityService() {
    private var lastTapAt = 0L

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || event.packageName?.toString() != MainActivity.VOICE_PACKAGE) return
        val prefs = getSharedPreferences("bridge", MODE_PRIVATE)
        val number = prefs.getString("pending_number", "").orEmpty()
        val capturedAt = prefs.getLong("last_callback_time", 0L)
        if (number.isBlank() || System.currentTimeMillis() - capturedAt > 90_000L) return
        if (System.currentTimeMillis() - lastTapAt < 2_500L) return

        val root = rootInActiveWindow ?: return
        val digits = number.filter { it.isDigit() }
        if (digits.length >= 7 && !treeContainsNumber(root, digits)) return

        val button = findCallButton(root) ?: return
        lastTapAt = System.currentTimeMillis()
        val clicked = clickNodeOrParent(button)
        if (clicked) {
            prefs.edit()
                .putLong("auto_call_tapped_at", System.currentTimeMillis())
                .remove("pending_number")
                .apply()
        }
    }

    private fun treeContainsNumber(node: AccessibilityNodeInfo, digits: String): Boolean {
        val text = node.text?.toString().orEmpty().filter { it.isDigit() }
        val desc = node.contentDescription?.toString().orEmpty().filter { it.isDigit() }
        if (text.contains(digits) || desc.contains(digits)) return true
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            if (treeContainsNumber(child, digits)) return true
        }
        return false
    }

    private fun findCallButton(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        val text = node.text?.toString()?.trim()?.lowercase().orEmpty()
        val desc = node.contentDescription?.toString()?.trim()?.lowercase().orEmpty()
        val className = node.className?.toString().orEmpty()
        val isCallLabel = text == "call" || text == "make call" || text == "place call" ||
            desc == "call" || desc == "make call" || desc == "place call"
        val isButtonLike = className.contains("Button", ignoreCase = true) ||
            node.isClickable || desc == "call"
        if (isCallLabel && isButtonLike && node.isEnabled) return node

        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val match = findCallButton(child)
            if (match != null) return match
        }
        return null
    }

    private fun clickNodeOrParent(node: AccessibilityNodeInfo): Boolean {
        var current: AccessibilityNodeInfo? = node
        repeat(5) {
            val item = current ?: return false
            if (item.isClickable && item.isEnabled) {
                if (item.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return true
            }
            current = item.parent
        }
        return false
    }

    override fun onInterrupt() = Unit
}