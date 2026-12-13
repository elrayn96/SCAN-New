package com.intellectus.scwn

import android.content.ClipData
import android.view.DragEvent
import android.view.Gravity
import android.view.View
import android.widget.CheckBox
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.core.view.setPadding
import androidx.core.widget.doAfterTextChanged

internal class CreateContent(
    private val host: CreateActivity,
    private val flow: CreateFlow,
    private val files: List<DemoEntry>,
    private val documents: Set<Int>,
    private val redraw: () -> Unit,
    private val back: () -> Unit
) : CreateViews(host) {
    val scroll = host.findViewById<ScrollView>(R.id.creation_scroll)
    private val header = host.findViewById<LinearLayout>(R.id.creation_header)
    private val body = host.findViewById<LinearLayout>(R.id.creation_body)
    private val footer = host.findViewById<LinearLayout>(R.id.creation_footer)
    private val byId = files.associateBy { it.id }
    private val selected get() = flow.ordered.map { byId.getValue(it) }
    private lateinit var meter: ProgressBar
    private lateinit var percent: TextView
    private var lastPhase = -1
    private val phases = mutableListOf<TextView>()

    fun render() {
        header.removeAllViews()
        body.removeAllViews()
        footer.removeAllViews()
        scroll.scrollTo(0, 0)
        val title = when (flow.step) {
            CreateStep.EXPORT -> R.string.scan_export
            CreateStep.PICK -> R.string.join_pick
            CreateStep.ORDER -> R.string.join_sort
            CreateStep.ENTRY -> if (flow.action == Creation.SCAN) R.string.create_scan else flow.action.title
            else -> R.string.join_docs
        }
        header.put(tool(R.drawable.home_back, str(R.string.back_home), action = back))
        header.put(label(str(title), 21, true).apply {
            id = R.id.creation_heading
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
        }, 1f)
        body.put(centered(str(R.string.create_demo)).apply { textSize = 12f })
        when (flow.step) {
            CreateStep.ENTRY -> entry()
            CreateStep.EXPORT -> {
                body.put(picture(R.drawable.create_scan_art), gap = 16)
                option(R.string.scan_format, resources.getStringArray(R.array.create_formats),
                    flow.format) { flow.format = it }
                if (flow.format == 0) {
                    option(R.string.scan_size, resources.getStringArray(R.array.create_sizes),
                        flow.size) { flow.size = it }
                }
                button(R.string.scan_finish) { notice(str(R.string.scan_notice)) }
            }
            CreateStep.PICK -> pick()
            CreateStep.ORDER -> order()
            CreateStep.PROGRESS -> progress()
            CreateStep.RESULT -> result()
        }
    }

    private fun button(text: Int, action: () -> Unit) = primary(text, action).also {
        it.id = R.id.creation_primary
        footer.put(it)
    }

    private fun next() {
        if (flow.next()) redraw()
    }

    private fun notice(message: String) {
        AlertDialog.Builder(host).setTitle(R.string.demo).setMessage(message)
            .setPositiveButton(R.string.close, null).show()
    }

    private fun hero(title: Int, note: Int) {
        val artwork = when (flow.action) {
            Creation.IMAGES -> picture(R.drawable.create_pictures)
            Creation.PDF -> symbol(Creation.PDF).apply {
                (this as TextView).textSize = 23f
                setPadding(dp(14), dp(26), dp(14), dp(18))
            }
            Creation.SCAN -> picture(R.drawable.create_scan_art)
            Creation.BLANK -> picture(R.drawable.home_empty)
            Creation.JOIN -> picture(R.drawable.create_merge_art)
        }
        body.put(row().apply {
            gravity = Gravity.CENTER
            put(artwork)
        }, gap = 24)
        body.put(centered(str(title), true), gap = 16)
        body.put(centered(str(note)), gap = 8)
    }

    private fun option(title: Int, choices: Array<String>, index: Int, select: (Int) -> Unit) {
        body.put(row().card().apply {
            setPadding(dp(12), dp(8), dp(12), dp(8))
            put(label(str(title), 14, true), 1f)
            put(label(choices[index], 14), 1f, 8)
            put(icon(R.drawable.home_next, size = 18))
        }.tap {
            AlertDialog.Builder(host).setTitle(title)
                .setSingleChoiceItems(choices, index) { dialog, which ->
                    dialog.dismiss()
                    select(which)
                    redraw()
                }.show()
        }, gap = 10)
    }

    private fun entry() {
        when (flow.action) {
            Creation.SCAN -> {
                body.put(column().card().apply {
                    setBackgroundColor(0xFF101827.toInt())
                    setPadding(dp(14))
                    put(centered(str(R.string.demo_camera)).apply { setTextColor(host.getColor(white)) })
                    put(icon(R.drawable.home_scan, white, 180).apply {
                        minimumHeight = dp(210)
                        scaleType = android.widget.ImageView.ScaleType.FIT_CENTER
                    }, gap = 12)
                    put(centered(str(R.string.scan_guidance)).apply { setTextColor(host.getColor(white)) })
                }, gap = 10)
                body.put(centered(str(R.string.scan_original)), gap = 12)
                option(R.string.scan_mode, resources.getStringArray(R.array.capture_modes),
                    flow.capture) { flow.capture = it }
                button(R.string.scan_start, ::next)
            }
            Creation.IMAGES, Creation.PDF -> {
                val images = flow.action == Creation.IMAGES
                if (images) hero(R.string.images_title, R.string.images_note)
                else hero(R.string.pdf_title, R.string.pdf_note)
                body.put(primary(if (images) R.string.images_start else R.string.pdf_start) {
                    notice(str(R.string.demo_picker))
                }.apply { id = R.id.creation_primary }, gap = 24)
                body.put(column().card(R.drawable.bg_badge).apply {
                    setPadding(dp(16))
                    put(label(str(R.string.import_tips), 16, true))
                    put(label(str(if (images) R.string.images_tips else R.string.pdf_tips)), gap = 8)
                }, gap = 20)
            }
            Creation.BLANK -> {
                hero(R.string.blank_title, R.string.blank_note)
                body.put(label(str(R.string.blank_name), 15, true), gap = 22)
                val field = EditText(host).apply {
                    id = R.id.creation_name
                    hint = str(R.string.blank_name)
                    setSingleLine()
                    setText(flow.name)
                    setSelection(text.length)
                    doAfterTextChanged { flow.name = it.toString() }
                }
                body.put(row().card().apply {
                    put(field, 1f)
                    put(tool(R.drawable.ic_close, str(R.string.clear_home)) { field.text.clear() })
                }, gap = 8)
                button(R.string.create_title) {
                    val name = flow.name.trim()
                    if (name.isEmpty() || name.any { it == '/' || it == '\\' }) {
                        field.error = str(R.string.blank_invalid)
                    } else notice(str(R.string.demo_blank, name))
                }
            }
            Creation.JOIN -> {
                hero(R.string.join_title, R.string.join_note)
                body.put(label(str(R.string.files_info, str(R.string.join_order), str(R.string.join_manual)))
                    .card().apply { setPadding(dp(14)) }, gap = 20)
                button(R.string.join_choose, ::next)
            }
        }
    }

    private fun amount(kb: Long) = if (kb < 1000) str(R.string.files_kb, kb)
        else str(R.string.files_mb, kb / 1000.0)

    private fun info(file: DemoEntry) = column().apply {
        put(label(file.name, 15, true))
        val pages = resources.getQuantityString(R.plurals.page_count, file.pages, file.pages)
        put(label(str(R.string.files_info, pages, amount(file.kb)), 13, color = R.color.muted))
    }

    private fun pick() {
        val chips = row()
        resources.getStringArray(R.array.join_groups).forEachIndexed { i, name ->
            val active = flow.group == i
            chips.put(label(name, 14, true, if (active) white else R.color.ink).apply {
                setPadding(dp(12))
                isSelected = active
                setBackgroundResource(if (active) R.drawable.home_banner else R.drawable.bg_badge)
            }.tap { flow.group = i; redraw() }, gap = if (i > 0) 6 else 0)
        }
        body.put(HorizontalScrollView(host).apply { addView(chips) }, gap = 12)
        val summary = centered("").apply { id = R.id.creation_summary }
        footer.put(summary)
        val proceed = button(R.string.join_next, ::next)
        fun update() {
            summary.text = str(R.string.join_selected, selected.size, amount(selected.sumOf { it.kb }))
            proceed.isEnabled = flow.ready
            proceed.alpha = if (flow.ready) 1f else 0.45f
        }
        val visible = when (flow.group) {
            0 -> files.take(4)
            1 -> files.filter { it.id in documents }
            else -> files.filterNot { it.id in documents }
        }
        if (visible.isEmpty()) body.put(centered(str(R.string.join_empty)), gap = 16)
        visible.forEach { file ->
            val check = CheckBox(host).apply {
                isChecked = file.id in flow.ordered
                isClickable = false
                isFocusable = false
            }
            body.put(row().card().apply {
                setPadding(dp(6), dp(10), dp(12), dp(10))
                isSelected = check.isChecked
                put(check)
                put(symbol(Creation.PDF))
                put(info(file), 1f, 10)
            }.tap {
                flow.toggle(file.id)
                check.isChecked = file.id in flow.ordered
                (check.parent as View).isSelected = check.isChecked
                update()
            }, gap = 8)
        }
        update()
    }

    private fun order() {
        body.put(centered(str(R.string.join_drag)), gap = 12)
        val entries = selected
        fun move(from: Int, to: Int) {
            if (flow.move(from, to)) {
                val y = scroll.scrollY
                redraw()
                scroll.post { scroll.scrollTo(0, y) }
            }
        }
        entries.forEachIndexed { index, file ->
            val card = column().card().apply { setPadding(dp(10)) }
            val handle = tool(R.drawable.home_list, str(R.string.join_handle, file.name)) {
                notice(str(R.string.join_drag))
            }
            handle.setOnLongClickListener {
                it.startDragAndDrop(ClipData.newPlainText("position", index.toString()),
                    View.DragShadowBuilder(card), index, 0)
            }
            card.put(row().apply {
                put(symbol(Creation.PDF))
                put(info(file), 1f, 8)
                put(handle)
            })
            card.put(row().apply {
                gravity = Gravity.END
                put(tool(R.drawable.home_back, str(R.string.join_up, file.name)) {
                    move(index, index - 1)
                }.apply { rotation = 90f; isEnabled = index > 0; alpha = if (isEnabled) 1f else 0.3f })
                put(tool(R.drawable.home_next, str(R.string.join_down, file.name)) {
                    move(index, index + 1)
                }.apply { rotation = 90f; isEnabled = index < entries.lastIndex; alpha = if (isEnabled) 1f else 0.3f })
            })
            card.setOnDragListener { view, event ->
                val source = event.localState as? Int ?: return@setOnDragListener false
                when (event.action) {
                    DragEvent.ACTION_DRAG_ENTERED -> view.alpha = 0.65f
                    DragEvent.ACTION_DRAG_EXITED, DragEvent.ACTION_DRAG_ENDED -> view.alpha = 1f
                    DragEvent.ACTION_DROP -> view.post { move(source, index) }
                }
                true
            }
            body.put(card, gap = 10)
        }
        button(R.string.join_docs, ::next)
    }

    private fun progress() {
        body.put(picture(R.drawable.create_merge_art), gap = 24)
        body.put(centered(str(R.string.join_preparing), true), gap = 18)
        body.put(centered(str(R.string.join_count, selected.size)), gap = 8)
        meter = ProgressBar(host, null, android.R.attr.progressBarStyleHorizontal)
        percent = centered("")
        body.put(meter, gap = 20)
        body.put(percent)
        lastPhase = -1
        phases.clear()
        resources.getStringArray(R.array.join_steps).forEach { name ->
            val phase = label(name)
            phases.add(phase)
            body.put(phase, gap = 16)
        }
        updateProgress()
        button(R.string.files_cancel, back)
    }

    fun updateProgress() {
        meter.progress = flow.progress
        percent.text = str(R.string.join_percent, flow.progress)
        val currentPhase = flow.progress / 33
        if (currentPhase == lastPhase) return
        lastPhase = currentPhase
        phases.forEachIndexed { i, phase ->
            val done = flow.progress >= (i + 1) * 33
            phase.alpha = if (flow.progress >= i * 33) 1f else 0.5f
            val marker = if (done) R.drawable.create_check else R.drawable.ic_activity
            val drawable = host.getDrawable(marker)?.mutate()
            drawable?.setBounds(0, 0, dp(20), dp(20))
            if (!done) drawable?.setTint(host.getColor(R.color.accent))
            phase.compoundDrawablePadding = dp(12)
            phase.setCompoundDrawablesRelative(drawable, null, null, null)
        }
    }

    private fun result() {
        body.put(picture(R.drawable.create_check), gap = 22)
        body.put(centered(str(R.string.join_done), true), gap = 14)
        body.put(centered(str(R.string.join_result)), gap = 8)
        val pages = selected.sumOf { it.pages }
        body.put(row().card().apply {
            setPadding(dp(14))
            put(symbol(Creation.PDF))
            put(column().apply {
                put(label(str(R.string.join_file), 16, true))
                put(label(resources.getQuantityString(R.plurals.page_count, pages, pages)))
            }, 1f, 12)
        }, gap = 20)
        body.put(primary(R.string.join_open) {
            notice(selected.mapIndexed { i, file -> "${i + 1}. ${file.name}" }.joinToString("\n"))
        }, gap = 16)
        listOf(R.string.join_location, R.string.files_share).forEach { option ->
            body.put(link(option) { notice(str(R.string.join_unavailable)) }.card(), gap = 10)
        }
        button(R.string.join_finish) { host.finish() }
    }
}
