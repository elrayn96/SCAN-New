package com.intellectus.scwn

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class RecentFilterTest {
    private val today = LocalDate.of(2026, 12, 13)

    @Test fun searchIsTrimmedAndCaseInsensitive() {
        val result = RecentFilter().results(samples, " RECIBO ", today)
        assertEquals(listOf("Recibo.pdf", "Recibo_energia.pdf"), result.map { it.name })
    }

    @Test fun combinedFilterIncludesBothRangeBoundaries() {
        val filter = RecentFilter(setOf(FileKind.PDF), 4, today.minusDays(8), today.minusDays(1))
        assertEquals(listOf(1L, 8L), filter.results(samples, "recibo", today).map { it.daysAgo })
    }

    @Test fun relativePeriodsIncludeToday() {
        listOf(7, 1, 4, 6).forEachIndexed { index, count ->
            assertEquals(count, RecentFilter(period = index).results(samples, "", today).size)
        }
    }

    @Test fun kindsAndOrderingAreIndependent() {
        val filter = RecentFilter(setOf(FileKind.IMAGE, FileKind.OTHER), order = 1)
        assertEquals(listOf(35L, 17L), filter.results(samples, "", today).map { it.daysAgo })
        assertEquals("Apontamentos.pdf", RecentFilter(order = 2).results(samples, "", today).first().name)
    }

    @Test fun missingTextAndEmptyHistoryReturnNoMatches() {
        assertEquals(0, RecentFilter().results(samples, "xyz", today).size)
        assertEquals(0, RecentFilter().results(emptyList(), "", today).size)
    }

    @Test fun numericSizeAndReverseName() {
        val largest = RecentFilter(order = 4).results(samples, "", today)
        assertEquals(3400L, largest.first().kb)
        assertEquals(8L, largest.last().kb)
        assertEquals(largest.reversed(), RecentFilter(order = 5).results(samples, "", today))
        assertEquals(RecentFilter(order = 2).results(samples, "", today).reversed(),
            RecentFilter(order = 3).results(samples, "", today))
    }

    @Test fun invalidRangeAndSingleDay() {
        val filter = RecentFilter(period = 4, start = today, end = today.minusDays(1))
        assertEquals(false, filter.valid)
        assertEquals(emptyList<Sample>(), filter.results(samples, "", today))
        assertEquals(samples.take(1), filter.copy(end = today).results(samples, "", today))
    }

    @Test fun resetRestoresAllTypesAndPeriods() {
        val narrowed = RecentFilter(setOf(FileKind.IMAGE), period = 1)
        assertEquals(0, narrowed.results(samples, "", today).size)
        assertEquals(samples, RecentFilter().results(samples, "", today))
    }

    @Test fun hiddenItemsStaySearchableAndCanReturn() {
        val tree = DemoFiles()
        val item = tree.homeItems().first()
        tree.hideRecent(item.id)
        tree.navigate(0, true)
        assertEquals(false, tree.visible().any { it.id == item.id })
        assertEquals(false, tree.homeItems().contains(item))
        assertEquals(item, tree.homeItems(true).first { it.id == item.id })
        tree.showRecent(item.id)
        assertEquals(true, tree.isRecent(item.id))
        tree.hideRecent(item.id)
        tree.restoreRecents()
        assertEquals(item, tree.homeItems().first())
    }

    @Test fun changesUseStableIdsAcrossFolders() {
        val tree = DemoFiles()
        val item = tree.homeItems().first()
        val parent = tree[item.id].parent
        tree.favourite(item.id)
        assertEquals(false, tree.edit(parent, item.id, "  "))
        assertEquals(true, tree.edit(parent, item.id, "Aula.pdf"))
        assertEquals(true, tree.transfer(setOf(item.id), 0, true))
        val copies = tree.homeItems().filter { it.name == "Aula.pdf" }
        assertEquals(2, copies.map { it.id }.distinct().size)
        assertEquals(true, copies.all { it.favourite })
        tree.remove(setOf(item.id))
        assertEquals(1, tree.homeItems().count { it.name == "Aula.pdf" })
    }
}
