package com.intellectus.scwn

import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.widget.LinearLayout
import android.widget.ScrollView
import kotlin.math.abs

class DragSurface @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) :
    LinearLayout(context, attrs) {
    var movePanel: (Float) -> Unit = {}
    var settle: (Boolean) -> Unit = {}
    private val slop = ViewConfiguration.get(context).scaledTouchSlop
    private var start = 0f
    private var x = 0f
    private var dragging = false

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        val dy = event.rawY - start
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                start = event.rawY
                x = event.rawX
                dragging = false
            }
            MotionEvent.ACTION_MOVE -> {
                val scroll = (0 until childCount).map { getChildAt(it) }.filterIsInstance<ScrollView>().firstOrNull()
                if (!dragging && scroll?.canScrollVertically(-1) == true) start = event.rawY
                else if (!dragging && dy > slop && dy > abs(event.rawX - x)) {
                    dragging = true
                    val cancel = MotionEvent.obtain(event)
                    cancel.action = MotionEvent.ACTION_CANCEL
                    super.dispatchTouchEvent(cancel)
                    cancel.recycle()
                }
                if (dragging) movePanel(dy.coerceAtLeast(0f))
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> if (dragging) {
                dragging = false
                settle(event.actionMasked == MotionEvent.ACTION_UP && dy > minOf(height * .25f, 26 * resources.displayMetrics.density))
                return true
            }
        }
        return dragging || super.dispatchTouchEvent(event)
    }
}
