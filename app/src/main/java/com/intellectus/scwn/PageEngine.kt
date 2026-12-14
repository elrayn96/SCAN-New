package com.intellectus.scwn

import android.graphics.*
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.media.ExifInterface
import android.os.ParcelFileDescriptor
import java.io.File
import java.io.InterruptedIOException
import kotlin.math.*

internal class PageEngine(private val store: DocumentStore) {
    private fun image(file: File, edge: Int): Bitmap {
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.path, opts)
        require(opts.outWidth > 0 && opts.outHeight > 0 && opts.outMimeType in
            setOf("image/jpeg","image/png","image/webp","image/heic","image/heif"))
        opts.inJustDecodeBounds = false
        while (max(opts.outWidth, opts.outHeight) / opts.inSampleSize.coerceAtLeast(1) > edge) {
            opts.inSampleSize = opts.inSampleSize.coerceAtLeast(1) * 2
        }
        val bitmap = requireNotNull(BitmapFactory.decodeFile(file.path, opts))
        val orientation = runCatching { ExifInterface(file.path).getAttributeInt(ExifInterface.TAG_ORIENTATION, 1) }
            .getOrDefault(1)
        val transform = Matrix()
        if (orientation in listOf(2,4,5,7)) transform.postScale(-1f, 1f)
        when (orientation) {
            3,4 -> transform.postRotate(180f)
            5,8 -> transform.postRotate(-90f)
            6,7 -> transform.postRotate(90f)
        }
        return transformed(bitmap, transform)
    }

    private fun transformed(bitmap: Bitmap, matrix: Matrix): Bitmap {
        if (matrix.isIdentity) return bitmap
        val result = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        if (result !== bitmap) bitmap.recycle()
        return result
    }

    fun renderPdf(file: File, index: Int, edge: Int): Bitmap =
        ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { fd ->
            PdfRenderer(fd).use { renderer ->
                renderer.openPage(index).use { page ->
                    val ratio = edge.toDouble() / max(page.width, page.height)
                    val result = Bitmap.createBitmap(max(1, (page.width*ratio).toInt()),
                        max(1, (page.height*ratio).toInt()), Bitmap.Config.ARGB_8888)
                    result.eraseColor(Color.WHITE)
                    page.render(result, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    result
                }
            }
        }

    fun render(page: ScanPage, edge: Int): Bitmap {
        require(edge in 1..4096)
        val original = when {
            page.source == "blank" -> Bitmap.createBitmap(max(1, edge*595/842), edge,
                Bitmap.Config.ARGB_8888).apply { eraseColor(Color.WHITE) }
            page.number >= 0 -> renderPdf(store.source(page.source), page.number, edge)
            else -> image(store.source(page.source), edge)
        }
        val matrix = Matrix()
        if (page.flip) matrix.postScale(-1f, 1f)
        matrix.postRotate(page.angle.toFloat())
        if (page.corners == fullPage && page.effect == 0 && page.light == 0 && page.contrast == 0)
            return transformed(original, matrix)
        val src = page.corners.flatMap { listOf(it.x * original.width, it.y * original.height) }.toFloatArray()
        fun length(a: Int, b: Int) = hypot(src[a]-src[b], src[a+1]-src[b+1])
        val w = max(length(0,2), length(4,6)).coerceIn(1f,edge.toFloat())
        val h = max(length(0,6), length(2,4)).coerceIn(1f,edge.toFloat())
        val warp = Matrix()
        check(warp.setPolyToPoly(src, 0, floatArrayOf(0f,0f,w,0f,w,h,0f,h), 0, 4))
        val target = Bitmap.createBitmap(w.roundToInt(), h.roundToInt(), Bitmap.Config.ARGB_8888)
        val colours = ColorMatrix()
        colours.setSaturation(when (page.effect) { 1,2 -> 0f; 3 -> 1.5f; else -> 1f })
        val scale = if (page.effect == 2) 255f else 1f + page.contrast / 100f
        val offset = 128f * (1 - scale) + page.light * scale
        colours.postConcat(ColorMatrix(floatArrayOf(scale,0f,0f,0f,offset, 0f,scale,0f,0f,offset,
            0f,0f,scale,0f,offset, 0f,0f,0f,1f,0f)))
        Canvas(target).drawBitmap(original, warp, Paint(Paint.FILTER_BITMAP_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(colours)
        })
        original.recycle()
        return transformed(target, matrix)
    }

    fun export(pages: List<ScanPage>, name: String, settings: OutputOptions,
               cancelled: () -> Boolean, progress: (Int) -> Unit): StoredPdf {
        require(pages.isNotEmpty())
        val temp = store.source(uniqueId())
        try {
            val pdf = PdfDocument()
            try {
                pages.forEachIndexed { index, page ->
                    if (cancelled()) throw InterruptedIOException()
                    val bitmap = render(page, settings.edge)
                    try {
                        val paper = Paper.choose(settings.paper, settings.orientation, bitmap.width, bitmap.height)
                        val margin = min(settings.margin, (min(paper.width, paper.height)-1)/2)
                        val fit = paper.fit(bitmap.width, bitmap.height, margin)
                        val w = bitmap.width * fit
                        val h = bitmap.height * fit
                        val dest = RectF((paper.width-w)/2, (paper.height-h)/2,
                            (paper.width+w)/2, (paper.height+h)/2)
                        val sheet = pdf.startPage(PdfDocument.PageInfo.Builder(paper.width, paper.height, index+1).create())
                        try {
                            sheet.canvas.drawColor(Color.WHITE)
                            sheet.canvas.drawBitmap(bitmap, null, dest, Paint(Paint.FILTER_BITMAP_FLAG))
                            if (settings.numbers) sheet.canvas.drawText((index+1).toString(),
                                paper.width/2f, paper.height-6f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                                    textSize = 10f
                                    textAlign = Paint.Align.CENTER
                                })
                        } finally { pdf.finishPage(sheet) }
                    } finally { bitmap.recycle() }
                    progress(index+1)
                }
                if (cancelled()) throw InterruptedIOException()
                temp.outputStream().use { pdf.writeTo(it); it.fd.sync() }
            } finally {
                pdf.close()
            }
            if (cancelled()) throw InterruptedIOException()

            return store.commit(temp, name, pages.size)
        } finally { temp.delete() }
    }
}

internal data class OutputOptions(val paper: Int, val orientation: Int, val level: Int,
                                 val margin: Int, val numbers: Boolean) {
    val edge get() = listOf(840,1120,1500,2000,2600)[level]
}
