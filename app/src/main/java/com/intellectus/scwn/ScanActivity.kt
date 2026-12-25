package com.intellectus.scwn

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.media.ExifInterface
import android.media.MediaActionSound
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.util.LayoutDirection
import android.view.*
import android.widget.*
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.*
import androidx.camera.core.resolutionselector.ResolutionSelector
import android.util.Size
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.doOnPreDraw
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import java.io.File

internal class ScanState : ViewModel() {
    val gate = Stability()
    var busy = false
    var result: Boolean? = null
    var notifyResult: (() -> Unit)? = null
    lateinit var session: CaptureSession
    fun load(dir: File) {
        if (!::session.isInitialized) {
            val data = CaptureSession(dir)
            data.restore()
            session = data
        }
    }
}

class ScanActivity : AppCompatActivity() {
    internal val capturing get() = state.busy
    internal val scanAccent get() = intent.getIntExtra("scanAccent",getColor(R.color.accent))
    private val state by lazy { ViewModelProvider(this)[ScanState::class.java] }
    private val ui by lazy { ScanControls(this) }
    private val prefs by lazy { getSharedPreferences("camera", MODE_PRIVATE) }
    private val main by lazy { ContextCompat.getMainExecutor(this) }
    private val sound = MediaActionSound()
    private val worker = java.util.concurrent.Executors.newSingleThreadExecutor()
    private var watchedPreview: PreviewView? = null
    private var provider: ProcessCameraProvider? = null
    private var camera: Camera? = null
    private var capture: ImageCapture? = null
    internal var toneDialog: ToneDialog? = null
    internal var restoredTone: IntArray? = null
    internal var inReview = false
    internal fun selectedPage(number: Int) { reviewing = number }
    private var reviewing = -1
    private var generation = 0
    private var exitDialog: AlertDialog? = null
    private var ready = false
    private var recoveryChecked = false
    private var asking = false
    private var mode = 0
    private val permission = registerForActivityResult(ActivityResultContracts.RequestPermission()) {
        asking = false
        if (lifecycle.currentState.isAtLeast(androidx.lifecycle.Lifecycle.State.RESUMED)) render()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ScanTime.enabled = (applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0 && android.util.Log.isLoggable("ScanTiming",android.util.Log.DEBUG)
        val opening = ScanTime.start()
        enableEdgeToEdge()
        setContentView(ui.root)
        ui.root.postOnAnimation { ScanTime.end("cameraFrameCallback",opening) }
        ViewCompat.setOnApplyWindowInsetsListener(ui.root) { v, insets ->
            val safe = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            v.setPadding(safe.left, safe.top, safe.right, safe.bottom)
            insets
        }
        restoredTone = savedInstanceState?.getIntArray("tonePanel")
        inReview = savedInstanceState?.getBoolean("reviewMode") ?: false
        reviewing = savedInstanceState?.getInt("page", -1) ?: prefs.getInt("draftPage", -1)
        mode = savedInstanceState?.getInt("mode") ?: prefs.getInt("draftMode",0).coerceIn(resources.getStringArray(R.array.cam_modes).indices)
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (!ui.cancelRotation()) closeSession()
            }
        })
        if (reviewing < 0 && savedInstanceState == null && !permitted() && !getSharedPreferences("camera", MODE_PRIVATE).getBoolean("asked", false)) {
            prefs.edit().putBoolean("asked", true).apply()
            asking = true
            permission.launch(Manifest.permission.CAMERA)
        }
    }

    private fun permitted() = checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putIntArray("tonePanel",toneDialog?.snapshot() ?: restoredTone)
        outState.putBoolean("reviewMode",inReview)
        outState.putInt("page", reviewing)
        outState.putInt("mode", mode)
        super.onSaveInstanceState(outState)
    }

    override fun onResume() {
        super.onResume()
        state.notifyResult = ::receive
        if (!asking && toneDialog?.snapshot()==null) {
            if (state.result != null) receive() else render()
        }
    }

    private fun releaseCamera() {
        watchedPreview?.previewStreamState?.removeObservers(this)
        watchedPreview = null
        generation++
        camera?.cameraInfo?.cameraState?.removeObservers(this)
        camera?.cameraControl?.enableTorch(false)
        provider?.unbindAll()
        camera = null
        capture = null
    }

    override fun onPause() {
        state.notifyResult = null
        releaseCamera()
        super.onPause()
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        ui.cache.clear()
    }

    override fun onDestroy() {
        toneDialog?.close()
        worker.shutdownNow()
        sound.release()
        ui.dispose()
        super.onDestroy()
    }

    private fun render() {
        releaseCamera()
        ui.reset()
        try {
            state.load(File(noBackupFilesDir, "manual-camera"))
            ready = true
        } catch (error: java.io.IOException) {
            unavailable(error, R.string.cam_session_error)
            return
        }
        if (!recoveryChecked) {
            recoveryChecked = true
            val session = state.session
            worker.execute {
                val candidate = session.recoverable() ?: return@execute
                runOnUiThread {
                    if (isDestroyed || isFinishing || exitDialog!=null || state.busy || session.pages.isNotEmpty() || !lifecycle.currentState.isAtLeast(androidx.lifecycle.Lifecycle.State.RESUMED)) return@runOnUiThread
                    AlertDialog.Builder(this).setTitle(R.string.recover_scan)
                        .setNegativeButton(R.string.skip_recovery,null)
                        .setPositiveButton(R.string.recover_now) { _,_ ->
                            if (!state.busy && session.recover(candidate)) {
                                mode = session.pages.last().mode
                                review(session.pages.lastIndex)
                            } else Toast.makeText(this,R.string.cam_session_error,Toast.LENGTH_LONG).show()
                        }.show()
                }
            }
        }
        val pages = state.session.pages
        if (state.busy) {
            ui.root.addView(ui.caption(getString(R.string.cam_wait)))
            return
        }
        if (reviewing in pages.indices) {
            ui.review(state.session, reviewing)
            return
        }
        reviewing = -1
        if (!permitted()) {
            ui.error(getString(R.string.cam_permission), R.string.cam_settings) {
                startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
            }
            if (shouldShowRequestPermissionRationale(Manifest.permission.CAMERA)) {
                ui.root.addView(ui.caption(getString(R.string.cam_retry)).apply {
                    setOnClickListener { asking = true; permission.launch(Manifest.permission.CAMERA) }
                })
            }
            return
        }
        val token = generation
        val opening = ScanTime.start()
        val preview = PreviewView(this).apply { implementationMode = PreviewView.ImplementationMode.COMPATIBLE }
        ui.viewfinder(preview, pages, mode, prefs.getBoolean("sound", true),
            { mode = it }, { prefs.edit().putBoolean("sound", it).apply() })
        val future = try { ProcessCameraProvider.getInstance(this) } catch (e: RuntimeException) {
            unavailable(e)
            return
        }
        fun bindPreview() {
            if (token != generation) return
            future.addListener({
                if (token == generation) try {
                    val owner = future.get()
                    provider = owner
                    val rear = CameraSelector.DEFAULT_BACK_CAMERA
                    if (!owner.hasCamera(rear)) {
                        unavailable(IllegalStateException("No back camera"), R.string.cam_error)
                        return@addListener
                    }
                    val stream = Preview.Builder().build().also { it.setSurfaceProvider(preview.surfaceProvider) }
                    val request = prefs.getString("jpegSize","").orEmpty()
                    var sizes = emptyList<Size>()
                    val selector = ResolutionSelector.Builder().setResolutionFilter { available,_ ->
                        sizes = available.toList()
                        available.sortedBy { resolutionPriority(it.width,it.height,request) }
                    }.build()
                    val shot = ImageCapture.Builder()
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
                        .setResolutionSelector(selector).build()
                    val analysis = ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST).build()
                    // PreviewView may not yet expose a viewport. Match its FILL_CENTER
                    // geometry using the attached display, never a guessed rotation.
                    val display = preview.display
                    if (display == null || preview.width <= 0 || preview.height <= 0) {
                        unavailable(IllegalStateException("Preview ${preview.width}x${preview.height}, display=$display"))
                        return@addListener
                    }
                    val viewport = preview.viewPort ?: ViewPort.Builder(
                        android.util.Rational(preview.width, preview.height), display.rotation
                    ).setScaleType(ViewPort.FILL_CENTER)
                        .setLayoutDirection(
                            if (preview.layoutDirection == View.LAYOUT_DIRECTION_RTL) LayoutDirection.RTL
                            else LayoutDirection.LTR
                        ).build()
                    val group = UseCaseGroup.Builder().setViewPort(viewport)
                        .addUseCase(stream).addUseCase(shot).addUseCase(analysis).build()
                    val bound = try {
                        owner.bindToLifecycle(this, rear, group)
                    } catch (error: IllegalArgumentException) {
                        diagnostic("Analysis binding failed", error)
                        owner.unbindAll()
                        Toast.makeText(this, R.string.no_edges, Toast.LENGTH_LONG).show()
                        val manual = UseCaseGroup.Builder().setViewPort(viewport)
                            .addUseCase(stream).addUseCase(shot).build()
                        owner.bindToLifecycle(this, rear, manual)
                    }
                    if (owner.isBound(analysis)) analysis.setAnalyzer(worker,
                        LivePage(this, ui.stage, state.gate, { prefs.getInt("auto", -1) },
                            { generation == token && !state.busy && hasWindowFocus() }))
                    ScanTime.end("bind",opening)
                    var waiting=true
                    watchedPreview = preview
                    preview.previewStreamState.observe(this) {
                        if (waiting && token==generation && it==PreviewView.StreamState.STREAMING) {
                            waiting=false
                            ScanTime.end("previewStreaming",opening)
                        }
                    }
                    val actual = shot.resolutionInfo?.resolution
                    ui.resolution.isEnabled = actual!=null
                    if (actual!=null) {
                        configureSize(actual,sizes,request,token)
                    }
                    camera = bound
                    capture = shot
                    bound.cameraInfo.cameraState.observe(this) { status ->
                        if (token == generation && status.error != null && status.type != CameraState.Type.CLOSING) {
                            val failure = status.error ?: return@observe
                            val message = when (failure.code) {
                                CameraState.ERROR_CAMERA_IN_USE, CameraState.ERROR_MAX_CAMERAS_IN_USE -> R.string.cam_busy
                                else -> R.string.cam_error
                            }
                            unavailable(IllegalStateException("CameraState ${failure.code}", failure.cause), message)
                        }
                    }
                    if (token != generation) return@addListener
                    ui.connect(preview, bound, shot, prefs.getInt("flash", 0)) { flash ->
                        prefs.edit().putInt("flash", flash).apply()
                        bound.cameraControl.enableTorch(flash == 3)
                        shot.flashMode = when (flash) {
                            1 -> ImageCapture.FLASH_MODE_ON
                            2 -> ImageCapture.FLASH_MODE_AUTO
                            else -> ImageCapture.FLASH_MODE_OFF
                        }
                    }
                } catch (e: Exception) {
                    unavailable(e)
                }
            }, main)
        }
        preview.doOnPreDraw {
            if (token != generation) return@doOnPreDraw
            if (preview.width > 0 && preview.height > 0 && preview.isAttachedToWindow) {
                bindPreview()
            } else {
                // Allow one more layout for insets and weighted children, never a retry loop.
                preview.doOnPreDraw { bindPreview() }
                preview.requestLayout()
            }
        }
    }

    private fun configureSize(actual: Size, candidates: List<Size>, request: String, token: Int) {
        fun description(size: Size) = getString(R.string.resolution_size,size.width,size.height,
            megapixels(size.width,size.height))
        val options = (candidates + actual).distinct().filter { it.width>0 && it.height>0 }
            .sortedByDescending { it.width.toLong()*it.height }
        val control = ui.resolution
        control.text = getString(R.string.resolution_mp,megapixels(actual.width,actual.height))
        control.contentDescription = getString(R.string.resolution_label,description(actual))
        control.tooltipText = control.contentDescription
        if (request.isNotEmpty() && request!=actual.toString()) {
            Toast.makeText(this,getString(R.string.resolution_fallback,description(actual)),Toast.LENGTH_LONG).show()
            prefs.edit().remove("jpegSize").apply()
        }
        control.setOnClickListener {
            if (state.busy || token!=generation) return@setOnClickListener
            PopupMenu(this,control).apply {
                menu.add(0,0,0,R.string.resolution_auto)
                options.forEachIndexed { i,size ->
                    menu.add(0,i+1,i+1,description(size)).apply {
                        isCheckable=true
                        isChecked=size==actual
                    }
                }
                prefs.getString("lastJpeg",null)?.let { last ->
                    menu.add(getString(R.string.resolution_actual,last)).isEnabled=false
                }
                setOnMenuItemClickListener { item ->
                    if (!state.busy && token==generation) {
                        prefs.edit().putString("jpegSize",options.getOrNull(item.itemId-1)?.toString().orEmpty()).apply()
                        render()
                    }
                    true
                }
                show()
            }
        }
    }

    private fun diagnostic(message: String, error: Throwable) {
        if (applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE != 0) {
            android.util.Log.e("ScanCamera", message, error)
        }
    }

    private fun unavailable(error: Throwable, message: Int = R.string.cam_init_error) {
        diagnostic("Scan initialization failed", error)
        releaseCamera()
        ui.reset()
        ui.error(getString(if (message != R.string.cam_session_error && !permitted()) R.string.cam_permission else message), R.string.cam_retry, ::render)
    }

    internal fun removePage(index: Int) {
        val session = state.session
        if (!session.remove(index)) {
            Toast.makeText(this,R.string.cam_save_error,Toast.LENGTH_LONG).show()
            return
        }
        prefs.edit().remove("draftPage").remove("draftMode").apply()
        review(index.coerceAtMost(session.pages.lastIndex))
    }

    internal fun review(index: Int) {
        if (state.busy) return
        if (index < 0) inReview = false
        reviewing = index
        render()
    }

    private fun receive() {
        val success = state.result
        state.result = null
        if (success == true) {
            if (state.session.batch && capture != null) {
                ui.shutter.scanReveal()
                ui.updateCounter(state.session.pages)
                ui.shutter.isEnabled = true
                return
            }
            reviewing = if (state.session.batch) -1 else state.session.pages.lastIndex
        }
        else Toast.makeText(this, R.string.cam_save_error, Toast.LENGTH_LONG).show()
        render()
    }

    internal fun shoot() {
        val shot = capture ?: return
        if (state.busy || exitDialog != null || isFinishing || !lifecycle.currentState.isAtLeast(androidx.lifecycle.Lifecycle.State.RESUMED) || !permitted()) return
        if (camera?.cameraInfo?.cameraState?.value?.type != CameraState.Type.OPEN) return
        val model = state
        val selected = mode
        val file = try { model.session.reserve() } catch (_: java.io.IOException) {
            Toast.makeText(this, R.string.cam_save_error, Toast.LENGTH_LONG).show()
            return
        }
        model.gate.lock()
        if (prefs.getBoolean("buzz", false)) ui.shutter.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
        model.busy = true
        ui.shutter.isEnabled = false
        val started = ScanTime.start()
        fun complete(ok: Boolean) = main.execute {
            ScanTime.end("jpeg",started)
            if (!ok) { file.delete(); model.gate.retry() }
            model.busy = false
            model.result = ok
            model.notifyResult?.invoke()
        }
        try {
            shot.targetRotation = ui.root.display?.rotation ?: Surface.ROTATION_0
            if (prefs.getBoolean("sound", true)) sound.play(MediaActionSound.SHUTTER_CLICK)
            shot.takePicture(ImageCapture.OutputFileOptions.Builder(file).build(), java.util.concurrent.ForkJoinPool.commonPool(),
                object : ImageCapture.OnImageSavedCallback {
                    override fun onError(exception: ImageCaptureException) {
                        diagnostic("Capture failed", exception)
                        complete(false)
                    }
                    override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                        try {
                            val exif = ExifInterface(file.absolutePath)
                            val bounds = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds=true }
                            android.graphics.BitmapFactory.decodeFile(file.absolutePath,bounds)
                            val w=bounds.outWidth
                            val h=bounds.outHeight
                            if (w>0 && h>0) {
                                val actual=getString(R.string.resolution_size,w,h,megapixels(w,h))
                                prefs.edit().putString("lastJpeg",actual).apply()
                                if (ScanTime.enabled) android.util.Log.d("ScanTiming","jpeg=${w}x$h bytes=${file.length()}")
                            }
                            model.session.commit(file, selected, exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, 1))
                        } catch (error: Exception) {
                            diagnostic("Cannot commit capture", error)
                            complete(false)
                            return
                        }
                        complete(true)
                    }
                })
        } catch (_: RuntimeException) { complete(false) }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (capture != null && (event.keyCode == KeyEvent.KEYCODE_VOLUME_UP || event.keyCode == KeyEvent.KEYCODE_VOLUME_DOWN)) {
            if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) shoot()
            return true
        }
        return super.dispatchKeyEvent(event)
    }

    internal fun closeSession() {
        if (state.busy || exitDialog != null || isFinishing) return
        if (!ready || state.session.pages.isEmpty()) { finish(); return }
        with(ui) {
            val pages = state.session.pages
            val count = resources.getQuantityString(R.plurals.session_pages,pages.size,pages.size)
            val panel = column().apply {
                background = android.graphics.drawable.GradientDrawable().apply {
                    val tint = androidx.core.graphics.ColorUtils.blendARGB(getColor(R.color.surface),scanAccent,.055f)
                    setColor(androidx.core.graphics.ColorUtils.setAlphaComponent(tint,246))
                    setStroke(dp(1),androidx.core.graphics.ColorUtils.setAlphaComponent(scanAccent,45))
                    cornerRadius = dp(22).toFloat()
                }
                setPadding(dp(20), dp(20), dp(20), dp(12))
                gravity = Gravity.CENTER_HORIZONTAL
                val warning = ImageView(this@ScanActivity).apply {
                    setImageResource(R.drawable.scan_warning)
                    setPadding(dp(12),dp(12),dp(12),dp(12))
                    if (androidx.core.graphics.ColorUtils.calculateLuminance(getColor(R.color.surface))>.5)
                        setColorFilter(0xff925400.toInt())
                    background = android.graphics.drawable.GradientDrawable().apply {
                        shape = android.graphics.drawable.GradientDrawable.OVAL
                        setColor(0x24ffb638)
                    }
                    importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                }
                addView(warning,dp(50),dp(50))
                put(label(str(R.string.cam_close),19,true).apply { gravity = Gravity.CENTER },gap=12)
                put(label(str(R.string.draft_resume,count),14,false,R.color.muted).apply {
                    gravity = Gravity.CENTER
                },gap=6)
            }
            val dialog = AlertDialog.Builder(this@ScanActivity)
                .setView(ScrollView(this@ScanActivity).apply { addView(panel) }).create()
            exitDialog = dialog
            dialog.setOnDismissListener { exitDialog = null }
            dialog.setCanceledOnTouchOutside(true)
            fun choice(title: Int, tint: Int, action: () -> Unit): TextView {
                return label(str(title),16,true,tint).apply {
                    gravity = Gravity.CENTER
                    setPadding(dp(10),dp(9),dp(10),dp(9))
                    tap { if (dialog.isShowing && !isFinishing) action() }
                }
            }
            val save = choice(R.string.save_draft,R.color.surface) {
                val page = if (reviewing >= 0) reviewing else state.session.pages.lastIndex
                if (state.session.saveDraft() && prefs.edit().putInt("draftPage",page).putInt("draftMode",mode).commit()) {
                    dialog.dismiss()
                    finish()
                } else Toast.makeText(this@ScanActivity, R.string.draft_error, Toast.LENGTH_LONG).show()
            }
            save.setTextColor(if (androidx.core.graphics.ColorUtils.calculateContrast(android.graphics.Color.WHITE, scanAccent) >= 4.5) android.graphics.Color.WHITE else android.graphics.Color.BLACK)
            save.background = android.graphics.drawable.GradientDrawable().apply {
                setColor(scanAccent)
                cornerRadius = dp(15).toFloat()
            }
            fun decorate(view: TextView, icon: Int) {
                val mark = getDrawable(icon)?.mutate() ?: return
                mark.setTint(view.currentTextColor)
                mark.setBounds(0,0,dp(20),dp(20))
                view.compoundDrawablePadding = dp(6)
                view.setCompoundDrawablesRelative(mark,null,null,null)
            }
            decorate(save,R.drawable.edit_draft)
            panel.put(save,gap=14)
            val discard = choice(R.string.cam_discard,R.color.destructive_text) {
                if (state.session.discard()) {
                    prefs.edit().remove("draftPage").remove("draftMode").apply()
                    dialog.dismiss()
                    finish()
                } else Toast.makeText(this@ScanActivity, R.string.discard_error, Toast.LENGTH_LONG).show()
            }
            decorate(discard,R.drawable.edit_delete)
            val cancel = choice(R.string.cam_keep,R.color.ink) { dialog.cancel() }
            decorate(cancel,R.drawable.edit_close)
            discard.background = android.graphics.drawable.GradientDrawable().apply {
                cornerRadius = dp(12).toFloat()
                setStroke(dp(1),androidx.core.graphics.ColorUtils.setAlphaComponent(discard.currentTextColor,85))
            }
            cancel.background = android.graphics.drawable.GradientDrawable().apply {
                cornerRadius = dp(12).toFloat()
                setColor(androidx.core.graphics.ColorUtils.setAlphaComponent(cancel.currentTextColor,20))
            }
            panel.put(discard,gap=8)
            panel.put(cancel,gap=8)
            dialog.show()
            panel.scanReveal()
            dialog.window?.setLayout(minOf(dp(344),resources.displayMetrics.widthPixels-dp(40)),ViewGroup.LayoutParams.WRAP_CONTENT)
            dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
            dialog.window?.setDimAmount(.52f)
        }
    }
}
