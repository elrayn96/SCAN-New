package com.intellectus.scwn

import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.widget.FrameLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class CreationDock(context: Context, attrs: AttributeSet?) : FrameLayout(context,attrs) {
    var open: (() -> Unit)? = null
    private var x0 = 0f
    private var y0 = 0f
    private var tracking = false
    private var claimed = false

    override fun onInterceptTouchEvent(event: MotionEvent): Boolean {
        val density = resources.displayMetrics.density
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                x0 = event.x
                y0 = event.y
                val safe = ViewCompat.getRootWindowInsets(this)
                    ?.getInsets(WindowInsetsCompat.Type.systemGestures())?.bottom ?: 0
                val location = IntArray(2)
                getLocationInWindow(location)
                tracking = y0+location[1] < rootView.height-safe && y0<height-paddingBottom
                claimed = false
            }
            MotionEvent.ACTION_POINTER_DOWN -> tracking = false
            MotionEvent.ACTION_MOVE -> if (tracking) {
                val dx = kotlin.math.abs(event.x-x0)
                val up = y0-event.y
                if (dx>14*density && dx>up || up < -12*density) tracking=false
                if (tracking && up>=32*density && up>dx*1.6f) {
                    claimed = true
                    open?.invoke()
                    return true
                }
            }
        }
        return false
    }
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (tracking && !claimed && event.actionMasked == MotionEvent.ACTION_MOVE) onInterceptTouchEvent(event)
        return claimed || tracking || super.onTouchEvent(event)
    }
}
