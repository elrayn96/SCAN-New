package com.intellectus.scwn

import android.animation.ValueAnimator
import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.VelocityTracker
import android.view.View
import android.view.ViewConfiguration
import android.view.ViewGroup
import android.widget.HorizontalScrollView
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import androidx.core.animation.doOnEnd
import kotlin.math.abs

/** Each child is a live scrollable page. Only the adjacent pair draws during a drag. */
class TabPage(context: Context, attrs: AttributeSet) : FrameLayout(context, attrs) {
    private val density = resources.displayMetrics.density
    private val slop = ViewConfiguration.get(context).scaledTouchSlop
    private var swipe = TabSwipe(slop, 56f * density)
    private var tracker: VelocityTracker? = null
    private var intercepted = false
    private var index = 0
    private var progress = 0f
    private var settling: ValueAnimator? = null
    internal var enabledForTabs: () -> Boolean = { false }
    internal var onSelected: (Int) -> Unit = {}

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w != oldw) {
            stopMotion()
            swipe = TabSwipe(slop, maxOf(56f * density, w * 0.28f))
            place(0f)
        }
    }

    private fun place(offset: Float) {
        progress = offset
        val neighbour = index + if (offset < 0) 1 else -1
        for (i in 0 until childCount) {
            val child = getChildAt(i)
            val visible = i == index || (offset != 0f && i == neighbour)
            child.visibility = if (visible) View.VISIBLE else View.INVISIBLE
            if (visible) child.translationX = (i - index + offset) * width
            child.importantForAccessibility = if (i == index) {
                View.IMPORTANT_FOR_ACCESSIBILITY_AUTO
            } else View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
        }
    }

    private fun stopMotion() {
        settling?.removeAllListeners()
        settling?.cancel()
        settling = null
        tracker?.recycle()
        tracker = null
        swipe.cancel()
    }

    fun showPage(target: Int, animate: Boolean) {
        stopMotion()
        val previous = index
        index = target
        // Non-adjacent button taps must never display an intermediate destination.
        val from = if (animate && abs(previous - target) == 1) target - previous else 0
        settle(from.toFloat())
    }

    private fun settle(from: Float) {
        if (from == 0f || !ValueAnimator.areAnimatorsEnabled()) {
            place(0f)
            return
        }
        place(from)
        settling = ValueAnimator.ofFloat(from, 0f).apply {
            duration = (120 + 110 * abs(from)).toLong()
            interpolator = DecelerateInterpolator()
            addUpdateListener { place(it.animatedValue as Float) }
            doOnEnd { settling = null }
            start()
        }
    }

    // A scrollable strip owns the whole drag, including reversals at its ends.
    private fun insideStrip(view: View, x: Float, y: Float): Boolean {
        if (view is HorizontalScrollView) {
            return view.canScrollHorizontally(-1) || view.canScrollHorizontally(1)
        }
        if (view !is ViewGroup) return false
        for (i in 0 until view.childCount) {
            val child = view.getChildAt(i)
            if (child.visibility != View.VISIBLE) continue
            val localX = x + view.scrollX - child.x
            val localY = y + view.scrollY - child.y
            if (localX >= 0 && localX < child.width && localY >= 0 && localY < child.height &&
                insideStrip(child, localX, localY)) return true
        }
        return false
    }

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                settling?.end()
                intercepted = false
                swipe.cancel()
                tracker?.recycle()
                tracker = null
                val edge = 24f * density
                if (enabledForTabs() && event.x in edge..(width - edge) &&
                    !insideStrip(this, event.x, event.y)) {
                    swipe.start(event.x, event.y)
                    tracker = VelocityTracker.obtain().also { it.addMovement(event) }
                }
            }
            MotionEvent.ACTION_POINTER_DOWN, MotionEvent.ACTION_CANCEL -> {
                swipe.cancel()
                tracker?.recycle()
                tracker = null
                if (intercepted && progress != 0f) settle(progress)
            }
            MotionEvent.ACTION_MOVE -> {
                tracker?.addMovement(event)
                swipe.move(event.x, event.y)
                if (swipe.horizontal && !intercepted) {
                    val cancel = MotionEvent.obtain(event)
                    cancel.action = MotionEvent.ACTION_CANCEL
                    super.dispatchTouchEvent(cancel)
                    cancel.recycle()
                    intercepted = true
                }
                if (swipe.horizontal) place(swipe.offset(event.x, index, childCount, width))
            }
            MotionEvent.ACTION_UP -> {
                if (intercepted && swipe.horizontal) {
                    tracker?.addMovement(event)
                    tracker?.computeCurrentVelocity(1000)
                    val speed = (tracker?.xVelocity ?: 0f) / density
                    val old = index
                    index = swipe.finish(event.x, event.y, old, childCount, speed)
                    if (index != old) onSelected(index)
                    settle(progress + (index - old))
                }
                tracker?.recycle()
                tracker = null
                swipe.cancel()
            }
        }
        return intercepted || super.dispatchTouchEvent(event)
    }

    override fun onDetachedFromWindow() {
        stopMotion()
        super.onDetachedFromWindow()
    }
}
