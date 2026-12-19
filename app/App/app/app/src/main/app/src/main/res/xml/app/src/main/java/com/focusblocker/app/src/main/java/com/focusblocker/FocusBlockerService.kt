package com.focusblocker

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class FocusBlockerService : AccessibilityService() {

    private val blockedApps = setOf(
        "com.instagram.android",
        "com.snapchat.android",
        "com.facebook.katana"
    )

    // Edit this list with your YouTube study channels (all lowercase)
    private val studyChannels = setOf(
        "physics wallah",
        "magnet brains",
        "next toppers",
        "dear sir",
        "khan academy"
    )

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val pkg = event?.packageName?.toString() ?: return

        if (pkg in blockedApps) {
            performGlobalAction(GLOBAL_ACTION_HOME)
            return
        }

        if (pkg == "com.google.android.youtube") {
            val root = rootInActiveWindow ?: return

            val shortsNodes = root.findAccessibilityNodeInfosByViewId(
                "com.google.android.youtube:id/reel_player_page_container"
            )
            if (!shortsNodes.isNullOrEmpty()) {
                performGlobalAction(GLOBAL_ACTION_BACK)
                return
            }

            val watchNodes = root.findAccessibilityNodeInfosByViewId(
                "com.google.android.youtube:id/watch_player"
            )
            if (!watchNodes.isNullOrEmpty()) {
                val pageText = collectText(root).lowercase()
                val isStudyVideo = studyChannels.any { pageText.contains(it) }
                if (!isStudyVideo) {
                    performGlobalAction(GLOBAL_ACTION_BACK)
                }
            }
        }
    }

    private fun collectText(node: AccessibilityNodeInfo?): String {
        if (node == null) return ""
        val sb = StringBuilder()
        node.text?.let { sb.append(it).append(" ") }
        for (i in 0 until node.childCount) {
            sb.append(collectText(node.getChild(i)))
        }
        return sb.toString()
    }

    override fun onInterrupt() {}
}
