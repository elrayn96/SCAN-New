package com.intellectus.scwn

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.ObjectInputStream
import java.io.ObjectOutputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DemoFilesTest {
    private val tree = DemoFiles()
    private fun find(parent: Int, name: String) = tree.children(parent).single { it.name == name }.id
    private val docs = find(0, "Documentos")
    private val receipts = find(docs, "Recibos")
    private val work = find(0, "Trabalho")

    @Test fun backClearsSelectionBeforeAscending() {
        tree.navigate(receipts)
        tree.selected.add(find(receipts, "Arquivo"))
        assertTrue(tree.back())
        assertEquals(receipts, tree.folder)
        assertTrue(tree.selected.isEmpty())
        assertTrue(tree.back())
        assertEquals(docs, tree.folder)
        assertTrue(tree.back())
        assertFalse(tree.back())
    }

    @Test fun rejectCyclesAndOverwritesWithoutPartialChanges() {
        assertFalse(tree.transfer(setOf(docs), receipts, false))
        assertFalse(tree.transfer(setOf(docs), docs, true))
        assertTrue(tree.edit(work, null, "recibos"))
        val before = tree.children(docs)
        assertFalse(tree.transfer(setOf(receipts, find(docs, "Contratos")), work, false))
        assertEquals(before, tree.children(docs))
    }

    @Test fun copyIsIndependentAndIncludesEachDescendantOnce() {
        val initial = tree.size(0)
        val added = tree.size(receipts)
        assertTrue(tree.transfer(setOf(receipts, find(receipts, "Arquivo")), work, true))
        assertEquals(initial + added, tree.size(0))
        val copy = find(work, "Recibos")
        tree.remove(setOf(receipts))
        assertEquals(initial, tree.size(0))
        assertEquals(added, tree.size(copy))
        assertEquals(2, tree.children(copy).size)
    }

    @Test fun moveToNewFolderAndRenamePreserveIdentity() {
        assertTrue(tree.transferIntoNew(setOf(receipts), work, "Arquivo", false))
        val folder = find(work, "Arquivo")
        assertTrue(tree.edit(folder, receipts, "Facturas"))
        assertEquals(receipts, find(folder, "Facturas"))
        assertEquals(listOf(work, folder, receipts), tree.path(receipts).map { it.id })
        assertFalse(tree.edit(work, null, "ARQUIVO"))
        assertFalse(tree.edit(work, null, "../fora"))
        assertFalse(tree.edit(work, null, " "))
    }

    @Test fun filtersAreScopedAndRecentsExcludeFolders() {
        tree.navigate(docs)
        tree.query = "RECIBO"
        tree.type = 1
        assertEquals(2, tree.visible().size)
        tree.navigate(0, true)
        assertTrue(tree.visible().none { it.folder })
        tree.sort = 4
        assertEquals("Relatório.pdf", tree.visible().first().name)
        tree.favourite(receipts)
        tree.navigate(0)
        tree.favouritesOnly = true
        assertEquals(receipts, tree.visible().single().id)
    }

    @Test fun rotationSnapshotPreservesSelectionAndMode() {
        tree.navigate(docs)
        tree.mode = 2
        tree.selected.add(receipts)
        val bytes = ByteArrayOutputStream()
        ObjectOutputStream(bytes).use { it.writeObject(tree) }
        val restored = ObjectInputStream(ByteArrayInputStream(bytes.toByteArray())).use {
            it.readObject() as DemoFiles
        }
        assertEquals(setOf(receipts), restored.selected)
        assertEquals(2, restored.mode)
        assertEquals(docs, restored.folder)
    }

    @Test fun failedBatchRollsBackNewDestination() {
        assertTrue(tree.edit(work, null, "Recibos"))
        val before = tree.children(0)
        assertFalse(tree.transferIntoNew(setOf(receipts, find(work, "Recibos")), 0, "Temp", true))
        assertEquals(before, tree.children(0))
    }
}
