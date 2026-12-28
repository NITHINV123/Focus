package com.nithin.focus.blocking

import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import com.nithin.focus.session.TimeText
import com.nithin.focus.ui.Theme
import com.nithin.focus.ui.addSpaced
import com.nithin.focus.ui.column
import com.nithin.focus.ui.label
import com.nithin.focus.ui.primaryButton

/** The full screen cover shown on top of a blocked app. */
class BlockScreen(private val context: Context) {

    private val windowManager = context.getSystemService(WindowManager::class.java)
    private val audioManager = context.getSystemService(AudioManager::class.java)

    /** Taking over the sound makes a playing video pause behind the cover. */
    private val pauseOtherAudio = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()
        )
        .setOnAudioFocusChangeListener { }
        .build()

    private var cover: View? = null
    private var countdown: TextView? = null

    fun show(remainingMillis: Long) {
        if (cover == null && Settings.canDrawOverlays(context)) addCover()
        countdown?.text = TimeText.countdown(remainingMillis)
    }

    fun hide() {
        val view = cover ?: return
        windowManager.removeView(view)
        audioManager.abandonAudioFocusRequest(pauseOtherAudio)
        cover = null
        countdown = null
    }

    private fun addCover() {
        val view = buildView()
        windowManager.addView(view, layoutParams())
        audioManager.requestAudioFocus(pauseOtherAudio)
        cover = view
    }

    private fun buildView(): LinearLayout = context.column(padding = 32).apply {
        gravity = Gravity.CENTER
        setBackgroundColor(Theme.BACKGROUND)
        isClickable = true // Stops touches from reaching the app below.

        val time = context.label("", size = 56f, bold = true).apply { gravity = Gravity.CENTER }
        countdown = time

        addSpaced(context.label("Stay focused", size = 24f, bold = true).apply { gravity = Gravity.CENTER })
        addSpaced(time, top = 16)
        addSpaced(
            context.label("This app opens again when your session ends.", color = Theme.MUTED)
                .apply { gravity = Gravity.CENTER },
            top = 8,
        )
        addSpaced(context.primaryButton("Go to home screen") { openHomeScreen() }, top = 40)
    }

    private fun openHomeScreen() {
        val home = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_HOME)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(home)
    }

    private fun layoutParams() = WindowManager.LayoutParams(
        WindowManager.LayoutParams.MATCH_PARENT,
        WindowManager.LayoutParams.MATCH_PARENT,
        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
        PixelFormat.OPAQUE,
    )
}
