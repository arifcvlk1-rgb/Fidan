package com.fidan.odak

import android.accessibilityservice.AccessibilityService
import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast

/** Seans sırasında TikTok / Instagram açılırsa ana ekrana geri atar. */
class BlockerService : AccessibilityService() {

    companion object {
        val BLOCKED = setOf(
            "com.instagram.android",
            "com.instagram.lite",
            "com.zhiliaoapp.musically",
            "com.zhiliaoapp.musically.go",
            "com.ss.android.ugc.trill"
        )

        fun isEnabled(c: Context): Boolean {
            val enabled = Settings.Secure.getString(
                c.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            ) ?: return false
            val cn = ComponentName(c, BlockerService::class.java)
            val short = cn.flattenToShortString()
            val full = cn.flattenToString()
            return enabled.split(':').any {
                it.equals(short, ignoreCase = true) || it.equals(full, ignoreCase = true)
            }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return
        if (pkg !in BLOCKED) return
        if (!Store.isBlocking(this)) return

        performGlobalAction(GLOBAL_ACTION_HOME)
        Toast.makeText(this, "Odak modundasın 🌱 Fidanın büyüyor!", Toast.LENGTH_SHORT).show()
    }

    override fun onInterrupt() {}
}
