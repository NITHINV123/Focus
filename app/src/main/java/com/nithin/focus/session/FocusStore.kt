package com.nithin.focus.session

import android.content.Context
import android.content.SharedPreferences

/** Saves everything the app remembers: choices, the running session and past sessions. */
class FocusStore(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("focus", Context.MODE_PRIVATE)

    var selectedPackages: Set<String>
        get() = prefs.getStringSet(KEY_SELECTED, null).orEmpty().toSet()
        set(value) = prefs.edit().putStringSet(KEY_SELECTED, value).apply()

    var durationMinutes: Int
        get() = prefs.getInt(KEY_DURATION, DEFAULT_MINUTES)
        set(value) = prefs.edit().putInt(KEY_DURATION, value).apply()

    var history: FocusHistory
        get() = FocusHistory.decode(prefs.getString(KEY_HISTORY, null).orEmpty())
        set(value) = prefs.edit().putString(KEY_HISTORY, value.encode()).apply()

    var session: FocusSession?
        get() {
            val duration = prefs.getLong(KEY_SESSION_DURATION, 0)
            if (duration <= 0) return null
            return FocusSession(
                blockedPackages = prefs.getStringSet(KEY_SESSION_APPS, null).orEmpty().toSet(),
                durationMillis = duration,
                startedAt = TimeSnapshot(
                    wallMillis = prefs.getLong(KEY_SESSION_WALL, 0),
                    elapsedMillis = prefs.getLong(KEY_SESSION_ELAPSED, 0),
                    bootCount = prefs.getInt(KEY_SESSION_BOOT, 0),
                ),
            )
        }
        set(value) {
            val editor = prefs.edit()
            if (value == null) {
                editor.remove(KEY_SESSION_DURATION)
            } else {
                editor.putStringSet(KEY_SESSION_APPS, value.blockedPackages)
                    .putLong(KEY_SESSION_DURATION, value.durationMillis)
                    .putLong(KEY_SESSION_WALL, value.startedAt.wallMillis)
                    .putLong(KEY_SESSION_ELAPSED, value.startedAt.elapsedMillis)
                    .putInt(KEY_SESSION_BOOT, value.startedAt.bootCount)
            }
            // commit() writes at once, so a sudden restart cannot lose the session.
            editor.commit()
        }

    private companion object {
        const val DEFAULT_MINUTES = 60
        const val KEY_SELECTED = "selected_packages"
        const val KEY_DURATION = "duration_minutes"
        const val KEY_HISTORY = "history"
        const val KEY_SESSION_APPS = "session_packages"
        const val KEY_SESSION_DURATION = "session_duration"
        const val KEY_SESSION_WALL = "session_start_wall"
        const val KEY_SESSION_ELAPSED = "session_start_elapsed"
        const val KEY_SESSION_BOOT = "session_start_boot"
    }
}
