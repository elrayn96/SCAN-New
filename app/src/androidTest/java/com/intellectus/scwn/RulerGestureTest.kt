package com.intellectus.scwn

import android.os.SystemClock
import android.view.MotionEvent
import androidx.test.core.app.ActivityScenario
import org.junit.Assert.*
import org.junit.Test

class RulerGestureTest {
    @Test fun quarterTurnsAccumulateFromFineAngle() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { host ->
                val angles = mutableListOf<Int>()
                val ruler = AngleRuler(host,30) { angles.add(it) }
                ruler.turn(90)
                ruler.turn(-90)
                ruler.turn(-90)
                assertEquals(listOf(120,30,300),angles)
            }
        }
    }
    @Test fun cancellingDragRestoresOpeningAngle() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { host ->
                val changes = mutableListOf<Int>()
                val ruler = AngleRuler(host,359) { changes.add(it) }
                ruler.layout(0,0,1080,240)
                val time = SystemClock.uptimeMillis()
                fun send(action: Int, x: Float, delta: Long) {
                    val e = MotionEvent.obtain(time,time+delta,action,x,40f,0)
                    try { assertTrue(ruler.onTouchEvent(e)) } finally { e.recycle() }
                }
                send(MotionEvent.ACTION_DOWN,540f,0)
                send(MotionEvent.ACTION_MOVE,300f,32)
                assertTrue(changes.last() in 0..100)
                send(MotionEvent.ACTION_CANCEL,300f,48)
                assertEquals(359,changes.last())
            }
        }
    }
}
