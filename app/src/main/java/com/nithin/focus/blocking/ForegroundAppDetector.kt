package com.nithin.focus.blocking

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context

/** Finds out which app is on the screen. Needs the Usage access permission. */
class ForegroundAppDetector(context: Context) {

    private val usageStats = context.getSystemService(UsageStatsManager::class.java)
    private var lastCheckMillis = 0L
    private var currentPackage: String? = null

    fun currentPackage(): String? {
        val now = System.currentTimeMillis()
        val events = usageStats.queryEvents(searchStart(now), now) ?: return currentPackage
        val event = UsageEvents.Event()
        while (events.getNextEvent(event)) {
            if (event.eventType == APP_OPENED) currentPackage = event.packageName
        }
        lastCheckMillis = now
        return currentPackage
    }

    /** Android can report events a little late, so each check overlaps the one before. */
    private fun searchStart(now: Long): Long {
        val neverChecked = lastCheckMillis == 0L
        val clockMovedBack = lastCheckMillis > now
        return if (neverChecked || clockMovedBack) now - FIRST_LOOK_BACK else lastCheckMillis - OVERLAP
    }

    private companion object {
        /** Same value as ACTIVITY_RESUMED, which only has that name from Android 10. */
        @Suppress("DEPRECATION")
        const val APP_OPENED = UsageEvents.Event.MOVE_TO_FOREGROUND
        const val FIRST_LOOK_BACK = 60 * 60 * 1000L
        const val OVERLAP = 5_000L
    }
}
