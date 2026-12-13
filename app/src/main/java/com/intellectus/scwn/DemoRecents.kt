package com.intellectus.scwn

import java.time.LocalDate

internal enum class FileKind { PDF, IMAGE, OTHER }

internal data class Sample(
    val name: String, val pages: Int, val kb: Long, val daysAgo: Long,
    val kind: FileKind = FileKind.PDF, val id: Int = 0, val favourite: Boolean = false
)

internal val samples = listOf(
    Sample("Documento 01.pdf", 3, 1200, 0),
    Sample("Recibo.pdf", 1, 240, 1),
    Sample("Apontamentos.pdf", 8, 3400, 2),
    Sample("Contrato.pdf", 5, 1900, 5),
    Sample("Recibo_energia.pdf", 2, 560, 8),
    Sample("Fotografia.jpg", 1, 820, 17, FileKind.IMAGE),
    Sample("Notas de preparação da apresentação do projecto de fim de semestre", 1, 8, 35, FileKind.OTHER)
)

internal data class RecentFilter(
    val types: Set<FileKind> = emptySet(),
    val period: Int = 0,
    val start: LocalDate = LocalDate.now().minusDays(6),
    val end: LocalDate = LocalDate.now(),
    val order: Int = 0
) {
    val valid get() = period != 4 || !start.isAfter(end)

    fun results(items: List<Sample>, query: String, today: LocalDate): List<Sample> {
        if (!valid) return emptyList()
        val filtered = items.filter {
            val date = today.minusDays(it.daysAgo)
            it.name.contains(query.trim(), ignoreCase = true) &&
                (types.isEmpty() || it.kind in types) &&
                when (period) {
                    1 -> date == today
                    2 -> it.daysAgo < 7
                    3 -> it.daysAgo < 30
                    4 -> date in start..end
                    else -> true
                }
        }
        return when (order) {
            1 -> filtered.sortedByDescending { it.daysAgo }
            2 -> filtered.sortedBy { it.name.lowercase() }
            3 -> filtered.sortedByDescending { it.name.lowercase() }
            4 -> filtered.sortedByDescending { it.kb }
            5 -> filtered.sortedBy { it.kb }
            else -> filtered.sortedBy { it.daysAgo }
        }
    }
}
