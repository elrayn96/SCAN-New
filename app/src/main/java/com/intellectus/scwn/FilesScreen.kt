package com.intellectus.scwn

import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.CheckBox
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.setPadding
import com.google.android.material.bottomsheet.BottomSheetDialog
import java.time.LocalDate
import java.time.format.DateTimeFormatter

internal class FilesScreen(
    private val host: AppCompatActivity,
    private val model: DemoFiles,
    private val onSelection: (Boolean) -> Unit
) : HomeViews(host) {
    private val body = column().apply {
        setPadding(dp(16))
        clipToPadding = false
    }
    val page = ScrollView(host).apply {
        id = R.id.files_page
        isSaveEnabled = false
        addView(body)
    }
    private val actions = host.findViewById<LinearLayout>(R.id.files_actions)
    private val kinds = resources.getStringArray(R.array.kind_labels)
    private val orders = resources.getStringArray(R.array.files_orders)
    private val views = resources.getStringArray(R.array.files_views)
    private val selecting get() = model.selected.isNotEmpty()
    private val folder get() = model.folder
    private val order get() = if (model.sort >= 0) model.sort else if (model.recent) 2 else 0

    var onLibraryRendered: (() -> Unit)? = null

    init { render() }

    fun save(out: Bundle) = out.putSerializable("files", model)
    fun restoreRecents() { model.restoreRecents(); render() }
    fun recent() { model.navigate(0, true); render(true) }
    fun back(): Boolean {
        val wasSelecting = selecting
        if (!model.back()) return false
        render(!wasSelecting)
        return true
    }

    private fun openFolder(key: Int) {
        model.navigate(key)
        render(true)
    }

    private fun toggle(key: Int) {
        if (!model.selected.add(key)) model.selected.remove(key)
        render()
    }

    private fun date(value: LocalDate) = value.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))

    private fun size(entry: DemoEntry): String {
        val kb = model.size(entry.id)
        return if (kb < 1000) str(R.string.files_kb, kb) else str(R.string.files_mb, kb / 1000.0)
    }

    private fun summary(entry: DemoEntry): String {
        val n = if (entry.folder) model.children(entry.id).size else entry.pages
        val count = if (entry.folder) R.plurals.files_count else R.plurals.page_count
        return str(R.string.files_info, resources.getQuantityString(count, n, n), size(entry))
    }

    private fun mark(entry: DemoEntry): View = when (entry.kind) {
        null -> ImageView(host).apply { setImageResource(R.drawable.files_folder) }
        FileKind.IMAGE -> icon(R.drawable.home_image, R.color.image_icon, 32)
        FileKind.OTHER -> icon(R.drawable.home_doc, R.color.accent, 32)
        FileKind.PDF -> label(str(R.string.pdf_mark), 11, true, android.R.color.white).apply {
            gravity = Gravity.CENTER
            setBackgroundResource(R.drawable.home_pdf)
            setPadding(dp(5), dp(10), dp(5), dp(6))
        }
    }

    private fun render(top: Boolean = false) {
        body.removeAllViews()
        val items = model.visible()
        body.put(row().apply {
            if (selecting || folder != 0 || model.recent || model.favouritesOnly || model.type != 0 || model.query.isNotEmpty()) {
                put(tool(if (selecting) R.drawable.ic_close else R.drawable.home_back,
                    str(if (selecting) R.string.files_cancel_selection else R.string.back_home)) { back() })
            }
            val heading = when {
                selecting -> str(R.string.files_selected, model.selected.size)
                model.favouritesOnly -> str(R.string.files_favourites)
                model.recent -> str(R.string.recents)
                folder != 0 -> model[folder].name
                else -> str(R.string.files)
            }
            put(label(heading, if (selecting) 18 else 23, true).apply {
                id = R.id.files_title
                accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            }, 1f)
            if (!selecting) put(tool(R.drawable.home_search, str(R.string.files_search)) {
                prompt(R.string.files_search, model.query, R.string.search_title) { value ->
                    model.query = value.trim()
                    render(true)
                    true
                }
            })
            put(tool(R.drawable.home_more, str(R.string.files_options)) { options(items) })
        })
        body.put(label(str(R.string.demo), 12, color = R.color.muted))
        if (model.query.isNotEmpty()) {
            body.put(row().card().apply {
                setPadding(dp(12), 0, 0, 0)
                put(label(model.query), 1f)
                put(tool(R.drawable.ic_close, str(R.string.clear_home)) {
                    model.selected.clear()
                    model.query = ""
                    render(true)
                })
            }, gap = 8)
        }
        if (folder != 0 || model.recent || model.favouritesOnly) {
            body.put(crumbs(folder) { openFolder(it) }, gap = 4)
        }
        if (!selecting && folder == 0) {
            val chips = row()
            (listOf(str(R.string.all_types)) + kinds).forEachIndexed { i, name ->
                val chosen = model.type == i
                chips.put(label(name, 14, true, if (chosen) android.R.color.white else R.color.ink).apply {
                    isSelected = chosen
                    gravity = Gravity.CENTER
                    setPadding(dp(12))
                    setBackgroundResource(if (chosen) R.drawable.home_banner else R.drawable.bg_badge)
                }.tap { model.type = i; render(true) }, gap = if (i == 0) 0 else 6)
            }
            body.put(HorizontalScrollView(host).apply { addView(chips) }, gap = 12)
        }
        body.put(row().apply {
            put(row().apply {
                put(label(orders[order], 14, true), 1f)
                put(icon(R.drawable.files_sort, size = 18))
            }.tap { sortMenu() }, 1f)
            put(tool(R.drawable.home_list, views[0], model.mode == 0) { viewMode(0) }.apply { id = R.id.files_list })
            put(tool(R.drawable.home_grid, views[1], model.mode == 1) { viewMode(1) }.apply { id = R.id.files_grid })
        }, gap = 8)
        if (items.isEmpty()) {
            val empty = model.query.isEmpty() && !model.favouritesOnly && !model.recent && model.type == 0
            body.put(label(str(if (empty) R.string.files_empty else R.string.no_matches)), gap = 20)
        }
        val columns = if (model.mode == 1 && !compact) 2 else 1
        items.chunked(columns).forEach { group ->
            body.put(cardRow().apply {
                group.forEachIndexed { i, entry -> put(item(entry), 1f, i * 8) }
                if (group.size < columns) put(View(host), 1f, 8)
            }, gap = if (model.mode == 1) 8 else 3)
        }
        if (folder == 0 && !selecting && !model.recent) {
            body.put(column().card().apply {
                setPadding(dp(14))
                put(label(str(R.string.files_storage), 15, true))
                put(label(str(R.string.files_capacity), 13, color = R.color.muted), gap = 4)
                put(ProgressBar(host, null, android.R.attr.progressBarStyleHorizontal).apply {
                    max = 1280
                    progress = 523
                }, gap = 8)
            }, gap = 18)
        }
        selectionBar()
        onLibraryRendered?.invoke()
        if (top) page.scrollTo(0, 0)
    }

    private fun item(entry: DemoEntry): View {
        val chosen = entry.id in model.selected
        val tile = model.mode == 1
        val info = column().apply {
            put(label(entry.name, 15, true))
            put(label(summary(entry), 13, color = R.color.muted), gap = 3)
            if (model.mode == 2) {
                put(label(str(R.string.files_info, date(entry.modified), location(entry.parent)), 12,
                    color = R.color.muted), gap = 4)
            }
            if (entry.favourite) put(label(str(R.string.files_star), 12, true, R.color.accent))
        }
        val end = if (selecting) CheckBox(host).apply {
            isChecked = chosen
            isClickable = false
            isFocusable = false
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        } else tool(R.drawable.home_more, str(R.string.more_doc, entry.name)) { contextMenu(entry) }
        return (if (tile) column() else row()).apply {
            card(if (chosen) R.drawable.bg_badge else R.drawable.bg_panel)
            setPadding(dp(10), dp(8), dp(6), dp(8))
            isSelected = chosen
            if (tile) {
                put(row().apply { put(mark(entry)); put(View(host), 1f); put(end) })
                put(info, gap = 4)
            } else {
                if (selecting) put(end)
                put(mark(entry))
                put(info, 1f, 10)
                if (!selecting) put(end)
            }
            setOnLongClickListener { toggle(entry.id); true }
        }.tap { if (selecting) toggle(entry.id) else open(entry) }
    }

    private fun location(key: Int) = model.path(key).fold(str(R.string.files)) { path, entry ->
        str(R.string.files_path, path, entry.name)
    }

    private fun crumbs(key: Int, jump: (Int) -> Unit): View {
        val trail = row().apply {
            put(link(R.string.files) { jump(0) })
            for (entry in model.path(key)) {
                put(icon(R.drawable.home_next, R.color.muted, 16))
                put(label(entry.name, 14, true, R.color.accent).apply {
                    setPadding(dp(8))
                }.tap { jump(entry.id) })
            }
        }
        return HorizontalScrollView(host).apply {
            addView(trail)
            post { scrollTo(trail.width, 0) }
        }
    }

    private fun open(entry: DemoEntry) {
        if (entry.folder) openFolder(entry.id) else properties(entry)
    }

    private fun viewMode(mode: Int) { model.mode = mode; render() }

    private fun sortMenu() {
        AlertDialog.Builder(host).setTitle(R.string.order_by)
            .setSingleChoiceItems(orders, order) { dialog, index ->
                dialog.dismiss()
                model.sort = index
                render(true)
            }.show()
    }

    private fun sheet(title: String, content: LinearLayout.(BottomSheetDialog) -> Unit) {
        val dialog = BottomSheetDialog(host)
        val panel = column().apply {
            setPadding(dp(16))
            setBackgroundResource(R.drawable.bg_dock)
            put(label(title, 19, true))
            put(label(str(R.string.demo), 12, color = R.color.muted), gap = 4)
            content(dialog)
        }
        dialog.setContentView(ScrollView(host).apply { addView(panel) })
        dialog.show()
        dialog.behavior.state = com.google.android.material.bottomsheet.BottomSheetBehavior.STATE_EXPANDED
    }

    private fun LinearLayout.option(dialog: BottomSheetDialog, name: Int, image: Int, action: () -> Unit) {
        val tint = if (name == R.string.files_delete) R.color.destructive_text else R.color.ink
        put(row().apply {
            put(icon(image, tint))
            put(label(str(name), color = tint), 1f, 16)
        }.tap { dialog.dismiss(); action() }, gap = 4)
    }

    private fun options(items: List<DemoEntry>) {
        sheet(str(R.string.files_options)) { dialog ->
            if (items.isNotEmpty()) option(dialog, R.string.files_all, R.drawable.home_list) {
                model.selected.addAll(items.map { it.id })
                render()
            }
            if (!selecting) {
                option(dialog, R.string.files_new, R.drawable.ic_create) {
                    prompt(R.string.files_new, "", R.string.create) { name ->
                        if (!model.edit(folder, null, name)) false else {
                            openFolder(folder)
                            true
                        }
                    }
                }
                option(dialog, R.string.files_favourites, R.drawable.files_star) {
                    model.navigate(0)
                    model.favouritesOnly = true
                    render(true)
                }
                option(dialog, R.string.recents, R.drawable.ic_activity) { recent() }
            }
            option(dialog, R.string.order_by, R.drawable.files_sort) { sortMenu() }
            option(dialog, R.string.files_view, R.drawable.home_grid) {
                AlertDialog.Builder(host).setTitle(R.string.files_view)
                    .setSingleChoiceItems(views, model.mode) { choice, index ->
                        choice.dismiss()
                        viewMode(index)
                    }.show()
            }
        }
    }

    fun contextMenu(entry: DemoEntry, recent: RecentActions? = null) {
        val keys = setOf(entry.id)
        sheet(entry.name) { dialog ->
            put(label(summary(entry), 13, color = R.color.muted), gap = 4)
            option(dialog, R.string.files_open, R.drawable.ic_files) {
                if (recent == null) open(entry) else recent.preview()
            }
            if (recent == null) {
                option(dialog, R.string.files_select, R.drawable.home_list) { toggle(entry.id) }
            } else {
                option(dialog, R.string.empty_preview, R.drawable.home_grid) { recent.empty() }
                val visible = model.isRecent(entry.id)
                option(dialog, if (visible) R.string.remove_recent else R.string.home_restore_one,
                    if (visible) R.drawable.ic_close else R.drawable.panel_retry) {
                    if (visible) model.hideRecent(entry.id) else model.showRecent(entry.id)
                    render()
                }
            }
            option(dialog, R.string.files_share, R.drawable.files_share) {
                if (recent == null) shareNotice() else recent.share()
            }
            option(dialog, R.string.files_copy, R.drawable.files_copy) { destination(keys, true) }
            option(dialog, R.string.files_move, R.drawable.files_move) { destination(keys, false) }
            option(dialog, R.string.files_rename, R.drawable.files_edit) {
                prompt(R.string.files_rename, entry.name, R.string.files_rename) { value ->
                    model.edit(entry.parent, entry.id, value).also { if (it) render() }
                }
            }
            val star = if (entry.favourite) R.string.files_unlike else R.string.files_like
            option(dialog, star, R.drawable.files_star) { model.favourite(entry.id); render() }
            option(dialog, R.string.files_properties, R.drawable.files_info) { properties(entry) }
            option(dialog, R.string.files_delete, R.drawable.files_delete) { confirmDelete(keys) }
        }
    }

    private fun properties(entry: DemoEntry) {
        sheet(str(R.string.files_properties)) { dialog ->
            put(row().apply { put(mark(entry)); put(label(entry.name, 18, true), 1f, 10) }, gap = 16)
            val typeName = entry.kind?.let { kinds[it.ordinal] } ?: str(R.string.files_folder)
            listOf(
                R.string.files_type to typeName,
                R.string.files_location to location(entry.parent),
                R.string.files_size to summary(entry),
                R.string.files_created to date(entry.created),
                R.string.files_modified to date(entry.modified)
            ).forEach { (key, value) ->
                put(row().apply {
                    put(label(str(key), 14, true), 1f)
                    put(label(value, 14), 1.5f, 8)
                }, gap = 16)
            }
            put(link(R.string.close) { dialog.dismiss() }, gap = 16)
        }
    }

    private fun prompt(title: Int, initial: String, positive: Int, accept: (String) -> Boolean) {
        val field = EditText(host).apply {
            hint = str(if (title == R.string.files_search) title else R.string.files_name)
            setSingleLine()
            setText(initial)
            selectAll()
        }
        val dialog = AlertDialog.Builder(host).setTitle(title)
            .setView(column().apply { setPadding(dp(16)); put(field) })
            .setNegativeButton(R.string.files_cancel, null).setPositiveButton(positive, null).show()
        dialog.getButton(android.content.DialogInterface.BUTTON_POSITIVE).setOnClickListener {
            if (accept(field.text.toString())) dialog.dismiss()
            else field.error = str(R.string.files_invalid)
        }
    }

    private fun confirmDelete(keys: Set<Int>) {
        AlertDialog.Builder(host).setTitle(R.string.files_delete).setMessage(R.string.files_confirm)
            .setNegativeButton(R.string.files_cancel, null)
            .setPositiveButton(R.string.files_delete) { _, _ -> model.remove(keys); render() }.show()
    }

    private fun destination(keys: Set<Int>, copy: Boolean) {
        val title = if (copy) R.string.files_copy_to else R.string.files_move_to
        val verb = if (copy) R.string.files_copy else R.string.files_move
        sheet(str(title)) { dialog ->
            val picker = column()
            put(picker, gap = 8)
            fun choose(target: Int) {
                picker.removeAllViews()
                picker.put(crumbs(target) { choose(it) })
                model.children(target).filter { it.folder && model.allowed(keys, it.id) }.forEach { entry ->
                    picker.put(row().apply {
                        put(mark(entry))
                        put(label(entry.name), 1f, 12)
                    }.tap { choose(entry.id) })
                }
                picker.put(link(R.string.files_new) {
                    prompt(R.string.files_new, "", R.string.files_new_target) { name ->
                        model.transferIntoNew(keys, target, name, copy).also {
                            if (it) { dialog.dismiss(); render() }
                        }
                    }
                })
                picker.put(row().apply {
                    put(link(R.string.files_cancel) { dialog.dismiss() }, 1f)
                    put(link(verb) {
                        if (model.transfer(keys, target, copy)) {
                            dialog.dismiss()
                            render()
                        } else Toast.makeText(host, R.string.files_conflict, Toast.LENGTH_LONG).show()
                    }, 1f)
                })
            }
            choose(0)
        }
    }

    private fun shareNotice() {
        Toast.makeText(host, str(R.string.unavailable, str(R.string.files_share)), Toast.LENGTH_SHORT).show()
    }

    private fun selectionBar() {
        actions.removeAllViews()
        onSelection(selecting)
        if (!selecting) return
        val keys = model.selected.toSet()
        fun action(name: Int, image: Int, run: () -> Unit) {
            actions.put(column().apply {
                setPadding(dp(2), dp(8), dp(2), dp(8))
                put(icon(image, android.R.color.white))
                put(label(str(name), 12, true, android.R.color.white).apply { gravity = Gravity.CENTER }, gap = 4)
            }.tap(run), 1f)
        }
        action(R.string.files_copy, R.drawable.files_copy) { destination(keys, true) }
        action(R.string.files_move, R.drawable.files_move) { destination(keys, false) }
        action(R.string.files_share, R.drawable.files_share) { shareNotice() }
        action(R.string.files_delete, R.drawable.files_delete) { confirmDelete(keys) }
    }
}
