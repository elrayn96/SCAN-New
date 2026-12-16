package com.intellectus.scwn

import android.graphics.Bitmap
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import java.util.concurrent.ExecutorService

internal class CropEditor(
    private val host: ScanActivity, private val session: CaptureSession, private val index: Int,
    private val ui: ScanControls, private val executor: ExecutorService
) : HomeViews(host) {
    private val page = session.pages[index]
    private val history = session.history(page)
    private val photo = CropSurface(host) { next -> history.apply(next); refresh() }
    private var original: Bitmap? = null
    private var detected: List<Float>? = null
    private var preview = false
    private var revision = 0
    private val undo = button(R.drawable.edit_undo, R.string.crop_undo) { history.undo(); refresh() }
    private val redo = button(R.drawable.edit_redo, R.string.crop_redo) { history.redo(); refresh() }
    private val action = ui.caption(str(R.string.crop_review)).card(R.drawable.bg_action)
    private fun button(image: Int, title: Int, click: () -> Unit) =
        tool(image,str(title),action=click).apply { setColorFilter(Color.WHITE) }

    private fun notice(title: Int) = Toast.makeText(host,title,Toast.LENGTH_SHORT).show()
    private fun refresh() {
        val bitmap = original ?: return
        val edit = history.edit
        if (!history.save()) notice(R.string.cam_save_error)
        val token = ++revision
        photo.rotation = 0f
        undo.isEnabled = history.canUndo
        redo.isEnabled = history.canRedo
        listOf(undo,redo).forEach { it.alpha = if (it.isEnabled) 1f else .35f }
        action.setText(if (preview) R.string.crop_edit else R.string.crop_review)
        if (!preview) {
            photo.display(bitmap,edit,true)
            return
        }
        photo.display(bitmap,edit,false)
        executor.execute {
            val output = runCatching {
                val full = PageImage.read(page,4096) ?: bitmap
                PageImage.rectify(full,edit)
            }.getOrNull()
            host.runOnUiThread {
                if (token == revision && photo.parent != null) {
                    if (output != null) photo.display(output,edit,false)
                    else { preview = false; notice(R.string.cam_review_error); refresh() }
                }
            }
        }
    }

    fun attach() {
        val root = ui.root
        root.put(row().apply {
            put(button(R.drawable.home_back, R.string.back_home) { host.review(-1) })
            put(ui.caption(str(R.string.cam_count,index+1,session.pages.size)),1f)
            put(button(R.drawable.edit_delete,R.string.crop_remove) {
                AlertDialog.Builder(host).setMessage(R.string.crop_confirm)
                    .setNegativeButton(R.string.cam_keep,null)
                    .setPositiveButton(R.string.crop_remove) { _, _ -> host.removePage(index) }.show()
            })
            put(button(R.drawable.ic_close,R.string.close,host::closeSession))
        })
        photo.contentDescription = str(R.string.crop_edit)
        root.addView(photo,LinearLayout.LayoutParams(-1,0,1f))
        val controls = row()
        controls.put(undo)
        controls.put(redo)
        controls.put(button(R.drawable.home_scan,R.string.redetect) {
            preview = false
            if (detected == null) notice(R.string.adjust_crop)
            history.apply(history.edit.copy(quad=detected ?: wholePage))
            refresh()
        })
        controls.put(button(R.drawable.home_doc,R.string.full_page) {
            preview = false
            history.apply(history.edit.copy(quad=wholePage))
            refresh()
        })
        controls.put(button(R.drawable.edit_rotate,R.string.crop_rotate) {
            history.apply(history.edit.copy(angle=(history.edit.angle+90)%360))
            preview = true
            refresh()
        })
        controls.put(button(R.drawable.edit_flip,R.string.crop_flip) {
            history.apply(history.edit.copy(flip = !history.edit.flip))
            preview = true
            refresh()
        })
        controls.put(button(R.drawable.home_filters,R.string.crop_angle) {
            val angle = SeekBar(host).apply {
                max = 360
                progress = (history.edit.angle + 540) % 360
                contentDescription = str(R.string.crop_angle)
            }
            val dialog = AlertDialog.Builder(host).setView(angle)
                .setPositiveButton(android.R.string.ok) { _, _ ->
                    history.apply(history.edit.copy(angle=angle.progress-180))
                    preview = true
                    refresh()
                }.setNegativeButton(android.R.string.cancel,null).show()
            angle.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(v: SeekBar, value: Int, user: Boolean) {
                    dialog.setTitle("${value-180}°")
                    photo.rotation = (value-180-(if (preview) history.edit.angle else 0)).toFloat()
                }
                override fun onStartTrackingTouch(v: SeekBar) {}
                override fun onStopTrackingTouch(v: SeekBar) {}
            })
            dialog.setOnDismissListener { photo.rotation = 0f }
        })
        root.put(HorizontalScrollView(host).apply { addView(controls) })
        val strip = HorizontalScrollView(host)
        val thumbs = row()
        strip.addView(thumbs)
        session.pages.forEachIndexed { number, item ->
            val thumb = ImageView(host).apply {
                scaleType = ImageView.ScaleType.CENTER_CROP
                contentDescription = str(R.string.crop_page,number+1)
                isSelected = number == index
                if (isSelected) setBackgroundColor(context.getColor(R.color.accent))
                setPadding(dp(3),dp(3),dp(3),dp(3))
                tap { host.review(number) }
            }
            thumbs.addView(thumb,LinearLayout.LayoutParams(dp(56),dp(64)))
            ui.thumbnail(item,thumb)
        }
        thumbs.put(button(R.drawable.add_page,R.string.cam_add) { host.review(-1) })
        strip.post { strip.scrollTo(index*dp(56)-strip.width/2+dp(28),0) }
        root.put(strip)
        if (session.offerBatch) {
            val prompt = row()
            prompt.put(ui.caption(str(R.string.scan_all)).tap {
                session.chooseBatch(true)
                host.review(-1)
            },1f)
            prompt.put(button(R.drawable.ic_close,R.string.close) {
                session.chooseBatch(false)
                prompt.isVisible = false
            })
            root.put(prompt)
        }
        action.isEnabled = false
        root.put(action.tap { preview = !preview; refresh() })
        executor.execute {
            val source = runCatching { PageImage.read(page,1600) }.getOrNull()
            val corners = source?.let { PageImage.detect(it) }
            host.runOnUiThread {
                if (photo.parent == null) return@runOnUiThread
                if (source == null) { notice(R.string.cam_review_error); return@runOnUiThread }
                original = source
                detected = corners
                if (!history.initialized) {
                    history.apply(PageEdit(corners ?: wholePage))
                    if (corners == null) notice(R.string.adjust_crop)
                }
                action.isEnabled = true
                refresh()
            }
        }
    }
}
