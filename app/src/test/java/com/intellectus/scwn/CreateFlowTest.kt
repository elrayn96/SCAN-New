package com.intellectus.scwn

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.ObjectInputStream
import java.io.ObjectOutputStream
import org.junit.Assert.*
import org.junit.Test

class CreateFlowTest {
    private val flow = CreateFlow(Creation.JOIN, "")
    private fun orderTwo() {
        assertTrue(flow.next())
        flow.toggle(42)
        flow.toggle(17)
        assertTrue(flow.next())
    }

    @Test fun requireTwoDistinctExamples() {
        assertTrue(flow.next())
        assertFalse(flow.next())
        flow.toggle(42)
        assertFalse(flow.next())
        flow.toggle(42)
        assertTrue(flow.ordered.isEmpty())
    }

    @Test fun manualOrderSurvivesBackAndForward() {
        orderTwo()
        assertFalse(flow.move(1, 2))
        assertFalse(flow.move(-1, 0))
        assertTrue(flow.move(1, 0))
        assertTrue(flow.back())
        assertTrue(flow.next())
        assertEquals(listOf(17, 42), flow.ordered)
    }

    @Test fun cancelClearsProgressButRetainsFiles() {
        orderTwo()
        flow.next()
        flow.advance(62)
        flow.advance(15)
        assertEquals(62, flow.progress)
        assertTrue(flow.back())
        flow.advance(100)
        assertEquals(0, flow.progress)
        assertEquals(CreateStep.ORDER, flow.step)
        assertEquals(listOf(42, 17), flow.ordered)
    }

    @Test fun restoreAndFinishSimulation() {
        orderTwo()
        flow.next()
        flow.advance(45)
        val bytes = ByteArrayOutputStream()
        ObjectOutputStream(bytes).use { it.writeObject(flow) }
        val restored = ObjectInputStream(ByteArrayInputStream(bytes.toByteArray())).use {
            it.readObject() as CreateFlow
        }
        assertEquals(45, restored.progress)
        assertEquals(flow.ordered, restored.ordered)
        restored.advance(102)
        assertEquals(CreateStep.RESULT, restored.step)
        assertEquals(100, restored.progress)
        assertFalse(restored.back())
    }

    @Test fun onlyJoinCanEnterThePicker() {
        Creation.entries.filterNot { it == Creation.JOIN }.forEach {
            val other = CreateFlow(it, "")
            assertFalse(other.next())
            assertFalse(other.back())
            assertEquals(CreateStep.ENTRY, other.step)
        }
    }

    @Test fun pickerCategoriesFollowMovesAndRenames() {
        val tree = DemoFiles()
        val item = tree.pdfExamples().first { tree.inDocuments(it.id) }
        val root = tree.path(item.id).first()
        assertTrue(tree.edit(0, root.id, "Arquivo pessoal"))
        assertTrue(tree.inDocuments(item.id))
        assertTrue(tree.transfer(setOf(item.id), 0, false))
        assertFalse(tree.inDocuments(item.id))
    }

    @Test fun examplesArePdfOnlyAndDoNotModifyTheExplorer() {
        val files = DemoFiles()
        val before = files.size(0)
        val recent = files.pdfExamples()
        assertTrue(recent.size > 1)
        assertTrue(recent.all { it.kind == FileKind.PDF })
        flow.next()
        recent.take(2).forEach { flow.toggle(it.id) }
        flow.next()
        flow.next()
        flow.advance(100)
        assertEquals(before, files.size(0))
        assertEquals(recent, files.pdfExamples())
    }
}
