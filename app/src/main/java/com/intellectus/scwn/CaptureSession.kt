package com.intellectus.scwn

import java.io.File
import java.io.IOException
import java.util.UUID

internal data class Shot(val file: File, val mode: Int, val orientation: Int) {
    val pdfPage get() = file.nameWithoutExtension.substringAfterLast(".pdf-", "").toIntOrNull()
}

/** A committed JPEG is the journal entry. Rebuild the compact index after interrupted writes. */
internal class CaptureSession(private val dir: File) {
    val pages = mutableListOf<Shot>()
    private val edits = mutableMapOf<File, EditHistory>()
    private val decision get() = File(dir,"batch")
    var batch = false
        private set
    private var captures = 0
    private var invitation = 0
    private var reachedTen = false
    val offerBatch get() = !batch && invitation != 0
    private fun record(enabled: Boolean, prompt: Int) {
        decision.replaceMetadata { it.writeText("$enabled,$captures,$prompt,$reachedTen") }
    }
    private fun advance() {
        if (!reachedTen && pages.size >= 10) {
            reachedTen = true
            invitation = if (batch) 0 else 10
        }
        runCatching { record(batch,invitation) }
    }
    private fun resetBatch() {
        captures = 0
        invitation = 0
        reachedTen = false
        batch = false
    }
    fun chooseBatch(value: Boolean): Boolean = try {
        record(value,0)
        invitation = 0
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
    // JPEGs are immutable. A second directory entry survives deletion of either half.
    fun splitBook(position: Int): Boolean {
        val shot = pages.getOrNull(position) ?: return false
        if (shot.mode != 9) return false
        val left = history(shot)
        val edit = left.edit
        val q = edit.quad
        val top = listOf((q[0]+q[2])/2,(q[1]+q[3])/2)
        val bottom = listOf((q[4]+q[6])/2,(q[5]+q[7])/2)
        val a = q.take(2)+top+bottom+q.takeLast(2)
        val b = top+q.subList(2,6)+bottom
        if (!validQuad(a) || !validQuad(b)) return false
        val target = File(dir,shot.file.nameWithoutExtension+"z.jpg")
        val meta = File(target.path+".edit")
        if (target.exists() || meta.exists()) return false
        val right = shot.copy(file=target)
        val second = EditHistory(meta)
        second.apply(edit.copy(quad=b))
        if (!second.save()) return false
        try {
            java.nio.file.Files.createLink(target.toPath(),shot.file.toPath())
        } catch (_: Exception) {
            meta.delete()
            return false
        }
        val first = EditHistory(File(shot.file.path+".edit"))
        first.apply(edit.copy(quad=a))
        if (!first.save()) {
            target.delete()
            meta.delete()
            return false
        }
        left.apply(first.edit)
        pages.add(position+1,right)
        advance()
        edits[target]=second
        runCatching { writeIndex() }
        return true
    }

    fun remove(index: Int): Boolean {
        val file = pages[index].file
        if (!file.delete()) return false
        pages.removeAt(index)
        edits.remove(file)
        File(file.path+".edit").delete()
        if (pages.isEmpty()) { resetBatch(); decision.delete() }
        runCatching { writeIndex() }
        return true
    }
    private val index get() = File(dir, "pages.tsv")

    fun restore() {
        pages.clear()
        resetBatch()
        if (!dir.exists()) return
        val flags = if (decision.isFile) decision.readText().split(',') else emptyList()
        batch = flags.firstOrNull().toBoolean()
        val files = dir.listFiles() ?: throw IOException("list")
        for (file in files.sortedBy { it.name }) {
            if (file.extension != "jpg" || file.length() == 0L) continue
            val parts = file.nameWithoutExtension.split('_')
            if (parts.size != 4) continue
            pages.add(Shot(file, parts[1].toIntOrNull() ?: continue, parts[2].toIntOrNull() ?: continue))
        }
        // Old drafts used file order. A valid index now takes precedence after a move.
        if (index.isFile) {
            val positions=index.readLines().map { it.substringBefore('\t') }.withIndex().associate { it.value to it.index }
            pages.sortBy { positions[it.file.name] ?: Int.MAX_VALUE }
        }
        captures = flags.getOrNull(1)?.toIntOrNull() ?: pages.size
        invitation = flags.getOrNull(2)?.toIntOrNull() ?: if (flags.isEmpty() && pages.size in 2..4) 2 else 0
        reachedTen = pages.size >= 10 || flags.getOrNull(3).toBoolean()
        writeIndex()
    }

    fun reorder(next:List<Shot>):Boolean {
        if(next.size!=pages.size || next.toSet()!=pages.toSet()) return false
        val old=pages.toList()
        pages.clear()
        pages.addAll(next)
        return try { writeIndex(); true } catch (_:IOException) {
            pages.clear()
            pages.addAll(old)
            false
        }
    }

    // One link per PDF page shares the original bytes. Deleting a page only unlinks that entry.
    fun appendSource(source:File, orientation:Int, pdfCount:Int) {
        require(pdfCount>=0 && source.length()>0)
        if (!dir.isDirectory && !dir.mkdirs()) throw IOException("mkdir")
        val added=mutableListOf<Shot>()
        try {
            val start=nextOrder()
            val id=UUID.randomUUID()
            repeat(maxOf(1,pdfCount)) { i ->
                val suffix=if(pdfCount==0) "" else ".pdf-$i"
                val target=File(dir,"${(start+i).toString().padStart(12,'0')}_0_${orientation}_$id$suffix.jpg")
                java.nio.file.Files.createLink(target.toPath(),source.toPath())
                added.add(Shot(target,0,orientation))
            }
            pages.addAll(added)
            writeIndex()
        } catch(e:Exception) {
            pages.removeAll(added.toSet())
            added.forEach { it.file.delete() }
            throw e
        }
    }

    private fun nextOrder()=(pages.maxOfOrNull { it.file.name.substringBefore('_').toLongOrNull() ?: 0L } ?: 0L)+1

    fun reserve(): File {
        if (!dir.isDirectory && !dir.mkdirs()) throw IOException("mkdir")
        if (dir.usableSpace < 8L * 1024 * 1024) throw IOException("space")
        return File(dir, UUID.randomUUID().toString() + ".part")
    }

    fun commit(temp: File, mode: Int, orientation: Int) {
        val order = nextOrder()
        val target = File(dir, "${order.toString().padStart(12, '0')}_${mode}_${orientation}_${temp.nameWithoutExtension}.jpg")
        if (temp.length() == 0L || !temp.renameTo(target)) throw IOException("capture")
        pages.add(Shot(target, mode, orientation))
        try { writeIndex() } catch (e: IOException) {
            pages.removeAt(pages.lastIndex)
            target.delete()
            throw e
        }
        captures++
        if (!batch && captures == 2 && !reachedTen) invitation = 2
        if (invitation == 2 && captures >= 5) invitation = 0
        advance()
    }

    private fun writeIndex() = index.replaceMetadata { pending ->
        pending.bufferedWriter().use { out ->
            pages.forEach { out.appendLine("${it.file.name}\t${it.mode}\t${it.orientation}") }
        }
    }

    private val prefix get() = dir.name+".discarded-"
    fun recoverable(now: Long = System.currentTimeMillis()): File? {
        val entries = dir.parentFile?.listFiles() ?: return null
        return entries.filter { file ->
            if (!file.isDirectory || !file.name.startsWith(prefix)) return@filter false
            val time = file.name.removePrefix(prefix).toLongOrNull() ?: return@filter false
            val age = now-time
            if (age>=600000L) file.deleteRecursively()
            age in 0L until 600000L
        }.maxByOrNull { it.name }
    }

    fun recover(file: File, now: Long = System.currentTimeMillis()): Boolean {
        if (pages.isNotEmpty() || recoverable(now)!=file) return false
        if (dir.exists()) {
            val files = dir.listFiles() ?: return false
            if (files.any { it != index } || (index.exists() && !index.delete()) || !dir.delete()) return false
        }
        if (!file.renameTo(dir)) return false
        return try { restore(); pages.isNotEmpty() } catch (_: IOException) { false }
    }

    fun discard(now: Long = System.currentTimeMillis()): Boolean {
        if (!saveDraft()) return false
        val target = File(dir.parentFile,prefix+now)
        if (target.exists() || !dir.renameTo(target)) return false
        pages.clear()
        edits.clear()
        resetBatch()
        return true
    }
}
