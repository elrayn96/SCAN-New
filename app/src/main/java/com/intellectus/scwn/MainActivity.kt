package com.intellectus.scwn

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
    private lateinit var filesModel: DemoFiles
    private lateinit var explorer: FilesScreen
    private lateinit var panels: InterfaceState
    private lateinit var feed: ActivityPanel
    private lateinit var settingsPanel: SettingsPanel
    private var current = Tab.HOME
    private lateinit var pager: TabPage
    private val backToHome = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() {
            if (current == Tab.FILES && explorer.back()) return
            if (current == Tab.ACTIVITY && feed.back()) return
            if (current == Tab.SETTINGS && settingsPanel.back()) return
            select(Tab.HOME)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.Theme_SCANNew)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        if (savedInstanceState == null) brandLaunch()
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val safe = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout() or
                    WindowInsetsCompat.Type.ime()
            )
            view.setPadding(safe.left, safe.top, safe.right, safe.bottom)
            insets
        }
        onBackPressedDispatcher.addCallback(this, backToHome)
        pager = findViewById(R.id.page)
        @Suppress("DEPRECATION")
        filesModel = savedInstanceState?.getSerializable("files") as? DemoFiles ?: DemoFiles()
        explorer = FilesScreen(this, filesModel) { selecting ->
            findViewById<View>(R.id.files_actions).isVisible = selecting
            if (current == Tab.FILES || selecting) {
                findViewById<View>(R.id.dock_holder).isVisible = !selecting
            }
        }
        homeScreen = HomeScreen(this, filesModel, explorer, savedInstanceState?.getBundle("home")) {
            explorer.recent()
            select(Tab.FILES)
        }
        explorer.onLibraryRendered = homeScreen::refreshLibrary
        if (filesModel.selected.isNotEmpty()) findViewById<View>(R.id.dock_holder).isVisible = false
        pager.addView(explorer.page)
        @Suppress("DEPRECATION")
        panels = savedInstanceState?.getSerializable("panels") as? InterfaceState ?: InterfaceState()
        feed = ActivityPanel(this, panels)
        settingsPanel = SettingsPanel(this, panels)
        listOf(feed, settingsPanel).forEach { panel ->
            panel.render()
            pager.addView(panel.page)
        }
        pager.enabledForTabs = { findViewById<View>(R.id.dock_holder).isVisible }
        pager.onSelected = { markSelected(Tab.entries[it]) }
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
            showCreateMenu()
        }
        savedInstanceState?.getIntArray("pageOffsets")?.forEachIndexed { i, y ->
            val page = pager.getChildAt(i) as? ScrollView
            if (page != null) page.post { page.scrollTo(0, y) }
        }
        val restored = savedInstanceState?.getString("tab")
        select(Tab.entries.firstOrNull { it.name == restored } ?: Tab.HOME, initial = true)
    }

    internal fun showCreateMenu() {
        val manager = supportFragmentManager
        if (!manager.isStateSaved && manager.findFragmentByTag("create") == null) {
            CreateSheet().showNow(manager, "create")
        }
    }

    internal fun openCreation(action: Creation) {
        val examples = if (action == Creation.JOIN) filesModel.pdfExamples() else emptyList()
        val documentIds = examples.filter { filesModel.inDocuments(it.id) }.map { it.id }.toIntArray()
        startActivity(CreateActivity.intent(this, action, examples, documentIds))
    }

    private fun select(tab: Tab, initial: Boolean = false) {
        if (!initial && tab == current) return
        pager.showPage(tab.ordinal, animate = !initial)
        markSelected(tab)
    }

    private fun markSelected(tab: Tab) {
        current = tab
        backToHome.isEnabled = tab != Tab.HOME
        Tab.entries.forEach { findViewById<View>(it.viewId).isSelected = it == tab }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        explorer.save(outState)
        outState.putSerializable("panels", panels)
        outState.putBundle("home", homeScreen.save())
        outState.putIntArray("pageOffsets", IntArray(pager.childCount) { pager.getChildAt(it).scrollY })
        outState.putString("tab", current.name)
        super.onSaveInstanceState(outState)
    }
}
