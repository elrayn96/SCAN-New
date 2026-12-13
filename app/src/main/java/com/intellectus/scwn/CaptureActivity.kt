@file:Suppress("DEPRECATION")
package com.intellectus.scwn

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.hardware.Camera
import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

/** The platform camera remains available from API 26 without a new runtime dependency. */
class CaptureActivity : AppCompatActivity(), SurfaceHolder.Callback {
    private var camera: Camera? = null
    private lateinit var preview: SurfaceView
    private lateinit var shutter: TextView
    private lateinit var controls: LinearLayout
    private var ready = false
    private var active = false
    private var busy = false
    private var zoomBase = 0
    private var factor = 1f
    private var asked = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.BLACK)
        }
        preview = SurfaceView(this)
        root.addView(preview, LinearLayout.LayoutParams(-1,0,1f))
        controls = LinearLayout(this)
        root.addView(HorizontalScrollView(this).apply { addView(controls) })
        with(CreateViews(this)) {
            shutter = primary(R.string.take_page) { shoot() }
            root.put(shutter)
            root.put(link(R.string.files_cancel) { finish() }.apply { setTextColor(Color.WHITE) })
        }
        setContentView(root)
        ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            v.setPadding(bars.left,bars.top,bars.right,bars.bottom)
            insets
        }
        preview.holder.addCallback(this)
        gestures()
        asked = savedInstanceState?.getBoolean("asked") == true
        if (!asked && !allowed()) {
            asked = true
            requestPermissions(arrayOf(Manifest.permission.CAMERA), 17)
        }
    }

    private fun allowed() = checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean("asked", asked)
        super.onSaveInstanceState(outState)
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (allowed()) start() else fail()
    }

    override fun onResume() { super.onResume(); active = true; start() }
    override fun onPause() { active = false; releaseCamera(); super.onPause() }
    override fun surfaceCreated(holder: SurfaceHolder) { ready = true; start() }
    override fun surfaceDestroyed(holder: SurfaceHolder) { ready = false; releaseCamera() }
    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) = Unit
    private fun releaseCamera() {
        val previous = camera
        camera = null
        runCatching { previous?.release() }
    }
    private fun fail() {
        releaseCamera()
        Toast.makeText(this, R.string.camera_error, Toast.LENGTH_LONG).show()
        finish()
    }

    @SuppressLint("MissingPermission")
    private fun start() {
        if (!ready || !active || busy || camera != null || !allowed()) return
        try {
            val info = Camera.CameraInfo()
            val id = (0 until Camera.getNumberOfCameras()).first {
                Camera.getCameraInfo(it, info)
                info.facing == Camera.CameraInfo.CAMERA_FACING_BACK
            }
            val cam = Camera.open(id)
            camera = cam
            val degrees = windowManager.defaultDisplay.rotation * 90
            val rotation = (info.orientation - degrees + 360) % 360
            cam.setDisplayOrientation(rotation)
            val p = cam.parameters
            val size = p.supportedPictureSizes.minByOrNull {
                kotlin.math.abs(it.width.toLong()*it.height - 5000000L)
            }!!
            p.setPictureSize(size.width, size.height)
            p.setRotation(rotation)
            p.jpegQuality = 92
            if (p.supportedFocusModes.orEmpty().contains(Camera.Parameters.FOCUS_MODE_CONTINUOUS_PICTURE))
                p.focusMode = Camera.Parameters.FOCUS_MODE_CONTINUOUS_PICTURE
            val modes = p.supportedFlashModes.orEmpty().filter { it in listOf("off","auto","on","torch") }
            if ("off" in modes) p.flashMode = "off"
            cam.parameters = p
            cam.setPreviewDisplay(preview.holder)
            cam.setErrorCallback { _, current -> if (camera === current) fail() }
            cam.startPreview()
            controls.removeAllViews()
            fun add(title: Int, action: () -> Unit) {
                controls.addView(Button(this).apply { setText(title); setOnClickListener { action() } })
            }
            modes.forEach { mode ->
                add(when (mode) {
                    "torch" -> R.string.torch
                    "auto" -> R.string.flash_auto
                    "on" -> R.string.flash_on
                    else -> R.string.flash_off
                }) { adjust { flashMode = mode } }
            }
            if (p.minExposureCompensation < p.maxExposureCompensation) {
                fun step(delta: Int) = adjust {
                    exposureCompensation = (exposureCompensation + delta)
                        .coerceIn(minExposureCompensation, maxExposureCompensation)
                }
                add(R.string.darker) { step(-1) }
                add(R.string.lighter) { step(1) }
            }
        } catch (_: Exception) { fail() }
    }

    private fun adjust(update: Camera.Parameters.() -> Unit) {
        val current = camera ?: return
        if (!busy) runCatching { current.parameters = current.parameters.apply(update) }
            .onFailure { Toast.makeText(this, R.string.unsupported_control, Toast.LENGTH_SHORT).show() }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun gestures() {
        val detectorZoom = ScaleGestureDetector(this, object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScaleBegin(detector: ScaleGestureDetector): Boolean {
                zoomBase = runCatching { camera?.parameters?.zoom }.getOrNull() ?: 0
                factor = 1f
                return true
            }
            override fun onScale(detector: ScaleGestureDetector): Boolean {
                factor *= detector.scaleFactor
                adjust { if (isZoomSupported) zoom = (zoomBase + (factor-1)*maxZoom).toInt().coerceIn(0,maxZoom) }
                return true
            }
        })
        preview.setOnClickListener {
            if (!busy) runCatching { camera?.autoFocus { _, cam -> runCatching { cam.cancelAutoFocus() } } }
        }
        preview.setOnTouchListener { _, event ->
            detectorZoom.onTouchEvent(event)
            event.pointerCount > 1
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        if (keyCode == KeyEvent.KEYCODE_VOLUME_UP || keyCode == KeyEvent.KEYCODE_VOLUME_DOWN) {
            if (event.repeatCount == 0) shoot()
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    private fun shoot() {
        val cam = camera ?: return
        if (busy) return
        busy = true
        shutter.isEnabled = false
        try {
            cam.takePicture(null, null, Camera.PictureCallback { bytes, _ ->
                val store = DocumentStore(applicationContext)
                val id = uniqueId()
                val weak = java.lang.ref.WeakReference(this)
                scanWorker.execute {
                    val ok = runCatching {
                        val file = store.source(id)
                        file.outputStream().use { it.write(bytes); it.fd.sync() }
                        PageEngine(store).render(ScanPage(id), 320).recycle()
                        store.save(store.load() + ScanPage(id))
                    }.isSuccess
                    weak.get()?.runOnUiThread {
                        val host = weak.get() ?: return@runOnUiThread
                        if (ok) { host.setResult(RESULT_OK, Intent()); host.finish() }
                        else host.fail()
                    }
                }
            })
        } catch (_: Exception) { fail() }
    }
}
