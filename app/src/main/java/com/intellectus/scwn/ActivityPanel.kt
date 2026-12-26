package com.intellectus.scwn

import android.content.Context
import android.view.Gravity
import android.widget.ProgressBar
import androidx.appcompat.app.AlertDialog

internal class ActivityPanel(context: Context, state: InterfaceState) :
    DemoPanel(context, state, R.id.feed_page) {
    private val names = items(R.array.task_names)
    private val files = items(R.array.task_files)
    private val stages = items(R.array.stage_names)
    private val commands = items(R.array.task_commands)
    private val symbols = intArrayOf(R.drawable.home_scan, R.drawable.home_doc,
        R.drawable.home_stack, R.drawable.home_doc)

    override fun back(): Boolean {
        if (state.detail < 0) return false
        state.detail = -1
        render()
        return true
    }

    override fun render() {
        val task = state.tasks.getOrNull(state.detail)
        if (task != null) {
            details(task)
            return
        }
        heading(str(R.string.activity_label), R.id.feed_title, true,
            tool(R.drawable.home_bell, str(R.string.notifications)) { notice(R.string.alert_notice) })
        choices(items(R.array.feed_tabs).toList(), state.filter) {
            state.filter = it
            state.collapsed.clear()
            render()
        }
        body.put(link(R.string.work_library) { context.work() })
        val progress=context.getSharedPreferences("pdf-destination",0).getString("progress",null)
        if(progress!=null && state.filter in 0..1) body.put(row().apply {
            put(label(str(R.string.pdf_saving)+" "+progress),1f)
            if(progress!="…") put(link(R.string.files_cancel) { PdfJob.cancel(context) })
        })
        val exports=if(state.filter==0 || state.filter==3) context.publishedPdfs() else emptyList()
        exports.forEach { pdf -> body.put(label(pdf.name).tap { context.viewPublished(pdf.uri) }) }
        val groups = state.groups()
        if (groups.isEmpty() && exports.isEmpty() && progress==null) body.put(centered(str(R.string.empty_feed)), gap = 28)
        groups.forEach { stage ->
            val tasks = state.tasks.filter { it.stage == stage }
            val hidden = stage in state.collapsed
            body.put(row().apply {
                put(label(str(R.string.section_count, stages[stage.ordinal], tasks.size), 16, true,
                    if (stage == Stage.FAILED) R.color.destructive_text else R.color.ink), 1f)
                put(icon(if (hidden) R.drawable.home_next else R.drawable.home_down, size = 18))
            }.tap {
                if (hidden) state.collapsed.remove(stage) else state.collapsed.add(stage)
                val offset = page.scrollY
                render()
                page.post { page.scrollTo(0, offset) }
            }, gap = 8)
            if (!hidden) tasks.forEach { taskCard(it) }
        }
    }

    private fun act(task: SampleTask, command: TaskAction) {
        fun change() {
            task.perform(command)
            state.collapsed.remove(task.stage)
            render()
        }
        if (command == TaskAction.CANCEL) {
            AlertDialog.Builder(context).setMessage(R.string.task_cancel)
                .setNegativeButton(R.string.files_cancel, null)
                .setPositiveButton(R.string.confirm_demo) { _, _ -> change() }.show()
        } else change()
    }

    private fun taskCard(task: SampleTask) {
        val i = task.sample
        val shortcut = task.actions.firstOrNull()
        val glyph = when (shortcut) {
            TaskAction.PAUSE -> R.drawable.panel_pause
            TaskAction.RETRY -> R.drawable.panel_retry
            else -> R.drawable.panel_play
        }
        body.put(surface().apply {
            when (task.stage) {
                Stage.DONE -> put(badge(R.drawable.panel_tick, R.color.image_icon))
                Stage.DRAFT -> put(badge(R.drawable.home_doc, R.color.muted))
                else -> put(badge(symbols[i % 4], if (i == 1 || i == 3) R.color.pdf_icon else R.color.accent))
            }
            put(column().apply {
                put(label(names[i], 15, true))
                put(label(files[i], 13, color = R.color.muted), gap = 3)
                if (task.stage == Stage.RUNNING || task.stage == Stage.PAUSED) {
                    put(row().apply {
                        put(ProgressBar(context, null, android.R.attr.progressBarStyleHorizontal).apply {
                            progress = task.progress
                        }, 1f)
                        put(label(str(R.string.feed_percent, task.progress), 12), gap = 6)
                    }, gap = 5)
                }
            }, 1f, 10)
            if (shortcut == null) put(icon(R.drawable.home_next, size = 18))
            else put(tool(glyph, commands[shortcut.ordinal] + " · " + names[i], true) {
                act(task, shortcut)
            })
        }.tap { state.detail = i; render() }, gap = 6)
    }

    private fun details(task: SampleTask) {
        val draft = task.stage == Stage.DRAFT
        heading(str(if (draft) R.string.draft_detail else R.string.feed_detail), R.id.feed_title, false)
        body.put(row().apply {
            gravity = Gravity.CENTER
            put(if (draft) picture(R.drawable.create_scan_art) else badge(symbols[task.sample % 4]))
        }, gap = 20)
        body.put(centered(names[task.sample], true), gap = 10)
        body.put(centered(files[task.sample]), gap = 4)
        if (draft) {
            body.put(centered(str(R.string.draft_notice)), gap = 20)
            return
        }
        body.put(row().apply {
            gravity = Gravity.CENTER
            put(android.widget.FrameLayout(context).apply {
                val side = dp(128)
                addView(ProgressBar(context, null, android.R.attr.progressBarStyleHorizontal).apply {
                    progressDrawable = context.getDrawable(R.drawable.task_ring)
                    progress = task.progress
                }, side, side)
                addView(centered(str(R.string.feed_percent, task.progress), true), side, side)
            })
        }, gap = 14)
        line(str(R.string.task_state), stages[task.stage.ordinal])
        if (task.stage != Stage.WAITING) {
            line(str(R.string.task_begin), str(R.string.task_clock))
            line(str(R.string.task_elapsed), str(R.string.feed_mock))
        }
        line(str(R.string.task_size), str(R.string.feed_amount))
        task.actions.forEach { command ->
            body.put(label(commands[command.ordinal], 15, true,
                if (command == TaskAction.CANCEL) R.color.destructive_text else R.color.accent).apply {
                gravity = Gravity.CENTER
            }.card().tap { act(task, command) }, gap = 10)
        }
    }
}
