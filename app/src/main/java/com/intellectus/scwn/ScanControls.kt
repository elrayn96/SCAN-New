package com.intellectus.scwn

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.drawable.GradientDrawable
import android.view.*
import android.widget.*
import androidx.camera.core.Camera
import androidx.camera.core.FocusMeteringAction
import androidx.camera.view.PreviewView
import androidx.core.view.doOnLayout
import java.util.concurrent.Executors

internal class ScanControls(private val host: ScanActivity) : HomeViews(host) {
    val root = column().apply {
        id = R.id.camera_root
        setBackgroundColor(Color.BLACK)
        gravity = Gravity.CENTER
    }
    private val decoder = Executors.newSingleThreadExecutor()
    private var revision = 0
    lateinit var shutter: View
    private lateinit var flashButton: TextView
    private lateinit var exposure: SeekBar

    fun reset() { revision++; root.removeAllViews() }
    fun dispose() { revision++; decoder.shutdownNow() }

    fun caption(value: String) = label(value, 15, true, android.R.color.white).apply {
        gravity = Gravity.CENTER
        setPadding(dp(8), 0, dp(8), 0)
        minimumHeight = dp(48)
    }

    private fun control(image: Int, title: Int, action: () -> Unit) =
        tool(image, str(title), action = action).apply { setColorFilter(Color.WHITE) }

    fun error(reason: String, title: Int, retry: () -> Unit) {
        root.put(caption(reason))
        root.put(caption(str(title)).tap(retry))
        root.put(caption(str(R.string.close)).tap { host.closeSession() })
    }

    fun review(pages: List<Shot>, index: Int) {
        root.put(row().apply {
            put(control(R.drawable.home_back, R.string.back_home) { host.review(-1) })
            put(caption(str(R.string.cam_count, index + 1, pages.size)), 1f)
            put(control(R.drawable.ic_close, R.string.close, host::closeSession))
        })
        val photo = ImageView(host).apply {
            id = R.id.camera_review
            scaleType = ImageView.ScaleType.FIT_CENTER
            contentDescription = str(R.string.cam_review)
        }
        root.addView(photo, LinearLayout.LayoutParams(-1, 0, 1f))
        decode(pages[index], photo, false)
        root.put(row().apply {
            put(control(R.drawable.home_back, R.string.cam_prev) { host.review(index - 1) }.apply {
                visibility = if (index > 0) View.VISIBLE else View.INVISIBLE
            })
            put(caption(str(R.string.cam_add)).tap { host.review(-1) }, 1f)
            put(control(R.drawable.home_next, R.string.cam_next) { host.review(index + 1) }.apply {
                visibility = if (index < pages.lastIndex) View.VISIBLE else View.INVISIBLE
            })
        })
    }

    private fun decode(page: Shot, target: ImageView, small: Boolean) {
        val token = revision
        decoder.execute {
            val path = page.file.absolutePath
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(path, opts)
            val limit = if (small) 24 else 1600
            while (maxOf(opts.outWidth, opts.outHeight) / opts.inSampleSize.coerceAtLeast(1) > limit)
                opts.inSampleSize = opts.inSampleSize.coerceAtLeast(1) * 2
            opts.inJustDecodeBounds = false
            val result = BitmapFactory.decodeFile(path, opts)?.let { source ->
                val angle = when (page.orientation) { 6 -> 90f; 3 -> 180f; 8 -> 270f; else -> 0f }
                Bitmap.createBitmap(source, 0, 0, source.width, source.height, Matrix().apply { postRotate(angle) }, true)
            }
            root.post {
                if (token == revision) {
                    if (result != null) target.setImageBitmap(result)
                    else Toast.makeText(context, R.string.cam_review_error, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    fun viewfinder(preview: PreviewView, pages: List<Shot>, mode: Int, sound: Boolean,
        select: (Int) -> Unit, setSound: (Boolean) -> Unit) {
        flashButton = caption("")
        root.put(row().apply {
            put(control(R.drawable.ic_close, R.string.close, host::closeSession))
            put(flashButton, 1f)
            put(CheckBox(host).apply {
                setText(R.string.cam_sound)
                setTextColor(Color.WHITE)
                isChecked = sound
                setOnCheckedChangeListener { _, checked -> setSound(checked) }
            })
        })
        root.addView(preview, LinearLayout.LayoutParams(-1, 0, 1f))
        exposure = SeekBar(host).apply {
            visibility = View.GONE
            contentDescription = str(R.string.cam_exposure)
        }
        root.put(exposure)
        val strip = HorizontalScrollView(host).apply { isHorizontalScrollBarEnabled = false }
        val choices = row()
        strip.addView(choices)
        val labels = resources.getStringArray(R.array.cam_modes).map { caption(it) }
        fun highlight(index: Int) {
            labels.forEachIndexed { i, label ->
                label.isSelected = i == index
                label.setTextColor(if (label.isSelected) Color.CYAN else Color.WHITE)
            }
            val item = labels[index]
            strip.post { strip.smoothScrollTo(item.left + (item.width - strip.width) / 2, 0) }
        }
        labels.forEachIndexed { i, item ->
            choices.put(item.tap { select(i); highlight(i) })
            item.minimumWidth = dp(104)
        }
        strip.doOnLayout {
            choices.setPadding((strip.width - labels.first().width).coerceAtLeast(0) / 2, 0,
                (strip.width - labels.last().width).coerceAtLeast(0) / 2, 0)
            highlight(mode)
        }
        root.put(strip)
        val controls = FrameLayout(host)
        shutter = View(host).apply {
            id = R.id.camera_shutter
            contentDescription = str(R.string.cam_capture)
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.WHITE)
                setStroke(dp(4), Color.LTGRAY)
            }
            tap(host::shoot)
            isEnabled = false
        }
        controls.addView(shutter, FrameLayout.LayoutParams(dp(68), dp(68), Gravity.CENTER))
        if (pages.isNotEmpty()) {
            val image = ImageView(host).apply { scaleType = ImageView.ScaleType.CENTER_CROP }
            decode(pages.last(), image, true)
            val thumb = FrameLayout(host).apply {
                contentDescription = str(R.string.cam_review)
                addView(image)
                addView(caption(pages.size.toString()).apply { setBackgroundColor(0x66000000) })
                tap { host.review(pages.lastIndex) }
            }
            controls.addView(thumb, FrameLayout.LayoutParams(dp(54), dp(54), Gravity.END or Gravity.CENTER_VERTICAL).apply {
                marginEnd = dp(20)
            })
        }
        controls.setPadding(0, dp(6), 0, dp(12))
        root.put(controls)
    }

    fun connect(preview: PreviewView, camera: Camera, initial: Int, change: (Int) -> Unit) {
        val info = camera.cameraInfo
        val control = camera.cameraControl
        info.cameraState.observe(host) { status ->
            shutter.isEnabled = status.type == androidx.camera.core.CameraState.Type.OPEN
        }
        if (info.hasFlashUnit()) {
            flashButton.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.cam_flash, 0, 0, 0)
            val names = resources.getStringArray(R.array.cam_flash)
            fun choose(i: Int) { flashButton.text = names[i]; change(i) }
            choose(initial.coerceIn(names.indices))
            flashButton.tap {
                PopupMenu(host, flashButton).apply {
                    names.forEachIndexed { i, name -> menu.add(0, i, i, name) }
                    setOnMenuItemClickListener { choose(it.itemId); true }
                    show()
                }
            }
        } else flashButton.setText(R.string.cam_no_flash)
        val state = info.exposureState
        if (state.isExposureCompensationSupported) {
            val range = state.exposureCompensationRange
            exposure.visibility = View.VISIBLE
            exposure.max = range.upper - range.lower
            exposure.progress = state.exposureCompensationIndex - range.lower
            exposure.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(bar: SeekBar, value: Int, user: Boolean) {
                    if (user) control.setExposureCompensationIndex(value + range.lower)
                }
                override fun onStartTrackingTouch(bar: SeekBar) {}
                override fun onStopTrackingTouch(bar: SeekBar) {}
            })
        }
        val pinch = ScaleGestureDetector(host, object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScale(detector: ScaleGestureDetector): Boolean {
                val zoom = info.zoomState.value ?: return false
                control.setZoomRatio((zoom.zoomRatio * detector.scaleFactor).coerceIn(zoom.minZoomRatio, zoom.maxZoomRatio))
                return true
            }
        })
        val tapDetector = GestureDetector(host, object : GestureDetector.SimpleOnGestureListener() {
            override fun onDown(e: MotionEvent) = true
            override fun onSingleTapUp(e: MotionEvent): Boolean {
                val point = preview.meteringPointFactory.createPoint(e.x, e.y)
                val action = FocusMeteringAction.Builder(point).build()
                if (info.isFocusMeteringSupported(action)) control.startFocusAndMetering(action)
                preview.performClick()
                return true
            }
        })
        preview.setOnTouchListener { _, event ->
            pinch.onTouchEvent(event)
            tapDetector.onTouchEvent(event)
            true
        }
    }
}
