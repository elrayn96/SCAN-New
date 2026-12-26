package com.intellectus.scwn

import android.graphics.*
import com.intellectus.scwn.engine.NativeBridge
import kotlin.math.*

internal object PageImage {
    fun read(page: Shot, limit: Int): Bitmap? {
        page.pdfPage?.let { index ->
            val fd=android.os.ParcelFileDescriptor.open(page.file,android.os.ParcelFileDescriptor.MODE_READ_ONLY)
            return fd.use {
                android.graphics.pdf.PdfRenderer(fd).use { pdf ->
                    pdf.openPage(index).use { sheet ->
                        val scale=limit.toDouble()/max(sheet.width,sheet.height)
                        Bitmap.createBitmap(max(1,(sheet.width*scale).roundToInt()),max(1,(sheet.height*scale).roundToInt()),Bitmap.Config.ARGB_8888).also {
                            it.eraseColor(Color.WHITE)
                            sheet.render(it,null,null,android.graphics.pdf.PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        }
                    }
                }
            }
        }
        val path = page.file.absolutePath
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, opts)
        opts.inSampleSize = 1
        while (max(opts.outWidth,opts.outHeight)/opts.inSampleSize > limit) opts.inSampleSize *= 2
        opts.inJustDecodeBounds = false
        val decoded = ScanTime.measure("decode") { BitmapFactory.decodeFile(path, opts) } ?: return null
        val raw=if(!decoded.hasAlpha()) decoded else Bitmap.createBitmap(decoded.width,decoded.height,Bitmap.Config.ARGB_8888).also {
            it.eraseColor(Color.WHITE)
            Canvas(it).drawBitmap(decoded,0f,0f,null)
            it.setHasAlpha(false)
        }
        ScanTime.bitmap("decoded",raw)
        val angle = when (page.orientation) { 5, 6 -> 90f; 3 -> 180f; 7, 8 -> 270f; else -> 0f }
        if (page.orientation !in 2..8) return raw
        return Bitmap.createBitmap(raw,0,0,raw.width,raw.height,Matrix().apply {
            setRotate(angle)
            when (page.orientation) {
                2, 5, 7 -> postScale(-1f, 1f)
                4 -> postScale(1f, -1f)
            }
        },true)
    }

    fun detect(bitmap: Bitmap, limit: Int = 480): List<Float>? {
        val scale = min(1f, limit.toFloat() / max(bitmap.width, bitmap.height))
        val w = (bitmap.width * scale).toInt()
        val h = (bitmap.height * scale).toInt()
        if (min(w,h)<20) return null
        val small = ScanTime.measure("downsample") { Bitmap.createScaledBitmap(bitmap,w,h,true) }
        val pixels = IntArray(w*h)
        small.getPixels(pixels,0,w,0,0,w,h)
        val plane = ByteArray(pixels.size) {
            val c = pixels[it]
            ((Color.red(c)*77+Color.green(c)*150+Color.blue(c)*29) shr 8).toByte()
        }
        val result = ScanTime.measure("detectJni") { NativeBridge.detect(plane,w,h) } ?: return null
        return result.take(8).takeIf { result[8] >= .70f && validQuad(it) }
    }

    fun orientationMatrix(w: Float, h: Float, edit: PageEdit) = Matrix().apply {
        setTranslate(-w/2, -h/2)
        if (edit.flip) postScale(-1f,1f)
        postRotate(edit.angle.toFloat())
    }

    // Always use the upright original, never the output of a previous edit.
    fun renderFinal(page: Shot, edit: PageEdit): Bitmap =
        ScanTime.measure("final") {
            val cap = if (Runtime.getRuntime().maxMemory() < 192L*1024*1024) 2560 else 4096
            val source = read(page,cap) ?: read(page,cap/2)
            rectify(requireNotNull(source),edit).also { ScanTime.bitmap("final",it) }
        }

    fun rectify(source: Bitmap, edit: PageEdit): Bitmap {
        if (edit.tone == Tone() && edit.curve == 0) return geometry(source,edit)
        val flat = geometry(source,edit.copy(angle=0,flip=false))
        val output = if (edit.curve == 0) flat else flatten(flat,edit.curve)
        if (edit.tone != Tone()) check(ScanTime.measure("filterJni") { NativeBridge.process(output,edit.tone.args()) })
        if (edit.angle == 0 && !edit.flip) return output
        return ScanTime.measure("rotation") { geometry(output,PageEdit(angle=edit.angle,flip=edit.flip)) }
    }

    // Manual symmetric bow compensation. Keep all four borders fixed.
    private fun flatten(source: Bitmap, amount: Int): Bitmap {
        val n = 32
        val mesh = FloatArray(2*(n+1)*(n+1))
        var k = 0
        for (j in 0..n) for (i in 0..n) {
            val u = i.toFloat()/n
            val v = j.toFloat()/n
            mesh[k++] = source.width*u
            mesh[k++] = source.height*(v + amount*.001f*16*u*(1-u)*v*(1-v))
        }
        val out = Bitmap.createBitmap(source.width,source.height,Bitmap.Config.ARGB_8888)
        Canvas(out).drawBitmapMesh(source,n,n,mesh,0,null,0,Paint(Paint.FILTER_BITMAP_FLAG))
        return out
    }

    private fun geometry(source: Bitmap, edit: PageEdit): Bitmap {
        val q = FloatArray(8) { edit.quad[it] * if (it%2 == 0) source.width else source.height }
        fun side(a: Int,b: Int) = hypot(q[a]-q[b],q[a+1]-q[b+1])
        val w = max(side(0,2),side(4,6)).coerceAtLeast(1f)
        val h = max(side(2,4),side(6,0)).coerceAtLeast(1f)
        val transform = Matrix()
        require(transform.setPolyToPoly(q,0,floatArrayOf(0f,0f,w,0f,w,h,0f,h),0,4))
        val rotate = orientationMatrix(w,h,edit)
        val bounds = RectF(0f,0f,w,h)
        rotate.mapRect(bounds)
        rotate.postTranslate(-bounds.left,-bounds.top)
        val ratio = min(1f, sqrt(10000000f / (bounds.width()*bounds.height())))
        rotate.postScale(ratio,ratio)
        val result = Bitmap.createBitmap(ceil(bounds.width()*ratio).toInt().coerceAtLeast(1),
            ceil(bounds.height()*ratio).toInt().coerceAtLeast(1),Bitmap.Config.ARGB_8888)
        val started=ScanTime.start()
        Canvas(result).apply {
            drawColor(Color.WHITE)
            concat(rotate)
            clipRect(0f,0f,w,h)
            drawBitmap(source,transform,Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
        }
        ScanTime.end("perspective",started)
        ScanTime.bitmap("geometry",result)
        return result
    }
}
