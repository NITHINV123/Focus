package com.nithin.focus.ui

import android.annotation.SuppressLint
import android.content.Context
import android.view.Gravity
import android.widget.LinearLayout
import com.nithin.focus.session.FocusStore
import com.nithin.focus.session.TimeText

/** Shown when no session is running: choose the time, choose the apps, start. */
@SuppressLint("ViewConstructor") // Only created from code.
class SetupView(
    context: Context,
    private val store: FocusStore,
    onChooseApps: () -> Unit,
    onStart: () -> Unit,
) : LinearLayout(context) {

    private val durationLabel = context.label("", size = 48f, bold = true).apply { gravity = Gravity.CENTER }

    init {
        orientation = VERTICAL
        addSpaced(context.label("Study for", color = Theme.MUTED).apply { gravity = Gravity.CENTER })
        addSpaced(durationLabel, top = 4)
        addSpaced(stepButtons(), top = 16)
        addSpaced(quickButtons(), top = 8)
        addSpaced(context.secondaryButton(chosenAppsText(), onChooseApps), top = 32)
        addSpaced(context.primaryButton("Start session", onStart), top = 12)
        showDuration()
    }

    private fun stepButtons() = context.row().apply {
        addEqual(context.secondaryButton("− 5 min") { setDuration(store.durationMinutes - STEP) })
        addEqual(context.secondaryButton("+ 5 min") { setDuration(store.durationMinutes + STEP) }, start = 8)
    }

    private fun quickButtons() = context.row().apply {
        QUICK_CHOICES.forEachIndexed { index, minutes ->
            val button = context.secondaryButton(TimeText.minutes(minutes)) { setDuration(minutes) }
            addEqual(button, start = if (index == 0) 0 else 8)
        }
    }

    private fun setDuration(minutes: Int) {
        store.durationMinutes = minutes.coerceIn(STEP, MAX_MINUTES)
        showDuration()
    }

    private fun showDuration() {
        durationLabel.text = TimeText.minutes(store.durationMinutes)
    }

    private fun chosenAppsText() = when (val count = store.selectedPackages.size) {
        0 -> "Choose apps to block"
        1 -> "1 app will be blocked"
        else -> "$count apps will be blocked"
    }

    private companion object {
        const val STEP = 5
        const val MAX_MINUTES = 12 * 60
        val QUICK_CHOICES = listOf(25, 60, 120, 180)
    }
}
