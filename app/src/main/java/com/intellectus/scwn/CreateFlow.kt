package com.intellectus.scwn

import java.io.Serializable

internal enum class Creation { SCAN, IMAGES, PDF, BLANK, JOIN }
internal enum class CreateStep { ENTRY, EXPORT, PICK, ORDER, PROGRESS, RESULT }

/** Stores only example identifiers and form options. No document data or device paths. */
internal class CreateFlow(val action: Creation, var name: String) : Serializable {
    var step = CreateStep.ENTRY
        private set
    var capture = 0
    var size = 2
    var format = 0
    var group = 0
    var progress = 0
        private set
    private val selection = mutableListOf<Int>()
    val ordered: List<Int> get() = selection.toList()
    val ready get() = selection.size >= 2

    fun toggle(id: Int) {
        if (step != CreateStep.PICK) return
        if (!selection.remove(id)) selection.add(id)
    }

    fun moveDocument(id: Int, target: Int) = move(selection.indexOf(id), target)

    fun move(from: Int, to: Int): Boolean {
        if (step != CreateStep.ORDER || from !in selection.indices || to !in selection.indices) return false
        selection.add(to, selection.removeAt(from))
        return true
    }

    fun next(): Boolean {
        if (action == Creation.SCAN && step == CreateStep.ENTRY) {
            step = CreateStep.EXPORT
            return true
        }
        if (action != Creation.JOIN) return false
        step = when (step) {
            CreateStep.ENTRY -> CreateStep.PICK
            CreateStep.PICK -> if (ready) CreateStep.ORDER else return false
            CreateStep.ORDER -> CreateStep.PROGRESS
            else -> return false
        }
        return true
    }

    fun advance(percent: Int) {
        if (step != CreateStep.PROGRESS) return
        progress = percent.coerceIn(progress, 100)
        if (progress == 100) step = CreateStep.RESULT
    }

    fun back(): Boolean {
        step = when (step) {
            CreateStep.PICK, CreateStep.EXPORT -> CreateStep.ENTRY
            CreateStep.ORDER -> CreateStep.PICK
            CreateStep.PROGRESS -> {
                progress = 0
                CreateStep.ORDER
            }
            else -> return false
        }
        return true
    }
}
