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
    private var sample = state?.getBoolean("sample") == true
    private var unread = state?.getBoolean("unread", true) ?: true
    private var active = true
    private var mode = state?.getInt("mode") ?: 0
    private val grid get() = mode == 1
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
        it.putBoolean("sample", sample)
        it.putBoolean("unread", unread)
        it.putInt("screen", screen.ordinal)
        it.putInt("previewId", previewId)
        it.putBoolean("fromSearch", fromSearch)
        it.putBoolean("filters", filterDialog?.isShowing == true)
        it.putInt("mode", mode)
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
        if (screen != Screen.SEARCH) {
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
                val badge = label(1.toString(), 11, true, android.R.color.white).apply {
                    gravity = Gravity.CENTER
                    setBackgroundResource(R.drawable.home_pdf)
                    isVisible = sample && unread
                }
                val alerts = android.widget.FrameLayout(context).apply {
                    addView(bell)
                    addView(badge, android.widget.FrameLayout.LayoutParams(dp(18), dp(18), Gravity.TOP or Gravity.END))
                }
                if (sample && unread) bell.contentDescription = str(R.string.bell_count)
                bell.setOnClickListener {
                    val message = column().apply {
                        setPadding(dp(16))
                        put(label(str(R.string.notifications), 17, true))
                        val content = column()
                        put(content)
                        fun update() {
                            content.removeAllViews()
                            badge.isVisible = sample && unread
                            bell.contentDescription = if (sample && unread) str(R.string.bell_count) else str(R.string.notifications)
                            if (!sample) {
                                content.put(icon(R.drawable.home_bell, R.color.muted, 36), gap = 18)
                                content.put(label(str(R.string.home_alerts), 14).apply { gravity = Gravity.CENTER }, gap = 10)
                                return
                            }
                            listOf(R.string.sample_alert, R.string.alert_previous).forEachIndexed { index, title ->
                                val fresh = index == 0 && unread
                                content.put(column().apply {
                                    val normal = android.graphics.drawable.GradientDrawable().apply {
                                        cornerRadius = dp(12).toFloat()
                                        setColor(context.getColor(R.color.surface))
                                    }
                                    background = normal
                                    setPadding(dp(10))
                                    androidx.core.view.ViewCompat.setStateDescription(this,
                                        str(if (fresh) R.string.alert_new else R.string.alert_read))
                                    val text = label(str(title), 14, fresh)
                                    fun markRead(read: Boolean) {
                                        val symbol = requireNotNull(context.getDrawable(if (read) R.drawable.home_doc else R.drawable.home_bell)).mutate()
                                        symbol.setTint(if (read) context.getColor(R.color.muted) else host.alertAccent())
                                        symbol.setBounds(0,0,dp(20),dp(20))
                                        text.compoundDrawablePadding = dp(10)
                                        text.setCompoundDrawablesRelative(symbol,null,null,null)
                                        text.minimumHeight = dp(32)
                                    }
                                    markRead(!fresh)
                                    put(text)
                                    if (fresh) {
                                        val accent = host.alertAccent()
                                        val highlight = android.graphics.drawable.GradientDrawable().apply {
                                            cornerRadius = dp(12).toFloat()
                                            setStroke(dp(1), androidx.core.graphics.ColorUtils.blendARGB(context.getColor(R.color.alert_unread_surface), accent, .14f))
                                            setColor(androidx.core.graphics.ColorUtils.blendARGB(
                                                context.getColor(R.color.alert_unread_surface), accent, .05f))
                                        }
                                        background = highlight
                                        tap {
                                            unread = false
                                            badge.isVisible = false
                                            bell.contentDescription = str(R.string.notifications)
                                            androidx.core.view.ViewCompat.setStateDescription(this, str(R.string.alert_read))
                                            markRead(true)
                                            text.typeface = android.graphics.Typeface.create(text.typeface, android.graphics.Typeface.NORMAL)
                                            setOnClickListener(null)
                                            isClickable = false
                                            foreground = null
                                            background = normal
                                            if (android.animation.ValueAnimator.areAnimatorsEnabled()) {
                                                // Animate only the row surface, behind the label.
                                                val fade = android.graphics.drawable.TransitionDrawable(arrayOf(
                                                    highlight, normal))
                                                fade.isCrossFadeEnabled = true
                                                background = fade
                                                fade.startTransition(150)
                                            }
                                        }
                                    }
                                }, gap = 12)
                            }
                        }
                        update()
                        if (host.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE != 0)
                            put(link(R.string.toggle_alert) { sample = !sample; update() })
                    }
                    android.widget.PopupWindow(message, minOf(dp(280), page.width - dp(32)), -2, true).apply {
                        setBackgroundDrawable(host.getDrawable(R.drawable.alert_panel))
                        elevation = dp(4).toFloat()
                        if (android.animation.ValueAnimator.areAnimatorsEnabled()) animationStyle = R.style.ScanPopup
                        isOutsideTouchable = true

                        showAsDropDown(bell, 0, 0, Gravity.END)
                    }
                }
                put(alerts)
            })
        }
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
        parent.put(explorer.modeButton(mode, R.id.home_mode) {
            mode = it
            render()
        })
    }

    private fun documents(parent: LinearLayout, items: List<Sample>) {
        val columns = if (!grid || compact) 1 else (resources.configuration.screenWidthDp / 176).coerceIn(2, 4)
        items.chunked(columns).forEach { group ->
            parent.put(cardRow().apply {
                group.forEachIndexed { i, item -> put(document(item), 1f, if (i == 0) 0 else 10) }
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

    private fun document(item: Sample) = explorer.documentCard(library[item.id], mode, false,
        { details(item) }, { menu(item) }, { menu(item) })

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
