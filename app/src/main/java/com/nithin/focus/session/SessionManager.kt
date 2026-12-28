package com.nithin.focus.session

import android.content.Context
import android.os.SystemClock
import android.provider.Settings
import com.nithin.focus.blocking.BlockerService

/** The only place that starts and ends sessions. */
class SessionManager(private val context: Context) {

    private val store = FocusStore(context)

    val current: FocusSession? get() = store.session

    fun now() = TimeSnapshot(
        wallMillis = System.currentTimeMillis(),
        elapsedMillis = SystemClock.elapsedRealtime(),
        bootCount = Settings.Global.getInt(context.contentResolver, Settings.Global.BOOT_COUNT, 0),
    )

    fun start(blockedPackages: Set<String>, minutes: Int) {
        if (current != null) return
        store.session = FocusSession(blockedPackages, minutes * MILLIS_PER_MINUTE, now())
        BlockerService.start(context)
    }

    /** Used by the emergency exit. */
    fun endEarly() {
        val session = current ?: return
        close(session)
        BlockerService.stop(context)
    }

    /** Ends the session if its time is up. Returns true if it ended just now. */
    fun finishIfDue(): Boolean {
        val session = current ?: return false
        if (!session.isFinished(now())) return false
        close(session)
        return true
    }

    private fun close(session: FocusSession) {
        val record = FocusRecord(
            startedAtMillis = session.startedAt.wallMillis,
            plannedMinutes = (session.durationMillis / MILLIS_PER_MINUTE).toInt(),
            focusedMinutes = (session.focusedMillis(now()) / MILLIS_PER_MINUTE).toInt(),
        )
        store.session = null
        if (record.focusedMinutes > 0) store.history = store.history.plus(record)
    }

    private companion object {
        const val MILLIS_PER_MINUTE = 60_000L
    }
}
