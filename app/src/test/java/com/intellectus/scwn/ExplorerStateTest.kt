package com.intellectus.scwn

import org.junit.Assert.*
import org.junit.Test

class ExplorerStateTest {
    @Test fun cancelledSearchKeepsFolderAndDisplayOrder() {
        val files = DemoFiles()
        val docs = files.visible().single { it.name == "Documentos" }
        files.navigate(docs.id)
        files.mode = 2
        files.sort = 5
        val before = files.visible()
        files.searching = true
        files.query = "recibo"
        assertEquals(listOf("Recibos", "Recibo.pdf", "Recibo_energia.pdf"), files.visible().map { it.name })
        files.query = "Fotografia.jpg"
        assertTrue(files.visible().isEmpty())
        assertTrue(files.back())
        assertEquals(before, files.visible())
        assertEquals(2, files.mode)
        assertEquals(5, files.sort)
        assertEquals(docs.id, files.folder)
    }

    @Test fun selectionThenEmptyQueryThenTypeUnwindSeparately() {
        val files = DemoFiles()
        files.type = 2
        files.searching = true
        files.selected.add(files.visible().single().id)
        assertTrue(files.back())
        assertTrue(files.searching)
        assertTrue(files.back())
        assertFalse(files.searching)
        assertEquals(2, files.type)
        assertTrue(files.back())
        assertEquals(0, files.type)
        assertFalse(files.back())
    }

    @Test fun storageScenarioDoesNotChangeSamples() {
        val files = DemoFiles()
        val baseline = files.homeItems()
        files.lowSpace = true
        files.navigate(0, true)
        assertEquals(baseline, files.homeItems())
        assertTrue(files.lowSpace)
    }

    @Test fun typeChangesKeepQueryAndNumericOrdering() {
        val files = DemoFiles()
        files.searching = true
        files.query = "RECIBO"
        files.type = 1
        files.sort = 4
        assertEquals(listOf(560L, 240L), files.visible().map { it.kb })
        files.type = 2
        assertTrue(files.visible().isEmpty())
        files.sort = 5
        files.type = 1
        assertEquals(listOf(240L, 560L), files.visible().map { it.kb })
    }
}
