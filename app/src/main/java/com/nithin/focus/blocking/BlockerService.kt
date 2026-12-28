package com.nithin.focus.blocking

import android.app.AlarmManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import com.nithin.focus.session.FocusSession
import com.nithin.focus.session.SessionManager

/** Runs during a session. Checks the open app again and again, and covers it if it is blocked. */
class BlockerService : Service() {

    private val handler = Handler(Looper.getMainLooper())
    private val checkAgain = Runnable { check() }

    private lateinit var sessions: SessionManager
    private lateinit var detector: ForegroundAppDetector
    private lateinit var blockScreen: BlockScreen
    private lateinit var notifications: SessionNotifications
    private lateinit var power: PowerManager

    override fun onCreate() {
        super.onCreate()
        sessions = SessionManager(this)
        detector = ForegroundAppDetector(this)
        blockScreen = BlockScreen(this)
        notifications = SessionNotifications(this)
        power = getSystemService(PowerManager::class.java)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val remaining = sessions.current?.remainingMillis(sessions.now()) ?: 0
        // Android requires this call on every start, even when the session is already over.
        showRunningNotification(remaining)
        if (remaining > 0) wakeUpAfter(remaining)
        check()
        return START_STICKY
    }

    override fun onDestroy() {
        handler.removeCallbacks(checkAgain)
        blockScreen.hide()
        getSystemService(AlarmManager::class.java).cancel(wakeUpIntent())
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun check() {
        handler.removeCallbacks(checkAgain)
        if (sessions.finishIfDue()) notifications.showCompleted()

        val session = sessions.current
        if (session == null) {
            stopSelf()
            return
        }
        if (power.isInteractive) coverIfBlocked(session)
        handler.postDelayed(checkAgain, if (power.isInteractive) CHECK_SCREEN_ON else CHECK_SCREEN_OFF)
    }

    private fun coverIfBlocked(session: FocusSession) {
        if (session.blocks(detector.currentPackage())) {
            blockScreen.show(session.remainingMillis(sessions.now()))
        } else {
            blockScreen.hide()
        }
    }

    private fun showRunningNotification(remainingMillis: Long) {
        val notification = notifications.running(remainingMillis)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                SessionNotifications.ID_RUNNING,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
            )
        } else {
            startForeground(SessionNotifications.ID_RUNNING, notification)
        }
    }

    /** A sleeping phone pauses the checks, so an alarm ends the session on time. */
    private fun wakeUpAfter(remainingMillis: Long) {
        val alarms = getSystemService(AlarmManager::class.java)
        val time = SystemClock.elapsedRealtime() + remainingMillis
        val exactAllowed = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarms.canScheduleExactAlarms()
        if (exactAllowed) {
            alarms.setExactAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, time, wakeUpIntent())
        } else {
            alarms.setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, time, wakeUpIntent())
        }
    }

    private fun wakeUpIntent(): PendingIntent = PendingIntent.getForegroundService(
        this,
        0,
        Intent(this, BlockerService::class.java),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    companion object {
        private const val CHECK_SCREEN_ON = 700L
        private const val CHECK_SCREEN_OFF = 3_000L

        fun start(context: Context) {
            context.startForegroundService(Intent(context, BlockerService::class.java))
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, BlockerService::class.java))
        }
    }
}
