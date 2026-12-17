package com.intellectus.scwn

import android.graphics.Bitmap
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import android.graphics.drawable.GradientDrawable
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
    @Volatile private var revision = 0
    private var lastPreview: Bitmap? = null
    private val undo = button(R.drawable.edit_undo, R.string.crop_undo) { history.undo(); refresh() }
    private val redo = button(R.drawable.edit_redo, R.string.crop_redo) { history.redo(); refresh() }
    private val action = ui.caption(str(R.string.crop_review)).card(R.drawable.bg_action)
    private fun button(image: Int, title: Int, click: () -> Unit) =
        tool(image,str(title),action=click).apply { setColorFilter(Color.WHITE) }

    private fun notice(title: Int) = Toast.makeText(host,title,Toast.LENGTH_SHORT).show()
    private val tools = column()
    private val rotationPanel = column()
    private val toolbar = row()
    private var pending: PageEdit? = null

    fun cancelRotation(apply: Boolean = false): Boolean {
        if (pending == null) return false
        if (apply) pending?.let { history.apply(it) }
        pending = null
        photo.visibility = View.VISIBLE
        rotationPanel.removeAllViews()
        rotationPanel.visibility = View.GONE
        tools.visibility = View.VISIBLE
        revision++
        val previous = lastPreview
        if (!apply && preview && previous != null) photo.display(previous,history.edit,false)
        else refresh()
        return true
    }

    private fun rotate(quarterTurn: Boolean) {
        val source = original ?: return
        if (pending != null) return
        tools.visibility = View.GONE
        rotationPanel.visibility = View.VISIBLE
        val value = ui.caption("")
        val dial = SeekBar(host).apply {
            max = 359
            minimumHeight = dp(48)
            contentDescription = str(R.string.crop_angle)
        }
        val presets = row()
        var flat: Bitmap? = null
        fun showAngle(angle: Int) {
            val edit = history.edit.copy(angle=angle)
            pending = edit
            if (flat != null) value.text = str(R.string.angle_value,angle)
            for (i in 0 until presets.childCount) {
                val item = presets.getChildAt(i) as TextView
                item.isSelected = angle == i*90
                item.setTextColor(if (item.isSelected) Color.rgb(105,185,255) else Color.WHITE)
            }
            flat?.let { photo.display(it,edit,false,orient=true) }
        }
        val token = ++revision
        val crop = history.edit.copy(angle=0,flip=false)
        val confirm = ui.caption(str(android.R.string.ok)).card(R.drawable.bg_action).tap {
            cancelRotation(true)
        }
        confirm.isEnabled = false
        confirm.alpha = .35f
        photo.visibility = View.INVISIBLE
        value.setText(R.string.crop_loading)
        executor.execute {
            val base = runCatching { PageImage.rectify(source,crop) }.getOrNull()
            host.runOnUiThread {
                if (token != revision || photo.parent !== ui.root) return@runOnUiThread
                if (base == null) {
                    cancelRotation()
                    notice(R.string.cam_review_error)
                } else {
                    confirm.isEnabled = true
                    confirm.alpha = 1f
                    flat = base
                    showAngle(dial.progress)
                    photo.visibility = View.VISIBLE
                }
            }
        }
        for (angle in 0..270 step 90) {
            presets.put(ui.caption(str(R.string.angle_value,angle)).tap { dial.progress = angle },1f)
        }
        dial.progress = (history.edit.angle + 360 + if (quarterTurn) 90 else 0) % 360
        dial.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(bar: SeekBar, progress: Int, user: Boolean) = showAngle(progress)
            override fun onStartTrackingTouch(bar: SeekBar) {}
            override fun onStopTrackingTouch(bar: SeekBar) {}
        })
        rotationPanel.put(row().apply {
            put(value)
            put(dial,1f)
        })
        rotationPanel.put(presets)
        rotationPanel.put(row().apply {
            put(ui.caption(str(R.string.cam_keep)).tap { cancelRotation() },1f)
            put(confirm,1f)
        })
        showAngle(dial.progress)
    }

    private fun refresh() {
        val bitmap = original ?: return
        val edit = history.edit
        if (!history.save()) notice(R.string.cam_save_error)
        val token = ++revision
        for (i in 0 until toolbar.childCount) toolbar.getChildAt(i).isEnabled = true
        undo.isEnabled = history.canUndo
        redo.isEnabled = history.canRedo
        listOf(undo,redo).forEach { it.alpha = if (it.isEnabled) 1f else .35f }
        action.setText(if (preview) R.string.crop_edit else R.string.crop_review)
        lastPreview = null
        photo.visibility = View.VISIBLE
        action.isEnabled = true
        if (!preview) {
            photo.display(bitmap,edit,true)
            return
        }
        photo.visibility = View.INVISIBLE
        action.setText(R.string.crop_loading)
        action.isEnabled = false
        executor.execute {
            if (token != revision) return@execute
            val output = runCatching {
                val full = PageImage.read(page,4096) ?: bitmap
                PageImage.rectify(full,edit)
            }.getOrNull()
            host.runOnUiThread {
                if (token == revision && photo.parent === ui.root) {
                    photo.visibility = View.VISIBLE
                    action.setText(R.string.crop_edit)
                    action.isEnabled = true
                    lastPreview = output
                    if (output != null) photo.display(output,edit,false)
                    else { preview = false; notice(R.string.cam_review_error); refresh() }
                }
            }
        }
    }

    fun attach() {
        val root = ui.root
        root.put(row().apply {
            addView(Space(host),LinearLayout.LayoutParams(dp(96),0))
            put(ui.caption(str(R.string.cam_count,index+1,session.pages.size)),1f)
            put(button(R.drawable.edit_delete,R.string.crop_remove) {
                AlertDialog.Builder(host).setMessage(R.string.crop_confirm)
                    .setNegativeButton(R.string.cam_keep,null)
                    .setPositiveButton(R.string.crop_remove) { _, _ -> host.removePage(index) }.show()
            })
            put(button(R.drawable.edit_close,R.string.close,host::closeSession))
        })
        photo.contentDescription = str(R.string.crop_edit)
        root.addView(photo,LinearLayout.LayoutParams(-1,0,1f))
        val controls = toolbar
        controls.put(undo)
        controls.put(redo)
        controls.put(button(R.drawable.edit_auto,R.string.redetect) {
            preview = false
            if (detected == null) notice(R.string.adjust_crop)
            history.apply(history.edit.copy(quad=detected ?: wholePage))
            refresh()
        })
        controls.put(button(R.drawable.edit_whole,R.string.full_page) {
            preview = false
            history.apply(history.edit.copy(quad=wholePage))
            refresh()
        })
        controls.put(button(R.drawable.edit_rotate,R.string.crop_rotate) { rotate(true) })
        val mirror = button(R.drawable.edit_flip,R.string.crop_flip) {}
        mirror.tap {
            PopupMenu(host,mirror).apply {
                menu.add(0,1,0,R.string.flip_x)
                menu.add(0,2,1,R.string.flip_y)
                setOnMenuItemClickListener {
                    history.apply(history.edit.mirrored(it.itemId == 2))
                    refresh()
                    true
                }
                show()
            }
        }
        controls.put(mirror)
        controls.put(button(R.drawable.edit_adjust,R.string.crop_angle) { rotate(false) })
        for (i in 0 until controls.childCount) controls.getChildAt(i).isEnabled = false
        controls.gravity = Gravity.CENTER
        controls.setBackgroundColor(0xff10151d.toInt())
        tools.put(HorizontalScrollView(host).apply {
            isFillViewport = true
            addView(controls)
        })
        val strip = HorizontalScrollView(host)
        val thumbs = row()
        strip.addView(thumbs)
        session.pages.forEachIndexed { number, item ->
            val thumb = ImageView(host).apply {
                scaleType = ImageView.ScaleType.FIT_CENTER
                contentDescription = str(R.string.crop_page,number+1)
                isSelected = number == index
                background = GradientDrawable().apply {
                    cornerRadius = dp(7).toFloat()
                    setColor(0xff171b22.toInt())
                    if (number == index) setStroke(dp(2),Color.rgb(35,148,255))
                }
                setPadding(dp(3),dp(3),dp(3),dp(3))
                tap { if (number != index) host.review(number) }
            }
            thumbs.addView(thumb,LinearLayout.LayoutParams(dp(56),dp(64)).apply { marginEnd = dp(5) })
            if (number == index) ui.thumbnail(item,thumb) else thumb.post { if (photo.parent === root && !executor.isShutdown) ui.thumbnail(item,thumb) }
        }
        thumbs.put(button(R.drawable.add_page,R.string.cam_add) { host.review(-1) })
        strip.post { strip.scrollTo(index*dp(61)-strip.width/2+dp(28),0) }
        strip.setPadding(dp(6),dp(4),dp(6),dp(4))
        val short = resources.configuration.screenHeightDp < 460
        val footer = if (short) row().also { tools.put(it) } else tools
        footer.put(strip, if (short) 1f else 0f)
        if (session.offerBatch) {
            val prompt = row().apply { setBackgroundColor(0xff14243a.toInt()) }
            prompt.put(ui.caption(str(R.string.scan_all)).tap {
                if (session.chooseBatch(true)) host.review(-1) else notice(R.string.draft_error)
            },1f)
            prompt.put(button(R.drawable.edit_close,R.string.batch_dismiss) {
                if (session.chooseBatch(false)) {
                    for (i in 0 until prompt.childCount) prompt.getChildAt(i).isEnabled = false
                    val size = prompt.height
                    android.animation.ValueAnimator.ofInt(size,0).apply {
                        duration = 160
                        addUpdateListener { frame ->
                            val h = frame.animatedValue as Int
                            prompt.alpha = 1f-frame.animatedFraction
                            if (!short) {
                                prompt.layoutParams.height = h
                                prompt.requestLayout()
                            }
                            if (h == 0) prompt.visibility = View.GONE
                        }
                        start()
                    }
                } else notice(R.string.draft_error)
            })
            footer.put(prompt, if (short) 1f else 0f)
            prompt.alpha = 0f
            prompt.animate().alpha(1f).setDuration(150).start()
        }
        action.isEnabled = false
        footer.put(action.tap { preview = !preview; refresh() }, if (short) 1f else 0f)
        root.put(tools)
        root.put(rotationPanel.apply { visibility = View.GONE })
        executor.execute {
            val source = runCatching { PageImage.read(page,1600) }.getOrNull()
            val corners = source?.let { PageImage.detect(it) }
            host.runOnUiThread {
                if (photo.parent !== ui.root) return@runOnUiThread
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
