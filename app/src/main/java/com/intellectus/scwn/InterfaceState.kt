package com.intellectus.scwn

import java.io.Serializable

internal enum class Stage { RUNNING, WAITING, PAUSED, FAILED, DONE, DRAFT, CANCELLED }
internal enum class TaskAction { PAUSE, RESUME, CANCEL, RETRY, START, FINISH }

internal class SampleTask(val sample: Int, initial: Stage, percent: Int) : Serializable {
    var stage = initial
        private set
    var progress = percent
        private set

    val actions get() = when (stage) {
        Stage.RUNNING -> listOf(TaskAction.PAUSE, TaskAction.CANCEL, TaskAction.FINISH)
        Stage.PAUSED -> listOf(TaskAction.RESUME, TaskAction.CANCEL)
        Stage.WAITING -> listOf(TaskAction.START, TaskAction.CANCEL)
        Stage.FAILED, Stage.CANCELLED -> listOf(TaskAction.RETRY)
        else -> emptyList()
    }

    fun perform(action: TaskAction): Boolean {
        if (action !in actions) return false
        stage = when (action) {
            TaskAction.PAUSE -> Stage.PAUSED
            TaskAction.CANCEL -> Stage.CANCELLED
            TaskAction.FINISH -> Stage.DONE
            else -> Stage.RUNNING
        }
        if (action == TaskAction.RETRY) progress = 0
        if (stage == Stage.DONE) progress = 100
        return true
    }
}

internal class InterfaceState(withExamples:Boolean=true) : Serializable {
    val tasks = if(!withExamples) emptyList<SampleTask>() else listOf(
        SampleTask(0, Stage.RUNNING, 60), SampleTask(1, Stage.RUNNING, 72),
        SampleTask(2, Stage.WAITING, 0), SampleTask(3, Stage.FAILED, 35),
        SampleTask(4, Stage.DRAFT, 0), SampleTask(5, Stage.DRAFT, 0),
        SampleTask(6, Stage.DRAFT, 0)
    ) + (7..10).map { SampleTask(it, Stage.DONE, 100) }
    var filter = 0
    var detail = -1
    val collapsed = mutableSetOf<Stage>()
    fun groups() = when (filter) {
        1 -> listOf(Stage.RUNNING, Stage.PAUSED, Stage.WAITING)
        2 -> listOf(Stage.DRAFT)
        3 -> listOf(Stage.DONE)
        else -> Stage.entries
    }.filter { stage -> tasks.any { it.stage == stage } }

    var settingsOrigin = 0
    var settingsQuery: String? = null
    var category = -1
    var colourPicker = false
    var pendingColour = 0
    var colour = 0
    var theme = 2
    val choices = mutableMapOf<String, Int>()
    val switches = mutableMapOf<String, Boolean>()
    fun selectColour(index: Int) {
        require(index in 0..11)
        pendingColour = index
    }
    fun closePicker(apply: Boolean) {
        if (apply) colour = pendingColour
        pendingColour = colour
        colourPicker = false
    }
    fun settingsBack(): Boolean {
        if (colourPicker) closePicker(false)
        else if (category >= 0) category = -1
        else return false
        return true
    }
}
