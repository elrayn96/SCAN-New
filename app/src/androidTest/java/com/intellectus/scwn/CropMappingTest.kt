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

    @Test fun asymmetricTrapezoidKeepsFourLandmarksInOutput() {
        val source = Bitmap.createBitmap(500,400,Bitmap.Config.ARGB_8888)
        source.eraseColor(Color.BLACK)
        val quad = listOf(.12f,.15f,.84f,.08f,.91f,.85f,.18f,.90f)
        val colors = listOf(Color.RED,Color.GREEN,Color.BLUE,Color.YELLOW)
        val canvas = Canvas(source)
        val paint = android.graphics.Paint()
        for (i in colors.indices) {
            paint.color = colors[i]
            canvas.drawCircle(quad[2*i]*500,quad[2*i+1]*400,34f,paint)
        }
        val flat = PageImage.rectify(source,PageEdit(quad))
        for (angle in listOf(0,1,37,90,180,270,359)) for (flip in listOf(false,true)) {
            val output = PageImage.rectify(source,PageEdit(quad,angle,flip))
            val theta = Math.toRadians(angle.toDouble())
            val c = kotlin.math.cos(theta)
            val s = kotlin.math.sin(theta)
            for (i in colors.indices) {
                val x = (flat.width/2.0-10) * (if ((i == 1 || i == 2) != flip) 1 else -1)
                val y = (flat.height/2.0-10) * (if (i >= 2) 1 else -1)
                val u = (output.width/2.0 + c*x - s*y).toInt()
                val v = (output.height/2.0 + s*x + c*y).toInt()
                assertEquals("angle=$angle flip=$flip corner=$i",colors[i],output.getPixel(u,v))
            }
        }
    }

    @Test fun rightHandSelectionBecomesTopBandAt270() {
        val source = Bitmap.createBitmap(660,1090,Bitmap.Config.ARGB_8888)
        source.eraseColor(Color.RED)
        Canvas(source).drawRect(245f,0f,660f,1090f,android.graphics.Paint().apply { color=Color.BLUE })
        val edit = PageEdit().move(7,245f/660f,0f).copy(angle=270)
        val output = PageImage.rectify(source,edit)
        assertEquals(1090f,output.width.toFloat(),1f)
        assertEquals(415f,output.height.toFloat(),1f)
        for (x in listOf(4,540,1084)) for (y in listOf(4,200,410)) {
            assertEquals(Color.BLUE,output.getPixel(x,y))
        }
    }
}
