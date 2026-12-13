package com.intellectus.scwn

import android.animation.ValueAnimator
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible

private enum class Tab(val viewId: Int, val label: Int, val icon: Int) {
    HOME(R.id.tab_home, R.string.home, R.drawable.ic_home),
    FILES(R.id.tab_files, R.string.files, R.drawable.ic_files),
    ACTIVITY(R.id.tab_activity, R.string.activity_label, R.drawable.ic_activity),
    SETTINGS(R.id.tab_settings, R.string.settings, R.drawable.ic_settings)
}

class MainActivity : AppCompatActivity() {
    private lateinit var homeScreen: HomeScreen
    private var current = Tab.HOME
    private val offsets = Bundle()
    private val backToHome = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() = select(Tab.HOME)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.Theme_SCANNew)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val safe = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout() or
                    WindowInsetsCompat.Type.ime()
            )
            view.setPadding(safe.left, safe.top, safe.right, safe.bottom)
            insets
        }
        onBackPressedDispatcher.addCallback(this, backToHome)
        homeScreen = HomeScreen(this, savedInstanceState?.getBundle("home")) { select(Tab.FILES) }
        findViewById<TabPage>(R.id.page).apply {
            enabledForTabs = { this@MainActivity.findViewById<View>(R.id.dock_holder).isVisible }
            onSwipe = { gesture, x, y ->
                val next = gesture.finish(x, y, current.ordinal, Tab.entries.size)
                select(Tab.entries[next])
            }
        }
        val dock = findViewById<LinearLayout>(R.id.dock)
        val labels = mutableListOf<TextView>()
        Tab.entries.forEach { tab ->
            val button = layoutInflater.inflate(R.layout.nav_tab, dock, false)
            button.id = tab.viewId
            button.contentDescription = getString(tab.label)
            button.findViewById<ImageView>(R.id.tab_icon).setImageResource(tab.icon)
            val label = button.findViewById<TextView>(R.id.tab_label)
            label.setText(tab.label)
            labels.add(label)
            button.setOnClickListener { select(tab) }
            // Leave the centre slot for the raised creation button.
            dock.addView(button, if (tab.ordinal < 2) tab.ordinal else tab.ordinal + 1)
        }
        // Keep the four labels consistent when the font scale or window width changes.
        dock.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
            val fit = labels.all { label ->
                label.paint.measureText(label.text.toString()) + 2 <= (label.parent as View).width
            }
            labels.forEach { it.isVisible = fit }
        }
        findViewById<View>(R.id.create).apply { clipToOutline = true }.setOnClickListener {
            val manager = supportFragmentManager
            if (!manager.isStateSaved && manager.findFragmentByTag("create") == null) {
                CreateSheet().showNow(manager, "create")
            }
        }
        savedInstanceState?.getBundle("offsets")?.let { offsets.putAll(it) }
        val restored = savedInstanceState?.getString("tab")
        select(Tab.entries.firstOrNull { it.name == restored } ?: Tab.HOME, initial = true)
    }

    private fun select(tab: Tab, initial: Boolean = false) {
        if (!initial && tab == current) return
        val page = findViewById<ScrollView>(R.id.page)
        if (!initial) offsets.putInt(current.name, page.scrollY)
        val direction = tab.ordinal.compareTo(current.ordinal)
        current = tab
        backToHome.isEnabled = tab != Tab.HOME
        Tab.entries.forEach { findViewById<View>(it.viewId).isSelected = it == tab }
        val home = tab == Tab.HOME
        findViewById<View>(R.id.home_body).isVisible = home
        findViewById<View>(R.id.other_panel).isVisible = !home
        findViewById<TextView>(R.id.other_title).apply {
            isVisible = !home
            if (!home) setText(tab.label)
        }
        page.post { if (current == tab) page.scrollTo(0, offsets.getInt(tab.name)) }
        page.animate().cancel()
        page.alpha = 1f
        page.translationX = 0f
        if (!initial && ValueAnimator.areAnimatorsEnabled()) {
            page.alpha = 0.65f
            page.translationX = direction * page.width * 0.12f
            page.animate().translationX(0f).alpha(1f).setDuration(180).start()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBundle("home", homeScreen.save())
        offsets.putInt(current.name, findViewById<ScrollView>(R.id.page).scrollY)
        outState.putBundle("offsets", offsets)
        outState.putString("tab", current.name)
        super.onSaveInstanceState(outState)
    }
}
