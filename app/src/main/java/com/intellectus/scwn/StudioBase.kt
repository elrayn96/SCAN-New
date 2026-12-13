package com.intellectus.scwn

import android.content.Intent
import android.graphics.*
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.io.InterruptedIOException
import java.util.concurrent.atomic.AtomicBoolean

internal class CropImage(context: android.content.Context, val bitmap: Bitmap) : View(context) {
    private val rect = RectF()
    private val pen = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.CYAN
        strokeWidth = 3 * resources.displayMetrics.density
    }
    var points = fullPage
        set(value) { field = value; invalidate() }
    private var handle = -1
    private fun x(i: Int) = rect.left + points[i].x * rect.width()
    private fun y(i: Int) = rect.top + points[i].y * rect.height()

    override fun onDraw(canvas: Canvas) {
        val pad = 12f * resources.displayMetrics.density
        val scale = minOf((width-2*pad)/bitmap.width, (height-2*pad)/bitmap.height)
        if (scale <= 0) return
        val dx = (width-bitmap.width*scale)/2
        val dy = (height-bitmap.height*scale)/2
        rect.set(dx,dy,width-dx,height-dy)
        canvas.drawBitmap(bitmap, null, rect, null)
        for (i in 0..3) {
            canvas.drawLine(x(i),y(i),x((i+1)%4),y((i+1)%4),pen)
            canvas.drawCircle(x(i),y(i),pen.strokeWidth*3,pen)
        }
    }

    override fun performClick(): Boolean { super.performClick(); return true }
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (rect.isEmpty) return false
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                handle = (0..3).minByOrNull { kotlin.math.hypot(event.x-x(it), event.y-y(it)) } ?: 0
                parent.requestDisallowInterceptTouchEvent(true)
            }
            MotionEvent.ACTION_MOVE -> if (handle >= 0) {
                val next = points.toMutableList()
                next[handle] = Corner(((event.x-rect.left)/rect.width()).coerceIn(0f,1f),
                    ((event.y-rect.top)/rect.height()).coerceIn(0f,1f))
                if (validQuad(next)) points = next
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                handle = -1
                parent.requestDisallowInterceptTouchEvent(false)
                if (event.actionMasked == MotionEvent.ACTION_UP) performClick()
            }
        }
        return true
    }
}

internal abstract class StudioBase : AppCompatActivity() {
    val store by lazy { DocumentStore(applicationContext) }
    val ui by lazy { CreateViews(this) }
    val prefs get() = store.prefs
    val body by lazy { ui.column() }
    private val stopped = AtomicBoolean()
    var busy = false
    private var pendingExport: String? = null
    private val treePicker = registerForActivityResult(ActivityResultContracts.OpenDocumentTree()) { tree ->
        val id = pendingExport
        pendingExport = null
        if (tree != null) {
            try {
                store.grant(tree)
                if (id != null) publish(id) else redraw()
            } catch (_: Exception) { notice(R.string.folder_failed) }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pendingExport = savedInstanceState?.getString("pendingExport")
    }

    fun setup() {
        with(ui) {
            val outer = ScrollView(this@StudioBase).apply {
                setBackgroundResource(R.drawable.bg_canvas)
                addView(body)
            }
            body.setPadding(dp(16),dp(12),dp(16),dp(24))
            setContentView(outer)
            inset(outer)
        }
    }

    fun inset(root: View) {
        ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
            val safe = insets.getInsets(WindowInsetsCompat.Type.systemBars() or
                WindowInsetsCompat.Type.displayCutout() or WindowInsetsCompat.Type.ime())
            v.setPadding(safe.left,safe.top,safe.right,safe.bottom)
            insets
        }
    }

    abstract fun redraw()
    fun notice(message: Int) = messageBox(getString(message))
    fun messageBox(text: String) {
        if (!isFinishing && !isDestroyed) AlertDialog.Builder(this).setTitle(R.string.app_name)
            .setMessage(text).setPositiveButton(R.string.close,null).show()
    }

    fun confirm(title: Int, message: String, yes: () -> Unit) {
        AlertDialog.Builder(this).setTitle(title).setMessage(message)
            .setNegativeButton(R.string.files_cancel,null)
            .setPositiveButton(R.string.confirm_demo) { _, _ -> yes() }.show()
    }

    fun chooseFolder(id: String? = null) {
        pendingExport = id
        val initial = android.provider.DocumentsContract.buildDocumentUri(
            "com.android.externalstorage.documents", "primary:Documents")
        try { treePicker.launch(initial) } catch (_: Exception) { notice(R.string.folder_failed) }
    }

    fun publish(id: String) {
        val repo = store
        if (prefs.getString("tree",null) == null) {
            confirm(R.string.export_folder,getString(R.string.folder_advice)) { chooseFolder(id) }
            return
        }
        job(R.string.export_folder, { cancel ->
            repo.publish(repo.list().first { it.id == id }, cancel)
        }, { confirm(R.string.export_folder,getString(R.string.folder_failed)) { chooseFolder(id) } }) {
            redraw()
            messageBox(getString(R.string.verified_copy,it))
        }
    }

    fun send(doc: StoredPdf, open: Boolean = false) {
        val uri = store.uri(doc)
        val intent = if (open) Intent(Intent.ACTION_VIEW).setDataAndType(uri,"application/pdf")
            else Intent(Intent.ACTION_SEND).setType("application/pdf").putExtra(Intent.EXTRA_STREAM,uri)
        intent.clipData = android.content.ClipData.newRawUri("PDF",uri)
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        try { startActivity(Intent.createChooser(intent,null)) }
        catch (_: Exception) { notice(R.string.no_handler) }
    }

    fun <T> job(title: Int, work: (() -> Boolean) -> T, failure: ((Throwable) -> Unit)? = null,
                done: (T) -> Unit) {
        if (busy) return
        busy = true
        stopped.set(false)
        val dialog = AlertDialog.Builder(this).setTitle(title).setView(ProgressBar(this))
            .setCancelable(false).setNegativeButton(R.string.files_cancel,null).show()
        progressDialog = dialog
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setOnClickListener { stopped.set(true) }
        val stop = stopped
        val completion: (Result<T>) -> Unit = complete@ { outcome ->
            if (isFinishing || isDestroyed) return@complete
            callback = null
            busy = false
            dialog.dismiss()
            progressDialog = null
            outcome.fold(done) { error ->
                if (error is InterruptedIOException) notice(R.string.stopped_job)
                else if (failure != null) failure(error)
                else notice(if (error is SecurityException) R.string.protected_input else R.string.job_error)
            }
        }
        callback = completion
        val weak = java.lang.ref.WeakReference(completion)
        scanWorker.execute {
            val outcome = runCatching { work { stop.get() } }
            android.os.Handler(android.os.Looper.getMainLooper()).post { weak.get()?.invoke(outcome) }
        }
    }

    private var progressDialog: AlertDialog? = null
    private var callback: Any? = null
    override fun onDestroy() {
        stopped.set(true)
        callback = null
        progressDialog?.dismiss()
        super.onDestroy()
    }
    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("pendingExport",pendingExport)
        super.onSaveInstanceState(outState)
    }
}
