package com.intellectus.scwn

import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.setPadding
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private enum class Screen { HOME, SEARCH, PREVIEW }

internal class HomeScreen(
    private val host: MainActivity, private val library: DemoFiles,
    private val explorer: FilesScreen, state: Bundle?, private val seeAll: () -> Unit
) : HomeViews(host) {
    private val page = host.findViewById<ScrollView>(R.id.home_scroll)
    private val body = host.findViewById<LinearLayout>(R.id.home_body)
    private val dock = host.findViewById<View>(R.id.dock_holder)
    private val search = HomeSearch(host, state)
    private var screen = Screen.entries.getOrNull(state?.getInt("screen") ?: 0) ?: Screen.HOME
    private var previewId = state?.getInt("previewId") ?: 0
    private var fromSearch = state?.getBoolean("fromSearch") == true
    private var filterDialog: com.google.android.material.bottomsheet.BottomSheetDialog? = null
    private var active = true
    private var grid = state?.getBoolean("grid") == true
    private var previewEmpty = state?.getBoolean("empty") == true
    private var recent = library.homeItems()

    fun refreshLibrary() {
        val updated = library.homeItems()
        if (updated != recent || screen == Screen.SEARCH) {
            recent = updated
            render()
        }
    }
    private val positions = state?.getBundle("positions") ?: Bundle()
    private val back = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() = goBack()
    }

    init {
        host.onBackPressedDispatcher.addCallback(host, back)
        render()
        if (state?.getBoolean("filters") == true) page.post { filters() }
    }

    fun dispose() {
        filterDialog?.dismiss()
    }

    fun setActive(value: Boolean) {
        active = value
        back.isEnabled = active && screen != Screen.HOME
    }

    private fun filters() {
        page.keyboard(false)
        val dialog = com.google.android.material.bottomsheet.BottomSheetDialog(host)
        filterDialog = dialog
        dialog.setOnDismissListener { if (filterDialog === dialog) filterDialog = null }
        val panel = column().apply { setPadding(dp(16)) }
        val content = column()
        panel.put(row().apply {
            put(label(str(R.string.filters), 20, true), 1f)
            put(link(R.string.clear_home) {
                search.clearDraft()
                content.removeAllViews()
                search.filters(content) { dialog.dismiss(); navigate(Screen.SEARCH) }
            }.card(R.drawable.bg_badge))
        })
        panel.put(content, gap = 8)
        search.filters(content) { dialog.dismiss(); navigate(Screen.SEARCH) }
        showPanel(dialog, panel)
    }

    fun save() = Bundle().also {
        it.putInt("screen", screen.ordinal)
        it.putInt("previewId", previewId)
        it.putBoolean("fromSearch", fromSearch)
        it.putBoolean("filters", filterDialog?.isShowing == true)
        it.putBoolean("grid", grid)
        it.putBoolean("empty", previewEmpty)
        it.putBundle("positions", positions)
        search.save(it)
    }

    private fun goBack() {
        val returnToSearch = screen == Screen.PREVIEW && fromSearch
        navigate(if (returnToSearch) Screen.SEARCH else Screen.HOME)
    }

    private fun navigate(next: Screen) {
        WindowCompat.getInsetsController(host.window, page).hide(WindowInsetsCompat.Type.ime())
        positions.putInt(screen.name, page.scrollY)
        if (next == Screen.HOME) search.reset()
        screen = next
        render()
        page.post { page.scrollTo(0, positions.getInt(next.name)) }
    }

    private fun render() {
        body.removeAllViews()
        setActive(active)
        if (active) dock.isVisible = screen != Screen.PREVIEW
        val items = when {
            previewEmpty -> emptyList()
            screen == Screen.HOME -> recent
            else -> library.homeItems(includeHidden = true)
        }
        if (screen != Screen.PREVIEW) {
            home(items)
            return
        }
        body.put(row().apply {
            put(tool(R.drawable.home_back, str(R.string.back_home)) { goBack() })
            put(label(str(R.string.home_preview), 20, true), 1f)
        })
        val item = items.firstOrNull { it.id == previewId } ?: return
        body.put(label(item.name, 18, true), gap = 16)
        body.put(label(summary(item), 14, color = R.color.muted), gap = 6)
        if (item.kind == FileKind.IMAGE) {
            body.put(icon(R.drawable.sample_landscape, size = 180).apply { clearColorFilter() }, gap = 24)
        } else {
            body.put(ExamplePage(context, library[item.id]).apply {
                minimumHeight = dp(320)
            }, gap = 24)
        }
    }

    private fun home(items: List<Sample>) {
        body.put(row().apply {
            put(android.widget.ImageView(context).apply {
                setImageResource(R.mipmap.ic_launcher)
                adjustViewBounds = true
                maxWidth = dp(44)
                maxHeight = dp(44)
            })
            put(column().apply {
                put(label(str(R.string.app_name), 23, true).apply { id = R.id.title_text })
                put(label(str(R.string.documents_demo), 12, color = R.color.muted))
            }, 1f, 10)
            val bell = tool(R.drawable.home_bell, str(R.string.notifications)) {}
            bell.setOnClickListener {
                val message = label(str(R.string.home_alerts), 14).apply { setPadding(dp(16)) }
                android.widget.PopupWindow(message, minOf(dp(280), page.width - dp(32)), -2, true).apply {
                    setBackgroundDrawable(host.getDrawable(R.drawable.bg_panel))
                    elevation = dp(4).toFloat()
                    isOutsideTouchable = true
                    message.setOnClickListener { dismiss() }
                    showAsDropDown(bell, 0, 0, Gravity.END)
                }
            }
            put(bell)
        })
        if (screen == Screen.SEARCH) {
            search.search(body, items, ::filters, ::goBack) { parent, matches ->
                parent.put(row().apply {
                    put(label(str(R.string.results_count, matches.size), 18, true), 1f)
                    modes(this)
                })
                documents(parent, matches)
            }
            return
        }
        body.put(row().card(R.drawable.bg_dock).apply {
            put(row().apply {
                id = R.id.open_search
                setPadding(dp(14), 0, 0, 0)
                put(icon(R.drawable.home_search))
                put(label(str(R.string.search_docs)), 1f, 10)
            }.tap {
                navigate(Screen.SEARCH)
                body.findViewById<View>(R.id.search_input).keyboard(true)
            }, 1f)
            put(tool(R.drawable.home_filters, str(R.string.filters)) {
                search.beginFilters()
                filters()
            })
        }, gap = 16)
        if (items.isEmpty()) {
            empty()
            return
        }
        creationActions(body, host::openCreation)
        body.put(row().apply {
            put(label(str(R.string.recents), 19, true), 1f)
            if (!compact) put(link(R.string.see_all, seeAll))
            modes(this)
        }, gap = if (grid) 12 else 16)
        if (compact) body.put(link(R.string.see_all, seeAll))
        documents(body, items)
    }

    private fun modes(parent: LinearLayout) {
        parent.put(tool(R.drawable.home_list, str(R.string.list_mode), !grid) {
            if (grid) { grid = false; render() }
        }.apply { id = R.id.home_list_toggle })
        parent.put(tool(R.drawable.home_grid, str(R.string.grid_mode), grid) {
            if (!grid) { grid = true; render() }
        }.apply { id = R.id.home_grid_toggle })
    }

    private fun documents(parent: LinearLayout, items: List<Sample>) {
        val columns = if (!grid || compact) 1 else (resources.configuration.screenWidthDp / 176).coerceIn(2, 4)
        items.chunked(columns).forEach { group ->
            parent.put(cardRow().apply {
                group.forEachIndexed { i, item -> put(document(item, grid), 1f, if (i == 0) 0 else 10) }
                repeat(columns - group.size) { put(View(context), 1f, 10) }
            }, gap = 8)
        }
    }

    private fun empty() {
        body.put(android.widget.ImageView(context).apply {
            setImageResource(R.drawable.home_empty)
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        }, gap = 48)
        if (!previewEmpty && library.homeItems(true).isNotEmpty()) {
            body.put(label(str(R.string.home_no_history)).apply { gravity = Gravity.CENTER }, gap = 16)
            body.put(link(R.string.restore_samples) { explorer.restoreRecents() })
            return
        }
        body.put(label(str(R.string.empty_title), 19, true).apply { gravity = Gravity.CENTER }, gap = 20)
        body.put(label(str(R.string.empty_note)).apply { gravity = Gravity.CENTER }, gap = 10)
        body.put(CreateViews(context).primary(R.string.home_scan_empty) {
            host.openCreation(Creation.SCAN)
        }, gap = 28)
        val importButton = row().card().apply {
            gravity = Gravity.CENTER
            put(icon(R.drawable.ic_files))
            put(label(str(R.string.import_files), 16, true), gap = 10)
        }
        body.put(importButton.tap { importChoices(importButton, host::openCreation) }, gap = 12)
        if (previewEmpty) body.put(link(R.string.restore_samples) {
            previewEmpty = false
            explorer.restoreRecents()
            render()
        }, gap = 12)
    }

    private fun sizeLabel(kb: Long) = if (kb < 1000) str(R.string.files_kb, kb)
        else str(R.string.files_mb, kb / 1000.0)

    private fun summary(item: Sample): String {
        val date = when (item.daysAgo) {
            0L -> str(R.string.today)
            1L -> str(R.string.yesterday)
            else -> LocalDate.now().minusDays(item.daysAgo)
                .format(DateTimeFormatter.ofPattern("dd MMM", Locale.forLanguageTag("pt-MZ")))
        }
        return str(R.string.summary_doc,
            resources.getQuantityString(R.plurals.page_count, item.pages, item.pages), sizeLabel(item.kb), date)
    }

    private fun document(item: Sample, tile: Boolean): View {
        val mark = when (item.kind) {
            FileKind.IMAGE -> icon(R.drawable.home_image, R.color.image_icon, 28)
            FileKind.OTHER -> icon(R.drawable.home_doc, R.color.accent, 28)
            FileKind.PDF -> label(str(R.string.pdf_mark), 11, true, android.R.color.white).apply {
                gravity = Gravity.CENTER
                setBackgroundResource(R.drawable.home_pdf)
                setPadding(dp(4), dp(10), dp(4), dp(6))
            }
        }
        val more = tool(R.drawable.home_more, str(R.string.more_doc, item.name)) { menu(item) }
        val info = column().apply {
            put(label(item.name, 15, true).apply {
                maxLines = if (tile) 3 else 2
                ellipsize = android.text.TextUtils.TruncateAt.END
            })
            if (item.favourite) put(label(str(R.string.files_star), 12, true, R.color.accent))
            val metadata = if (tile) {
                resources.getQuantityString(R.plurals.page_count, item.pages, item.pages) +
                    "\n" + sizeLabel(item.kb)
            } else summary(item)
            put(label(metadata, 13, color = R.color.muted), gap = 4)
        }
        return (if (tile) column() else row()).card().apply {
            elevation = 0f
            setPadding(dp(10), dp(8), 0, dp(8))
            if (tile) {
                put(row().apply { put(mark); put(View(context), 1f); put(more) })
                info.setPadding(0, 0, dp(8), 0)
                put(info)
            } else {
                put(mark)
                put(info, 1f, 10)
                put(more)
            }
        }.tap { details(item) }.apply {
            setOnLongClickListener { menu(item); true }
        }
    }

    private fun details(item: Sample) {
        previewId = item.id
        fromSearch = screen == Screen.SEARCH
        navigate(Screen.PREVIEW)
    }

    private fun menu(item: Sample) {
        explorer.contextMenu(library[item.id], RecentActions(
            preview = { details(item) },
            empty = {
                previewEmpty = true
                navigate(Screen.HOME)
            },
            share = {
                AlertDialog.Builder(host).setTitle(R.string.files_share)
                    .setMessage(str(R.string.home_share_demo, item.name))
                    .setPositiveButton(R.string.close, null).show()
            }
        ))
    }
}

internal class RecentActions(val preview: () -> Unit, val empty: () -> Unit, val share: () -> Unit)
