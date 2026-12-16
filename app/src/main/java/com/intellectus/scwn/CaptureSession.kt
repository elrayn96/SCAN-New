package com.intellectus.scwn

import java.io.File
import java.io.IOException
import java.util.UUID

internal data class Shot(val file: File, val mode: Int, val orientation: Int)

/** A committed JPEG is the journal entry. Rebuild the compact index after interrupted writes. */
internal class CaptureSession(private val dir: File) {
    val pages = mutableListOf<Shot>()
    private val index get() = File(dir, "pages.tsv")

    fun restore() {
        pages.clear()
        if (!dir.exists()) return
        val files = dir.listFiles() ?: throw IOException("list")
        for (file in files.sortedBy { it.name }) {
            if (file.extension != "jpg" || file.length() == 0L) continue
            val parts = file.nameWithoutExtension.split('_')
            if (parts.size != 4) continue
            pages.add(Shot(file, parts[1].toIntOrNull() ?: continue, parts[2].toIntOrNull() ?: continue))
        }
        writeIndex()
    }

    fun reserve(): File {
        if (!dir.isDirectory && !dir.mkdirs()) throw IOException("mkdir")
        if (dir.usableSpace < 8L * 1024 * 1024) throw IOException("space")
        return File(dir, UUID.randomUUID().toString() + ".part")
    }

    fun commit(temp: File, mode: Int, orientation: Int) {
        val order = (pages.lastOrNull()?.file?.name?.substringBefore('_')?.toLongOrNull() ?: 0L) + 1
        val target = File(dir, "${order.toString().padStart(12, '0')}_${mode}_${orientation}_${temp.nameWithoutExtension}.jpg")
        if (temp.length() == 0L || !temp.renameTo(target)) throw IOException("capture")
        pages.add(Shot(target, mode, orientation))
        writeIndex()
    }

    private fun writeIndex() {
        val pending = File(dir, "index.tmp")
        pending.bufferedWriter().use { out ->
            pages.forEach { out.appendLine("${it.file.name}\t${it.mode}\t${it.orientation}") }
        }
        if (!pending.renameTo(index)) throw IOException("index")
    }

    fun discard(): Boolean {
        if (!dir.deleteRecursively()) return false
        pages.clear()
        return true
    }
}
