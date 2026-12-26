package com.intellectus.scwn

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.*
import android.view.*
import kotlin.math.*

/** Two neighbours per side, outer slots use smaller previews. A pinch owns the gesture until the last pointer leaves. */
internal class ReviewStrip(context: Context, private val detail: () -> Unit, private val select: (Int)->Unit) : View(context) {
    private val paint = Paint(Paint.FILTER_BITMAP_FLAG)
    private val box = RectF()
    private val slots = arrayOfNulls<Bitmap>(5)
    private val stride get() = width*.79f
    private var shift = 0f
    private var zoom = 1f
    private var dx = 0f
    private var dy = 0f
    private var touchX = 0f
    private var touchY = 0f
    private var exploring = false
    private var settling: ValueAnimator? = null
    private val pinch = ScaleGestureDetector(context, object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
        override fun onScale(detector: ScaleGestureDetector): Boolean {
            val next = (zoom*detector.scaleFactor).coerceIn(1f,5f)
            if (zoom<=1.4f && next>1.4f) detail()
            val ratio = next/zoom
            dx = dx*ratio+(detector.focusX-width/2)*(1-ratio)
            dy = dy*ratio+(detector.focusY-height/2)*(1-ratio)
            zoom = next
            clamp()
            invalidate()
            return true
        }
    })
    private fun clamp() {
        val b = slots[2] ?: return
        val fit = min(width*.76f/b.width,height*.94f/b.height)*zoom
        val mx = max(0f,(fit*b.width-width)/2)
        val my = max(0f,(fit*b.height-height)/2)
        dx = dx.coerceIn(-mx,mx)
        dy = dy.coerceIn(-my,my)
    }
    fun advance(step: Int) {
        val previous = slots.copyOf()
        clear()
        for (i in slots.indices) slots[i] = previous.getOrNull(i+step)
    }
    private var time = 0L
    private var speed = 0f
    fun bind(offset: Int, image: Bitmap?) {
        slots[2+offset] = image
        invalidate()
    }
    fun clear() {
        settling?.removeAllListeners()
        settling?.cancel()
        settling = null
        slots.fill(null)
        shift=0f; zoom=1f; dx=0f; dy=0f
        invalidate()
    }
    override fun onDetachedFromWindow() { clear(); super.onDetachedFromWindow() }

    override fun onDraw(canvas: Canvas) {
        for (i in -2..2) {
            val b = slots[i+2] ?: continue
            if (zoom>1 && i!=0) continue
            val position = i+shift/stride
            val scale = (1f-.13f*min(1f,abs(position)))*min(width*.76f/b.width,height*.94f/b.height)*zoom
            val cx = width/2f+i*stride+shift+dx
            val cy = height/2f+dy
            val hw = b.width*scale/2
            val hh = b.height*scale/2
            box.set(cx-hw,cy-hh,cx+hw,cy+hh)
            if (zoom==1f) {
                // Align narrow portrait pages towards the viewport until centred.
                box.offset(-position.coerceIn(-1f,1f)*(width*.38f-hw),0f)
            }
            canvas.drawBitmap(b,null,box,paint)
        }
    }
    override fun onTouchEvent(e: MotionEvent): Boolean {
        if (settling != null || slots[2]==null) return true
        pinch.onTouchEvent(e)
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                time = e.eventTime
                speed = 0f
                exploring = zoom>1f
                touchX=e.x; touchY=e.y
            }
            MotionEvent.ACTION_POINTER_DOWN -> { exploring=true; shift=0f }
            MotionEvent.ACTION_POINTER_UP -> {
                val id = if (e.actionIndex==0) 1 else 0
                touchX=e.getX(id); touchY=e.getY(id)
            }
            MotionEvent.ACTION_MOVE -> {
                if (e.pointerCount==1) {
                    if (exploring) {
                        dx+=e.x-touchX; dy+=e.y-touchY
                        clamp()
                    } else {
                        speed = .6f*speed+.4f*(e.x-touchX)/(e.eventTime-time).coerceAtLeast(1L)
                        time = e.eventTime
                        shift = (shift+e.x-touchX).coerceIn(if (slots[3]==null) 0f else -stride,
                            if (slots[1]==null) 0f else stride)
                    }
                    touchX=e.x; touchY=e.y
                }
                invalidate()
            }
            MotionEvent.ACTION_CANCEL -> { shift=0f; invalidate() }
            MotionEvent.ACTION_UP -> {
                if (exploring || shift==0f) { performClick(); return true }
                val fling = e.eventTime-time<85 && speed*shift>0 && abs(speed)>.65f*resources.displayMetrics.density
                val step = if (abs(shift)<stride*(if (fling) .06f else .24f)) 0 else if (shift>0) -1 else 1
                val a = ValueAnimator.ofFloat(shift,-step*stride)
                settling = a
                val started=ScanTime.start()
                a.interpolator = android.view.animation.DecelerateInterpolator()
                a.duration = (110+120*abs(shift+step*stride)/stride).toLong()
                a.addUpdateListener { shift=it.animatedValue as Float; invalidate() }
                a.addListener(object : android.animation.AnimatorListenerAdapter() {
                    override fun onAnimationEnd(animator: android.animation.Animator) {
                        settling=null
                        ScanTime.end("snap",started)
                        if (step!=0) select(step)
                    }
                })
                a.start()
            }
        }
        return true
    }
    override fun performClick(): Boolean { super.performClick(); return true }
}
