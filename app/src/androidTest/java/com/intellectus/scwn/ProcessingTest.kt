package com.intellectus.scwn

import android.graphics.Bitmap
import android.graphics.Color
import org.junit.Assert.*
import org.junit.Test

class ProcessingTest {
    private fun source() = Bitmap.createBitmap(160,100,Bitmap.Config.ARGB_8888).apply {
        for (y in 0 until height) for (x in 0 until width)
            setPixel(x,y,if (y<50) { if (x<80) Color.RED else Color.GREEN }
                else if (x<80) Color.BLUE else Color.YELLOW)
    }

    @Test fun rotationUsesTheRectifiedQuadrilateral() {
        val original=source()
        val edit=PageEdit(listOf(.11f,.05f,.87f,.13f,.92f,.87f,.23f,.94f))
        val expected=listOf(Color.RED,Color.BLUE,Color.YELLOW,Color.GREEN)
        for (i in 0..3) {
            val result=PageImage.rectify(original,edit.copy(angle=90*i))
            assertEquals(expected[i],result.getPixel(result.width/5,result.height/5))
            assertEquals(i%2==0,result.width>result.height)
        }
        assertEquals(Color.RED,original.getPixel(0,0))
    }

    @Test fun nativeFiltersNeverMutateTheSourceOrReuseAStaleEdit() {
        val source=source()
        val cache=ReviewCache()
        val shot=Shot(java.io.File("test.jpg"),1,1)
        val first=cache.rendered(shot,PageEdit(),160) { source }
        assertSame(first,cache.rendered(shot,PageEdit(),160) { error("cache miss") })
        val gray=cache.rendered(shot,PageEdit(tone=Tone(2)),160) { source }
        val p=gray.getPixel(20,20)
        assertEquals(Color.red(p),Color.blue(p))
        assertEquals(Color.RED,first.getPixel(20,20))
        assertEquals(Color.RED,source.getPixel(20,20))
        for (i in 0..7) {
            val zero=PageImage.rectify(source,PageEdit(tone=Tone(i,mix=0)))
            assertTrue(first.sameAs(zero))
        }
    }
}
