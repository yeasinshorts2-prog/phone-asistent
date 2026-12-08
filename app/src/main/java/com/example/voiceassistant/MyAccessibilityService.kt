package com.example.voiceassistant

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class MyAccessibilityService : AccessibilityService() {

    companion object {
        var instance: MyAccessibilityService? = null
    }

    override fun onServiceConnected() { instance = this }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}
    override fun onDestroy() { instance = null; super.onDestroy() }

    // স্ক্রিনে লেখা দেখে বাটনে ট্যাপ (যেমন "Send")
    fun clickByText(text: String): Boolean {
        val root = rootInActiveWindow ?: return false
        val nodes = root.findAccessibilityNodeInfosByText(text)
        for (n in nodes) {
            var node: AccessibilityNodeInfo? = n
            while (node != null) {
                if (node.isClickable) {
                    node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                    return true
                }
                node = node.parent
            }
        }
        return false
    }

    // কন্টেন্ট-ডেসক্রিপশন দিয়ে ট্যাপ (আইকন বাটনের জন্য, যেমন হোয়াটসঅ্যাপের Send)
    fun clickByDescription(desc: String): Boolean {
        val root = rootInActiveWindow ?: return false
        return findAndClick(root, desc)
    }

    private fun findAndClick(node: AccessibilityNodeInfo, desc: String): Boolean {
        if (node.contentDescription?.toString()?.contains(desc, true) == true) {
            var n: AccessibilityNodeInfo? = node
            while (n != null) {
                if (n.isClickable) {
                    n.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                    return true
                }
                n = n.parent
            }
        }
        for (i in 0 until node.childCount) {
            val c = node.getChild(i) ?: continue
            if (findAndClick(c, desc)) return true
        }
        return false
    }
}
