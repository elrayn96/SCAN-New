package com.intellectus.scwn

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible

private enum class Tab(val viewId: Int, val label: Int, val icon: Int) {
    HOME(R.id.tab_home, R.string.home, R.drawable.tab_home),
    FILES(R.id.tab_files, R.string.files, R.drawable.tab_files),
    ACTIVITY(R.id.tab_activity, R.string.activity_label, R.drawable.tab_activity),
    SETTINGS(R.id.tab_settings, R.string.settings, R.drawable.tab_settings)
}

class MainActivity : AppCompatActivity() {
    internal companion object {
        var filesFactory:()->DemoFiles = { DemoFiles(false) }
        var panelsFactory:()->InterfaceState = { InterfaceState(false) }
    }
    private lateinit var creation: CreateSheet
    private lateinit var homeScreen: HomeScreen
    private lateinit var filesModel: DemoFiles
    private lateinit var explorer: FilesScreen
    private lateinit var panels: InterfaceState
    internal fun alertAccent() = if (panels.colour == 0) getColor(R.color.accent)
        else Appearance.accent(panels.colour)
    internal lateinit var feed: ActivityPanel
        private set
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
        PdfJob.recover(applicationContext)
        ScanTime.enabled = (applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0 && android.util.Log.isLoggable("ScanTiming",android.util.Log.DEBUG)
        val opening = ScanTime.start()
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        findViewById<View>(android.R.id.content).postOnAnimation { ScanTime.end("homeFrameCallback",opening) }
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
        filesModel = savedInstanceState?.getSerializable("files") as? DemoFiles ?: filesFactory()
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
        panels = savedInstanceState?.getSerializable("panels") as? InterfaceState ?: panelsFactory()
        feed = ActivityPanel(this, panels)
        settingsPanel = SettingsPanel(this, panels)
        feed.render()
        pager.addView(feed.page)
        if (savedInstanceState != null) settingsPanel.render()
        else pager.postOnAnimation { pager.post { if (!isDestroyed) settingsPanel.render() } }
        pager.addView(settingsPanel.page)
        pager.enabledForTabs = { findViewById<View>(R.id.dock_holder).isVisible }
        pager.onSelected = { markSelected(Tab.entries[it]) }
        val dock = findViewById<LinearLayout>(R.id.dock)
        Tab.entries.forEach { tab ->
            val button = layoutInflater.inflate(R.layout.nav_tab, dock, false)
            button.id = tab.viewId
            button.contentDescription = getString(tab.label)
            button.tooltipText = button.contentDescription
            button.findViewById<ImageView>(R.id.tab_icon).setImageResource(tab.icon)
            button.setOnClickListener { select(tab) }
            // Leave the centre slot for the raised creation button.
            dock.addView(button, if (tab.ordinal < 2) tab.ordinal else tab.ordinal + 1)
        }
        findViewById<View>(R.id.create).apply { clipToOutline = true; tooltipText = contentDescription }.setOnClickListener {
            showCreateMenu()
        }
        savedInstanceState?.getIntArray("pageOffsets")?.forEachIndexed { i, y ->
            val page = pager.getChildAt(i) as? ScrollView
            if (page != null) page.post { page.scrollTo(0, y) }
        }
        creation = CreateSheet(this)
        findViewById<CreationDock>(R.id.dock_holder).open = { if (!creation.open) showCreateMenu() }
        if (savedInstanceState?.getBoolean("createOpen") == true) creation.show(true)
        val restored = savedInstanceState?.getString("tab")
        select(Tab.entries.firstOrNull { it.name == restored } ?: Tab.HOME, initial = true)
    }

    internal fun showCreateMenu() {
        creation.show(!creation.open)
    }

    internal fun openCreation(action: Creation) {
        if(action==Creation.IMAGES || action==Creation.PDF) {
            startActivity(android.content.Intent(this,ScanActivity::class.java)
                .putExtra("import",action==Creation.PDF).putExtra("scanAccent",alertAccent()))
            return
        }
        if (action == Creation.SCAN) {
            startActivity(android.content.Intent(this, ScanActivity::class.java).putExtra("scanAccent", alertAccent()))
            return
        }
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
        if (current != tab) {
            currentFocus?.let { it.keyboard(false); it.clearFocus() }
        }
        current = tab
        homeScreen.setActive(tab == Tab.HOME)
        backToHome.isEnabled = tab != Tab.HOME
        Tab.entries.forEach { target ->
            val button = findViewById<View>(target.viewId)
            val active = target == tab
            if (button.isSelected != active) {
                button.isSelected = active
                val icon = button.findViewById<ImageView>(R.id.tab_icon)
                icon.animate().cancel()
                icon.scaleX = 0.86f
                icon.scaleY = 0.86f
                icon.animate().scaleX(1f).scaleY(1f).setDuration(160).start()
            }
        }
    }

    private val progressListener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _,key ->
        if(key=="progress") feed.render()
        if(key=="unread") homeScreen.refreshBadge()
    }
    private val publicationListener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _,_ -> refreshExports() }
    private fun refreshExports() {
        if (filesModel.sync(publishedPdfs())) {
            explorer.refreshPublished()
            homeScreen.refreshLibrary()
            feed.render()
        }
    }
    override fun onStart() {
        super.onStart()
        getSharedPreferences("pdf-destination",MODE_PRIVATE).registerOnSharedPreferenceChangeListener(progressListener)
        feed.render()
        homeScreen.refreshBadge()
        getSharedPreferences("pdf-index",MODE_PRIVATE).registerOnSharedPreferenceChangeListener(publicationListener)
        refreshExports()
    }
    override fun onStop() {
        getSharedPreferences("pdf-destination",MODE_PRIVATE).unregisterOnSharedPreferenceChangeListener(progressListener)
        getSharedPreferences("pdf-index",MODE_PRIVATE).unregisterOnSharedPreferenceChangeListener(publicationListener)
        super.onStop()
    }

    override fun onDestroy() {
        homeScreen.dispose()
        super.onDestroy()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        explorer.save(outState)
        outState.putBoolean("createOpen", creation.open)
        outState.putSerializable("panels", panels)
        outState.putBundle("home", homeScreen.save())
        outState.putIntArray("pageOffsets", IntArray(pager.childCount) { pager.getChildAt(it).scrollY })
        outState.putString("tab", current.name)
        super.onSaveInstanceState(outState)
    }
}
