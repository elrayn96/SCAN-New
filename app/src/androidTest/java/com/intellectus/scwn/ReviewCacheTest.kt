package com.intellectus.scwn

import android.graphics.Bitmap
import java.io.File
import org.junit.Assert.*
import org.junit.Test

class ReviewCacheTest {
    @Test fun pagesAndRotationsHaveDistinctEntriesUntilPressure() {
        val cache = ReviewCache()
        val first = Shot(File("one.jpg"),0,1)
        val second = Shot(File("two.jpg"),0,1)
        var decoded = 0
        fun render(shot: Shot, angle: Int) = cache.rendered(shot,PageEdit(angle=angle),1600) {
            decoded++
            Bitmap.createBitmap(80,40,Bitmap.Config.ARGB_8888)
        }
        val firstImage = render(first,0)
        assertNotSame(firstImage,render(second,0))
        assertEquals(40,render(first,90).width)
        assertSame(firstImage,render(first,0))
        assertEquals(3,decoded)
        cache.clear()
        assertNotSame(firstImage,render(first,0))
        assertEquals(4,decoded)
    }
}
