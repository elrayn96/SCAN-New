package com.intellectus.scwn

import android.os.SystemClock
import android.view.MotionEvent
import androidx.test.core.app.ActivityScenario
import org.junit.Assert.assertEquals
import org.junit.Test

class DockGestureTest {
    @Test fun onlyDeliberateUpwardMotionOpensCreation() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val dock = CreationDock(activity,null)
                val d = activity.resources.displayMetrics.density
                dock.layout(0,0,(320*d).toInt(),(84*d).toInt())
                var count = 0
                dock.open = { count++ }
                val now = SystemClock.uptimeMillis()
                fun send(action: Int, x: Float, y: Float) {
                    val event = MotionEvent.obtain(now,now,action,x*d,y*d,0)
                    try { dock.dispatchTouchEvent(event) } finally { event.recycle() }
                }
                for ((x,y) in listOf(154f to 53f,240f to 15f,158f to 12f)) {
                    send(MotionEvent.ACTION_DOWN,160f,60f)
                    send(MotionEvent.ACTION_MOVE,x,y)
                    send(MotionEvent.ACTION_MOVE,x,y-1)
                    send(MotionEvent.ACTION_UP,x,y)
                }
                assertEquals(1,count)
            }
        }
    }
}
