package com.nithin.focus.ui

import android.annotation.SuppressLint
import android.content.Context
import android.os.SystemClock
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import com.nithin.focus.session.TimeText

/** Shown while a session runs: the countdown and the emergency exit. */
@SuppressLint("ViewConstructor") // Only created from code.
class SessionView(
    context: Context,
    blockedCount: Int,
    private val onEmergencyExit: () -> Unit,
) : LinearLayout(context) {

    private val countdown = context.label("", size = 60f, bold = true).apply { gravity = Gravity.CENTER }
    private val exitHint = context.label("", size = 14f, color = Theme.MUTED).apply { gravity = Gravity.CENTER }
    private val exitButton = context.secondaryButton("") { exitPressed() }
    private val keepGoingButton = context.primaryButton("Keep studying") { cancelExit() }

    /** When the wait began, or null if the user has not asked to exit. */
    private var exitAskedAt: Long? = null

    init {
        orientation = VERTICAL
        val apps = if (blockedCount == 1) "1 app is blocked" else "$blockedCount apps are blocked"
        addSpaced(context.label("Time left", color = Theme.MUTED).apply { gravity = Gravity.CENTER })
        addSpaced(countdown, top = 4)
        addSpaced(context.label(apps, color = Theme.MUTED).apply { gravity = Gravity.CENTER }, top = 4)
        addSpaced(exitHint, top = 56)
        addSpaced(keepGoingButton, top = 12)
        addSpaced(exitButton, top = 12)
        showExitState()
    }

    /** Call this about once a second. */
    fun update(remainingMillis: Long) {
        countdown.text = TimeText.countdown(remainingMillis)
        showExitState()
    }

    /** Also called when the user leaves the screen, so the wait has to be sat through. */
    fun cancelExit() {
        exitAskedAt = null
        showExitState()
    }

    private fun exitPressed() {
        if (exitAskedAt == null) {
            exitAskedAt = SystemClock.elapsedRealtime()
            showExitState()
        } else if (waitLeft() == 0L) {
            onEmergencyExit()
        }
    }

    private fun waitLeft(): Long {
        val askedAt = exitAskedAt ?: return EXIT_WAIT_MILLIS
        return (askedAt + EXIT_WAIT_MILLIS - SystemClock.elapsedRealtime()).coerceAtLeast(0)
    }

    private fun showExitState() {
        val asked = exitAskedAt != null
        val waitOver = asked && waitLeft() == 0L
        keepGoingButton.visibility = if (asked) View.VISIBLE else View.GONE
        exitButton.isEnabled = !asked || waitOver
        exitButton.alpha = if (exitButton.isEnabled) 1f else 0.6f
        exitButton.text = when {
            !asked -> "Emergency exit"
            waitOver -> "End session now"
            else -> "Wait ${TimeText.countdown(waitLeft())}"
        }
        exitHint.text = if (asked) "Stay on this screen until the wait ends. Do you really need to stop?" else ""
    }

    private companion object {
        const val EXIT_WAIT_MILLIS = 60_000L
    }
}
