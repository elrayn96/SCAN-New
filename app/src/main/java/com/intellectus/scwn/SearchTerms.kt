package com.intellectus.scwn

import java.text.Normalizer

private val marks = Regex("\\p{M}+")
internal fun String.searchKey() = Normalizer.normalize(trim().lowercase(), Normalizer.Form.NFD)
    .replace(marks, "")

internal fun submitted(previous: List<String>, value: String): List<String> {
    val term = value.trim()
    if (term.isEmpty()) return previous
    return (listOf(term) + previous.filterNot { it.searchKey() == term.searchKey() }).take(20)
}
