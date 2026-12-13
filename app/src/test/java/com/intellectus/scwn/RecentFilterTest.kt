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
}
