package com.intellectus.scwn

import android.app.Dialog
import android.graphics.Bitmap
import android.graphics.Color
import android.view.*
import android.widget.*
import androidx.appcompat.app.AlertDialog
import java.util.concurrent.ExecutorService

internal class ToneDialog(
    private val host: ScanActivity, private val session: CaptureSession, private val index: Int,
    private val source: Bitmap, private val worker: ExecutorService, private val done: () -> Unit
) : HomeViews(host) {
    private val dialog = Dialog(host,android.R.style.Theme_Material_NoActionBar)
    private val image = CropSurface(host) { }
    private val shot = session.pages[index]
    private val edit = session.history(shot).edit
    private val controls = resources.getStringArray(R.array.tone_controls)
    private val names = resources.getStringArray(R.array.tone_names)
    private val slider = SeekBar(host)
    private var values = edit.tone.args()+edit.curve
    private var parameter = 1
    private val level = text("")
    private val choices = row()
    @Volatile private var closed = false
    private var comparing = false
    private var current: Bitmap? = null
    private var before: Bitmap? = null
    @Volatile private var ticket = 0
    private var small: Bitmap? = null // Worker only
    private var base: Bitmap? = null

    private fun text(title: String) = label(title,14,true,android.R.color.white).apply {
        gravity = Gravity.CENTER
        setPadding(dp(8),0,dp(8),0)
    }
    private fun fail() = Toast.makeText(host,R.string.cam_review_error,Toast.LENGTH_SHORT).show()
    private fun update() {
        level.text = str(R.string.tone_level,controls[parameter-1],values[parameter])
        slider.contentDescription = level.text
        for (i in names.indices) {
            choices.getChildAt(i).apply {
                isSelected = i==values[0]
                setBackgroundColor(if (isSelected) 0xff154a78.toInt() else Color.TRANSPARENT)
            }
        }
        val token = ++ticket
        val curve = values[6]
        val tone = Tone(values[0],values[1],values[2],values[3],values[4],values[5])
        worker.execute {
            if (ticket!=token) return@execute
            val result = runCatching {
                val input = requireNotNull(small)
                val plain = requireNotNull(base)
                val processed = if (curve==0) PageImage.rectify(plain,PageEdit(tone=tone))
                    else PageImage.rectify(input,edit.copy(angle=0,flip=false,tone=tone,curve=curve))
                (if (curve==0) plain else PageImage.rectify(input,edit.copy(angle=0,flip=false,tone=Tone(),curve=curve))) to processed
            }.getOrNull()
            host.runOnUiThread {
                if (ticket!=token || !dialog.isShowing) return@runOnUiThread
                if (result==null) { fail(); return@runOnUiThread }
                before = result.first
                current = result.second
                if (!comparing) {
                    showImage(current)
                    if (android.animation.ValueAnimator.areAnimatorsEnabled() && image.alpha == 0f) image.animate().alpha(1f).setDuration(130).start()
                    else image.alpha=1f
                }
            }
        }
    }
    private fun showImage(bitmap: Bitmap?) {
        if (bitmap!=null) image.display(bitmap,edit,false,false,true)
    }
    private fun select(i: Int) {
        parameter=i
        slider.min=if (i==4 || i==5) 0 else -100
        slider.max=100
        slider.progress=values[i]
        update()
    }
    fun snapshot() = if (dialog.isShowing) values+parameter else null
    fun close() = dialog.dismiss()

    fun open(saved: IntArray? = null) {
        if (saved!=null && saved.size==8) {
            values=saved.copyOf(7)
            parameter=saved.last().coerceIn(1,6)
        }
        host.toneDialog=this
        val root = column().apply {
            setBackgroundColor(Color.BLACK)
            androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(this) { v,insets ->
                val safe = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars() or androidx.core.view.WindowInsetsCompat.Type.displayCutout())
                v.setPadding(safe.left,safe.top,safe.right,safe.bottom)
                insets
            }
        }
        val history = session.history(shot)
        fun command(iconId: Int, title: Int, enabled: Boolean = true, run: () -> Unit) =
            tool(iconId,str(title),action=run).apply {
                tooltipText=str(title)
                setColorFilter(Color.WHITE)
                isEnabled = enabled
                alpha = if (enabled) 1f else .35f
                scanPress()
            }
        fun navigate(forward: Boolean) {
            dialog.dismiss()
            if (forward) history.redo() else history.undo()
            done()
            ToneDialog(host,session,index,source,worker,done).open()
        }
        root.put(row().apply {
            put(command(R.drawable.edit_close,R.string.close) { host.closeSession() })
            put(command(R.drawable.edit_undo,R.string.crop_undo,history.canUndo) { navigate(false) })
            put(text(str(R.string.cam_count,index+1,session.pages.size)),1f)
            put(command(R.drawable.edit_redo,R.string.crop_redo,history.canRedo) { navigate(true) })
            if (!host.embedded) put(command(R.drawable.edit_delete,R.string.crop_remove) {
                AlertDialog.Builder(host).setMessage(R.string.crop_confirm)
                    .setNegativeButton(R.string.cam_keep,null)
                    .setPositiveButton(R.string.crop_remove) { _,_ ->
                        dialog.dismiss()
                        host.removePage(index)
                    }.show()
            })
        })
        dialog.setContentView(root)
        dialog.setOnDismissListener {
            closed = true
            ticket++
            if (host.toneDialog===this) host.toneDialog=null
        }
        image.contentDescription = str(R.string.tone_compare)
        image.alpha=0f
        image.tooltipText=str(R.string.tone_compare)
        image.setOnTouchListener { _,e ->
            comparing = e.actionMasked!=MotionEvent.ACTION_UP && e.actionMasked!=MotionEvent.ACTION_CANCEL
            showImage(if (comparing) before else current)
            true
        }
        // The same orientation matrix fits both compared images without cropping.
        root.addView(image,LinearLayout.LayoutParams(-1,0,1f))
        val icons = names.mapIndexed { i,name ->
            val icon = ImageView(host)
            choices.addView(column().apply {
                gravity = Gravity.CENTER
                addView(icon,dp(96),dp(70))
                put(text(name))
                tap { values[0]=i; update() }
            },LinearLayout.LayoutParams(dp(112),-2).apply { marginEnd=dp(6) })
            icon
        }
        root.put(HorizontalScrollView(host).apply { addView(choices) })
        root.put(row().apply {
            put(level.tap {
                AlertDialog.Builder(host).setItems(controls) { _,i -> select(i+1) }.show()
            })
            put(slider,1f)
        })
        slider.setOnSeekBarChangeListener(object: SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(bar: SeekBar, v: Int, user: Boolean) {
                if (user) { values[parameter]=v; update() }
            }
            override fun onStartTrackingTouch(bar: SeekBar) {}
            override fun onStopTrackingTouch(bar: SeekBar) {}
        })
        root.put(row().apply {
            gravity=Gravity.CENTER
            put(command(R.drawable.edit_close,R.string.cam_keep) { dialog.cancel() })
            put(command(R.drawable.tone_reset_icon,R.string.tone_reset) { values=Tone().args()+0; select(parameter) },gap=12)
            put(command(R.drawable.ic_settings,R.string.tone_default) { defaults() },gap=12)
            put(command(R.drawable.create_check,R.string.tone_apply) { scope() },gap=12)
        })
        dialog.show()
        worker.execute {
            runCatching {
                val ratio = minOf(1f,900f/maxOf(source.width,source.height))
                val input = Bitmap.createScaledBitmap(source,(source.width*ratio).toInt().coerceAtLeast(1),
                    (source.height*ratio).toInt().coerceAtLeast(1),true)
                small=input
                val plain = PageImage.rectify(input,edit.copy(angle=0,flip=false,tone=Tone(),curve=0))
                base=plain
                val factor = minOf(128f/plain.width,96f/plain.height)
                val mini = Bitmap.createScaledBitmap(plain,(plain.width*factor).toInt().coerceAtLeast(1),
                    (plain.height*factor).toInt().coerceAtLeast(1),true)
                icons.forEachIndexed { i,icon ->
                    if (closed) return@execute
                    val b=PageImage.rectify(mini,PageEdit(tone=Tone(i)))
                    host.runOnUiThread { if (dialog.isShowing) icon.setImageBitmap(b) }
                }
            }
        }
        select(parameter)
    }
    private fun defaults() {
        val mode = resources.getStringArray(R.array.cam_modes).getOrNull(shot.mode) ?: return
        val labels = arrayOf(str(R.string.tone_global),str(R.string.tone_for_mode,mode),str(R.string.tone_inherit))
        AlertDialog.Builder(host).setTitle(names[values[0]]).setItems(labels) { _,i ->
            val prefs = host.getSharedPreferences("filters",0).edit()
            when(i) {
                0 -> prefs.putInt("global",values[0])
                1 -> prefs.putInt(shot.mode.toString(),values[0])
                else -> prefs.remove(shot.mode.toString())
            }.apply()
        }.show()
    }
    private fun scope() {
        val pages=session.pages.indices
        if (pages.count()==1) { commit(listOf(index)); return }
        AlertDialog.Builder(host).setTitle(R.string.tone_scope).setItems(R.array.tone_scopes) { _,i ->
            when(i) {
                0 -> commit(listOf(index))
                2 -> commit(pages.toList())
                else -> {
                    val selected=BooleanArray(pages.count()) { it==index }
                    AlertDialog.Builder(host).setMultiChoiceItems(
                        pages.map { str(R.string.tone_page,it+1) }.toTypedArray(),selected
                    ) { _,n,on -> selected[n]=on }.setPositiveButton(R.string.tone_apply) { _,_ ->
                        val ids=pages.filter { selected[it] }
                        if (ids.isNotEmpty()) commit(ids)
                    }.setNegativeButton(R.string.cam_keep,null).show()
                }
            }
        }.show()
    }
    private fun commit(ids: List<Int>) {
        val tone=Tone(values[0],values[1],values[2],values[3],values[4],values[5])
        val missing=ids.map { session.pages[it] }.filter { !session.history(it).initialized }
        val token=++ticket
        dialog.setCancelable(false)
        dialog.setContentView(ProgressBar(host),ViewGroup.LayoutParams(dp(48),dp(48)))
        worker.execute {
            val initial=runCatching {
                missing.associateWith { page ->
                    PageEdit(PageImage.detect(requireNotNull(PageImage.read(page,1600))) ?: wholePage)
                }
            }.getOrNull()
            host.runOnUiThread {
                if (token!=ticket || !dialog.isShowing || host.isDestroyed) return@runOnUiThread
                dialog.dismiss()
                if (initial==null) { fail(); return@runOnUiThread }
                var ok=true
                ids.forEach { n ->
                    val page=session.pages[n]
                    val h=session.history(page)
                    initial[page]?.let { h.apply(it) }
                    h.apply(h.edit.copy(tone=tone,curve=if (n==index) values[6] else h.edit.curve))
                    if (!h.save()) ok=false
                }
                if (!ok) Toast.makeText(host,R.string.draft_error,Toast.LENGTH_LONG).show()
                done()
            }
        }
    }
}
