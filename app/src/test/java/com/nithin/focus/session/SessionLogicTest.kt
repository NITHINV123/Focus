package com.nithin.focus.session

import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionLogicTest {

    private val hour = 3_600_000L
    private val start = TimeSnapshot(wallMillis = 1_000_000_000, elapsedMillis = 5_000, bootCount = 7)
    private val session = FocusSession(setOf("com.google.android.youtube"), 2 * hour, start)
    private val india = ZoneId.of("Asia/Kolkata")

    private fun after(millis: Long) =
        start.copy(wallMillis = start.wallMillis + millis, elapsedMillis = start.elapsedMillis + millis)

    @Test
    fun `blocks only the chosen apps`() {
        assertTrue(session.blocks("com.google.android.youtube"))
        assertFalse(session.blocks("com.whatsapp"))
        assertFalse(session.blocks(null))
    }

    @Test
    fun `two hour session ends at two hours and not before`() {
        assertFalse(session.isFinished(after(2 * hour - 1)))
        assertTrue(session.isFinished(after(2 * hour)))
        assertEquals(0, session.remainingMillis(after(5 * hour)))
    }

    @Test
    fun `moving the phone clock forward does not end the session`() {
        val cheating = after(hour).copy(wallMillis = start.wallMillis + 10 * hour)
        assertEquals(hour, session.remainingMillis(cheating))
    }

    @Test
    fun `session continues after a restart`() {
        val restarted = TimeSnapshot(start.wallMillis + hour, elapsedMillis = 20_000, bootCount = 8)
        assertEquals(hour, session.remainingMillis(restarted))
    }

    @Test
    fun `clock behind the start time after a restart never gives more than the full time`() {
        val restarted = TimeSnapshot(wallMillis = 0, elapsedMillis = 20_000, bootCount = 8)
        assertEquals(2 * hour, session.remainingMillis(restarted))
    }

    @Test
    fun `history survives saving and skips damaged lines`() {
        val history = FocusHistory(listOf(FocusRecord(2, 60, 60), FocusRecord(1, 30, 12)))
        assertEquals(history, FocusHistory.decode(history.encode()))
        assertEquals(history, FocusHistory.decode(history.encode() + "\nbroken\n1,x,3"))
        assertEquals(emptyList<FocusRecord>(), FocusHistory.decode("").records)
    }

    @Test
    fun `minutes are added up per day`() {
        val today = LocalDate.of(2026, 12, 28)
        fun at(date: LocalDate) = date.atTime(10, 0).atZone(india).toInstant().toEpochMilli()
        val history = FocusHistory(
            listOf(
                FocusRecord(at(today), 60, 60),
                FocusRecord(at(today), 30, 15),
                FocusRecord(at(today.minusDays(2)), 25, 25),
                FocusRecord(at(today.minusDays(9)), 25, 25),
            )
        )
        assertEquals(listOf(25, 0, 75), history.minutesPerDay(today, 3, india).map { it.second })
    }

    @Test
    fun `time is easy to read`() {
        assertEquals("25m", TimeText.minutes(25))
        assertEquals("2h", TimeText.minutes(120))
        assertEquals("1h 30m", TimeText.minutes(90))
        assertEquals("2:00:00", TimeText.countdown(2 * hour))
        assertEquals("0:01", TimeText.countdown(1))
        assertEquals("0:00", TimeText.countdown(0))
    }
}
