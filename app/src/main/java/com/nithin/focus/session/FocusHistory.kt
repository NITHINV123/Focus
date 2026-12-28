package com.nithin.focus.session

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** A session that is over. */
data class FocusRecord(
    val startedAtMillis: Long,
    val plannedMinutes: Int,
    val focusedMinutes: Int,
) {
    val completed: Boolean get() = focusedMinutes >= plannedMinutes

    fun date(zone: ZoneId): LocalDate = Instant.ofEpochMilli(startedAtMillis).atZone(zone).toLocalDate()
}

/** Past sessions, newest first. */
data class FocusHistory(val records: List<FocusRecord>) {

    fun plus(record: FocusRecord) = FocusHistory((listOf(record) + records).take(MAX_RECORDS))

    /** Minutes studied on each of the last [days] days, oldest first, ending on [today]. */
    fun minutesPerDay(today: LocalDate, days: Int, zone: ZoneId): List<Pair<LocalDate, Int>> {
        val minutesByDate = records.groupBy { it.date(zone) }
            .mapValues { (_, dayRecords) -> dayRecords.sumOf { it.focusedMinutes } }
        return (days - 1 downTo 0).map { daysAgo ->
            val date = today.minusDays(daysAgo.toLong())
            date to (minutesByDate[date] ?: 0)
        }
    }

    /** One line per record, so it can be saved as plain text. */
    fun encode(): String = records.joinToString("\n") {
        listOf(it.startedAtMillis, it.plannedMinutes, it.focusedMinutes).joinToString(",")
    }

    companion object {
        private const val MAX_RECORDS = 500

        /** Skips any line that cannot be read, so one bad line never loses the rest. */
        fun decode(text: String): FocusHistory = FocusHistory(text.lines().mapNotNull(::decodeLine))

        private fun decodeLine(line: String): FocusRecord? {
            val parts = line.split(",")
            if (parts.size != 3) return null
            return FocusRecord(
                startedAtMillis = parts[0].toLongOrNull() ?: return null,
                plannedMinutes = parts[1].toIntOrNull() ?: return null,
                focusedMinutes = parts[2].toIntOrNull() ?: return null,
            )
        }
    }
}
