package com.intellectus.scwn

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.SeekBar
import androidx.camera.core.Camera
import androidx.camera.core.ImageCapture
import androidx.camera.view.PreviewView

internal class LensFeedback(
    host: ScanActivity, private val stage: FrameLayout, preview: PreviewView,
    private val camera: Camera, shot: ImageCapture
) : HomeViews(host) {
    private val ring = View(host).apply {
        visibility = View.INVISIBLE
        background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setStroke(dp(2), Color.YELLOW)
        }
    }
    private val state = camera.cameraInfo.exposureState
    private val range = state.exposureCompensationRange
    private val supported = state.isExposureCompensationSupported && range.upper > range.lower
    private var generation = 0
    private var request = 0
    private val executor = androidx.core.content.ContextCompat.getMainExecutor(host)
    private val sun = object : android.graphics.drawable.Drawable() {
        val icon = requireNotNull(host.getDrawable(R.drawable.cam_sun)).mutate().apply { setTint(Color.YELLOW) }
        var turn = 0f
        override fun draw(canvas: android.graphics.Canvas) {
            canvas.save()
            canvas.rotate(turn,bounds.exactCenterX(),bounds.exactCenterY())
            icon.bounds = bounds
            icon.draw(canvas)
            canvas.restore()
        }
        override fun getIntrinsicWidth() = dp(24)
        override fun getIntrinsicHeight() = dp(24)
        override fun setAlpha(alpha: Int) { icon.alpha=alpha }
        override fun setColorFilter(filter: android.graphics.ColorFilter?) { icon.colorFilter=filter }
        @Deprecated("Android drawable API")
        override fun getOpacity() = android.graphics.PixelFormat.TRANSLUCENT
    }
    private val meter: SeekBar = SeekBar(host).apply {
        visibility = View.GONE
        max = 200
        progress = 100
        contentDescription = str(R.string.cam_exposure)
        minimumHeight = dp(48)
        progressDrawable = object : android.graphics.drawable.Drawable() {
            private val line = android.graphics.Paint().apply { color = Color.WHITE; strokeWidth = dp(1).toFloat() }
            override fun draw(canvas: android.graphics.Canvas) {
                val y = bounds.exactCenterY()
                val x = bounds.width()*progress/200f
                line.color = Color.YELLOW
                val gap = dp(11).toFloat()
                if (x > gap) canvas.drawLine(0f,y,x-gap,y,line)
                line.color = Color.WHITE
                if (x+gap < bounds.width()) canvas.drawLine(x+gap,y,bounds.width().toFloat(),y,line)
            }
            override fun setAlpha(alpha: Int) { line.alpha = alpha }
            override fun setColorFilter(filter: android.graphics.ColorFilter?) { line.colorFilter = filter }
            @Deprecated("Android drawable API")
            override fun getOpacity() = android.graphics.PixelFormat.TRANSLUCENT
            override fun getIntrinsicHeight() = dp(2)
        }
        background = null
        setPadding(dp(12),0,dp(12),0)
        thumb = sun
        thumbTintList = android.content.res.ColorStateList.valueOf(Color.YELLOW)
        thumbOffset = dp(12)
        splitTrack = false
        setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(bar: SeekBar, value: Int, user: Boolean) {
                sun.turn = if (android.animation.ValueAnimator.areAnimatorsEnabled()) (value-100)*1.8f else 0f
                bar.invalidate()
                if (user) compensate(value)
            }
            override fun onStartTrackingTouch(bar: SeekBar) {
                stage.removeCallbacks(hideControls)
                ring.animate().cancel()
                bar.animate().cancel()
                bar.alpha = 1f
            }
            override fun onStopTrackingTouch(bar: SeekBar) { stage.postDelayed(hideControls,3000) }
        })
    }
    private val hideControls: Runnable = Runnable {
        val token = generation
        meter.animate().alpha(0f).setDuration(120).start()
        ring.animate().alpha(0f).setDuration(120).withEndAction {
            if (generation==token) hideMeter()
        }.start()
    }
    private lateinit var zoomPanel: View

    init {
        stage.addView(ring, FrameLayout.LayoutParams(dp(56), dp(56)))
        stage.addView(meter, FrameLayout.LayoutParams(dp(80), dp(48)))
        val title = label("", 13, true, android.R.color.white).apply { gravity = Gravity.CENTER }
        val slider = SeekBar(host).apply {
            contentDescription = str(R.string.cam_zoom)
            minimumHeight = dp(48)
            max = 100
            tickMark = GradientDrawable().apply {
                setSize(dp(1), dp(9))
                setColor(Color.LTGRAY)
            }
        }
        val scale = column().apply {
            background = GradientDrawable().apply {
                setColor(0xBB101827.toInt())
                cornerRadius = dp(20).toFloat()
            }
            setPadding(dp(6), dp(6), dp(6), dp(6))
            put(title)
            put(slider)
            visibility = View.GONE
        }
        zoomPanel = scale
        stage.addView(scale, FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM).apply { setMargins(dp(16),0,dp(16),dp(8)) })
        val hide = Runnable { scale.visibility = View.GONE }
        fun reveal() {
            scale.visibility = View.VISIBLE
            scale.removeCallbacks(hide)
            scale.postDelayed(hide, 2400)
        }
        slider.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(view: SeekBar, value: Int, user: Boolean) {
                if (user) { camera.cameraControl.setLinearZoom(value / 100f); reveal() }
            }
            override fun onStartTrackingTouch(view: SeekBar) { scale.removeCallbacks(hide) }
            override fun onStopTrackingTouch(view: SeekBar) = reveal()
        })
        var previous = 1f
        val zoom = camera.cameraInfo.zoomState
        val observer = androidx.lifecycle.Observer<androidx.camera.core.ZoomState> { z ->
            val size = shot.resolutionInfo?.resolution
            title.text = str(R.string.zoom_status, z.zoomRatio, z.maxZoomRatio,
                size?.width ?: preview.width, size?.height ?: preview.height)
            slider.contentDescription = title.text
            slider.progress = (100 * z.linearZoom).toInt()
            if (previous != z.zoomRatio) reveal()
            previous = z.zoomRatio
        }
        zoom.observe(host, observer)
        stage.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(v: View) {}
            override fun onViewDetachedFromWindow(v: View) {
                hideMeter()
                zoom.removeObserver(observer)
                scale.removeCallbacks(hide)
            }
        })
    }

    fun hideMeter() {
        generation++
        request++
        stage.removeCallbacks(hideControls)
        ring.animate().cancel()
        meter.animate().cancel()
        meter.alpha = 1f
        ring.visibility = View.INVISIBLE
        meter.visibility = View.GONE
    }

    private fun compensate(position: Int) {
        val serial = ++request
        val index = exposureIndex(position,range.lower,range.upper)
        val result = camera.cameraControl.setExposureCompensationIndex(index)
        result.addListener({
            if (serial == request && stage.isAttachedToWindow && runCatching { result.get() }.isFailure) {
                val actual = camera.cameraInfo.exposureState.exposureCompensationIndex
                val extent = if (actual < 0) -range.lower else range.upper
                meter.progress = 100 + 100*actual/extent.coerceAtLeast(1)
            }
        },executor)
    }

    fun focus(x: Float, y: Float, action: androidx.camera.core.FocusMeteringAction) {
        hideMeter()
        zoomPanel.visibility = View.GONE
        val token = generation
        ring.x = x - dp(28)
        ring.y = y - dp(28)
        ring.visibility = View.VISIBLE
        ring.alpha = 1f
        ring.animate().cancel()
        ring.scaleX = 1f
        ring.scaleY = 1f
        if (android.animation.ValueAnimator.areAnimatorsEnabled()) {
            ring.animate().scaleX(1.13f).scaleY(1.13f).setDuration(62).withEndAction {
                if(token==generation) ring.animate().scaleX(1f).scaleY(1f)
                    .setInterpolator(android.view.animation.PathInterpolator(.2f,0f,0f,1f)).setDuration(135).start()
            }.start()
        }
        if (supported) {
            meter.progress = 100
            meter.x = (x-dp(40)).coerceIn(0f,(stage.width-dp(80)).coerceAtLeast(0).toFloat())
            val below = y+dp(20)
            meter.y = (if (below+dp(48) <= stage.height) below else y-dp(68)).coerceAtLeast(0f)
            meter.alpha = 0f
            meter.visibility = View.VISIBLE
            meter.animate().alpha(1f).setDuration(110).start()
            compensate(100)
        }
        val result = try { camera.cameraControl.startFocusAndMetering(action) } catch (_: IllegalArgumentException) {
            ring.alpha=.45f
            stage.postDelayed(hideControls,3000)
            return
        }
        result.addListener({
            if (token == generation && stage.isAttachedToWindow) {
                val locked = runCatching { result.get().isFocusSuccessful }.getOrDefault(false)
                ring.alpha = if (locked) 1f else .45f
            }
        },executor)
        stage.postDelayed(hideControls,3000)
    }
}
