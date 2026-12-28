package com.nithin.focus.blocking

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.nithin.focus.R
import com.nithin.focus.ui.MainActivity

/** Builds the "session running" and "session complete" notifications. */
class SessionNotifications(private val context: Context) {

    private val manager = context.getSystemService(NotificationManager::class.java)

    init {
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_RUNNING, "Session running", NotificationManager.IMPORTANCE_LOW)
        )
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_DONE, "Session complete", NotificationManager.IMPORTANCE_HIGH)
        )
    }

    /** The countdown runs by itself, so this does not need updating every second. */
    fun running(remainingMillis: Long): Notification = builder(CHANNEL_RUNNING)
        .setContentTitle("Study session running")
        .setContentText("Your chosen apps are blocked")
        .setOngoing(true)
        .setShowWhen(true)
        .setWhen(System.currentTimeMillis() + remainingMillis)
        .setUsesChronometer(true)
        .setChronometerCountDown(true)
        .build()

    fun showCompleted() {
        val notification = builder(CHANNEL_DONE)
            .setContentTitle("Session complete")
            .setContentText("Well done. Your apps are open again.")
            .setAutoCancel(true)
            .build()
        manager.notify(ID_DONE, notification)
    }

    private fun builder(channel: String) = Notification.Builder(context, channel)
        .setSmallIcon(R.drawable.ic_notification)
        .setContentIntent(
            PendingIntent.getActivity(
                context,
                0,
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_IMMUTABLE,
            )
        )

    companion object {
        const val ID_RUNNING = 1
        private const val ID_DONE = 2
        private const val CHANNEL_RUNNING = "running"
        private const val CHANNEL_DONE = "done"
    }
}
