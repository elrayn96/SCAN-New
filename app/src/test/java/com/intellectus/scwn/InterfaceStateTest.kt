package com.intellectus.scwn

import java.io.*
import org.junit.Assert.*
import org.junit.Test

class InterfaceStateTest {
    private val model = InterfaceState()
    @Test fun filtersMatchSeededGroups() {
        assertEquals(11, model.tasks.size)
        assertTrue(Stage.FAILED in model.groups())
        model.filter = 1
        assertEquals(listOf(Stage.RUNNING, Stage.WAITING), model.groups())
        model.filter = 2
        assertEquals(listOf(Stage.DRAFT), model.groups())
        model.filter = 3
        assertEquals(listOf(Stage.DONE), model.groups())
    }

    @Test fun queuePauseResumeAndComplete() {
        val task = model.tasks[2]
        assertFalse(task.perform(TaskAction.RESUME))
        assertTrue(task.perform(TaskAction.START))
        assertTrue(task.perform(TaskAction.PAUSE))
        assertFalse(task.perform(TaskAction.FINISH))
        assertTrue(task.perform(TaskAction.RESUME))
        assertTrue(task.perform(TaskAction.FINISH))
        assertEquals(100, task.progress)
        assertTrue(task.actions.isEmpty())
    }

    @Test fun retryAndCancelStayLocal() {
        val task = model.tasks[3]
        assertTrue(task.perform(TaskAction.RETRY))
        assertEquals(0, task.progress)
        assertTrue(task.perform(TaskAction.CANCEL))
        assertEquals(Stage.CANCELLED, task.stage)
        assertEquals(Stage.FAILED, InterfaceState().tasks[3].stage)
    }

    @Test fun draftsRejectAllCommands() {
        TaskAction.entries.forEach { assertFalse(model.tasks[4].perform(it)) }
    }

    @Test fun activeFilterCanBecomeEmpty() {
        model.filter = 1
        model.tasks.take(3).forEach { it.perform(TaskAction.CANCEL) }
        assertTrue(model.groups().isEmpty())
    }

    @Test fun colourCancelAndConfirm() {
        model.category = 0
        model.colourPicker = true
        model.selectColour(3)
        assertTrue(model.settingsBack())
        assertEquals(0, model.colour)
        assertEquals(0, model.category)
        model.selectColour(11)
        model.closePicker(true)
        assertEquals(11, model.colour)
        assertTrue(model.settingsBack())
        assertFalse(model.settingsBack())
    }

    @Test fun restoreNestedScreensAndTemporaryValues() {
        model.category = 0
        model.colourPicker = true
        model.selectColour(4)
        model.detail = 0
        model.tasks[0].perform(TaskAction.PAUSE)
        model.switches["test"] = true
        val bytes = ByteArrayOutputStream()
        ObjectOutputStream(bytes).use { it.writeObject(model) }
        val saved = ObjectInputStream(ByteArrayInputStream(bytes.toByteArray())).use {
            it.readObject() as InterfaceState
        }
        assertEquals(Stage.PAUSED, saved.tasks[saved.detail].stage)
        assertEquals(60, saved.tasks[0].progress)
        assertTrue(saved.colourPicker)
        assertEquals(4, saved.pendingColour)
        assertEquals(true, saved.switches["test"])
    }
}
