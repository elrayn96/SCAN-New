package com.intellectus.scwn

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.OverScroller
import kotlin.math.*

internal class AngleRuler(context: Context, initial: Int, private val changed: (Int)->Unit) : View(context) {
    private val d = resources.displayMetrics.density
    private val pen = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_SP,12f,resources.displayMetrics)
        textAlign = Paint.Align.CENTER
    }
    private val pitch = max(6*d,pen.measureText("330°")/11)
    private val labels = Array(360) { context.getString(R.string.angle_value,it) }
    private val scroll = OverScroller(context)
    private var angle = degrees(initial).toFloat()
    private var last = angle.toInt()
    private var start = angle
    private var moving = false
    private var down = angle
    private val accent = 0xffffd54f.toInt()
    fun turn(delta: Int) {
        scroll.forceFinished(true)
        moving = false
        update(degrees(last + delta).toFloat())
    }
    private fun update(v: Float) {
        angle = v
        val n = degrees(v.roundToInt())
        if (n != last) {
            last = n
            if (notable(n) && isHapticFeedbackEnabled) performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK)
            contentDescription = context.getString(R.string.crop_angle)+" "+labels[n]
            changed(n)
        }
        invalidate()
    }
    private fun settle(v: Int) {
        moving = false
        start = angle
        val distance = ((v-start)*pitch*10).roundToInt()
        if (!ValueAnimator.areAnimatorsEnabled() || distance==0) update(degrees(v).toFloat())
        else {
            scroll.startScroll(0,0,distance,0,170)
            postInvalidateOnAnimation()
        }
    }
    private val gestures = GestureDetector(context,object : GestureDetector.SimpleOnGestureListener() {
        override fun onDown(e: MotionEvent): Boolean {
            scroll.forceFinished(true)
            moving = false
            down = angle
            return true
        }
        override fun onScroll(e1: MotionEvent?, e2: MotionEvent, dx: Float, dy: Float): Boolean {
            update(angle+dx/pitch)
            return true
        }
        override fun onSingleTapUp(e: MotionEvent): Boolean {
            val at = angle+(e.x-width/2f)/pitch
            val nearest = (at.roundToInt()-15..at.roundToInt()+15).filter(::notable).minBy { abs(it-at) }
            settle(if (abs(nearest-at)*pitch <= 24*d) nearest else at.roundToInt())
            performClick()
            return true
        }
        override fun onFling(e1: MotionEvent?, e2: MotionEvent, vx: Float, vy: Float): Boolean {
            if (!ValueAnimator.areAnimatorsEnabled()) return false
            start = angle
            moving = true
            scroll.fling(0,0,(-vx).roundToInt(),0,-100000,100000,0,0)
            postInvalidateOnAnimation()
            return true
        }
    }).apply { setIsLongpressEnabled(false) }
    init {
        minimumHeight = (40*d+pen.fontSpacing).roundToInt()
        isFocusable = true
        isClickable = true
        contentDescription = context.getString(R.string.crop_angle)+" "+labels[last]
    }
    override fun onMeasure(w: Int,h: Int) { setMeasuredDimension(MeasureSpec.getSize(w),resolveSize(minimumHeight,h)) }
    override fun onTouchEvent(event: MotionEvent): Boolean {
        gestures.onTouchEvent(event)
        if (event.actionMasked==MotionEvent.ACTION_CANCEL) {
            scroll.forceFinished(true)
            moving=false
            update(down)
        } else if (event.actionMasked==MotionEvent.ACTION_UP && scroll.isFinished) settle(angle.roundToInt())
        return true
    }
    override fun performClick(): Boolean { super.performClick(); return true }
    override fun computeScroll() {
        if (!scroll.computeScrollOffset()) return
        update(start+scroll.currX/(if (moving) pitch else pitch*10))
        if (scroll.isFinished) {
            if (moving) settle(angle.roundToInt()) else update(degrees(angle.roundToInt()).toFloat())
        } else postInvalidateOnAnimation()
    }
    override fun onDraw(canvas: Canvas) {
        val mid = width/2f
        val radius = ceil(mid/pitch).toInt()+1
        for (i in angle.roundToInt()-radius..angle.roundToInt()+radius) {
            val x = mid+(i-angle)*pitch
            val major = notable(i)
            pen.color = if (major) Color.WHITE else Color.LTGRAY
            pen.strokeWidth = if (major) 2*d else d
            canvas.drawLine(x,(if (major) 6 else if (i%5==0) 12 else 18)*d,x,28*d,pen)
            if (major) canvas.drawText(labels[degrees(i)],x,34*d-pen.ascent(),pen)
        }
        pen.strokeWidth = 3*d
        pen.color = accent
        canvas.drawLine(mid,0f,mid,33*d,pen)
    }
    override fun onInitializeAccessibilityNodeInfo(info: AccessibilityNodeInfo) {
        super.onInitializeAccessibilityNodeInfo(info)
        info.isScrollable=true
        info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD)
        info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD)
    }
    override fun performAccessibilityAction(action: Int, args: android.os.Bundle?): Boolean {
        when(action) {
            AccessibilityNodeInfo.ACTION_SCROLL_FORWARD -> settle(angle.roundToInt()+1)
            AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD -> settle(angle.roundToInt()-1)
            else -> return super.performAccessibilityAction(action,args)
        }
        return true
    }
}
