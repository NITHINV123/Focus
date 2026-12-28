package com.nithin.focus.ui

import android.content.Context
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

/* Small building blocks shared by every screen. */

fun Context.dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

fun Context.column(padding: Int = 0): LinearLayout = LinearLayout(this).apply {
    orientation = LinearLayout.VERTICAL
    setPadding(dp(padding), dp(padding), dp(padding), dp(padding))
}

fun Context.row(): LinearLayout = LinearLayout(this).apply {
    orientation = LinearLayout.HORIZONTAL
    gravity = Gravity.CENTER_VERTICAL
}

fun Context.card(): LinearLayout = column(padding = 16).apply { background = rounded(Theme.CARD) }

fun Context.label(
    text: String,
    size: Float = 16f,
    color: Int = Theme.TEXT,
    bold: Boolean = false,
): TextView = TextView(this).apply {
    this.text = text
    setTextColor(color)
    setTextSize(TypedValue.COMPLEX_UNIT_SP, size)
    if (bold) typeface = Typeface.DEFAULT_BOLD
}

fun Context.primaryButton(text: String, onClick: () -> Unit): Button =
    button(text, Theme.ACCENT, Theme.ON_ACCENT, onClick)

fun Context.secondaryButton(text: String, onClick: () -> Unit): Button =
    button(text, Theme.CARD, Theme.TEXT, onClick)

private fun Context.button(text: String, fill: Int, textColor: Int, onClick: () -> Unit) = Button(this).apply {
    this.text = text
    isAllCaps = false
    stateListAnimator = null
    background = rounded(fill)
    minHeight = dp(52)
    minimumWidth = 0
    minWidth = 0
    setTextColor(textColor)
    setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
    setOnClickListener { onClick() }
}

fun Context.rounded(color: Int): GradientDrawable = GradientDrawable().apply {
    setColor(color)
    cornerRadius = dp(12).toFloat()
}

fun Context.scrolling(content: View): ScrollView = ScrollView(this).apply {
    isFillViewport = true
    addView(content)
}

/** Adds a full width view with a gap above it. */
fun LinearLayout.addSpaced(view: View, top: Int = 0) {
    addView(view, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply { topMargin = context.dp(top) })
}

/** Adds a view that shares the row's width equally with the others. */
fun LinearLayout.addEqual(view: View, start: Int = 0) {
    addView(view, LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f).apply { marginStart = context.dp(start) })
}
