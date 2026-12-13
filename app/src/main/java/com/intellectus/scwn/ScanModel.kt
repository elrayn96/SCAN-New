package com.intellectus.scwn

import java.util.Locale

internal object PdfNames {
    fun clean(value: String): String {
        val base = value.trim().replace(Regex("(?i)\\.pdf$"), "").trim()
        require(base.isNotBlank() && !base.startsWith('.') && !base.endsWith('.') &&
            base.none { it.isISOControl() || it in "/\\:*?\"<>|" } && base.toByteArray().size <= 210)
        return "$base.pdf"
    }

    fun available(input: String, existing: Collection<String>): String {
        val used = existing.map { it.lowercase(Locale.ROOT) }.toSet()
        val name = clean(input)
        var candidate = name
        var index = 2
        while (candidate.lowercase(Locale.ROOT) in used) {
            candidate = name.dropLast(4) + " (" + index++ + ").pdf"
        }
        return candidate
    }
}

internal data class Corner(val x: Float, val y: Float)
internal val fullPage = listOf(Corner(0f,0f), Corner(1f,0f), Corner(1f,1f), Corner(0f,1f))

internal fun validQuad(points: List<Corner>): Boolean {
    if (points.size != 4 || points.any { it.x !in 0f..1f || it.y !in 0f..1f }) return false
    return points.indices.all {
        val a = points[it]
        val b = points[(it + 1) % 4]
        val c = points[(it + 2) % 4]
        (b.x-a.x)*(c.y-b.y) - (b.y-a.y)*(c.x-b.x) > 0.005f
    }
}

internal data class ScanPage(
    val source: String, val number: Int = -1, val angle: Int = 0, val flip: Boolean = false,
    val effect: Int = 0, val light: Int = 0, val contrast: Int = 0,
    val corners: List<Corner> = fullPage
) {
    init {
        require(source == "blank" || source.matches(Regex("[a-f0-9-]{36}")))
        require(number >= -1 && effect in 0..3 && light in -100..100 && contrast in -90..100)
        require(validQuad(corners))
    }

    fun encode() = listOf(source, number, angle, flip, effect, light, contrast,
        corners.joinToString(",") { "${it.x},${it.y}" }).joinToString("|")

    companion object {
        fun decode(line: String): ScanPage {
            val parts = line.split('|')
            require(parts.size == 8)
            val coords = parts[7].split(',').map { it.toFloat() }
            return ScanPage(parts[0], parts[1].toInt(), parts[2].toInt(), parts[3].toBooleanStrict(),
                parts[4].toInt(), parts[5].toInt(), parts[6].toInt(),
                coords.chunked(2).map { Corner(it[0], it[1]) })
        }
    }
}

internal class PageHistory(initial: List<ScanPage>) {
    var pages = initial.toList()
        private set
    private val past = ArrayDeque<List<ScanPage>>()
    private val future = ArrayDeque<List<ScanPage>>()
    val canUndo get() = past.isNotEmpty()
    val canRedo get() = future.isNotEmpty()

    fun change(next: List<ScanPage>) {
        if (next == pages) return
        past.addLast(pages)
        if (past.size > 32) past.removeFirst()
        pages = next.toList()
        future.clear()
    }
    fun move(from: Int, to: Int) {
        require(from in pages.indices && to in pages.indices)
        change(pages.toMutableList().apply { add(to, removeAt(from)) })
    }
    fun undo() {
        if (!canUndo) return
        future.addLast(pages)
        pages = past.removeLast()
    }
    fun redo() {
        if (!canRedo) return
        past.addLast(pages)
        pages = future.removeLast()
    }
}

internal data class Paper(val width: Int, val height: Int) {
    init { require(width > 0 && height > 0) }
    fun fit(w: Int, h: Int, margin: Int): Float {
        require(w > 0 && h > 0 && margin >= 0 && margin * 2 < minOf(width, height))
        return minOf((width-2*margin).toFloat()/w, (height-2*margin).toFloat()/h)
    }
    companion object {
        fun choose(format: Int, orientation: Int, w: Int, h: Int): Paper {
            require(w > 0 && h > 0)
            val (a,b) = when (format) {
                0 -> 595 to 842
                1 -> 420 to 595
                2 -> 612 to 792
                3 -> maxOf(1, (842.0 * minOf(w,h) / maxOf(w,h)).toInt()) to 842
                else -> error("format")
            }
            return if (orientation == 2 || (orientation == 0 && w > h)) Paper(b,a) else Paper(a,b)
        }
    }
}

/** A provider may omit the type. Decoding the actual content is always required. */
internal fun acceptsDeclaredType(mime: String?, pdf: Boolean): Boolean {
    val type = mime?.substringBefore(';')?.trim()?.lowercase(Locale.ROOT)
    if (type.isNullOrEmpty() || type == "application/octet-stream" || type == "*/*") return true
    return if (pdf) type == "application/pdf" else type in setOf(
        "image/jpeg","image/jpg","image/png","image/webp","image/heic","image/heif","image/*"
    )
}
