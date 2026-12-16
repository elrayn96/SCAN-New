package com.intellectus.scwn

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class SearchTermsTest {
    @Test fun accentsAndCaseDoNotChangeMatches() {
        val sample = samples.last()
        assertEquals(listOf(sample), RecentFilter().results(samples, " PREPARACAO ", LocalDate.now()))
    }

    @Test fun mostRecentSpellingWins() {
        assertEquals(listOf("Ação", "Recibo"), submitted(listOf("Recibo", "ACAO"), " Ação "))
    }

    @Test fun emptySubmissionDoesNotDisplaceEntries() {
        assertEquals(listOf("PDF"), submitted(listOf("PDF"), "   "))
    }

    @Test fun overflowDropsOnlyOldest() {
        val terms = (1..25).fold(emptyList<String>()) { history, i -> submitted(history, "Doc $i") }
        assertEquals((25 downTo 6).map { "Doc $it" }, terms)
    }

    @Test fun filesPreserveOriginalSpelling() {
        val model = DemoFiles()
        model.query = "FOTOGRAFÍA"
        assertEquals("Fotografia.jpg", model.visible().single().name)
    }

    @Test fun suggestionsStayInsideFolderWithoutChangingQuery() {
        val files = DemoFiles()
        files.navigate(files.visible().single { it.name == "Documentos" }.id)
        files.query = "RELATORIO"
        val candidates = files.visible("", includeNested = true).map { it.name }
        org.junit.Assert.assertTrue("Recibo.pdf" in candidates)
        org.junit.Assert.assertFalse("Fotografia.jpg" in candidates)
        assertEquals("Relatório.pdf", files.visible().single().name)
        assertEquals("RELATORIO", files.query)
    }

    @Test fun spacesAloneDoNotExpandFolder() {
        val files = DemoFiles()
        assertEquals(files.visible(), files.visible("   "))
    }
}
