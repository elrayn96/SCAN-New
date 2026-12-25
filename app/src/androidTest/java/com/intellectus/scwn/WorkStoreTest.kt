package com.intellectus.scwn

import android.content.Context
import android.graphics.Color
import android.graphics.pdf.PdfDocument
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class WorkStoreTest {
    @Test fun lazyPagesKeepSourceAndReopenAfterStructuralUndo() {
        val ctx=ApplicationProvider.getApplicationContext<Context>()
        val store=WorkStore(ctx)
        val source=workId()
        val f=store.file(source)
        val doc=WorkDocument("fixture")
        try {
            PdfDocument().use { pdf ->
                for(i in 1..3) {
                    val page=pdf.startPage(PdfDocument.PageInfo.Builder(100*i,200,i).create())
                    page.canvas.drawColor(if(i==2) Color.RED else Color.WHITE)
                    pdf.finishPage(page)
                }
                f.outputStream().use { pdf.writeTo(it) }
            }
            val original=f.readBytes()
            val items=store.inspect(source)
            assertEquals(3,items.size)
            assertNull(store.cached(items[1],200))
            val bitmap=store.preview(items[1],200)
            assertEquals(200,bitmap.width)
            assertEquals(Color.RED,bitmap.getPixel(100,100))
            assertSame(bitmap,store.cached(items[1],200))
            assertNull(store.cached(items[1].copy(edit=PageEdit(angle=90)),200))
            val added=doc.apply(doc.now.insert(0,items))
            val removed=added.apply(added.now.remove(setOf(items[0].id,items[2].id)))
            store.save(removed)
            store.clear()
            assertEquals(added.now,WorkStore(ctx).read(doc.id).undo().now)
            assertArrayEquals(original,f.readBytes())
        } finally {
            File(ctx.noBackupFilesDir,"works5/${doc.id}.work").delete()
            f.delete()
        }
    }
}
