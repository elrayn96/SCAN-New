package com.intellectus.scwn

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.os.SystemClock
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.intellectus.scwn.engine.NativeBridge
import kotlin.math.abs

internal fun upright(x: Float, y: Float, rotation: Int) = when (rotation) {
    90 -> 1f-y to x
    180 -> 1f-x to 1f-y
    270 -> y to 1f-x
    else -> x to y
}

internal class Stability {
    private var since = 0L
    private var last: FloatArray? = null
    private var lastTime = 0L
    private var blocked: IntArray? = null
    private var changed = 0
    var signature: IntArray? = null
    fun retry() { blocked = null; last = null; changed = 0 }
    fun lock() { blocked = signature; changed = 0; last = null }
    fun update(q: FloatArray?, sample: IntArray, good: Boolean, now: Long, delay: Int): Int? {
        if (now - lastTime > 500) last = null
        lastTime = now
        signature = sample
        val prior = blocked
        if (prior != null) {
            val difference = sample.indices.sumOf { abs(sample[it]-prior[it]) } / sample.size
            changed = if (difference >= 16) changed + 1 else 0
            if (changed < 4) return null
            blocked = null
        }
        if (q == null || !good) { last = null; return null }
        val previous = last
        if (previous == null || q.indices.any { abs(previous[it]-q[it]) > .018f }) {
            since = now
            last = q.copyOf()
        }
        val elapsed = now - since - 700
        if (elapsed < 0) return null
        return (delay - (elapsed / 1000).toInt()).coerceAtLeast(0)
    }
}

internal class LivePage(
    private val host: ScanActivity, stage: FrameLayout, private val gate: Stability,
    private val delay: () -> Int, private val active: () -> Boolean
) : View(host), ImageAnalysis.Analyzer {
    private val status = TextView(host).apply {
        setTextColor(android.graphics.Color.WHITE)
        textSize = 13f
        val d = resources.displayMetrics.density
        setPadding((12*d).toInt(),(5*d).toInt(),(12*d).toInt(),(5*d).toInt())
        background = android.graphics.drawable.GradientDrawable().apply {
            setColor(0xbd10151d.toInt())
            cornerRadius = 16*d
        }
        visibility = GONE
        gravity = android.view.Gravity.CENTER
    }
    private val pen = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = host.getColor(R.color.accent)
        strokeWidth = 2.1f * resources.displayMetrics.density
        style = Paint.Style.STROKE
    }
    private var outline: FloatArray? = null
    private var missingSince = -1L
    private val tracker = OutlineTracker()
    private var buffer = ByteArray(0)
    private var interval = 70L
    private val tracePath = Path()
    private val clearOld = Runnable { outline = null; status.visibility = GONE; invalidate() }
    private var lastFrame = 0L
    init {
        stage.addView(this)
        stage.addView(status, FrameLayout.LayoutParams(-2,-2,android.view.Gravity.TOP or android.view.Gravity.CENTER_HORIZONTAL).apply {
            topMargin = (12*resources.displayMetrics.density).toInt()
        })
    }

    override fun onDraw(canvas: Canvas) {
        val q = outline ?: return
        val path = tracePath.apply { rewind() }
        path.moveTo(q[0]*width,q[1]*height)
        for (i in 1..3) path.lineTo(q[2*i]*width,q[2*i+1]*height)
        path.close()
        canvas.drawPath(path, pen)
    }

    override fun analyze(image: ImageProxy) {
        try {
            val now = SystemClock.elapsedRealtime()
            if (now - lastFrame < interval) return
            lastFrame = now
            val crop = image.cropRect
            val plane = image.planes[0]
            val buf = plane.buffer
            val longest = maxOf(crop.width(),crop.height())
            val limit = minOf(longest,288)
            val w = crop.width()*limit/longest
            val h = crop.height()*limit/longest
            if (minOf(w,h)<20) return
            if (buffer.size < w*h) buffer = ByteArray(w*h)
            val data = buffer
            val offset = buf.position()
            val started = SystemClock.elapsedRealtimeNanos()
            for (j in 0 until h) {
                val row = (crop.top+j*(crop.height()-1)/(h-1))*plane.rowStride + crop.left*plane.pixelStride
                for (i in 0 until w) data[j*w+i] = buf.get(offset+row+i*(crop.width()-1)/(w-1)*plane.pixelStride)
            }
            val sampled = SystemClock.elapsedRealtimeNanos()
            val result = NativeBridge.detect(data,w,h) ?: return
            if (ScanTime.enabled) {
                val done = SystemClock.elapsedRealtimeNanos()
                android.util.Log.d("ScanTiming","t=$now crop=${crop.width()}x${crop.height()} sample=${w}x$h yUs=${(sampled-started)/1000} jniUs=${(done-sampled)/1000}")
            }
            interval = ((SystemClock.elapsedRealtime()-now)*2).coerceIn(60L,160L)
            val signature = IntArray(144) { data[(it/12*h/12)*w + it%12*w/12].toInt() and 255 }
            val rotation = image.imageInfo.rotationDegrees
            val corners = if (result[8] < .70f) null else FloatArray(8).apply {
                for (i in 0..3) {
                    val (x,y) = upright(result[2*i],result[2*i+1],rotation)
                    this[2*i] = x
                    this[2*i+1] = y
                }
            }
            host.runOnUiThread {
                if (!active() || !isAttachedToWindow) return@runOnUiThread
                if (SystemClock.elapsedRealtime()-now > 220) return@runOnUiThread
                removeCallbacks(clearOld)
                postDelayed(clearOld,320)
                outline = tracker.display(corners,now,result[8])
                invalidate()
                val seconds = delay()
                val count = gate.update(corners, signature, seconds >= 0 && corners != null && outline != null && result[8] >= .78f &&
                    result[9] in 32f..244f && result[10] > 45f, now, seconds)
                if (corners != null) missingSince = -1L
                else if (missingSince < 0) missingSince = now
                val message = when {
                    corners == null && seconds >= 0 && now - missingSince >= 900 -> host.getString(R.string.find_page)
                    count != null && count > 0 -> count.toString()
                    else -> ""
                }
                if (status.text != message || (message.isNotEmpty() && status.visibility != VISIBLE)) {
                    status.text = message
                    status.visibility = if (message.isEmpty()) GONE else VISIBLE
                }
                if (message.isNotEmpty() && status.tag!=message) status.scanReveal()
                status.tag=message
                if (count == 0) host.shoot()
            }
        } finally { image.close() }
    }
}
