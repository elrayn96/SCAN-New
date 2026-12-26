package com.intellectus.scwn

import java.io.File
import kotlin.math.hypot

internal val wholePage = listOf(0f,0f,1f,0f,1f,1f,0f,1f)

internal fun validQuad(q: List<Float>): Boolean {
    if (q.size != 8 || q.any { it !in 0f..1f }) return false
    for (i in 0..6 step 2) {
        val b = (i+2)%8
        val c = (i+4)%8
        if ((q[b]-q[i])*(q[c+1]-q[b+1]) - (q[b+1]-q[i+1])*(q[c]-q[b]) < .008f) return false
    }
    return true
}

internal data class PageEdit(val quad: List<Float> = wholePage, val angle: Int = 0, val flip: Boolean = false,
    val tone: Tone = Tone(), val curve: Int = 0) {
    fun mirrored(vertical: Boolean): PageEdit =
        copy(angle = ((if (vertical) 180 else 0) - angle + 360) % 360, flip = !flip)

    fun move(handle: Int, dx: Float, dy: Float, aspect: Float = 1f): PageEdit {
        if (handle !in 0..7 || !aspect.isFinite() || aspect <= 0) return this
        val q = quad.toMutableList()
        val a = 2 * (handle % 4)
        val b = (a + 2) % 8
        if (handle < 4) {
            q[a] = (quad[a] + dx).coerceIn(0f, 1f)
            q[a+1] = (quad[a+1] + dy).coerceIn(0f, 1f)
        } else {
            // Project in pixel space, then bound a single translation for the pair.
            val x = quad[a+1] - quad[b+1]
            val y = (quad[b] - quad[a]) * aspect
            val length = hypot(x, y)
            if (length == 0f) return this
            val distance = (dx * aspect * x + dy * y) / length
            val tx = distance * (x / length) / aspect
            val ty = distance * (y / length)
            fun bound(v: Float, delta: Float) = when {
                delta > 0f -> (1f - v) / delta
                delta < 0f -> -v / delta
                else -> 1f
            }
            val scale = minOf(1f, bound(quad[a], tx), bound(quad[b], tx),
                bound(quad[a+1], ty), bound(quad[b+1], ty))
            for (i in intArrayOf(a, b)) {
                q[i] = (quad[i] + tx * scale).coerceIn(0f, 1f)
                q[i+1] = (quad[i+1] + ty * scale).coerceIn(0f, 1f)
            }
        }
        return if (validQuad(q)) copy(quad=q) else this
    }

}

internal class EditHistory(private val file: File) {
    private val past = mutableListOf<PageEdit>()
    private val future = mutableListOf<PageEdit>()
    var edit = PageEdit()
        private set
    val canUndo get() = past.isNotEmpty()
    val canRedo get() = future.isNotEmpty()
    var initialized = false
        private set
    init {
        if (file.isFile) runCatching {
            val lines=file.readLines()
            val fields = lines.first().split(',')
            val q = fields.take(8).map(String::toFloat)
            if (validQuad(q)) {
                edit = PageEdit(q, fields[8].toInt(), fields[9].toBoolean(),
                    Tone.read(fields.drop(10).take(6)),fields.getOrNull(16)?.toIntOrNull()?.coerceIn(-100,100) ?: 0)
                initialized = true
                for(line in lines.drop(1)) {
                    val f=line.split(',')
                    val corners=f.subList(1,9).map(String::toFloat)
                    if(!validQuad(corners)) continue
                    val value=PageEdit(corners,f[9].toInt(),f[10].toBoolean(),Tone.read(f.drop(11)),f[17].toInt())
                    if(f.first()=="u") past.add(value) else future.add(value)
                }
            }
        }
    }
    fun apply(next: PageEdit) {
        if (!validQuad(next.quad)) return
        if (initialized && edit == next) return
        if (initialized) {
            if (past.size >= 64) past.removeAt(0)
            past.add(edit)
        }
        initialized = true
        future.clear()
        edit = next.copy(quad = next.quad.toList())
    }
    fun undo() { if (canUndo) { future.add(edit); edit = past.removeAt(past.lastIndex) } }
    fun redo() { if (canRedo) { past.add(edit); edit = future.removeAt(future.lastIndex) } }
    fun save(): Boolean {
        if (!initialized) return true
        return try {
            file.replaceMetadata { tmp ->
                fun encode(e:PageEdit)=e.quad.joinToString(",") + ",${e.angle},${e.flip}," +
                    e.tone.args().joinToString(",") + ",${e.curve}"
                tmp.bufferedWriter().use { out ->
                    out.append(encode(edit))
                    past.forEach { out.append("\nu,").append(encode(it)) }
                    future.forEach { out.append("\nr,").append(encode(it)) }
                }
            }
            true
        } catch (_: java.io.IOException) {
            false
        }
    }
}
