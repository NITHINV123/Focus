package com.nithin.focus.ui

import android.app.Activity
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.widget.BaseAdapter
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.TextView
import com.nithin.focus.apps.InstalledApp
import com.nithin.focus.apps.InstalledApps
import com.nithin.focus.session.FocusStore
import kotlin.concurrent.thread

/** Lets the user tick the apps to block. Each tick is saved straight away. */
class AppPickerActivity : Activity() {

    private lateinit var store: FocusStore
    private lateinit var status: TextView
    private val adapter = AppAdapter()
    private var allApps: List<InstalledApp> = emptyList()
    private var search = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        store = FocusStore(this)
        status = label("Loading your apps…", color = Theme.MUTED)
        setContentView(buildScreen())
        loadApps()
    }

    private fun buildScreen(): View = column(padding = 20).apply {
        addSpaced(label("Apps to block", size = 24f, bold = true))
        addSpaced(searchBox(), top = 12)
        addSpaced(status, top = 8)
        addView(appList(), LinearLayout.LayoutParams(MATCH_PARENT, 0, 1f))
        addSpaced(primaryButton("Done") { finish() }, top = 12)
    }

    private fun searchBox() = EditText(this).apply {
        hint = "Search apps"
        setTextColor(Theme.TEXT)
        setHintTextColor(Theme.MUTED)
        setSingleLine()
        addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(text: Editable) {
                search = text.toString().trim()
                showApps()
            }

            override fun beforeTextChanged(text: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(text: CharSequence?, start: Int, before: Int, count: Int) = Unit
        })
    }

    private fun appList() = ListView(this).apply {
        divider = null
        adapter = this@AppPickerActivity.adapter
        setOnItemClickListener { _, _, position, _ -> toggle(position) }
    }

    private fun loadApps() {
        thread {
            val apps = InstalledApps(applicationContext).load()
            runOnUiThread {
                allApps = apps
                forgetRemovedApps()
                showApps()
            }
        }
    }

    /** An uninstalled app would still count as chosen, but could not be unticked. */
    private fun forgetRemovedApps() {
        val installed = allApps.map { it.packageName }.toSet()
        store.selectedPackages = store.selectedPackages intersect installed
    }

    private fun showApps() {
        if (allApps.isEmpty()) return
        // Chosen apps come first, so they are easy to review.
        val chosen = store.selectedPackages
        adapter.apps = allApps
            .filter { it.name.contains(search, ignoreCase = true) }
            .sortedByDescending { it.packageName in chosen }
        showStatus()
    }

    private fun toggle(position: Int) {
        val app = adapter.apps[position].packageName
        val chosen = store.selectedPackages
        store.selectedPackages = if (app in chosen) chosen - app else chosen + app
        adapter.notifyDataSetChanged()
        showStatus()
    }

    private fun showStatus() {
        status.text = if (adapter.apps.isEmpty()) "No app found" else "${store.selectedPackages.size} chosen"
    }

    private inner class AppAdapter : BaseAdapter() {

        var apps: List<InstalledApp> = emptyList()
            set(value) {
                field = value
                notifyDataSetChanged()
            }

        override fun getCount() = apps.size
        override fun getItem(position: Int) = apps[position]
        override fun getItemId(position: Int) = position.toLong()

        override fun getView(position: Int, recycled: View?, parent: ViewGroup): View {
            val row = recycled as? AppRow ?: AppRow()
            val app = apps[position]
            row.show(app, isChosen = app.packageName in store.selectedPackages)
            return row
        }
    }

    private inner class AppRow : LinearLayout(this@AppPickerActivity) {

        private val icon = ImageView(context)
        private val name = context.label("")

        // The whole row handles the tap, so the box itself must not take it.
        private val checkBox = CheckBox(context).apply {
            isClickable = false
            isFocusable = false
        }

        init {
            gravity = android.view.Gravity.CENTER_VERTICAL
            setPadding(0, context.dp(10), 0, context.dp(10))
            addView(icon, LayoutParams(context.dp(40), context.dp(40)))
            addEqual(name, start = 16)
            addView(checkBox)
        }

        fun show(app: InstalledApp, isChosen: Boolean) {
            icon.setImageDrawable(app.icon)
            name.text = app.name
            checkBox.isChecked = isChosen
        }
    }
}
