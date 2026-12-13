package com.intellectus.scwn

import android.content.Context
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.DocumentsContract as Docs
import android.util.AtomicFile
import androidx.core.content.FileProvider
import java.io.*
import java.security.MessageDigest
import java.util.UUID
import java.util.concurrent.Executors

internal val scanWorker = Executors.newSingleThreadExecutor()
internal fun uniqueId() = UUID.randomUUID().toString()
internal data class StoredPdf(val id: String, val file: File, val count: Int, val star: Boolean,
                             val bytes: Long = file.length(), val modified: Long = file.lastModified())

internal fun pageCount(file: File): Int =
    ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { fd ->
        PdfRenderer(fd).use { renderer -> renderer.pageCount.also { require(it > 0) } }
    }

private fun InputStream.transfer(output: OutputStream?, cancelled: () -> Boolean): ByteArray {
    val hash = MessageDigest.getInstance("SHA-256")
    val buffer = ByteArray(65536)
    while (true) {
        if (cancelled()) throw InterruptedIOException()
        val n = read(buffer)
        if (n < 0) break
        hash.update(buffer, 0, n)
        output?.write(buffer, 0, n)
    }
    return hash.digest()
}

/** Only app-owned snapshots are mutated. SAF exports are independent user-owned copies. */
internal class DocumentStore(context: Context) {
    private val app = context.applicationContext
    private val resolver = app.contentResolver
    val prefs = app.getSharedPreferences("library-v1", Context.MODE_PRIVATE)
    private val library get() = File(app.filesDir, "library")
    private val privateRoot get() = app.noBackupFilesDir
    private val draft get() = AtomicFile(File(privateRoot, "pages.v1"))
    fun source(id: String): File {
        require(id.matches(Regex("[a-f0-9-]{36}")))
        return File(privateRoot, id)
    }

    fun stage(uri: Uri, pdf: Boolean = false, cancelled: () -> Boolean): File {
        require(uri.scheme == "content" && uri.authority != app.packageName + ".share")
        require(acceptsDeclaredType(resolver.getType(uri),pdf))
        val file = source(uniqueId())
        try {
            resolver.openInputStream(uri)!!.use { input ->
                file.outputStream().use { output -> input.transfer(output, cancelled); output.fd.sync() }
            }
            require(file.length() > 0)
            return file
        } catch (failure: Throwable) {
            file.delete()
            throw failure
        }
    }

    fun save(pages: List<ScanPage>) {
        val atomic = draft
        val stream = atomic.startWrite()
        try {
            val out = stream.bufferedWriter()
            out.appendLine("SCAN1")
            pages.forEach { out.appendLine(it.encode()) }
            out.flush()
            atomic.finishWrite(stream)
        } catch (failure: Throwable) {
            atomic.failWrite(stream)
            throw failure
        }
    }

    fun load(): List<ScanPage> {
        val input = try { draft.openRead() } catch (_: FileNotFoundException) { return emptyList() }
        return input.bufferedReader().use { reader ->
            require(reader.readLine() == "SCAN1")
            reader.lineSequence().map(ScanPage::decode).toList()
        }
    }

    fun list(): List<StoredPdf> = library.listFiles().orEmpty().mapNotNull { dir ->
        val file = dir.listFiles()?.firstOrNull { it.isFile && it.extension == "pdf" }
            ?: return@mapNotNull null
        StoredPdf(dir.name, file, prefs.getInt("pages:${dir.name}", 0),
            prefs.getBoolean("star:${dir.name}", false))
    }.sortedByDescending { it.modified }

    fun commit(temp: File, requested: String, expected: Int): StoredPdf {
        val count = pageCount(temp)
        require(expected == count)
        val name = PdfNames.available(requested, list().map { it.file.name })
        val id = uniqueId()
        val folder = File(library, id)
        check(folder.mkdirs())
        val dest = File(folder, name)
        check(temp.renameTo(dest))
        prefs.edit().putInt("pages:$id", count).apply()
        return StoredPdf(id, dest, count, false)
    }

    fun rename(doc: StoredPdf, name: String) {
        val target = PdfNames.clean(name)
        require(list().none { it.id != doc.id && it.file.name.equals(target, true) })
        check(doc.file.renameTo(File(doc.file.parentFile, target)))
    }

    fun trash(doc: StoredPdf) {
        val target = File(privateRoot, "trash-" + doc.id)
        check(!target.exists() && requireNotNull(doc.file.parentFile).renameTo(target))
    }

    fun trashList() = privateRoot.listFiles().orEmpty().filter {
        it.isDirectory && it.name.startsWith("trash-")
    }

    fun restore(dir: File) {
        require(dir in trashList())
        val target = File(library, dir.name.removePrefix("trash-"))
        val name = dir.listFiles()!!.single().name
        check(list().none { it.file.name.equals(name, true) })
        check(!target.exists() && dir.renameTo(target))
    }

    fun uri(doc: StoredPdf): Uri = FileProvider.getUriForFile(app, app.packageName + ".share", doc.file)

    fun grant(tree: Uri) {
        require(Docs.isTreeUri(tree))
        resolver.takePersistableUriPermission(tree, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or
            android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        prefs.edit().putString("tree", tree.toString()).apply()
    }

    fun saveImages(uri: Uri, pages: List<ScanPage>, format: ImageOutput, archive: Boolean,
                   edge: Int, stop: () -> Boolean) {
        require(uri.scheme == "content" && uri.authority != app.packageName + ".share")
        val temp = source(uniqueId())
        try {
            temp.outputStream().use { PageEngine(this).writeImages(pages, format, archive, it, edge, stop) }
            check(temp.length() > 0)
            val expected = temp.inputStream().use { input ->
                requireNotNull(resolver.openOutputStream(uri,"wt")).use { input.transfer(it,stop) }
            }
            val actual = requireNotNull(resolver.openInputStream(uri)).use { it.transfer(null,stop) }
            check(actual.contentEquals(expected))
        } finally { temp.delete() }
    }

    fun publish(doc: StoredPdf, cancelled: () -> Boolean): String {
        val tree = Uri.parse(requireNotNull(prefs.getString("tree", null)))
        val parent = Docs.getTreeDocumentId(tree)
        val children = Docs.buildChildDocumentsUriUsingTree(tree, parent)
        val names = mutableListOf<String>()
        val column = Docs.Document.COLUMN_DISPLAY_NAME
        requireNotNull(resolver.query(children, arrayOf(column), null, null, null)).use {
            while (it.moveToNext()) names.add(it.getString(0).orEmpty())
        }
        val name = PdfNames.available(doc.file.name, names)
        val target = requireNotNull(Docs.createDocument(resolver,
            Docs.buildDocumentUriUsingTree(tree, parent), "application/pdf", name))
        val key = "pending:" + doc.id
        check(prefs.edit().putString(key, target.toString()).commit())
        val original = doc.file.inputStream().use { input ->
            requireNotNull(resolver.openOutputStream(target, "w")).use { input.transfer(it, cancelled) }
        }
        val copy = requireNotNull(resolver.openInputStream(target)).use { it.transfer(null, cancelled) }
        check(original.contentEquals(copy))
        val actual = resolver.query(target, arrayOf(column), null, null, null)?.use {
            if (it.moveToFirst()) it.getString(0) else null
        } ?: name
        check(prefs.edit().remove(key).putString("export:" + doc.id, target.toString()).commit())
        return actual
    }
}
