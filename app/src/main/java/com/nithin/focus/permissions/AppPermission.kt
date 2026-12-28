package com.nithin.focus.permissions

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.AppOpsManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.os.Process
import android.provider.Settings

/** Each permission the app needs, why it needs it, and how to ask for it. */
enum class AppPermission(val title: String, val reason: String, val required: Boolean) {

    USAGE_ACCESS("Usage access", "To see when a blocked app is opened", required = true) {
        override fun isGranted(context: Context): Boolean {
            val appOps = context.getSystemService(AppOpsManager::class.java)
            @Suppress("DEPRECATION") // The newer method needs Android 10.
            val mode = appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName,
            )
            return mode == AppOpsManager.MODE_ALLOWED
        }

        override fun request(activity: Activity) =
            activity.openSettings(Settings.ACTION_USAGE_ACCESS_SETTINGS)
    },

    DRAW_OVER_APPS("Display over other apps", "To cover a blocked app", required = true) {
        override fun isGranted(context: Context) = Settings.canDrawOverlays(context)

        override fun request(activity: Activity) =
            activity.openSettings(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, activity.packageUri())
    },

    IGNORE_BATTERY_LIMITS("Run without battery limits", "So the phone does not stop a session", required = false) {
        override fun isGranted(context: Context) = context.getSystemService(PowerManager::class.java)
            .isIgnoringBatteryOptimizations(context.packageName)

        @SuppressLint("BatteryLife")
        override fun request(activity: Activity) =
            activity.openSettings(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, activity.packageUri())
    },

    NOTIFICATIONS("Notifications", "To show the countdown and tell you when you finish", required = false) {
        override fun isGranted(context: Context) =
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

        override fun request(activity: Activity) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                activity.requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 0)
            }
        }
    };

    abstract fun isGranted(context: Context): Boolean

    abstract fun request(activity: Activity)

    companion object {
        fun missing(context: Context): List<AppPermission> = entries.filterNot { it.isGranted(context) }
    }
}

private fun Context.packageUri(): Uri = Uri.fromParts("package", packageName, null)

/** Some phones leave out a settings page, so the app's own info page is the fallback. */
private fun Activity.openSettings(action: String, data: Uri? = null) {
    try {
        startActivity(Intent(action, data))
    } catch (_: ActivityNotFoundException) {
        openAppInfo()
    }
}

fun Activity.openAppInfo() {
    startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, packageUri()))
}
