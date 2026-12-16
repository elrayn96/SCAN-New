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
    private lateinit var flashButton: ImageView
    lateinit var stage: FrameLayout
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
            put(View(host), 1f)
            put(control(R.drawable.add_page, R.string.cam_add) { host.review(-1) })
            put(View(host), 1f)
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
        flashButton = control(R.drawable.flash_off, R.string.cam_no_flash) {}
        var audible = sound
        val audio = control(R.drawable.sound_on, R.string.cam_sound) {}
        fun refreshSound() {
            audio.setImageResource(if (audible) R.drawable.sound_on else R.drawable.sound_off)
            audio.contentDescription = str(if (audible) R.string.sound_on else R.string.sound_off)
            audio.tooltipText = audio.contentDescription
        }
        refreshSound()
        audio.setOnClickListener { audible = !audible; setSound(audible); refreshSound() }
        root.put(row().apply {
            put(control(R.drawable.ic_close, R.string.close, host::closeSession))
            put(View(host), 1f)
            put(flashButton)
            put(View(host), 1f)
            val prefs = host.getSharedPreferences("camera", android.content.Context.MODE_PRIVATE)
            val timer = control(R.drawable.home_calendar, R.string.auto_label) {}
            fun markTimer() {
                val seconds = prefs.getInt("auto", -1)
                timer.isSelected = seconds >= 0
                timer.setColorFilter(if (seconds >= 0) Color.YELLOW else Color.WHITE)
                timer.tooltipText = if (seconds >= 0) str(R.string.auto_time, seconds) else str(R.string.manual_only)
            }
            markTimer()
            timer.setOnClickListener {
                PopupMenu(host, timer).apply {
                    menu.add(1, 0, 0, R.string.manual_only)
                    for (seconds in 0..3) menu.add(1, seconds+1, seconds+1, str(R.string.auto_time, seconds))
                    menu.setGroupCheckable(1,true,true)
                    menu.findItem(prefs.getInt("auto",-1)+1).isChecked = true
                    menu.add(2, 5, 5, R.string.buzz).apply {
                        isCheckable = true
                        isChecked = prefs.getBoolean("buzz",false)
                    }
                    setOnMenuItemClickListener {
                        if (it.itemId == 5) prefs.edit().putBoolean("buzz", !it.isChecked).apply()
                        else prefs.edit().putInt("auto",it.itemId-1).apply()
                        markTimer()
                        true
                    }
                    show()
                }
            }
            put(timer)
            put(audio)
        })
        stage = FrameLayout(host).apply { addView(preview) }
        root.addView(stage, LinearLayout.LayoutParams(-1, 0, 1f))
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

    fun connect(preview: PreviewView, camera: Camera, shot: androidx.camera.core.ImageCapture, initial: Int, change: (Int) -> Unit) {
        val info = camera.cameraInfo
        val control = camera.cameraControl
        info.cameraState.observe(host) { status ->
            shutter.isEnabled = status.type == androidx.camera.core.CameraState.Type.OPEN
        }
        if (info.hasFlashUnit()) {
            val names = resources.getStringArray(R.array.cam_flash)
            val icons = listOf(R.drawable.flash_off, R.drawable.cam_flash, R.drawable.flash_auto, R.drawable.torch)
            var selected = initial.coerceIn(names.indices)
            fun choose(i: Int) {
                selected = i
                flashButton.setImageResource(icons[i])
                flashButton.contentDescription = names[i]
                flashButton.tooltipText = names[i]
                flashButton.setColorFilter(if (i == 0) Color.WHITE else Color.YELLOW)
                change(i)
            }
            choose(selected)
            flashButton.tap {
                val options = row()
                val popup = PopupWindow(options, -2, -2, true)
                popup.setBackgroundDrawable(GradientDrawable().apply {
                    setColor(0xE6323540.toInt())
                    cornerRadius = dp(26).toFloat()
                })
                popup.elevation = dp(5).toFloat()
                popup.isOutsideTouchable = true
                icons.forEachIndexed { i, image ->
                    options.put(tool(image, names[i]) { choose(i); popup.dismiss() }.apply {
                        isSelected = selected == i
                        setColorFilter(if (isSelected) Color.YELLOW else Color.WHITE)
                    })
                }
                popup.showAsDropDown(flashButton, -dp(72), 0)
            }
        } else {
            flashButton.setOnClickListener { Toast.makeText(host, R.string.cam_no_flash, Toast.LENGTH_SHORT).show() }
            flashButton.alpha = 0.45f
        }
        val feedback = LensFeedback(host, stage, preview, camera, shot)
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
                feedback.focus(e.x, e.y)
                val point = preview.meteringPointFactory.createPoint(e.x, e.y)
                val action = FocusMeteringAction.Builder(point, FocusMeteringAction.FLAG_AF or FocusMeteringAction.FLAG_AE or FocusMeteringAction.FLAG_AWB).build()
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
