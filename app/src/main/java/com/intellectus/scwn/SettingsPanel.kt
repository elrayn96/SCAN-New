package com.intellectus.scwn

import android.content.Context
import android.widget.ProgressBar
import android.widget.EditText
import android.widget.ArrayAdapter
import androidx.core.widget.doAfterTextChanged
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
        if (!state.settingsBack()) return false
        render()
        return true
    }

    override fun render() {
        val category = state.category
        if (category < 0) {
            heading(str(R.string.settings), R.id.settings_title, true,
                tool(R.drawable.home_search, str(R.string.settings_search)) {
                    searchCategories()
                })
            categories.forEachIndexed { i, name ->
                val tint = when (i) {
                    5 -> R.color.pdf_icon
                    6 -> R.color.merge_icon
                    7 -> R.color.image_icon
                    else -> R.color.accent
                }
                line(name, summaries[i], icons[i], tint) { open(i) }
            }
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
                selector(R.string.default_format, R.array.create_formats)
                if ((state.choices[str(R.string.default_format)] ?: 0) == 0)
                    selector(R.string.scan_size, R.array.create_sizes, 2)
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
                line(str(R.string.storage_location), str(R.string.storage_note), R.drawable.files_folder)
                section(str(R.string.used_demo))
                body.put(ProgressBar(context, null, android.R.attr.progressBarStyleHorizontal).apply {
                    progress = 22
                }, gap = 12)
                note(R.string.space_mock)
                line(str(R.string.storage_manage), symbol = R.drawable.panel_disk) { notice() }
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

    private fun searchCategories() {
        val field = EditText(context).apply {
            hint = str(R.string.settings_search)
            setSingleLine()
        }
        val adapter = ArrayAdapter<String>(context, android.R.layout.simple_list_item_1,
            categories.toMutableList())
        val dialog = AlertDialog.Builder(context).setCustomTitle(field)
            .setAdapter(adapter) { _, position ->
                val index = categories.indexOf(adapter.getItem(position).orEmpty())
                if (index >= 0) open(index)
            }
            .setNegativeButton(R.string.close, null).create()
        field.doAfterTextChanged { query ->
            val text = query.toString().trim()
            val results = categories.indices.filter {
                categories[it].contains(text, true) || summaries[it].contains(text, true)
            }
            adapter.clear()
            adapter.addAll(results.map { categories[it] })
            field.error = if (results.isEmpty()) str(R.string.no_matches) else null
        }
        dialog.show()
    }

    private fun open(index: Int) {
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

    private fun selector(title: Int, options: Int, initial: Int = 0) {
        val key = str(title)
        val names = items(options)
        var choice = state.choices[key] ?: initial
        line(key, names[choice]) {
            choice = state.choices[key] ?: initial
            AlertDialog.Builder(context).setTitle(title)
                .setSingleChoiceItems(names, choice) { _, i -> choice = i }
                .setNegativeButton(R.string.files_cancel, null)
                .setPositiveButton(R.string.confirm_demo) { _, _ ->
                    val offset = page.scrollY
                    state.choices[key] = choice
                    render()
                    page.post { page.scrollTo(0, offset) }
                }.show()
        }
    }
}
