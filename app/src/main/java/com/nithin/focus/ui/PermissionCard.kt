package com.nithin.focus.ui

import android.app.Activity
import android.os.Build
import android.widget.LinearLayout
import com.nithin.focus.permissions.AppPermission
import com.nithin.focus.permissions.openAppInfo

/** Lists the permissions that are still off, each with a button to turn it on. */
fun Activity.permissionCard(missing: List<AppPermission>): LinearLayout = card().apply {
    val blockingIsOff = missing.any { it.required }
    addSpaced(
        label(
            text = if (blockingIsOff) "Turn these on so blocking works" else "Recommended",
            size = 18f,
            color = if (blockingIsOff) Theme.WARNING else Theme.TEXT,
            bold = true,
        )
    )
    missing.forEach { addSpaced(permissionRow(it), top = 16) }

    val mayBeRestricted = blockingIsOff && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
    if (mayBeRestricted) {
        addSpaced(
            label(
                "Switch greyed out or \"Restricted setting\" shown? Open App info, tap the ⋮ menu " +
                    "at the top, choose \"Allow restricted settings\", then try again.",
                size = 14f,
                color = Theme.MUTED,
            ),
            top = 16,
        )
        addSpaced(secondaryButton("Open App info") { openAppInfo() }, top = 8)
    }
}

private fun Activity.permissionRow(permission: AppPermission): LinearLayout = row().apply {
    val text = column().apply {
        addSpaced(label(permission.title, bold = true))
        addSpaced(label(permission.reason, size = 14f, color = Theme.MUTED))
    }
    addEqual(text)
    addView(primaryButton("Turn on") { permission.request(this@permissionRow) })
}
