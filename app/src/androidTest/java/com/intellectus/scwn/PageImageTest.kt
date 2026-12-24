package com.intellectus.scwn

import android.graphics.Bitmap
import android.graphics.Color
import org.junit.Assert.*
import org.junit.Test

class PageImageTest {
    @Test fun syntheticPerspectiveKeepsOriginal() {
        val bitmap = Bitmap.createBitmap(300,400,Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(Color.BLUE)
        val edit = PageEdit(listOf(.2f,.1f,.8f,.1f,.95f,.85f,.1f,.9f))
        val output = PageImage.rectify(bitmap,edit)
        assertEquals(Color.BLUE,output.getPixel(output.width/2,output.height/2))
        assertEquals(300,bitmap.width)
        assertTrue(output.width < bitmap.width)
    }

    @Test fun noInventedOutlineOnPlainPage() {
        val bitmap = Bitmap.createBitmap(256,320,Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(Color.WHITE)
        assertNull(PageImage.detect(bitmap))
    }
}
