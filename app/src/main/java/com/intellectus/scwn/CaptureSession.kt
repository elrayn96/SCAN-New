package com.intellectus.scwn

import java.io.File
import java.io.IOException
import java.util.UUID

internal data class Shot(val file: File, val mode: Int, val orientation: Int)

/** A committed JPEG is the journal entry. Rebuild the compact index after interrupted writes. */
internal class CaptureSession(private val dir: File) {
    val pages = mutableListOf<Shot>()
    private val edits = mutableMapOf<File, EditHistory>()
    private val decision get() = File(dir,"batch")
    var batch = false
        private set
    val offerBatch get() = pages.size == 2 && !decision.exists()
    fun chooseBatch(value: Boolean): Boolean = try {
        decision.replaceMetadata { it.writeText(value.toString()) }
        batch = value
        true
    } catch (_: IOException) {
        false
    }

    fun saveDraft(): Boolean {
        if (pages.isEmpty() || pages.any { it.file.length() == 0L }) return false
        if (!edits.values.all { it.save() }) return false
        return try {
            writeIndex()
            true
        } catch (_: IOException) {
            false
        }
    }
    fun history(page: Shot) = edits.getOrPut(page.file) { EditHistory(File(page.file.path+".edit")) }
    fun remove(index: Int): Boolean {
        val file = pages[index].file
        if (!file.delete()) return false
        pages.removeAt(index)
        edits.remove(file)
        File(file.path+".edit").delete()
        if (pages.isEmpty()) { batch = false; decision.delete() }
        runCatching { writeIndex() }
        return true
    }
    private val index get() = File(dir, "pages.tsv")

    fun restore() {
        pages.clear()
        if (!dir.exists()) return
        batch = decision.isFile && decision.readText().toBoolean()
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

    private fun writeIndex() = index.replaceMetadata { pending ->
        pending.bufferedWriter().use { out ->
            pages.forEach { out.appendLine("${it.file.name}\t${it.mode}\t${it.orientation}") }
        }
    }

    fun discard(): Boolean {
        if (!dir.deleteRecursively()) return false
        pages.clear()
        return true
    }
}
