package com.intellectus.scwn

import android.content.Context
import android.graphics.*
import android.view.MotionEvent
import android.widget.ImageView
import kotlin.math.*

internal class CropSurface(context: Context, private val commit: (PageEdit) -> Unit) :
    androidx.appcompat.widget.AppCompatImageView(context) {
    private val density = resources.displayMetrics.density
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var original: Bitmap? = null
    private var edit = PageEdit()
    private var handle = -1
    private var x0 = 0f
    private var y0 = 0f
    private var initial = edit
    init { id = R.id.camera_review; scaleType = ImageView.ScaleType.FIT_CENTER }

    fun display(photo: Bitmap, state: PageEdit, editing: Boolean) {
        handle = -1
        original = if (editing) photo else null
        edit = state
        setImageBitmap(photo)
        invalidate()
    }

    private fun bounds(b: Bitmap) = RectF(0f,0f,b.width.toFloat(),b.height.toFloat()).also { imageMatrix.mapRect(it) }
    private fun point(i: Int, r: RectF): PointF {
        if (i>=4) {
            val a = point(i-4,r)
            val b = point((i-3)%4,r)
            return PointF((a.x+b.x)/2,(a.y+b.y)/2)
        }
        return PointF(r.left+edit.quad[i*2]*r.width(),r.top+edit.quad[i*2+1]*r.height())
    }
    override fun onTouchEvent(event: MotionEvent): Boolean {
        val b = original ?: return super.onTouchEvent(event)
        val r = bounds(b)
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                x0 = event.x
                y0 = event.y
                initial = edit
                fun distance(i: Int) = point(i,r).let { hypot(it.x-x0,it.y-y0) }
                handle = (0..7).minBy { distance(it) }
                if (distance(handle)>36*density) { handle = -1; return false }
                parent.requestDisallowInterceptTouchEvent(true)
            }
            MotionEvent.ACTION_MOVE -> if (handle>=0)
                edit = initial.move(handle,(event.x-x0)/r.width(),(event.y-y0)/r.height())
            MotionEvent.ACTION_CANCEL -> { edit = initial; handle = -1 }
            MotionEvent.ACTION_UP -> { handle = -1; commit(edit); performClick() }
        }
        invalidate()
        return true
    }
    override fun performClick(): Boolean { super.performClick(); return true }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val b = original ?: return
        val r = bounds(b)
        val path = Path()
        for (i in 0..3) {
            val p = point(i,r)
            if (i==0) path.moveTo(p.x,p.y) else path.lineTo(p.x,p.y)
        }
        path.close()
        canvas.save()
        canvas.clipOutPath(path)
        canvas.drawColor(0x88000000.toInt())
        canvas.restore()
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2*density
        paint.color = context.getColor(R.color.accent)
        canvas.drawPath(path,paint)
        paint.style = Paint.Style.FILL
        paint.color = Color.WHITE
        for (i in 0..7) point(i,r).let { canvas.drawCircle(it.x,it.y,density * (if (i<4) 7 else 5),paint) }
        if (handle<0) return
        val p = point(handle,r)
        val radius = min(52*density,min(width,height)/4f)
        val x = if (p.x<width/2f) width-radius else radius
        canvas.save()
        canvas.clipPath(Path().apply { addCircle(x,radius,radius,Path.Direction.CW) })
        canvas.drawColor(Color.BLACK)
        canvas.translate(x,radius)
        canvas.scale(2.5f,2.5f)
        canvas.translate(-p.x,-p.y)
        canvas.drawBitmap(b,null,r,paint)
        canvas.drawCircle(p.x,p.y,2*density,paint)
        canvas.restore()
        paint.style = Paint.Style.STROKE
        canvas.drawCircle(x,radius,radius-2,paint)
    }
}
