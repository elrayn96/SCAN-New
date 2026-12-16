package com.intellectus.scwn

import java.io.File
import kotlin.math.abs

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

internal data class PageEdit(val quad: List<Float> = wholePage, val angle: Int = 0, val flip: Boolean = false) {
    fun move(handle: Int, dx: Float, dy: Float): PageEdit {
        val q = quad.toMutableList()
        val points = if (handle < 4) listOf(handle) else listOf(handle-4,(handle-3)%4)
        for (i in points) {
            q[2*i]=(q[2*i]+dx).coerceIn(0f,1f)
            q[2*i+1]=(q[2*i+1]+dy).coerceIn(0f,1f)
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
            val fields = file.readText().split(',')
            val q = fields.take(8).map(String::toFloat)
            if (validQuad(q)) {
                edit = PageEdit(q, fields[8].toInt(), fields[9].toBoolean())
                initialized = true
            }
        }
    }
    fun apply(next: PageEdit) {
        if (!validQuad(next.quad)) return
        if (initialized && edit == next) return
        if (initialized) past.add(edit)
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
                tmp.writeText(edit.quad.joinToString(",") + ",${edit.angle},${edit.flip}")
            }
            true
        } catch (_: java.io.IOException) {
            false
        }
    }
}
