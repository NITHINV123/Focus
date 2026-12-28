package com.nithin.focus.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Toast
import com.nithin.focus.blocking.BlockerService
import com.nithin.focus.permissions.AppPermission
import com.nithin.focus.session.FocusSession
import com.nithin.focus.session.FocusStore
import com.nithin.focus.session.SessionManager

/** The home screen of the app. Shows either the setup or the running session. */
class MainActivity : Activity() {

    private val handler = Handler(Looper.getMainLooper())
    private val tick = Runnable { onTick() }

    private lateinit var store: FocusStore
    private lateinit var sessions: SessionManager
    private var sessionView: SessionView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        store = FocusStore(this)
        sessions = SessionManager(this)
    }

    override fun onResume() {
        super.onResume()
        // If the phone stopped the blocker, opening the app brings it back.
        if (sessions.current != null) BlockerService.start(this)
        render()
        onTick()
    }

    override fun onPause() {
        handler.removeCallbacks(tick)
        sessionView?.cancelExit()
        super.onPause()
    }

    private fun onTick() {
        handler.removeCallbacks(tick)
        val session = sessions.current
        val screenIsOutOfDate = (session != null) != (sessionView != null)
        if (screenIsOutOfDate) render()
        if (session != null) {
            sessionView?.update(session.remainingMillis(sessions.now()))
        }
        handler.postDelayed(tick, TICK_MILLIS)
    }

    private fun render() {
        val session = sessions.current
        val missing = AppPermission.missing(this)
        val screen = column(padding = 20).apply {
            addSpaced(header())
            if (missing.isNotEmpty()) addSpaced(permissionCard(missing), top = 20)
            addSpaced(if (session == null) setupView() else runningView(session), top = 40)
        }
        setContentView(scrolling(screen))
    }

    private fun header(): View = row().apply {
        addEqual(label("Focus", size = 24f, bold = true))
        addView(secondaryButton("History") { open(HistoryActivity::class.java) })
    }

    private fun setupView(): View {
        sessionView = null
        return SetupView(
            context = this,
            store = store,
            onChooseApps = { open(AppPickerActivity::class.java) },
            onStart = ::startSession,
        )
    }

    private fun runningView(session: FocusSession): View =
        SessionView(this, session.blockedPackages.size, onEmergencyExit = ::endSession).also { sessionView = it }

    private fun startSession() {
        val problem = when {
            store.selectedPackages.isEmpty() -> "Choose at least one app to block"
            AppPermission.missing(this).any { it.required } -> "Turn on the permissions at the top first"
            else -> null
        }
        if (problem != null) {
            Toast.makeText(this, problem, Toast.LENGTH_LONG).show()
            return
        }
        sessions.start(store.selectedPackages, store.durationMinutes)
        onTick()
    }

    private fun endSession() {
        sessions.endEarly()
        onTick()
    }

    private fun open(screen: Class<out Activity>) = startActivity(Intent(this, screen))

    private companion object {
        const val TICK_MILLIS = 500L
    }
}
