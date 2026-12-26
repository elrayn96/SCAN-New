package com.intellectus.scwn

import android.content.Context
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.SwitchCompat

internal class SettingsPanel(context: Context, state: InterfaceState) :
    DemoPanel(context, state, R.id.settings_page) {
    private val categories = items(R.array.categories)
    private val summaries = items(R.array.summaries)
    private val icons = intArrayOf(R.drawable.panel_palette, R.drawable.panel_globe,
        R.drawable.home_doc, R.drawable.home_scan, R.drawable.panel_disk,
        R.drawable.panel_shield, R.drawable.home_bell, R.drawable.files_info)

    override fun back(): Boolean {
        if (state.category < 0 && state.settingsQuery != null) {
            state.settingsQuery = null
            page.post { page.scrollTo(0, state.settingsOrigin) }
            page.keyboard(false)
        } else if (!state.settingsBack()) return false
        render()
        return true
    }

    override fun render() {
        val category = state.category
        if (category < 0) {
            body.removeAllViews()
            page.scrollTo(0, 0)
            val query = state.settingsQuery
            if (query == null) {
                body.put(row().card(R.drawable.bg_dock).apply {
                    id = R.id.settings_title
                    contentDescription = str(R.string.settings_search)
                    setPadding(dp(14), 0, dp(14), 0)
                    put(icon(R.drawable.home_search))
                    put(label(str(R.string.settings_search), color = R.color.muted), 1f, 10)
                }.tap {
                    state.settingsOrigin = page.scrollY
                    state.settingsQuery = ""
                    render()
                    body.findViewById<android.view.View>(R.id.settings_query).keyboard(true)
                })
            } else {
                searchBar(body, R.id.settings_query, R.string.settings_search, query, { categories.toList() + summaries.toList() }, { back() }, {
                    state.settingsQuery = it
                    showCategories(it)
                })
            }
            body.put(label(str(R.string.temporary), 12, color = R.color.muted), gap = 8)
            showCategories(query.orEmpty())
            return
        }
        heading(if (state.colourPicker) str(R.string.colour_title) else categories[category],
            R.id.settings_title, false)
        when (category) {
            0 -> Appearance(this).show()
            1 -> {
                note(R.string.language_note)
                items(R.array.languages).forEachIndexed { i, name ->
                    val active = i == (state.choices["language"] ?: 0)
                    body.put(surface().apply {
                        isSelected = active
                        put(label(name, 15, active), 1f)
                        if (active) put(icon(R.drawable.panel_tick, R.color.accent))
                    }.tap { state.choices["language"] = i; render() }, gap = 6)
                }
            }
            2 -> {
                selector(R.string.pdf_paper, R.array.pdf_papers, 0, "paper")
                selector(R.string.pdf_orientation, R.array.pdf_directions, 0, "orientation")
                selector(R.string.pdf_size, R.array.pdf_sizes, 2, "size")
                toggle(str(R.string.ocr_demo))
                note(R.string.ocr_note)
            }
            3 -> {
                line(str(R.string.rear_camera), symbol = R.drawable.home_scan)
                toggle(str(R.string.edge_detect), true)
                toggle(str(R.string.perspective), true)
                selector(R.string.initial_filter, R.array.filters_demo)
                toggle(str(R.string.enhance_demo))
                toggle(str(R.string.shadow_demo))
                selector(R.string.scan_mode, R.array.capture_modes)
            }
            4 -> {
                section(str(R.string.storage_internal_actual))
                val details = label(str(R.string.storage_calculating))
                body.put(details, gap = 12)
                val app = context.applicationContext
                java.util.concurrent.ForkJoinPool.commonPool().execute {
                    val summary = runCatching {
                        val volume = android.os.StatFs(app.noBackupFilesDir.path)
                        val total = volume.totalBytes
                        val available = volume.availableBytes
                        val occupied = total - volume.freeBytes
                        fun format(bytes: Long) = android.text.format.Formatter.formatFileSize(app, bytes)
                        val seen=hashSetOf<Pair<Long,Long>>()
                        val local = listOf("works5", "manual-camera").sumOf { directory ->
                            java.io.File(app.noBackupFilesDir, directory).walkTopDown()
                                .filter { it.isFile }.sumOf {
                                    val stat=android.system.Os.stat(it.path)
                                    if(seen.add(stat.st_dev to stat.st_ino)) it.length() else 0L
                                }
                        }
                        listOf(
                            str(R.string.storage_total_actual, format(total)),
                            str(R.string.storage_used_actual, format(occupied)),
                            str(R.string.storage_available_actual, format(available)),
                            str(R.string.storage_local_actual, format(local))
                        ).joinToString("\n")
                    }.getOrElse { str(R.string.storage_unknown_actual) }
                    details.post { if (details.isAttachedToWindow) details.text = summary }
                }
                note(R.string.storage_saf_unknown)
            }
            5 -> {
                note(R.string.security_note)
                toggle(str(R.string.lock_demo))
                selector(R.string.unlock_demo, R.array.lock_methods)
                toggle(str(R.string.protect_demo))
                line(str(R.string.permissions_demo), symbol = R.drawable.panel_shield) { notice() }
            }
            6 -> {
                note(R.string.alerts_note)
                items(R.array.alerts_demo).forEachIndexed { i, name -> toggle(name, i < 3) }
            }
            7 -> {
                @Suppress("DEPRECATION")
                val info = context.packageManager.getPackageInfo(context.packageName, 0)
                @Suppress("DEPRECATION")
                val version = str(R.string.version_demo, info.versionName.orEmpty(), info.versionCode)
                body.put(surface().apply {
                    put(icon(R.drawable.home_doc, size = 48).apply {
                        clearColorFilter()
                        setImageResource(R.mipmap.ic_launcher)
                    })
                    put(column().apply {
                        put(label(str(R.string.app_name), 18, true))
                        put(label(version, 14))
                    }, 1f, 12)
                }, gap = 12)
                items(R.array.about_demo).forEach { name ->
                    line(name, symbol = R.drawable.files_info) { notice() }
                }
            }
        }
    }

    private fun showCategories(query: String) {
        val header = if (state.settingsQuery == null) 2 else 3
        body.removeViews(header, body.childCount - header)
        val term = query.trim()
        categories.forEachIndexed { i, name ->
            if (name.searchKey().contains(term.searchKey()) || summaries[i].searchKey().contains(term.searchKey())) {
                val tint = when (i) {
                    5 -> R.color.destructive_text
                    6 -> R.color.merge_icon
                    7 -> R.color.image_icon
                    else -> R.color.accent
                }
                line(name, summaries[i], icons[i], tint) { open(i) }
            }
        }
        if (body.childCount == header) body.put(label(str(R.string.no_matches)), gap = 16)
    }

    private fun open(index: Int) {
        page.keyboard(false)
        state.category = index
        render()
    }

    private fun note(res: Int) = body.put(label(str(res), 14, color = R.color.muted), gap = 12)

    private fun toggle(name: String, initial: Boolean = false) {
        val control = SwitchCompat(context).apply {
            text = name
            setTextColor(context.getColor(R.color.ink))
            textSize = 15f
            minimumHeight = dp(52)
            setPadding(dp(12), dp(6), dp(12), dp(6))
            switchPadding = dp(10)
            isChecked = state.switches[name] ?: initial
            setOnCheckedChangeListener { _, value -> state.switches[name] = value }
        }
        body.put(control.card().apply { elevation = 0f }, gap = 8)
    }

    private fun selector(title: Int, options: Int, initial: Int = 0, preference: String? = null) {
        val pdf = context.getSharedPreferences("pdf-destination", Context.MODE_PRIVATE)
        val key = str(title)
        val names = items(options)
        var choice = if (preference == null) state.choices[key] ?: initial else pdf.getInt(preference,initial)
        line(key, names[choice]) {
            choice = if (preference == null) state.choices[key] ?: initial else pdf.getInt(preference,initial)
            AlertDialog.Builder(context).setTitle(title)
                .setSingleChoiceItems(names, choice) { _, i -> choice = i }
                .setNegativeButton(R.string.files_cancel, null)
                .setPositiveButton(R.string.confirm_demo) { _, _ ->
                    val offset = page.scrollY
                    if (preference == null) state.choices[key] = choice else pdf.edit().putInt(preference, choice).apply()
                    render()
                    page.post { page.scrollTo(0, offset) }
                }.show()
        }
    }
}
