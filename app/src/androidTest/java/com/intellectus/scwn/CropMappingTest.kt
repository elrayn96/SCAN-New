package com.intellectus.scwn

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.os.SystemClock
import android.view.MotionEvent
import android.widget.FrameLayout
import androidx.test.core.app.ActivityScenario
import org.junit.Assert.*
import org.junit.Test

class CropMappingTest {
    @Test fun dragAndCancelAcrossFittedOrientations() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val changes = mutableListOf<PageEdit>()
                val view = CropSurface(activity) { changes.add(it) }
                val parent = FrameLayout(activity)
                parent.addView(view)
                val bitmap = Bitmap.createBitmap(400,240,Bitmap.Config.ARGB_8888)
                val canvas = Canvas(Bitmap.createBitmap(720,900,Bitmap.Config.ARGB_8888))
                val time = SystemClock.uptimeMillis()
                fun send(action: Int, y: Float) {
                    val xy = floatArrayOf(200f,y)
                    view.imageMatrix.mapPoints(xy)
                    val event = MotionEvent.obtain(time,SystemClock.uptimeMillis(),action,xy[0],xy[1],0)
                    try { assertTrue(view.onTouchEvent(event)) } finally { event.recycle() }
                }
                for (angle in listOf(0,37,90,180,270)) {
                    for (flip in listOf(false,true)) {
                        changes.clear()
                        view.display(bitmap,PageEdit(angle=angle,flip=flip),true)
                        view.layout(0,0,720,900)
                        send(MotionEvent.ACTION_DOWN,0f)
                        send(MotionEvent.ACTION_MOVE,48f)
                        view.draw(canvas)
                        send(MotionEvent.ACTION_CANCEL,48f)
                        assertTrue(changes.isEmpty())
                        send(MotionEvent.ACTION_DOWN,0f)
                        send(MotionEvent.ACTION_MOVE,24f)
                        send(MotionEvent.ACTION_UP,48f)
                        val edit = changes.single()
                        assertEquals(.2f,edit.quad[1],.0001f)
                        assertEquals(.2f,edit.quad[3],.0001f)
                        assertEquals(angle,edit.angle)
                        assertEquals(flip,edit.flip)
                    }
                }
            }
        }
    }

    @Test fun rectifiedFlipUsesOriginalPixelsAndPreservesDimensions() {
        val bitmap = Bitmap.createBitmap(80,40,Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(Color.BLUE)
        for (x in 0..39) for (y in 0..39) bitmap.setPixel(x,y,Color.RED)
        val horizontal = PageImage.rectify(bitmap,PageEdit().mirrored(false))
        assertEquals(Color.BLUE,horizontal.getPixel(10,20))
        assertEquals(Color.RED,bitmap.getPixel(10,20))
        val rotated = PageImage.rectify(bitmap,PageEdit(angle=90))
        assertEquals(40,rotated.width)
        assertEquals(80,rotated.height)
        assertEquals(Color.RED,rotated.getPixel(20,10))
        assertEquals(Color.BLUE,rotated.getPixel(20,70))
    }
}
