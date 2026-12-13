package com.intellectus.scwn

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.isVisible
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

internal class MainActivity : StudioBase() {
    private lateinit var pager: TabPage
    private lateinit var dock: View
    private lateinit var search: HomeSearch
    private lateinit var sections: List<LinearLayout>
    private var tabIndex = 0
    private var searchMode = 0
    private var starred = false
    private var grid = false
    private var files = emptyList<StoredPdf>()
    private var drafts = 0
    private var trash = emptyList<java.io.File>()
    private var generation = 0
    private var loaded = false
    private val back = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() {
            if (searchMode > 0) {
                searchMode--
                redraw()
            } else choose(0)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.Theme_SCANNew)
        super.onCreate(savedInstanceState)
        val theme = prefs.getInt("theme",AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        if (AppCompatDelegate.getDefaultNightMode() != theme) AppCompatDelegate.setDefaultNightMode(theme)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        inset(findViewById(R.id.main))
        pager = findViewById(R.id.page)
        dock = findViewById(R.id.dock_holder)
        search = HomeSearch(this,savedInstanceState)
        grid = prefs.getBoolean("grid",false)
        starred = savedInstanceState?.getBoolean("starred") == true
        searchMode = savedInstanceState?.getInt("searchMode") ?: 0
        val bar = findViewById<LinearLayout>(R.id.dock)
        val panels = mutableListOf(findViewById<LinearLayout>(R.id.home_body))
        val labels = mutableListOf<TextView>()
        Tab.entries.forEach { tab ->
            if (tab.ordinal != 0) {
                val panel = ui.column().apply {
                    val pad = ui.dp(16)
                    setPadding(pad,pad,pad,pad)
                }
                panels.add(panel)
                pager.addView(ScrollView(this).apply { addView(panel); isSaveEnabled = false })
            }
            val button = layoutInflater.inflate(R.layout.nav_tab,bar,false)
            button.id = tab.viewId
            button.contentDescription = getString(tab.label)
            button.findViewById<ImageView>(R.id.tab_icon).setImageResource(tab.icon)
            labels.add(button.findViewById<TextView>(R.id.tab_label).apply { setText(tab.label) })
            button.setOnClickListener { choose(tab.ordinal) }
            bar.addView(button,if (tab.ordinal < 2) tab.ordinal else tab.ordinal+1)
        }
        bar.addOnLayoutChangeListener { _,_,_,_,_,_,_,_,_ ->
            val fit = labels.all { it.paint.measureText(it.text.toString())+2 <= (it.parent as View).width }
            labels.forEach { it.isVisible = fit }
        }
        sections = panels
        pager.enabledForTabs = { searchMode == 0 }
        pager.onSelected = { mark(it) }
        findViewById<View>(R.id.create).setOnClickListener {
            if (!supportFragmentManager.isStateSaved && supportFragmentManager.findFragmentByTag("create")==null)
                CreateSheet().showNow(supportFragmentManager,"create")
        }
        onBackPressedDispatcher.addCallback(this,back)
        choose(savedInstanceState?.getInt("tab") ?: 0,false)
        if (savedInstanceState == null) receive()
    }

    @Suppress("DEPRECATION")
    private fun receive() {
        val list = runCatching {
            when (intent.action) {
                Intent.ACTION_SEND -> listOfNotNull(intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM))
                Intent.ACTION_SEND_MULTIPLE -> intent.getParcelableArrayListExtra<Uri>(Intent.EXTRA_STREAM).orEmpty()
                else -> emptyList()
            }
        }.getOrDefault(emptyList())
        if (list.isEmpty()) return
        if (list.any { it.scheme != "content" || it.authority == "$packageName.share" ||
                checkUriPermission(it,android.os.Process.myPid(),android.os.Process.myUid(),
                    Intent.FLAG_GRANT_READ_URI_PERMISSION) != android.content.pm.PackageManager.PERMISSION_GRANTED }) {
            notice(R.string.job_error)
            return
        }
        confirm(R.string.import_files,getString(R.string.receive_files,list.size)) {
            startActivity(Intent(this,StudioActivity::class.java)
                .putExtra("mode",if (intent.type == "application/pdf") "PDF" else "IMAGES")
                .putParcelableArrayListExtra("input",ArrayList(list)))
        }
    }

    fun startEditor(mode: String) {
        startActivity(Intent(this,StudioActivity::class.java).putExtra("mode",mode))
    }

    private fun mark(index: Int) {
        tabIndex = index
        back.isEnabled = index != 0 || searchMode != 0
        Tab.entries.forEach { tab ->
            val button = findViewById<View>(tab.viewId)
            button.isSelected = tab.ordinal == index
            val icon = button.findViewById<ImageView>(R.id.tab_icon)
            if (button.isSelected) icon.setColorFilter(prefs.getInt("accent",getColor(R.color.accent)))
            else icon.clearColorFilter()
        }
    }

    private fun choose(index: Int, animate: Boolean = true) {
        pager.showPage(index,animate)
        mark(index)
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        val token = ++generation
        val repo = store
        val weak = java.lang.ref.WeakReference(this)
        scanWorker.execute {
            val result = runCatching { Triple(repo.list(),runCatching { repo.load().size }.getOrDefault(-1),repo.trashList()) }
            weak.get()?.runOnUiThread {
                val host = weak.get() ?: return@runOnUiThread
                if (!host.isDestroyed && token == host.generation) {
                    result.onSuccess { (files,count,deleted) ->
                        host.files = files
                        if (count < 0) host.notice(R.string.job_error)
                        host.drafts = count.coerceAtLeast(0)
                        host.trash = deleted
                        host.loaded = true
                        host.redraw()
                    }.onFailure { host.notice(R.string.job_error) }
                }
            }
        }
    }

    private fun open(doc: StoredPdf) {
        startActivity(Intent(this,ReaderActivity::class.java).putExtra("id",doc.id))
    }

    private fun options(doc: StoredPdf) {
        val names = listOf(R.string.files_open,R.string.files_share,R.string.export_folder,
            R.string.files_rename,if (doc.star) R.string.files_unlike else R.string.files_like,
            R.string.files_properties,R.string.external_open,R.string.files_delete)
        val repo = store
        AlertDialog.Builder(this).setTitle(doc.file.name)
            .setItems(names.map { getString(it) }.toTypedArray()) { _, i ->
                when (i) {
                    0 -> open(doc)
                    1 -> send(doc)
                    2 -> publish(doc.id)
                    3 -> {
                        val field = EditText(this).apply { setSingleLine(); setText(doc.file.name) }
                        AlertDialog.Builder(this).setTitle(R.string.files_rename).setView(field)
                            .setNegativeButton(R.string.files_cancel,null)
                            .setPositiveButton(R.string.files_rename) { _,_ ->
                                val name = field.text.toString()
                                job(R.string.files_rename,{ repo.rename(doc,name) }) { refresh() }
                            }.show()
                    }
                    4 -> { prefs.edit().putBoolean("star:" + doc.id,!doc.star).apply(); refresh() }
                    5 -> messageBox(getString(R.string.private_properties,doc.file.name,doc.count,doc.bytes))
                    6 -> send(doc,true)
                    7 -> confirm(R.string.files_delete,getString(R.string.trash_warning)) {
                        job(R.string.files_delete,{ repo.trash(doc) }) { refresh() }
                    }
                }
            }.show()
    }

    private fun populate(parent: LinearLayout, data: List<Sample>) = with(ui) {
        val cols = if (grid && !compact) 2 else 1
        data.chunked(cols).forEach { group ->
            parent.put(cardRow().apply {
                group.forEachIndexed { i, item ->
                    val doc = files[item.id]
                    val card = if (grid) column() else row()
                    val info = column().apply {
                        put(label(item.name,15,true).apply {
                            maxLines = 3
                            ellipsize = android.text.TextUtils.TruncateAt.END
                        })
                        val date = LocalDate.now().minusDays(item.daysAgo).toString()
                        val size = if (item.kb < 1000) str(R.string.files_kb,item.kb)
                            else str(R.string.files_mb,item.kb / 1000.0)
                        put(label(str(R.string.summary_doc,
                            resources.getQuantityString(R.plurals.page_count,item.pages,item.pages),size,date),
                            13,color=R.color.muted))
                        if (doc.star) put(label(str(R.string.files_star),12,true,R.color.accent))
                    }
                    val more = tool(R.drawable.home_more,str(R.string.more_doc,item.name)) { options(doc) }
                    card.card().apply {
                        elevation = 0f
                        setPadding(dp(9),dp(8),dp(5),dp(8))
                        if (grid) {
                            put(row().apply { put(symbol(Creation.PDF)); put(View(context),1f); put(more) })
                            put(info)
                        } else {
                            put(symbol(Creation.PDF)); put(info,1f,10); put(more)
                        }
                        tap { open(doc) }
                        setOnLongClickListener { options(doc); true }
                    }
                    put(card,1f,i*8)
                }
                if (group.size < cols) put(View(context),1f,8)
            },gap=8)
        }
    }

    private fun toolbar(panel: LinearLayout, title: String, home: Boolean) = with(ui) {
        panel.put(row().apply {
            put(label(title,18,true),1f)
            if (home && searchMode == 0) put(link(R.string.see_all) { choose(1) })
            else if (!home) put(tool(R.drawable.files_star,str(R.string.files_favourites),starred) {
                starred = !starred; redraw()
            })
            fun selectGrid(value: Boolean) {
                prefs.edit().putBoolean("grid",value).apply()
                this@MainActivity.grid = value
                redraw()
            }
            put(tool(R.drawable.home_list,str(R.string.list_mode),!grid) { selectGrid(false) })
            put(tool(R.drawable.home_grid,str(R.string.grid_mode),grid) { selectGrid(true) })
        },gap=12)
    }

    override fun redraw() {
        if (!loaded) return
        sections.forEach { it.removeAllViews() }
        dock.isVisible = searchMode == 0
        mark(tabIndex)
        val home = sections[0]
        val library = sections[1]
        val activity = sections[2]
        val settings = sections[3]
        val today = LocalDate.now()
        val items = files.mapIndexed { i, doc ->
            val date = Instant.ofEpochMilli(doc.modified).atZone(ZoneId.systemDefault()).toLocalDate()
            Sample(doc.file.name,doc.count,(doc.bytes+999)/1000,today.toEpochDay()-date.toEpochDay(),
                FileKind.PDF,i,doc.star)
        }
        with(ui) {
            if (searchMode == 0) {
                home.put(row().apply {
                    put(picture(R.mipmap.ic_launcher).apply {
                        adjustViewBounds = true; maxWidth = dp(44); maxHeight = dp(44)
                    })
                    put(column().apply {
                        put(label(str(R.string.app_name),23,true).apply { id = R.id.title_text })
                        put(label(str(R.string.documents_demo),12,color=R.color.muted))
                    },1f,10)
                    put(tool(R.drawable.home_bell,str(R.string.notifications)) { choose(2) })
                })
                home.put(row().card(R.drawable.bg_dock).apply {
                    put(tool(R.drawable.home_search,str(R.string.search_title)) { searchMode=1; redraw() })
                    put(label(str(R.string.search_docs)).tap { searchMode=1; redraw() }.apply {
                        id = R.id.open_search
                    },1f)
                    put(tool(R.drawable.home_filters,str(R.string.filters)) {
                        search.beginFilters(); searchMode=2; redraw()
                    })
                },gap=16)
                if (drafts > 0) home.put(link(R.string.resume_work) { startEditor("") })
                if (items.isEmpty()) {
                    home.put(picture(R.drawable.home_empty),gap=22)
                    home.put(centered(str(R.string.empty_title),true),gap=10)
                    home.put(centered(str(R.string.empty_note)),gap=6)
                }
                home.put(row().card(R.drawable.home_banner).apply {
                    setPadding(dp(14),dp(14),dp(12),dp(14))
                    put(icon(R.drawable.home_scan,white,36))
                    put(column().apply {
                        put(label(str(R.string.scan_doc),17,true,white))
                        put(label(str(R.string.scan_note),14,color=white))
                    },1f,12)
                    put(icon(R.drawable.home_next,white,24))
                }.tap { startEditor("SCAN") },gap=16)
                Creation.entries.drop(1).chunked(if (compact) 2 else 4).forEach { group ->
                    home.put(cardRow().apply {
                        group.forEachIndexed { i, kind ->
                            put(column().card(R.drawable.bg_badge).apply {
                                elevation = 0f
                                setPadding(dp(3),dp(9),dp(3),dp(9))
                                put(row().apply { gravity=android.view.Gravity.CENTER; put(symbol(kind)) })
                                put(centered(str(kind.title)).apply { textSize = 12f },gap=5)
                            }.tap { startEditor(kind.name) },1f,if (i>0) 6 else 0)
                        }
                    },gap=10)
                }
                if (items.isNotEmpty()) {
                    toolbar(home,str(R.string.recents),true)
                    populate(home,items.take(10))
                }
            } else {
                home.put(row().apply {
                    put(tool(R.drawable.home_back,str(R.string.back_home)) { searchMode--; redraw() })
                    put(label(str(if (searchMode==1) R.string.search_title else R.string.filters),20,true),1f)
                    if (searchMode==2) put(link(R.string.clear_home) { search.clearDraft(); redraw() })
                    else put(tool(R.drawable.home_filters,str(R.string.filters)) {
                        search.beginFilters(); searchMode=2; redraw()
                    })
                })
                val content = column()
                home.put(content)
                if (searchMode==2) search.filters(content) { searchMode=1; redraw() }
                else search.search(content,items,{ searchMode=2; redraw() }) { result, matches ->
                    toolbar(result,str(R.string.results_count,matches.size),true)
                    populate(result,matches)
                }
            }
            library.put(label(str(R.string.files),23,true).apply { id=R.id.files_title })
            library.put(label(str(R.string.local_library),14,color=R.color.muted))
            library.put(link(R.string.browse_directory) {
                if (prefs.contains("tree")) startActivity(Intent(this@MainActivity,TreeActivity::class.java))
                else chooseFolder()
            })
            library.put(link(R.string.search_title) { searchMode=1; choose(0,false); redraw() })
            toolbar(library,str(R.string.documents_demo),false)
            val visible = items.filter { !starred || it.favourite }
            if (visible.isEmpty()) library.put(centered(str(R.string.files_empty)),gap=24)
            populate(library,visible)
            activity.put(label(str(R.string.activity_label),23,true).apply { id=R.id.feed_title })
            if (drafts > 0) activity.put(primary(R.string.resume_work) { startEditor("") },gap=12)
            if (items.isEmpty() && drafts==0 && trash.isEmpty()) activity.put(centered(str(R.string.empty_feed)),gap=24)
            items.forEach { item ->
                val doc = files[item.id]
                val status = when {
                    prefs.contains("pending:"+doc.id) -> R.string.incomplete_copy
                    prefs.contains("export:"+doc.id) -> R.string.copy_checked
                    else -> R.string.local_library
                }
                activity.put(label(str(R.string.files_info,item.name,str(status))).card().apply {
                    setPadding(dp(12),dp(8),dp(12),dp(8))
                }.tap { options(doc) },gap=8)
            }
            if (trash.isNotEmpty()) activity.put(label(str(R.string.trash_title),18,true),gap=20)
            trash.forEach { dir ->
                val repo = store
                activity.put(link(R.string.restore_pdf) {
                    job(R.string.restore_pdf,{ repo.restore(dir) }) { refresh() }
                })
            }
            settings.put(label(str(R.string.settings),23,true).apply { id=R.id.settings_title })
            settings.put(link(R.string.appearance_theme) {
                val modes = intArrayOf(AppCompatDelegate.MODE_NIGHT_NO,AppCompatDelegate.MODE_NIGHT_YES,
                    AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
                AlertDialog.Builder(this@MainActivity).setItems(R.array.themes) { _,i ->
                    prefs.edit().putInt("theme",modes[i]).apply()
                    AppCompatDelegate.setDefaultNightMode(modes[i])
                }.show()
            }.card(),gap=12)
            settings.put(link(R.string.appearance_colour) {
                val colours = intArrayOf(R.color.accent,R.color.image_icon,R.color.merge_icon,R.color.pdf_icon)
                AlertDialog.Builder(this@MainActivity).setItems(R.array.live_colours) { _,i ->
                    prefs.edit().putInt("accent",getColor(colours[i])).apply()
                    mark(tabIndex)
                }.show()
            }.card(),gap=8)
            settings.put(link(R.string.scan_size) {
                AlertDialog.Builder(this@MainActivity).setSingleChoiceItems(R.array.create_sizes,
                    prefs.getInt("quality",2)) { dialog,i ->
                    prefs.edit().putInt("quality",i).apply(); dialog.dismiss()
                }.show()
            }.card(),gap=8)
            settings.put(link(R.string.storage_location) { chooseFolder() }.card(),gap=8)
            settings.put(label(str(R.string.folder_advice),14),gap=12)
            settings.put(link(R.string.offline_help) { notice(R.string.usage) }.card(),gap=12)
            settings.put(label(str(R.string.unsupported_mvp),14,color=R.color.muted),gap=16)
            @Suppress("DEPRECATION")
            val info = packageManager.getPackageInfo(packageName,0)
            @Suppress("DEPRECATION")
            settings.put(centered(str(R.string.version_demo,info.versionName.orEmpty(),info.versionCode)),gap=12)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        search.save(outState)
        outState.putInt("tab",tabIndex)
        outState.putBoolean("starred",starred)
        outState.putInt("searchMode",searchMode)
        super.onSaveInstanceState(outState)
    }
}
