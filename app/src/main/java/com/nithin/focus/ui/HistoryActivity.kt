package com.nithin.focus.ui

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import com.nithin.focus.session.FocusRecord
import com.nithin.focus.session.FocusStore
import com.nithin.focus.session.TimeText
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/** Shows study time for the last 7 days and the latest sessions. */
class HistoryActivity : Activity() {

    private val zone: ZoneId = ZoneId.systemDefault()
    private val dayFormat = DateTimeFormatter.ofPattern("EEE")
    private val dateFormat = DateTimeFormatter.ofPattern("d MMM, h:mm a")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val history = FocusStore(this).history
        val week = history.minutesPerDay(LocalDate.now(zone), days = 7, zone = zone)

        val screen = column(padding = 20).apply {
            addSpaced(label("History", size = 24f, bold = true))
            addSpaced(totals(week), top = 20)
            addSpaced(weekChart(week), top = 12)
            addSpaced(label("Latest sessions", size = 18f, bold = true), top = 28)
            if (history.records.isEmpty()) {
                addSpaced(label("Your finished sessions will show here.", color = Theme.MUTED), top = 8)
            }
            history.records.take(LATEST_COUNT).forEach { addSpaced(sessionRow(it), top = 14) }
        }
        setContentView(scrolling(screen))
    }

    private fun totals(week: List<Pair<LocalDate, Int>>): View = row().apply {
        addEqual(total("Today", week.last().second))
        addEqual(total("Last 7 days", week.sumOf { it.second }), start = 12)
    }

    private fun total(title: String, minutes: Int): View = card().apply {
        addSpaced(label(title, size = 14f, color = Theme.MUTED))
        addSpaced(label(TimeText.minutes(minutes), size = 24f, bold = true))
    }

    private fun weekChart(week: List<Pair<LocalDate, Int>>): View = card().apply {
        val longestDay = week.maxOf { it.second }.coerceAtLeast(1)
        week.forEachIndexed { index, (date, minutes) ->
            addSpaced(chartRow(date, minutes, longestDay), top = if (index == 0) 0 else 8)
        }
    }

    private fun chartRow(date: LocalDate, minutes: Int, longestDay: Int): View = row().apply {
        val barHeight = context.dp(12)
        val bar = View(context).apply { background = rounded(Theme.ACCENT) }
        addView(
            label(date.format(dayFormat), size = 14f, color = Theme.MUTED),
            LinearLayout.LayoutParams(context.dp(44), LinearLayout.LayoutParams.WRAP_CONTENT),
        )
        // The bar and the empty space share the width in proportion to the minutes.
        addView(bar, LinearLayout.LayoutParams(0, barHeight, minutes.toFloat()))
        addView(View(context), LinearLayout.LayoutParams(0, barHeight, (longestDay - minutes).toFloat()))
        addView(
            label(TimeText.minutes(minutes), size = 14f).apply { gravity = Gravity.END },
            LinearLayout.LayoutParams(context.dp(72), LinearLayout.LayoutParams.WRAP_CONTENT),
        )
    }

    private fun sessionRow(record: FocusRecord): View = row().apply {
        val startedAt = Instant.ofEpochMilli(record.startedAtMillis).atZone(zone).format(dateFormat)
        val result = if (record.completed) "Completed" else "Stopped early"
        val details = column().apply {
            addSpaced(label(startedAt))
            addSpaced(label("$result, planned ${TimeText.minutes(record.plannedMinutes)}", size = 14f, color = Theme.MUTED))
        }
        addEqual(details)
        addView(label(TimeText.minutes(record.focusedMinutes), size = 18f, bold = true))
    }

    private companion object {
        const val LATEST_COUNT = 30
    }
}
