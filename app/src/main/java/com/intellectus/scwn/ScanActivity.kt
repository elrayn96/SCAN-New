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
import androidx.core.graphics.ColorUtils
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.doOnPreDraw
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import java.io.File

internal class ScanState : ViewModel() {
    @Volatile var abort=false
    var importing=false
    var finishedImport=false
    var failures:List<Uri> = emptyList()
    var wasPdf=false
    var locked=false
    var addedAt=-1
    var progress:((Int,Int)->Unit)?=null
    var onImport:(()->Unit)?=null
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
    private var waiting=false
    private var initialPicker=false
    private var proposedName=""
    private val photos=registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.PickMultipleVisualMedia()) {
        receiveSources(it,false)
    }
    private val folder=registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()) { result ->
        val data=result.data
        proposedName=data?.getStringExtra("name") ?: proposedName
        if(data?.getBooleanExtra("destination",false)==true) {
            waiting=false
            if(result.resultCode==RESULT_OK) data.data?.let { exportTo(it,proposedName) }
        } else {
            val clip=data?.clipData
            receiveSources(if(result.resultCode==RESULT_OK && clip!=null)
                (0 until clip.itemCount).mapNotNull { clip.getItemAt(it).uri } else emptyList(),true)
        }
    }

    internal fun importSource(pdf:Boolean) {
        if(waiting || state.busy) return
        waiting=true
        if(pdf) folder.launch(Intent(this,ScanFolder::class.java))
        else photos.launch(androidx.activity.result.PickVisualMediaRequest(
            androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    private fun exportTo(parent:Uri,name:String) {
        val status=runCatching {
            state.load(File(noBackupFilesDir,"manual-camera"))
            PdfJob.submit(applicationContext,state.session,parent,"$name.pdf")
        }.getOrDefault(R.string.work_error)
        Toast.makeText(this,status,Toast.LENGTH_LONG).show()
    }

    private fun receiveSources(uris:List<Uri>,pdf:Boolean) {
        waiting=false
        if(uris.isEmpty()) {
            if(initialPicker) finish()
            return
        }
        initialPicker=false
        val model=state
        try { model.load(File(noBackupFilesDir,"manual-camera")) }
        catch(_:java.io.IOException) { Toast.makeText(this,R.string.work_error,Toast.LENGTH_LONG).show(); finish(); return }
        val session=model.session
        val from=session.pages.size
        val store=WorkStore(applicationContext)
        model.importing=true
        model.abort=false
        model.progress=null
        showImport()
        java.util.concurrent.ForkJoinPool.commonPool().execute {
            val failed=mutableListOf<Uri>()
            var locked=false
            for((i,uri) in uris.withIndex()) {
                if(model.abort) break
                try {
                    val key=store.copy(uri) { model.abort }
                    val src=store.file(key)
                    try {
                        val leaves=store.inspect(key)
                        require((leaves.first().kind==Origin.PDF)==pdf)
                        if(!model.abort) {
                            session.appendSource(src,leaves.first().exif,if(pdf) leaves.size else 0)
                            if(!pdf) leaves.first().edit?.let { edit ->
                                session.history(session.pages.last()).apply {
                                    apply(edit.copy(tone=Tone(getSharedPreferences("filters",0).let {
                                        it.getInt("0",it.getInt("global",0)).coerceIn(0,7)
                                    })))
                                    save()
                                }
                            }
                        }
                    } finally { src.delete() }
                } catch(e:Exception) {
                    if(e is SecurityException) locked=true
                    if(!model.abort) failed.add(uri)
                }
                main.execute { model.progress?.invoke(i+1,uris.size) }
            }
            main.execute {
                model.importing=false
                model.failures=failed
                model.locked=locked
                model.wasPdf=pdf
                model.addedAt=if(session.pages.size>from) from else -1
                model.finishedImport=true
                model.onImport?.invoke()
            }
        }
    }

    private fun showImport() {
        ui.reset()
        ui.root.addView(ui.caption(getString(R.string.work_import)))
        val bar=ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal)
        ui.root.addView(bar,LinearLayout.LayoutParams(-1,-2))
        ui.root.addView(ui.link(R.string.cam_keep) { state.abort=true })
        state.progress={ n,total -> bar.max=total; bar.progress=n }
    }

    private fun imported() {
        state.finishedImport=false
        state.progress=null
        val session=state.session
        val failed=state.failures
        if(state.addedAt>=0) {
            inReview=false
            reviewing=state.addedAt
            prefs.edit().putInt("draftPage",reviewing).apply()
        }
        fun resumeSession() {
            if(session.pages.isEmpty()) finish() else render()
        }
        if(failed.isEmpty()) resumeSession()
        else AlertDialog.Builder(this).setMessage(if(state.locked) getString(R.string.scan_protected)
                else getString(R.string.work_failed,failed.size))
            .setPositiveButton(R.string.cam_retry) { _,_->receiveSources(failed,state.wasPdf) }
            .setNegativeButton(R.string.work_continue) { _,_->resumeSession() }
            .setOnCancelListener { resumeSession() }.show()
    }

    private val bridgeId by lazy { intent.getStringExtra("bridge")?.takeIf { it.matches(Regex("[a-f0-9-]{36}")) } }
    internal val embedded get() = bridgeId != null
    internal fun acceptPage() {
        if (!state.busy && state.session.saveDraft()) {
            if (embedded) { setResult(RESULT_OK); finish() } else {
                waiting=true
                folder.launch(Intent(this,ScanFolder::class.java).putExtra("destination",true).putExtra("name",proposedName))
            }
        } else Toast.makeText(this,R.string.draft_error,Toast.LENGTH_LONG).show()
    }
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
    internal var restoredAngle: Int? = null
    internal var restoredTone: IntArray? = null
    internal var inReview = false
    internal fun selectedPage(number: Int) { reviewing = number }
    private var reviewing = -1
    private val rejectedSizes = mutableSetOf<String>()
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
        restoredAngle = savedInstanceState?.getInt("rotationPanel",-1)?.takeIf { it >= 0 }
        restoredTone = savedInstanceState?.getIntArray("tonePanel")
        inReview = savedInstanceState?.getBoolean("reviewMode") ?: false
        reviewing = savedInstanceState?.getInt("page", -1) ?: if (embedded) (if(intent.getBooleanExtra("edit",false)) 0 else -1) else prefs.getInt("draftPage", -1)
        mode = savedInstanceState?.getInt("mode") ?: if (embedded) 0 else prefs.getInt("draftMode",0).coerceIn(resources.getStringArray(R.array.cam_modes).indices)
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if(state.importing) state.abort=true
                else if(!ui.cancelRotation()) {
                    if(inReview && reviewing>=0) { inReview=false; render() } else closeSession()
                }
            }
        })
        waiting=savedInstanceState?.getBoolean("waiting") ?: false
        initialPicker=savedInstanceState?.getBoolean("initialPicker") ?: false
        proposedName=savedInstanceState?.getString("name").orEmpty()
        if(savedInstanceState==null && intent.hasExtra("import")) {
            initialPicker=true
            importSource(intent.getBooleanExtra("import",false))
            return
        }
        if (reviewing < 0 && savedInstanceState == null && !permitted() && !getSharedPreferences("camera", MODE_PRIVATE).getBoolean("asked", false)) {
            prefs.edit().putBoolean("asked", true).apply()
            asking = true
            permission.launch(Manifest.permission.CAMERA)
        }
    }

    private fun permitted() = checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("name",proposedName)
        outState.putBoolean("waiting",waiting)
        outState.putBoolean("initialPicker",initialPicker)
        outState.putInt("rotationPanel",ui.rotationAngle() ?: restoredAngle ?: -1)
        outState.putIntArray("tonePanel",toneDialog?.snapshot() ?: restoredTone)
        outState.putBoolean("reviewMode",inReview)
        outState.putInt("page", reviewing)
        outState.putInt("mode", mode)
        super.onSaveInstanceState(outState)
    }

    override fun onResume() {
        super.onResume()
        state.onImport=::imported
        if(waiting || isFinishing) return
        if(state.importing) { showImport(); return }
        if(state.finishedImport) { imported(); return }
        state.notifyResult = ::receive
        if (!asking && toneDialog?.snapshot()==null) {
            ui.rotationAngle()?.let { restoredAngle = it }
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
        ui.stopFlight()
        state.onImport=null
        state.progress=null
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
            state.load(File(noBackupFilesDir, bridgeId?.let { "bridge-$it" } ?: "manual-camera"))
            ready = true
        } catch (error: java.io.IOException) {
            unavailable(error, R.string.cam_session_error)
            return
        }
        if (!embedded && !recoveryChecked) {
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
                    val selector = ResolutionSelector.Builder()
                        .setAllowedResolutionMode(ResolutionSelector.PREFER_HIGHER_RESOLUTION_OVER_CAPTURE_RATE)
                        .setResolutionFilter { available,_ ->
                            sizes = available.toList()
                            available.sortedBy { resolutionPriority(it.width,it.height,request) }
                        }.build()
                    val shot = ImageCapture.Builder()
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
                        .setJpegQuality(100)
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
                        if (request.isNotEmpty()) {
                            rejectedSizes.add(request)
                            prefs.edit().remove("jpegSize").apply()
                            Toast.makeText(this,R.string.resolution_retry,Toast.LENGTH_LONG).show()
                            render()
                            return@addListener
                        }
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
                        configureSize(actual,sizes,request,token,bound.cameraInfo)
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

    @androidx.annotation.OptIn(markerClass = [androidx.camera.camera2.interop.ExperimentalCamera2Interop::class])
    private fun configureSize(actual: Size, candidates: List<Size>, request: String, token: Int, info: CameraInfo) {
        fun description(size: Size): String {
            val mp = megapixels(size.width, size.height)
            val nominal = when {
                mp >= 11.5 && mp < 12.5 -> 12
                mp >= 49.5 && mp < 50.5 -> 50
                else -> null
            }
            return if (nominal == null) getString(R.string.resolution_mp, mp)
            else getString(R.string.resolution_nominal_mp, nominal)
        }
        if (request.isNotEmpty() && request != actual.toString()) rejectedSizes.add(request)
        val groups = runCatching {
            val map = androidx.camera.camera2.interop.Camera2CameraInfo.from(info)
                .getCameraCharacteristic(android.hardware.camera2.CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP)
            val jpeg = android.graphics.ImageFormat.JPEG
            listOf(map?.getOutputSizes(jpeg),map?.getHighResolutionOutputSizes(jpeg))
                .map { sizes -> sizes.orEmpty().map { it.width to it.height } }
        }.getOrDefault(emptyList())
        val options = principalSizes(candidates.map { it.width to it.height }, groups, actual.width to actual.height)
            .map { Size(it.first,it.second) }.filter { it.toString() !in rejectedSizes }
        if (ScanTime.enabled) android.util.Log.d("ScanTiming","requested=$request negotiated=$actual")
        val control = ui.resolution
        control.text = if (request.isEmpty() || request!=actual.toString()) getString(R.string.resolution_auto) else description(actual)
        control.contentDescription = getString(R.string.resolution_label,description(actual))
        control.tooltipText = control.contentDescription
        if (request.isNotEmpty() && request!=actual.toString()) {
            Toast.makeText(this,getString(R.string.resolution_fallback,description(actual)),Toast.LENGTH_LONG).show()
            prefs.edit().remove("jpegSize").apply()
        }
        control.setOnClickListener {
            if (state.busy || token!=generation) return@setOnClickListener
            PopupMenu(this,control).apply {
                menu.add(0,0,0,R.string.resolution_auto).apply { isCheckable=true; isChecked=request.isEmpty() || request!=actual.toString() }
                options.forEachIndexed { i,size ->
                    menu.add(0,i+1,i+1,description(size)).apply {
                        isCheckable=true
                        isChecked=request==actual.toString() && size==actual
                    }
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
                ui.captureFeedback(state.session.pages.last())
                ui.shutter.isEnabled = camera?.cameraInfo?.cameraState?.value?.type == CameraState.Type.OPEN
                ui.shutter.alpha = 1f
                return
            }
            reviewing = if (state.session.batch) -1 else state.session.pages.lastIndex
        }
        else Toast.makeText(this, R.string.cam_save_error, Toast.LENGTH_LONG).show()
        render()
        if (success == true) ui.captureFeedback(state.session.pages.last())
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
        ui.shutter.alpha = .42f
        val started = ScanTime.start()
        val delivered = java.util.concurrent.atomic.AtomicBoolean()
        fun complete(ok: Boolean) = main.execute {
            if (!delivered.compareAndSet(false,true)) return@execute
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
                            ScanTime.end("requestToJpeg",started)
                            val exif = ScanTime.measure("exif") { ExifInterface(file.absolutePath) }
                            val bounds = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds=true }
                            android.graphics.BitmapFactory.decodeFile(file.absolutePath,bounds)
                            val w=bounds.outWidth
                            val h=bounds.outHeight
                            check(w>0 && h>0 && bounds.outMimeType=="image/jpeg")
                            if (ScanTime.enabled) {
                                android.util.Log.d("ScanTiming","jpeg=${w}x$h bytes=${file.length()}")
                            }
                            ScanTime.measure("persist") { model.session.commit(file, selected, exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, 1)) }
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
        if (embedded || !ready || state.session.pages.isEmpty()) { finish(); return }
        with(ui) {
            val accentBase = ColorUtils.setAlphaComponent(scanAccent, 255)
            val surface = ColorUtils.blendARGB(getColor(R.color.surface), accentBase, .065f)
            val ink = getColor(R.color.ink)
            var accent = accentBase
            // Keep the configured hue where possible, including pale custom accents.
            for (step in 1..10) {
                if (ColorUtils.calculateContrast(accent, surface) >= 4.5) break
                accent = ColorUtils.blendARGB(accentBase, ink, step / 10f)
            }
            val panel = column().apply {
                background = android.graphics.drawable.GradientDrawable().apply {
                    setColor(surface)
                    cornerRadius = dp(24).toFloat()
                }
                setPadding(dp(24), dp(16), dp(24), dp(6))
                put(label(str(R.string.cam_close), 20).apply {
                    gravity = Gravity.START
                    setPadding(0, 0, 0, dp(6))
                })
            }
            val dialog = AlertDialog.Builder(this@ScanActivity)
                .setView(ScrollView(this@ScanActivity).apply { addView(panel) }).create()
            exitDialog = dialog
            dialog.setOnDismissListener { exitDialog = null }
            dialog.setCanceledOnTouchOutside(true)
            fun choice(title: Int, tint: Int, action: () -> Unit): TextView {
                return label(str(title), 15, color = tint).apply {
                    gravity = Gravity.START or Gravity.CENTER_VERTICAL
                    setPadding(0, dp(6), 0, dp(6))
                    tap { if (dialog.isShowing && !isFinishing) action() }
                }
            }
            val save = choice(R.string.save_draft, R.color.ink) {
                val page = if (reviewing >= 0) reviewing else state.session.pages.lastIndex
                if (state.session.saveDraft() && prefs.edit().putInt("draftPage",page).putInt("draftMode",mode).commit()) {
                    dialog.dismiss()
                    finish()
                } else Toast.makeText(this@ScanActivity, R.string.draft_error, Toast.LENGTH_LONG).show()
            }
            fun decorate(view: TextView, icon: Int, tint: Int) {
                val mark = getDrawable(icon)?.mutate() ?: return
                mark.setTint(tint)
                mark.setBounds(0, 0, dp(24), dp(24))
                view.compoundDrawablePadding = dp(16)
                view.setCompoundDrawablesRelative(mark, null, null, null)
            }
            decorate(save, R.drawable.scan_exit_draft, accent)
            panel.put(save)
            val discard = choice(R.string.cam_discard,R.color.destructive_text) {
                if (state.session.discard()) {
                    prefs.edit().remove("draftPage").remove("draftMode").apply()
                    dialog.dismiss()
                    finish()
                } else Toast.makeText(this@ScanActivity, R.string.discard_error, Toast.LENGTH_LONG).show()
            }
            decorate(discard, R.drawable.scan_exit_leave, discard.currentTextColor)
            panel.put(discard)
            panel.addView(View(this@ScanActivity).apply {
                setBackgroundColor(ColorUtils.setAlphaComponent(ink, 40))
            }, ViewGroup.LayoutParams.MATCH_PARENT, dp(1))
            val cancel = choice(R.string.cam_keep, R.color.ink) { dialog.cancel() }.apply {
                gravity = Gravity.END or Gravity.CENTER_VERTICAL
                setTextColor(accent)
            }
            panel.put(cancel)
            dialog.show()
            panel.scanReveal()
            dialog.window?.setLayout(minOf(dp(344), (resources.displayMetrics.widthPixels * .835f).toInt()),ViewGroup.LayoutParams.WRAP_CONTENT)
            dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
            dialog.window?.setDimAmount(.52f)
        }
    }
}
