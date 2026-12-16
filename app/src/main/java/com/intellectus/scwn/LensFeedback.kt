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
    camera: Camera, shot: ImageCapture
) : HomeViews(host) {
    private val ring = View(host).apply {
        visibility = View.INVISIBLE
        background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setStroke(dp(2), Color.YELLOW)
        }
    }
    init {
        stage.addView(ring, FrameLayout.LayoutParams(dp(64), dp(64)))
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
                zoom.removeObserver(observer)
                scale.removeCallbacks(hide)
            }
        })
    }

    fun focus(x: Float, y: Float) {
        ring.animate().cancel()
        ring.x = (x - dp(32)).coerceIn(0f, (stage.width - dp(64)).coerceAtLeast(0).toFloat())
        ring.y = (y - dp(32)).coerceIn(0f, (stage.height - dp(64)).coerceAtLeast(0).toFloat())
        ring.visibility = View.VISIBLE
        ring.alpha = 1f
        ring.animate().alpha(0f).setStartDelay(900).setDuration(250).start()
    }
}
