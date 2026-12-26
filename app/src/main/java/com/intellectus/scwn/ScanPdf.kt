package com.intellectus.scwn

import android.content.ContentResolver
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.DocumentsContract
import java.io.File
import java.io.IOException
import kotlin.math.min
import kotlin.math.roundToInt

internal enum class ScanPaper(val width: Int, val height: Int) {
    AUTO(0, 0), A4(595, 842), A5(420, 595), LETTER(612, 792);

    fun dimensions(imageWidth: Int, imageHeight: Int, orientation: Int): Pair<Int, Int> {
        val landscape = orientation == 2 || (orientation == 0 && imageWidth > imageHeight)
        if (this == AUTO) {
            val shortEdge = (842.0 * min(imageWidth, imageHeight) /
                maxOf(imageWidth, imageHeight)).roundToInt().coerceAtLeast(49)
            return if (landscape) 842 to shortEdge else shortEdge to 842
        }
        return if (landscape) height to width else width to height
    }
}

internal class ScanPdf(private val store: WorkStore, private val resolver: ContentResolver) {
    fun save(
        pages: List<Leaf>, staging: File, parent: Uri, name: String, paper: ScanPaper,
        orientation: Int, size: Int, beforePublish: () -> Unit = {}, progress: (Int) -> Unit
    ): Uri {
        require(pages.isNotEmpty())
        if (pages.any { it.kind == Origin.PDF }) {
            require(paper == ScanPaper.AUTO && orientation == 0)
            val source = store.file(pages.first().source)
            require(pages.withIndex().all { (i,p) -> p.kind == Origin.PDF && p.ordinal == i &&
                p.edit == PageEdit() && java.nio.file.Files.isSameFile(source.toPath(),store.file(p.source).toPath()) })
            source.copyTo(staging, overwrite=true)
            progress(pages.size)
        } else render(pages, staging, paper, orientation, size, progress)
        check(staging.length() > 0)
        val fd = ParcelFileDescriptor.open(staging, ParcelFileDescriptor.MODE_READ_ONLY)
        try {
            PdfRenderer(fd).use { check(it.pageCount == pages.size) }
        } finally {
            runCatching { fd.close() }
        }
        beforePublish()
        val destination = DocumentsContract.createDocument(resolver, parent, "application/pdf", name)
            ?: throw IOException("Cannot create PDF")
        try {
            val output = resolver.openOutputStream(destination, "w") ?: throw IOException("Cannot open PDF")
            staging.inputStream().use { input -> output.use { input.copyTo(it) } }
            val saved = resolver.openInputStream(destination) ?: throw IOException("Cannot verify PDF")
            saved.buffered().use { actual ->
                staging.inputStream().buffered().use { expected ->
                    val expectedChunk = ByteArray(65536)
                    val actualChunk = ByteArray(65536)
                    while (true) {
                        val count = expected.read(expectedChunk)
                        if (count < 0) break
                        var offset = 0
                        while (offset < count) {
                            val read = actual.read(actualChunk, offset, count - offset)
                            check(read > 0)
                            offset += read
                        }
                        check((0 until count).all { expectedChunk[it] == actualChunk[it] })
                    }
                    check(actual.read() == -1)
                }
            }
        } catch (failure: Exception) {
            runCatching { DocumentsContract.deleteDocument(resolver, destination) }
            throw failure
        }
        return destination
    }

    private fun render(pages: List<Leaf>, staging: File, paper: ScanPaper, orientation: Int,
                       size: Int, progress: (Int) -> Unit) {
        val limit = listOf(1200, 1600, 2200, 3000, 4096)[size]
        val paint = Paint(Paint.FILTER_BITMAP_FLAG)
        val pdf = PdfDocument()
        try {
            pages.forEachIndexed { index, leaf ->
                val source = store.raw(leaf, limit)
                val image = leaf.edit?.let { PageImage.rectify(source, it) } ?: source
                val (width, height) = when {
                    paper != ScanPaper.AUTO -> paper.dimensions(image.width,image.height,orientation)
                    leaf.kind == Origin.PHOTO && leaf.ordinal == 7 -> paper.dimensions(image.width,image.height,orientation)
                    leaf.kind == Origin.PHOTO && leaf.ordinal == 5 -> {
                        val h = maxOf(595, (396.0 * image.height / image.width).roundToInt() + 24)
                        if (orientation == 2) h to 420 else 420 to h
                    }
                    else -> ScanPaper.A4.dimensions(image.width,image.height,orientation)
                }
                val margin = 12f
                val scale = min((width - 2 * margin) / image.width, (height - 2 * margin) / image.height)
                val left = (width - image.width * scale) / 2
                val top = (height - image.height * scale) / 2
                val page = pdf.startPage(PdfDocument.PageInfo.Builder(width, height, index + 1).create())
                page.canvas.drawColor(Color.WHITE)
                page.canvas.drawBitmap(image, null, RectF(left, top, width - left, height - top), paint)
                pdf.finishPage(page)
                progress(index + 1)
            }
            staging.outputStream().use { out -> pdf.writeTo(out); out.fd.sync() }
        } finally {
            pdf.close()
        }
    }
}
