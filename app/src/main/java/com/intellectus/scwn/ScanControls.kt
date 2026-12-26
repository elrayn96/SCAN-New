package com.intellectus.scwn

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.*
import android.widget.*
import androidx.camera.core.Camera
import androidx.camera.core.FocusMeteringAction
import androidx.camera.view.PreviewView
import androidx.core.view.doOnLayout
import java.util.concurrent.Executors

// A plain weighted View with WRAP_CONTENT height consumes the entire camera column.
internal fun LinearLayout.cameraGap() {
    addView(Space(context), LinearLayout.LayoutParams(0, 0, 1f))
}

internal class ScanControls(private val host: ScanActivity) : HomeViews(host) {
    val root = column().apply {
        id = R.id.camera_root
        setBackgroundColor(Color.BLACK)
        gravity = Gravity.CENTER
    }
    val cache = ReviewCache()
    private val decoder = Executors.newSingleThreadExecutor()
    @Volatile private var revision = 0
    lateinit var shutter: View
    lateinit var resolution: TextView
    private lateinit var flashButton: ImageView
    lateinit var stage: FrameLayout
    private var updateThumb: ((List<Shot>) -> Unit)? = null
    fun updateCounter(pages: List<Shot>) { updateThumb?.invoke(pages) }
    private var editor: CropEditor? = null
    fun rotationAngle() = editor?.rotationAngle()
    fun cancelRotation() = editor?.cancelRotation() == true
    private var flight: ImageView? = null
    private var destination: View? = null
    private var flightId = 0
    fun stopFlight() {
        flightId++
        flight?.let { it.animate().cancel(); root.overlay.remove(it) }
        flight = null
    }

    fun captureFeedback(page: Shot) {
        stopFlight()
        if (!android.animation.ValueAnimator.areAnimatorsEnabled()) return
        val token = revision
        val launchId = flightId
        decoder.execute {
            val bitmap = runCatching { cache.read(page, 384) }.getOrNull() ?: return@execute
            root.post {
                if (launchId != flightId || revision != token || !root.isShown || root.width == 0 || !host.hasWindowFocus()) return@post
                stopFlight()
                val target = editor?.captureTarget(page) ?: destination ?: return@post
                if (!target.isShown || target.width == 0) return@post
                val here = IntArray(2)
                val there = IntArray(2)
                root.getLocationInWindow(here)
                target.getLocationInWindow(there)
                val side = minOf(root.width,root.height)/2
                if (side <= dp(54)) return@post
                val tile = ImageView(host).apply {
                    scaleType = ImageView.ScaleType.FIT_CENTER
                    setImageBitmap(bitmap)
                    layout(0,0,side,side)
                    translationX = (root.width-side)/2f
                    translationY = (root.height-side)/2f
                }
                root.overlay.add(tile)
                flight = tile
                val scale = dp(54).toFloat()/side
                tile.animate().scaleX(scale).scaleY(scale)
                    .translationX(there[0]-here[0]+(target.width-side)/2f)
                    .translationY(there[1]-here[1]+(target.height-side)/2f)
                    .setDuration(270).setInterpolator(android.view.animation.DecelerateInterpolator())
                    .withEndAction {
                        root.overlay.remove(tile)
                        if (flight === tile) flight = null
                    }.start()
            }
        }
    }

    fun reset() { stopFlight(); destination = null; editor = null; updateThumb = null; revision++; root.removeAllViews() }
    fun dispose() { revision++; decoder.shutdownNow(); cache.clear() }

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

    fun review(session: CaptureSession, index: Int) {
        editor = CropEditor(host, session, index, this, decoder).also { it.attach() }
    }

    fun thumbnail(page: Shot, target: ImageView) = decode(page, target, false)

    private fun decode(page: Shot, target: ImageView, small: Boolean) {
        val request = Any()
        target.tag = request
        val token = revision
        decoder.execute {
            if (token != revision) return@execute
            val size=if (small) 96 else 144
            val result = runCatching {
                val image=requireNotNull(cache.read(page,size))
                val saved = EditHistory(java.io.File(page.file.path + ".edit"))
                if (saved.initialized) cache.rendered(page,saved.edit,size) { image }
                else image
            }.getOrNull()
            root.post {
                if (token == revision && target.tag === request) {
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
            put(control(R.drawable.edit_close, R.string.close, host::closeSession))
            resolution = caption(str(R.string.resolution_auto)).apply { isEnabled=false; textSize = 12f; minimumWidth = dp(48) }
            put(resolution)
            cameraGap()
            put(flashButton)
            cameraGap()
            val prefs = host.getSharedPreferences("camera", android.content.Context.MODE_PRIVATE)
            val timer = control(R.drawable.cam_timer, R.string.auto_label) {}
            fun markTimer() {
                val seconds = prefs.getInt("auto", -1)
                timer.isSelected = seconds >= 0
                timer.setColorFilter(if (seconds >= 0) Color.YELLOW else Color.WHITE)
                timer.contentDescription = if (seconds >= 0) str(R.string.auto_time, seconds) else str(R.string.manual_only)
                timer.tooltipText = timer.contentDescription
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
        stage = FrameLayout(host).apply {
            // The empty PreviewView must fill the stage even before CameraX adds a surface.
            addView(preview, FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
            ))
        }
        root.addView(stage, LinearLayout.LayoutParams(-1, 0, 1f))
        val names = resources.getStringArray(R.array.cam_modes)
        val families = resources.getStringArray(R.array.scan_families)
        val chosen = scanFamilies.map { it.first() }.toMutableList()
        var current = scanFamilies.indexOfFirst { mode in it }
        chosen[current] = mode
        val choices = row()
        var dragging = false
        val strip = object : HorizontalScrollView(host) {
            override fun fling(velocityX: Int) {
                super.fling((velocityX/3).coerceIn(-dp(750),dp(750)))
            }
            override fun dispatchTouchEvent(event: MotionEvent): Boolean {
                if (host.capturing) return true
                dragging = event.actionMasked!=MotionEvent.ACTION_UP && event.actionMasked!=MotionEvent.ACTION_CANCEL
                return super.dispatchTouchEvent(event)
            }
        }
        strip.isHorizontalScrollBarEnabled = false
        strip.addView(choices)
        val labels = families.map { caption(it) }
        fun mark(index: Int) {
            current = index
            select(chosen[index])
            labels.forEachIndexed { i, item ->
                item.isSelected = i == index
                item.contentDescription = str(R.string.scan_variant,families[i],names[chosen[i]])
                item.tooltipText = names[chosen[i]]
                item.setTextColor(if (item.isSelected) Color.rgb(116,198,255) else Color.WHITE)
                item.background = if (item.isSelected) android.graphics.drawable.InsetDrawable(
                    GradientDrawable().apply {
                        setColor(0x332384ed)
                        cornerRadius = dp(10).toFloat()
                    },dp(3),dp(7),dp(3),dp(7)) else null
                item.setPadding(dp(8),0,dp(8),0)
            }
        }
        fun centre(i: Int) {
            val item = labels[i]
            strip.smoothScrollTo(item.left+(item.width-strip.width)/2,0)
        }
        labels.forEachIndexed { i, item ->
            choices.put(item.tap {
                if (current != i) centre(i)
                else if (scanFamilies[i].size>1) {
                    val menu = PopupMenu(host,item)
                    for (id in scanFamilies[i]) {
                        menu.menu.add(0,id+1,0,names[id]).apply {
                            isCheckable = true
                            isChecked = id==chosen[i]
                        }
                    }
                    menu.setOnMenuItemClickListener {
                        if (!host.capturing && current==i) {
                            chosen[i]=it.itemId-1
                            mark(i)
                        }
                        true
                    }
                    menu.show()
                }
            })
            item.minimumWidth = dp(104)
        }
        strip.doOnLayout {
            choices.setPadding((strip.width-labels.first().width).coerceAtLeast(0)/2,0,
                (strip.width-labels.last().width).coerceAtLeast(0)/2,0)
            choices.doOnLayout {
                val centres = labels.map { it.left+it.width/2 }
                strip.scrollTo(centres[current]-strip.width/2,0)
                mark(current)
                val snap = Runnable { if (!dragging && strip.isAttachedToWindow) centre(current) }
                strip.setOnTouchListener { _, event ->
                    dragging = event.actionMasked!=MotionEvent.ACTION_UP && event.actionMasked!=MotionEvent.ACTION_CANCEL
                    strip.removeCallbacks(snap)
                    if (!dragging) strip.postDelayed(snap,100)
                    false
                }
                strip.setOnScrollChangeListener { _, x, _, _, _ ->
                    val next = nearestFamily(centres,x+strip.width/2)
                    if (!host.capturing && next!=current) mark(next)
                    strip.removeCallbacks(snap)
                    if (!dragging && kotlin.math.abs(x+strip.width/2-centres[current])>1)
                        strip.postDelayed(snap,100)
                }
            }
        }
        root.put(strip)
        val controls = FrameLayout(host)
        shutter = View(host).apply {
            id = R.id.camera_shutter
            contentDescription = str(R.string.cam_capture)
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.TRANSPARENT)
                setStroke(dp(2), Color.WHITE)
            }
            val disc = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.WHITE)
            }
            background = android.graphics.drawable.LayerDrawable(arrayOf(
                requireNotNull(background), android.graphics.drawable.InsetDrawable(disc,dp(6))
            ))
            tap(host::shoot)
            scanPress()
            isEnabled = false
        }
        controls.addView(shutter, FrameLayout.LayoutParams(dp(68), dp(68), Gravity.CENTER))
        if (pages.isNotEmpty()) {
            val image = ImageView(host).apply { scaleType = ImageView.ScaleType.FIT_CENTER }
            decode(pages.last(), image, true)
            val thumb = FrameLayout(host).apply {
                contentDescription = str(R.string.review_count,pages.size)
                background = GradientDrawable().apply {
                    setColor(0xff191c24.toInt())
                    cornerRadius = dp(10).toFloat()
                }
                clipToOutline = true
                addView(image)
                addView(label(pages.size.toString(),12,true,android.R.color.white).apply {
                    gravity = Gravity.CENTER
                    minimumWidth = dp(23)
                    minimumHeight = dp(21)
                    setPadding(dp(4),0,dp(4),0)
                    background = GradientDrawable().apply {
                        setColor(0xff1750be.toInt())
                        cornerRadius = dp(7).toFloat()
                    }
                },FrameLayout.LayoutParams(-2,-2,Gravity.BOTTOM or Gravity.END))
                tap { host.review(pages.lastIndex) }
            }
            destination = thumb
            updateThumb = { current ->
                thumb.contentDescription = str(R.string.review_count,current.size)
                decode(current.last(),image,true)
                (thumb.getChildAt(1) as TextView).text = current.size.toString()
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
            shutter.isEnabled = !host.capturing && status.type == androidx.camera.core.CameraState.Type.OPEN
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
                if (!host.hasWindowFocus()) return@tap
                val options = row()
                val popup = PopupWindow(options, -2, -2, true)
                popup.setBackgroundDrawable(GradientDrawable().apply {
                    setColor(0xE6323540.toInt())
                    cornerRadius = dp(26).toFloat()
                })
                popup.elevation = dp(5).toFloat()
                if (android.animation.ValueAnimator.areAnimatorsEnabled()) popup.animationStyle = R.style.ScanPopup
                popup.isOutsideTouchable = true
                icons.forEachIndexed { i, image ->
                    options.put(tool(image, names[i]) { choose(i); popup.dismiss() }.apply {
                        isSelected = selected == i
                        setColorFilter(if (isSelected) Color.YELLOW else Color.WHITE)
                    })
                }
                popup.showAsDropDown(flashButton, -dp(72), dp(8))
            }
        } else {
            flashButton.setOnClickListener { Toast.makeText(host, R.string.cam_no_flash, Toast.LENGTH_SHORT).show() }
            flashButton.alpha = 0.45f
        }
        val feedback = LensFeedback(host, stage, preview, camera, shot)
        val pinch = ScaleGestureDetector(host, object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScale(detector: ScaleGestureDetector): Boolean {
                feedback.hideMeter()
                val zoom = info.zoomState.value ?: return false
                control.setZoomRatio((zoom.zoomRatio * detector.scaleFactor).coerceIn(zoom.minZoomRatio, zoom.maxZoomRatio))
                return true
            }
        })
        val tapDetector = GestureDetector(host, object : GestureDetector.SimpleOnGestureListener() {
            override fun onDown(e: MotionEvent) = true
            override fun onSingleTapUp(e: MotionEvent): Boolean {
                if (pinch.isInProgress) return false
                val point = preview.meteringPointFactory.createPoint(e.x, e.y)
                val action = FocusMeteringAction.Builder(point, FocusMeteringAction.FLAG_AF or FocusMeteringAction.FLAG_AE or FocusMeteringAction.FLAG_AWB).build()
                if (info.isFocusMeteringSupported(action)) {
                    feedback.focus(e.x,e.y,action)
                }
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
