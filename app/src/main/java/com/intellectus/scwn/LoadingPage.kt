package com.intellectus.scwn

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.*
import android.view.View

/** Only attached on a cache miss. One shader per size, no bitmap or per-frame allocation. */
internal class LoadingPage(context:Context):View(context) {
    private val paint=Paint(Paint.ANTI_ALIAS_FLAG)
    private val shift=Matrix()
    private var pulse:ValueAnimator?=null
    private val box=RectF()
    init { importantForAccessibility=IMPORTANT_FOR_ACCESSIBILITY_NO }
    override fun onSizeChanged(w:Int,h:Int,oldw:Int,oldh:Int) {
        if(w<=0 || h<=0) return
        box.set(0f,0f,w.toFloat(),h.toFloat())
        paint.shader=LinearGradient(0f,0f,w.toFloat(),0f,
            intArrayOf(0x33788088,0x668a969f,0x33788088),null,Shader.TileMode.CLAMP)
    }
    override fun onDraw(canvas:Canvas) { canvas.drawRoundRect(box,10f,10f,paint) }
    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if(!ValueAnimator.areAnimatorsEnabled()) return
        pulse=ValueAnimator.ofFloat(-1f,1f).apply {
            duration=920
            repeatCount=ValueAnimator.INFINITE
            addUpdateListener {
                shift.setTranslate((it.animatedValue as Float)*width,0f)
                paint.shader?.setLocalMatrix(shift)
                invalidate()
            }
            start()
        }
    }
    override fun onDetachedFromWindow() {
        pulse?.cancel()
        pulse=null
        super.onDetachedFromWindow()
    }
}
