package com.nithin.focus.session

/** Turns times into short text for the screen. */
object TimeText {

    /** 90 -> "1h 30m" */
    fun minutes(totalMinutes: Int): String {
        val hours = totalMinutes / 60
        val minutes = totalMinutes % 60
        return when {
            hours == 0 -> "${minutes}m"
            minutes == 0 -> "${hours}h"
            else -> "${hours}h ${minutes}m"
        }
    }

    /** 3_661_000 -> "1:01:01". Rounds up, so the countdown reaches 0:00 only at the end. */
    fun countdown(millis: Long): String {
        val totalSeconds = (millis + 999) / 1000
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = (totalSeconds % 60).twoDigits()
        return if (hours > 0) "$hours:${minutes.twoDigits()}:$seconds" else "$minutes:$seconds"
    }

    private fun Long.twoDigits() = toString().padStart(2, '0')
}
