package com.intellectus.scwn

internal fun suffixOf(name: String, folder: Boolean): String {
    val dot = name.lastIndexOf('.')
    return if (folder || dot <= 0 || dot == name.lastIndex) "" else name.substring(dot)
}

internal fun fixedName(input: String, suffix: String): String {
    val value = input.trim()
    val base = if (suffix.isNotEmpty() && value.endsWith(suffix, true)) value.dropLast(suffix.length).trim() else value
    return if (base.isBlank() || base == "." || base == "..") "" else base + suffix
}
