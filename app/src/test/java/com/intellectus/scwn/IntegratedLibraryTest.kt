package com.intellectus.scwn

import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class IntegratedLibraryTest {
    private val tree = DemoFiles()
    private val today = LocalDate.now()
    private val receipt = tree.pdfExamples().single { it.name == "Recibo.pdf" }
    private val filter = RecentFilter(types = setOf(FileKind.PDF), order = 4)

    @Test fun backUnwindsSelectionQueryTypeThenRecents() {
        tree.navigate(0, true)
        tree.type = 1
        tree.query = "Recibo"
        tree.selected.add(receipt.id)
        assertTrue(tree.back())
        assertTrue(tree.selected.isEmpty())
        assertEquals("Recibo", tree.query)
        assertTrue(tree.back())
        assertEquals(1, tree.type)
        assertTrue(tree.back())
        assertEquals(0, tree.type)
        assertTrue(tree.recent)
        assertTrue(tree.visible().any { it.kind == FileKind.IMAGE })
        assertTrue(tree.back())
        assertFalse(tree.recent)
        assertFalse(tree.back())
    }

    @Test fun emptyTypeFilterReturnsToFavouritesOnly() {
        tree.favourite(receipt.id)
        tree.favouritesOnly = true
        tree.type = 2
        assertTrue(tree.visible().isEmpty())
        assertTrue(tree.back())
        assertTrue(tree.favouritesOnly)
        assertEquals(receipt.id, tree.visible().single().id)
        assertTrue(tree.back())
        assertFalse(tree.favouritesOnly)
    }

    @Test fun hiddenRenamedMatchCanBeRestoredAloneThenDeleted() {
        val other = tree.pdfExamples().first { it.id != receipt.id }
        tree.hideRecent(other.id)
        tree.hideRecent(receipt.id)
        assertTrue(tree.edit(receipt.parent, receipt.id, "Aula especial.pdf"))
        fun results(term: String) = filter.results(tree.homeItems(true, today), term, today)
        assertFalse(results("Recibo").any { it.id == receipt.id })
        assertEquals(receipt.id, results("AULA").single().id)
        tree.showRecent(receipt.id)
        tree.navigate(0, true)
        assertFalse(tree.visible().any { it.id == other.id })
        assertEquals(tree.homeItems().map { it.id }.toSet(), tree.visible().map { it.id }.toSet())
        tree.remove(setOf(receipt.id))
        assertTrue(results("Aula").isEmpty())
        assertFalse(tree.visible().any { it.id == receipt.id })
    }

    @Test fun numericSizeOrderAgreesAcrossTabsAfterCopy() {
        val target = tree.children(0).single { it.name == "Trabalho" }
        assertTrue(tree.transfer(setOf(receipt.id), target.id, true))
        tree.navigate(0, true)
        tree.type = 1
        tree.sort = 4
        val sizes = tree.visible().map { it.kb }
        assertEquals(2, tree.visible().count { it.name == receipt.name })
        assertEquals(sizes.sortedDescending(), sizes)
        assertEquals(sizes, filter.results(tree.homeItems(), "", today).map { it.kb })
    }
}
