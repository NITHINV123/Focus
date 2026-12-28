package com.nithin.focus.apps

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.provider.Settings
import android.telecom.TelecomManager

data class InstalledApp(val packageName: String, val name: String, val icon: Drawable)

/** Lists the apps that can be blocked. */
class InstalledApps(private val context: Context) {

    private val packages: PackageManager = context.packageManager

    /** Slow on phones with many apps, so call it from a background thread. */
    fun load(): List<InstalledApp> {
        val neverBlock = essentialPackages()
        return packages.queryIntentActivities(mainIntent(Intent.CATEGORY_LAUNCHER), 0)
            .distinctBy { it.activityInfo.packageName }
            .filter { it.activityInfo.packageName !in neverBlock }
            .map { InstalledApp(it.activityInfo.packageName, it.loadLabel(packages).toString(), it.loadIcon(packages)) }
            .sortedBy { it.name.lowercase() }
    }

    /** Calls, Settings, the home screen and this app must always open. */
    private fun essentialPackages(): Set<String> {
        val phone = context.getSystemService(TelecomManager::class.java)?.defaultDialerPackage
        val settings = Intent(Settings.ACTION_SETTINGS).resolveActivity(packages)?.packageName
        val homeScreens = packages.queryIntentActivities(mainIntent(Intent.CATEGORY_HOME), 0)
            .map { it.activityInfo.packageName }
        return setOfNotNull(context.packageName, phone, settings, "com.android.settings") + homeScreens
    }

    private fun mainIntent(category: String) = Intent(Intent.ACTION_MAIN).addCategory(category)
}
