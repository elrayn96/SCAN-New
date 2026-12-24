package com.intellectus.scwn

import android.content.Context
import android.graphics.*
import android.view.MotionEvent
import android.widget.ImageView
import kotlin.math.*

internal class CropSurface(context: Context, private val commit: (PageEdit) -> Unit) :
    androidx.appcompat.widget.AppCompatImageView(context) {
    private val density = resources.displayMetrics.density
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val transform = Matrix()
    private val inverse = Matrix()
    private var original: Bitmap? = null
    private var edit = PageEdit()
    private var handle = -1
    private val down = FloatArray(2)
    private var initial = edit
    private var oriented = false
    private var interactive = false
    private val blue = Color.rgb(35,148,255)

    init { id = R.id.camera_review; scaleType = ImageView.ScaleType.MATRIX }

    fun display(photo: Bitmap, state: PageEdit, editing: Boolean, draggable: Boolean = editing, orient: Boolean = editing) {
        handle = -1
        original = if (editing) photo else null
        interactive = draggable
        oriented = orient
        edit = state
        if ((drawable as? android.graphics.drawable.BitmapDrawable)?.bitmap !== photo) setImageBitmap(photo)
        fit()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w,h,oldw,oldh)
        fit()
    }

    private fun fit() {
        val image = drawable ?: return
        if (width == 0 || height == 0) return
        val w = image.intrinsicWidth.toFloat()
        val h = image.intrinsicHeight.toFloat()
        transform.set(PageImage.orientationMatrix(w,h,if (oriented) edit else PageEdit()))
        val bounds = RectF(0f,0f,w,h)
        transform.mapRect(bounds)
        val inset = if (original == null) 0f else 10*density
        val scale = min(max(1f,width-2*inset)/bounds.width(),max(1f,height-2*inset)/bounds.height())
        transform.postScale(scale,scale)
        transform.postTranslate(width/2f,height/2f)
        transform.invert(inverse)
        imageMatrix = transform
        invalidate()
    }

    private fun points(): FloatArray {
        val image = requireNotNull(drawable)
        val p = FloatArray(16)
        for (i in 0..7) {
            p[i] = edit.quad[i] * (if (i%2 == 0) image.intrinsicWidth else image.intrinsicHeight)
        }
        for (i in 0..7) p[i+8] = (p[i]+p[(i+2)%8])/2
        transform.mapPoints(p)
        return p
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val b = original ?: return super.onTouchEvent(event)
        if (!interactive) return false
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                val p = points()
                fun distance(i: Int) = hypot(p[2*i]-event.x,p[2*i+1]-event.y)
                val target = (0..7).minBy { distance(it) }
                if (distance(target)>28*density) return false
                handle = target
                initial = edit
                down[0] = event.x
                down[1] = event.y
                inverse.mapPoints(down)
                parent.requestDisallowInterceptTouchEvent(true)
            }
            MotionEvent.ACTION_MOVE, MotionEvent.ACTION_UP -> if (handle >= 0) {
                val v = floatArrayOf(event.x,event.y)
                inverse.mapPoints(v)
                val next = initial.move(handle,(v[0]-down[0])/requireNotNull(drawable).intrinsicWidth,
                    (v[1]-down[1])/requireNotNull(drawable).intrinsicHeight,b.width.toFloat()/b.height)
                if (next !== initial) edit = next
                if (event.actionMasked == MotionEvent.ACTION_UP) {
                    handle = -1
                    parent.requestDisallowInterceptTouchEvent(false)
                    if (edit != initial) commit(edit)
                    performClick()
                }
            }
            MotionEvent.ACTION_POINTER_DOWN, MotionEvent.ACTION_CANCEL -> if (handle >= 0) {
                edit = initial
                handle = -1
                parent.requestDisallowInterceptTouchEvent(false)
            }
        }
        invalidate()
        return true
    }

    override fun performClick(): Boolean { super.performClick(); return true }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (original == null) return
        val p = points()
        val path = Path().apply {
            moveTo(p[0],p[1])
            for (i in 2..6 step 2) lineTo(p[i],p[i+1])
            close()
        }
        canvas.save()
        canvas.clipOutPath(path)
        canvas.drawColor(0x70000000)
        canvas.restore()
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1.6f*density
        paint.color = blue
        canvas.drawPath(path,paint)
        if (!interactive) return
        for (i in 0..7) {
            val j = i*2
            canvas.save()
            canvas.translate(p[j],p[j+1])
            if (i >= 4) {
                val k = j-8
                val l = (k+2)%8
                canvas.rotate(Math.toDegrees(atan2(p[l+1]-p[k+1],p[l]-p[k]).toDouble()).toFloat())
            }
            for (outline in listOf(false,true)) {
                paint.color = if (outline) blue else Color.WHITE
                paint.style = if (outline) Paint.Style.STROKE else Paint.Style.FILL
                if (i < 4) canvas.drawCircle(0f,0f,6*density,paint)
                else canvas.drawRoundRect(-12*density,-3*density,12*density,3*density,3*density,3*density,paint)
            }
            canvas.restore()
        }
        if (handle < 0) return
        val px = p[2*handle]
        val py = p[2*handle+1]
        val r = min(52*density,min(width,height)/4f)
        val gap = 22*density+r
        val x = px.coerceIn(r,width-r)
        val y = (if (py >= gap+r || py > height/2f) py-gap else py+gap).coerceIn(r,height-r)
        canvas.save()
        canvas.translate(x,y)
        canvas.save()
        canvas.clipPath(Path().apply { addCircle(0f,0f,r,Path.Direction.CW) })
        canvas.drawColor(Color.BLACK)
        canvas.scale(2.5f,2.5f)
        canvas.translate(-px,-py)
        canvas.concat(transform)
        // Reuse the very same drawable, including density and bounds, as the main view.
        requireNotNull(drawable).draw(canvas)
        canvas.restore()
        paint.color = Color.WHITE
        canvas.drawCircle(0f,0f,r,paint)
        for (dark in listOf(true,false)) {
            paint.color = if (dark) Color.BLACK else Color.WHITE
            paint.strokeWidth = if (dark) 2*density else density
            canvas.drawLine(-r/2,0f,r/2,0f,paint)
            canvas.drawLine(0f,-r/2,0f,r/2,paint)
        }
        canvas.restore()
    }
}
