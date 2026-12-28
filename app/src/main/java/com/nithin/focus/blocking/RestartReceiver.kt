package com.nithin.focus.blocking

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.nithin.focus.session.SessionManager

/** Continues a running session after the phone restarts or the app is updated. */
class RestartReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val isRestart = intent.action == Intent.ACTION_BOOT_COMPLETED ||
            intent.action == Intent.ACTION_MY_PACKAGE_REPLACED
        if (isRestart && SessionManager(context).current != null) BlockerService.start(context)
    }
}
