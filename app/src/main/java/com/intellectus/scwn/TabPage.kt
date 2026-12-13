package com.intellectus.scwn

import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.widget.ScrollView

class TabPage(context: Context, attrs: AttributeSet) : ScrollView(context, attrs) {
    private val density = resources.displayMetrics.density
    private val swipe = TabSwipe(ViewConfiguration.get(context).scaledTouchSlop, 56f * density)
    private var intercepted = false
    internal var enabledForTabs: () -> Boolean = { false }
    internal var onSwipe: (TabSwipe, Float, Float) -> Unit = { _, _, _ -> }

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                intercepted = false
                swipe.cancel()
                // Leave both gesture-navigation edges to Android.
                val edge = 24f * density
                if (enabledForTabs() && event.x in edge..(width - edge)) {
                    swipe.start(event.x, event.y)
                }
            }
            MotionEvent.ACTION_POINTER_DOWN, MotionEvent.ACTION_CANCEL -> swipe.cancel()
            MotionEvent.ACTION_MOVE -> {
                swipe.move(event.x, event.y)
                if (swipe.horizontal && !intercepted) {
                    // Cancel the original card press before consuming the drag.
                    val cancel = MotionEvent.obtain(event)
                    cancel.action = MotionEvent.ACTION_CANCEL
                    super.dispatchTouchEvent(cancel)
                    cancel.recycle()
                    intercepted = true
                }
            }
            MotionEvent.ACTION_UP -> {
                if (intercepted && swipe.horizontal && enabledForTabs()) {
                    onSwipe(swipe, event.x, event.y)
                }
                swipe.cancel()
            }
        }
        return intercepted || super.dispatchTouchEvent(event)
    }
}
