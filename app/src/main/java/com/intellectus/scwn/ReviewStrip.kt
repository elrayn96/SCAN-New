package com.intellectus.scwn

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.*
import android.view.*
import kotlin.math.*

/** Three slots only. A pinch owns the gesture until the last pointer leaves. */
internal class ReviewStrip(context: Context, private val detail: () -> Unit, private val select: (Int)->Unit) : View(context) {
    private val paint = Paint(Paint.FILTER_BITMAP_FLAG)
    private val box = RectF()
    private val slots = arrayOfNulls<Bitmap>(3)
    private val stride get() = width*.89f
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
        val b = slots[1] ?: return
        val fit = min(width*.86f/b.width,height.toFloat()/b.height)*zoom
        val mx = max(0f,(fit*b.width-width)/2)
        val my = max(0f,(fit*b.height-height)/2)
        dx = dx.coerceIn(-mx,mx)
        dy = dy.coerceIn(-my,my)
    }
    fun neighbour(side: Int) = slots[1+side]
    fun bind(offset: Int, image: Bitmap?) {
        slots[1+offset] = image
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
        for (i in -1..1) {
            val b = slots[i+1] ?: continue
            if (zoom>1 && i!=0) continue
            val scale = min(width*.86f/b.width,height.toFloat()/b.height)*zoom
            val cx = width/2f+i*stride+shift+dx
            val cy = height/2f+dy
            val hw = b.width*scale/2
            val hh = b.height*scale/2
            box.set(cx-hw,cy-hh,cx+hw,cy+hh)
            if (i!=0 && abs(shift)<stride) {
                // Align narrow portrait pages towards the viewport until centred.
                box.offset(-i*(width*.43f-hw)*(1-abs(shift)/stride),0f)
            }
            canvas.drawBitmap(b,null,box,paint)
        }
    }
    override fun onTouchEvent(e: MotionEvent): Boolean {
        if (settling != null || slots[1]==null) return true
        pinch.onTouchEvent(e)
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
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
                        shift = (shift+e.x-touchX).coerceIn(if (slots[2]==null) 0f else -stride,
                            if (slots[0]==null) 0f else stride)
                    }
                    touchX=e.x; touchY=e.y
                }
                invalidate()
            }
            MotionEvent.ACTION_CANCEL -> { shift=0f; invalidate() }
            MotionEvent.ACTION_UP -> {
                if (exploring || shift==0f) { performClick(); return true }
                val step = if (abs(shift)<stride*.18f) 0 else if (shift>0) -1 else 1
                val a = ValueAnimator.ofFloat(shift,-step*stride)
                settling = a
                a.duration = 165
                a.addUpdateListener { shift=it.animatedValue as Float; invalidate() }
                a.addListener(object : android.animation.AnimatorListenerAdapter() {
                    override fun onAnimationEnd(animator: android.animation.Animator) {
                        settling=null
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
