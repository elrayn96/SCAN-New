package com.intellectus.scwn

import android.graphics.Bitmap
import java.io.*
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

internal enum class ImageOutput(val mime: String, val extension: String, val codec: Bitmap.CompressFormat) {
    JPEG("image/jpeg","jpg",Bitmap.CompressFormat.JPEG),
    PNG("image/png","png",Bitmap.CompressFormat.PNG),
    @Suppress("DEPRECATION")
    WEBP("image/webp","webp",Bitmap.CompressFormat.WEBP)
}

internal fun PageEngine.writeImages(pages: List<ScanPage>, format: ImageOutput, archive: Boolean,
                                    output: OutputStream, edge: Int, stop: () -> Boolean) {
    require(pages.isNotEmpty() && (archive || pages.size == 1))
    fun encode(page: ScanPage, stream: OutputStream) {
        if (stop()) throw InterruptedIOException()
        val image = render(page,edge)
        try {
            check(image.compress(format.codec,92,stream))
        } finally { image.recycle() }
    }
    if (archive) {
        ZipOutputStream(output).use { zip ->
            pages.forEachIndexed { i,page ->
                zip.putNextEntry(ZipEntry("SCAN-${i+1}.${format.extension}"))
                encode(page,zip)
                zip.closeEntry()
            }
        }
    } else encode(pages.single(),output)
}
