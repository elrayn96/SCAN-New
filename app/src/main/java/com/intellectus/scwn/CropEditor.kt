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
    private val host: ScanActivity, private val session: CaptureSession, private var index: Int,
    private val ui: ScanControls, private val executor: ExecutorService
) : HomeViews(host) {
    private val cache = ui.cache
    private val preferences = host.getSharedPreferences("filters",0)
    private fun initialTone(shot: Shot) = if(shot.pdfPage!=null) Tone() else Tone(preferences.getInt(shot.mode.toString(),preferences.getInt("global",0)).coerceIn(0,7))
    private val reviewSize = maxOf(resources.displayMetrics.widthPixels,resources.displayMetrics.heightPixels)
        .coerceIn(1200,1600)
    private var page = session.pages[index]
    private val persisted = mutableMapOf<Shot,PageEdit>()
    private var history = session.history(page)
    private val photo = CropSurface(host) { next -> history.apply(next); refresh() }
    private var original: Bitmap? = null
    private val detecting = ProgressBar(host).apply {
        id = R.id.scan_detect_progress
        visibility = View.GONE
        contentDescription = str(R.string.redetect)
    }
    private fun redetect() {
        val input = original ?: return
        if (detecting.visibility == View.VISIBLE) return
        val token = ++revision
        val selected = page
        detecting.visibility = View.VISIBLE
        executor.execute {
            val result = runCatching {
                val uncropped = PageImage.read(selected,2048) ?: input
                PageImage.detect(uncropped,512) ?: PageImage.detect(uncropped,288)
            }.getOrNull()
            host.runOnUiThread {
                if (token != revision || page != selected || stage.parent !== ui.root || host.isDestroyed) return@runOnUiThread
                detecting.visibility = View.GONE
                preview = false
                if (result == null) notice(R.string.adjust_crop)
                else history.apply(history.edit.copy(quad=result))
                refresh()
            }
        }
    }
    private var invitation:View?=null
    private var preview = host.inReview
    private val counter = ui.caption(str(R.string.cam_count,index+1,session.pages.size))
    private val carousel = ReviewStrip(host, ::zoomDetail) { step -> switchTo(index+step) }
    private val strip = HorizontalScrollView(host)
    private val thumbs = row()
    @Volatile private var revision = 0
    private var lastPreview: Bitmap? = null
    private val undo = button(R.drawable.edit_undo, R.string.crop_undo) { navigateHistory(false) }
    private val redo = button(R.drawable.edit_redo, R.string.crop_redo) { navigateHistory(true) }
    private val action = ui.caption(str(R.string.crop_review)).card(R.drawable.bg_action)
    private fun button(image: Int, title: Int, click: () -> Unit) =
        tool(image,str(title),action=click).apply { setColorFilter(Color.WHITE); scanPress() }

    private fun notice(title: Int) = Toast.makeText(host,title,Toast.LENGTH_SHORT).show()
    private val tools = column()
    private val rotationPanel = column()
    private val stage = FrameLayout(host)
    private val historyBar = row()
    private val toolbar = row()
    private lateinit var reviewBack: View
    private var cropControls: List<View> = emptyList()
    private var reviewControls: List<View> = emptyList()
    private var pending: PageEdit? = null
    fun rotationAngle() = pending?.angle

    fun cancelRotation(apply: Boolean = false): Boolean {
        if (pending == null) return false
        if (apply) pending?.let { history.apply(it) }
        pending = null
        historyBar.visibility = View.VISIBLE
        redo.visibility = View.VISIBLE
        photo.visibility = View.VISIBLE
        rotationPanel.removeAllViews()
        rotationPanel.visibility = View.GONE
        tools.visibility = View.VISIBLE
        revision++
        val previous = lastPreview
        if (!apply && preview && previous != null) {
            photo.visibility = View.GONE
            carousel.visibility = View.VISIBLE
        }
        else refresh()
        return true
    }

    private fun navigateHistory(forward: Boolean) {
        val reopen = cancelRotation()
        if (forward) history.redo() else history.undo()
        refresh()
        if (reopen) rotate()
    }

    private fun rotate(restored: Int? = null) {
        detecting.visibility = View.GONE
        val source = original ?: return
        if (pending != null) return
        carousel.visibility = View.GONE
        tools.visibility = View.GONE
        rotationPanel.visibility = View.VISIBLE
        rotationPanel.scanReveal()
        val value = ui.caption("")
        historyBar.visibility = View.VISIBLE
        revision++
        val token = revision
        var corrected: Bitmap? = null
        val geometry = history.edit.copy(angle=0,flip=false)
        val initial = degrees(restored ?: history.edit.angle)
        fun showAngle(angle: Int) {
            if (revision != token) return
            val edit = history.edit.copy(angle=angle)
            pending = edit
            value.text = str(R.string.angle_value,angle)
            corrected?.let { photo.display(it,edit,false,false,true) }
        }
        val confirm = ui.caption(str(android.R.string.ok)).card(R.drawable.bg_action).tap {
            cancelRotation(true)
        }
        photo.visibility = View.INVISIBLE
        (photo.layoutParams as FrameLayout.LayoutParams).also { it.topMargin = dp(48); photo.layoutParams = it }
        val ruler = AngleRuler(host,initial,::showAngle)
        rotationPanel.put(row().apply {
            gravity = Gravity.CENTER
            put(button(R.drawable.scan_left, R.string.turn_left) { ruler.turn(-90) })
            put(value)
            put(button(R.drawable.scan_right, R.string.turn_right) { ruler.turn(90) })
        })
        rotationPanel.put(ruler)
        rotationPanel.put(row().apply {
            put(ui.caption(str(R.string.cam_keep)).tap { cancelRotation() },1f)
            put(confirm,1f)
        })
        showAngle(initial)
        executor.execute {
            val result = runCatching { PageImage.rectify(source,geometry) }.getOrNull()
            host.runOnUiThread {
                if (revision != token || stage.parent !== ui.root) return@runOnUiThread
                if (result == null) { cancelRotation(); notice(R.string.cam_review_error) }
                else {
                    corrected = result
                    photo.visibility = View.VISIBLE
                    showAngle(requireNotNull(pending).angle)
                }
            }
        }
    }

    private fun refresh() {
        detecting.visibility = View.GONE
        val bitmap = original ?: return
        val edit = history.edit
        if (persisted[page] != edit) {
            if (history.save()) persisted[page] = edit else notice(R.string.cam_save_error)
        }
        val token = ++revision
        val activeThumb = thumbs.getChildAt(index) as ImageView
        activeThumb.tag = null
        val editedPage = page
        executor.execute {
            if (token != revision) return@execute
            val small = runCatching { cache.rendered(editedPage,edit,180) { requireNotNull(cache.read(editedPage,180)) } }.getOrNull()
            if (small != null) host.runOnUiThread {
                if (stage.parent === ui.root && session.history(editedPage).edit == edit &&
                    (editedPage == page || thumbs.indexOfChild(activeThumb) in window))
                    activeThumb.setImageBitmap(small)
            }
        }
        for (i in 0 until toolbar.childCount) toolbar.getChildAt(i).isEnabled = true
        undo.isEnabled = history.canUndo
        redo.isEnabled = history.canRedo
        listOf(undo,redo).forEach { it.alpha = if (it.isEnabled) 1f else .35f }
        action.setText(if (!preview) R.string.crop_review else if (host.embedded) R.string.tone_apply else R.string.pdf_finalize)
        cropControls.forEach { it.visibility = if (preview) View.GONE else View.VISIBLE }
        reviewControls.forEach { it.visibility = if (preview) View.VISIBLE else View.GONE }
        reviewBack.visibility = if (preview) View.VISIBLE else View.INVISIBLE
        bookVisibility()
        invitation?.visibility=if(preview) View.GONE else View.VISIBLE
        host.inReview = preview
        if (!preview || carousel.visibility != View.VISIBLE) {
            carousel.visibility = View.GONE
            carousel.clear()
        }
        lastPreview = null
        photo.visibility = View.VISIBLE
        action.isEnabled = true
        if (!preview) {
            (photo.layoutParams as FrameLayout.LayoutParams).also { it.topMargin = dp(48); photo.layoutParams = it }
            photo.display(bitmap,edit,true)
            return
        }
        photo.visibility = if (carousel.visibility == View.VISIBLE) View.GONE else View.INVISIBLE
        action.setText(R.string.crop_loading)
        action.isEnabled = false
        val selected = page
        executor.execute {
            if (token != revision) return@execute
            val output = runCatching {
                cache.rendered(selected,edit,reviewSize) {
                    bitmap
                }
            }.getOrNull()
            host.runOnUiThread {
                if (token == revision && stage.parent === ui.root) {
                    photo.visibility = View.VISIBLE
                    action.setText(if (host.embedded) R.string.tone_apply else R.string.pdf_finalize)
                    action.isEnabled = true
                    lastPreview = output
                    if (output != null) {
                        photo.visibility = View.GONE
                        carousel.visibility = View.VISIBLE
                        carousel.bind(0,output)
                        carousel.contentDescription = counter.text
                        neighbours(token)
                    }
                    else { preview = false; notice(R.string.cam_review_error); refresh() }
                }
            }
        }
    }

    private fun openTone(saved: IntArray?) {
        if (detecting.visibility == View.VISIBLE) {
            detecting.visibility = View.GONE
            refresh()
        }
        original?.let { input ->
            ToneDialog(host,session,index,input,executor) {
                preview = true
                window = IntRange.EMPTY
                visibleThumbs()
                refresh()
            }.open(saved)
        }
    }

    fun attach() {
        val root = ui.root
        root.put(row().apply {
            reviewBack = button(R.drawable.home_back, R.string.crop_edit) {
                preview = false
                refresh()
            }.apply { visibility = if (preview) View.VISIBLE else View.INVISIBLE }
            put(reviewBack)
            if (!host.embedded) addView(Space(host),dp(48),1)
            put(counter,1f)
            if (!host.embedded) put(button(R.drawable.edit_delete,R.string.crop_remove) {
                AlertDialog.Builder(host).setMessage(R.string.crop_confirm)
                    .setNegativeButton(R.string.cam_keep,null)
                    .setPositiveButton(R.string.crop_remove) { _, _ -> host.removePage(index) }.show()
            })
            put(button(R.drawable.edit_close,R.string.close,host::closeSession))
        })
        photo.contentDescription = str(R.string.crop_edit)
        stage.addView(photo)
        stage.addView(carousel)
        historyBar.apply {
            background = GradientDrawable().apply {
                setColor(0xe01a2432.toInt())
                cornerRadius = dp(24).toFloat()
            }
            gravity = Gravity.CENTER
            put(undo)
            addView(View(host).apply { setBackgroundColor(0x44ffffff) },dp(1),dp(20))
            put(redo)
        }
        stage.addView(historyBar,FrameLayout.LayoutParams(-2,-2,Gravity.TOP or Gravity.CENTER_HORIZONTAL))
        root.addView(stage,LinearLayout.LayoutParams(-1,0,1f))
        carousel.visibility = View.GONE
        val controls = toolbar
        undo.isEnabled = false
        redo.isEnabled = false
        stage.addView(detecting, FrameLayout.LayoutParams(dp(40),dp(40),Gravity.CENTER))
        val auto = button(R.drawable.edit_auto,R.string.redetect,::redetect)
        controls.put(auto)
        auto.visibility = if (preview) View.GONE else View.VISIBLE
        val whole = button(R.drawable.edit_whole,R.string.full_page) {
            preview = false
            history.apply(history.edit.copy(quad=wholePage))
            refresh()
        }
        controls.put(whole)
        whole.visibility = auto.visibility
        cropControls = listOf(auto, whole)
        val rotation = button(R.drawable.edit_rotate,R.string.crop_rotate) { rotate() }
        val filters = button(R.drawable.edit_filters,R.string.tone_title) { openTone(null) }
        val arrange=button(R.drawable.scan_reorder,R.string.scan_reorder) {
            SessionGrid(host,session,ui.cache,executor,page).show()
        }
        lateinit var importButton:View
        importButton=button(R.drawable.action_import,R.string.import_action) {
            importChoices(importButton) { host.importSource(it==Creation.PDF) }
        }
        reviewControls = if(host.embedded) listOf(rotation,filters) else listOf(rotation,filters,arrange,importButton)
        reviewControls.forEach { controls.put(it); it.visibility = if (preview) View.VISIBLE else View.GONE }
        val split = button(R.drawable.edit_book,R.string.book_split) {
            AlertDialog.Builder(host).setMessage(R.string.book_confirm)
                .setNegativeButton(R.string.cam_keep,null)
                .setPositiveButton(R.string.book_split) { _,_ ->
                    if (session.splitBook(index)) host.review(index) else notice(R.string.cam_save_error)
                }.show()
        }
        controls.put(split)
        fun showBook() { split.visibility = if (!preview && page.mode==9) View.VISIBLE else View.GONE }
        showBook()
        bookVisibility = ::showBook
        for (i in 0 until controls.childCount) controls.getChildAt(i).isEnabled = false
        controls.gravity = Gravity.CENTER
        controls.setBackgroundColor(0xff10151d.toInt())
        tools.put(HorizontalScrollView(host).apply {
            isFillViewport = true
            addView(controls)
        })
        strip.addView(thumbs)
        session.pages.forEachIndexed { number, _ ->
            val thumb = object : androidx.appcompat.widget.AppCompatImageView(host) {
                private val numberText = (number+1).toString()
                private val pen = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                    textSize = dp(11).toFloat()
                    textAlign = android.graphics.Paint.Align.CENTER
                }
                override fun onDraw(canvas: android.graphics.Canvas) {
                    super.onDraw(canvas)
                    val unit = resources.displayMetrics.density
                    val right = width-5*unit
                    pen.color = if (isSelected) 0xff005fb8.toInt() else 0xdc111922.toInt()
                    canvas.drawRoundRect(5*unit,height-21*unit,right,height-5*unit,5*unit,5*unit,pen)
                    pen.color = Color.WHITE
                    canvas.drawText(numberText,(right+5*unit)/2,height-10*unit,pen)
                }
            }.apply {
                scaleType = ImageView.ScaleType.FIT_CENTER
                contentDescription = str(R.string.crop_page,number+1)
                isSelected = number == index
                background = GradientDrawable().apply {
                    cornerRadius = dp(7).toFloat()
                    setColor(0xff171b22.toInt())
                    if (number == index) setStroke(dp(2),Color.rgb(35,148,255))
                }
                setPadding(dp(4),dp(4),dp(4),dp(23))
                tap { if (number != index) switchTo(number) }
            }
            thumbs.addView(thumb,LinearLayout.LayoutParams(dp(72),dp(94)).apply { marginEnd = dp(5) })

        }
        if (!host.embedded) thumbs.put(button(R.drawable.add_page,R.string.cam_add) { host.review(-1) }.apply {
            background = GradientDrawable().apply {
                setStroke(dp(1),0xff8493a9.toInt(),dp(4).toFloat(),dp(3).toFloat())
                cornerRadius = dp(8).toFloat()
            }
        })
        strip.post { strip.scrollTo(index*dp(77)-strip.width/2+dp(36),0) }
        strip.setPadding(dp(6),dp(4),dp(6),dp(4))
        val short = resources.configuration.screenHeightDp < 460
        val footer = if (short) row().also { tools.put(it) } else tools
        footer.put(strip, if (short) 1f else 0f)
        if (session.offerBatch || session.batch) {
            val invite = row()
            invitation=invite
            invite.visibility=if(preview) View.GONE else View.VISIBLE
            fun decide(enable: Boolean) {
                if (!session.chooseBatch(enable)) notice(R.string.draft_error)
                else if (enable) host.review(-1)
                else { invite.visibility = View.GONE; invitation=null }
            }
            invite.apply {
                gravity = Gravity.CENTER
                setBackgroundColor(0xff122338.toInt())
                put(ui.caption(str(if (session.batch) R.string.scan_all else R.string.batch_hint)),1f)
                put(ui.caption(str(if (session.batch) R.string.batch_off else R.string.batch_on)).apply {
                    setTextColor(0xff87caff.toInt())
                    setPadding(dp(8),0,dp(8),0)
                    tap { decide(!session.batch) }
                    scanPress()
                })
                if (!session.batch) put(button(R.drawable.edit_close,R.string.close) { decide(false) })
            }
            if (short) tools.put(invite) else footer.put(invite)
            invite.scanReveal()
        }
        action.isEnabled = false
        footer.put(action.tap {
            if (preview) host.acceptPage()
            else { preview = true; refresh() }
        }, if (short) 1f else 0f)
        root.put(tools)
        root.put(rotationPanel.apply { visibility = View.GONE })
        loadPage()
        strip.setOnScrollChangeListener { _, _, _, _, _ -> visibleThumbs() }
        strip.post { visibleThumbs() }
    }

    private var bookVisibility: () -> Unit = {}
    private var window = IntRange.EMPTY
    fun captureTarget(shot: Shot): View? = if (shot == page) thumbs.getChildAt(index) else null

    private fun visibleThumbs() {
        if (stage.parent !== ui.root || executor.isShutdown || strip.width<=0) return
        val pitch = dp(72)+dp(5)
        val next = (strip.scrollX/pitch-1).coerceAtLeast(0)..
            ((strip.scrollX+strip.width)/pitch+1).coerceAtMost(session.pages.lastIndex)
        if (next == window) return
        for (i in window) if (i !in next && i!=index) {
            val thumb = thumbs.getChildAt(i) as ImageView
            thumb.tag = null
            thumb.setImageDrawable(null)
        }
        for (i in next) if (i !in window && i!=index) {
            ui.thumbnail(session.pages[i],thumbs.getChildAt(i) as ImageView)
        }
        window = next
    }

    private fun zoomDetail() {
        val token = revision
        val shot = page
        val edit = history.edit
        val size = if (Runtime.getRuntime().maxMemory() < 256L*1024*1024) 2048 else 3072
        executor.execute {
            if (token != revision) return@execute
            val detail = runCatching {
                cache.rendered(shot,edit,size) { requireNotNull(PageImage.read(shot,size)) }
            }.getOrNull() ?: return@execute
            host.runOnUiThread {
                if (token == revision && preview && carousel.isAttachedToWindow) carousel.bind(0,detail)
            }
        }
    }

    private fun neighbours(token: Int) {
        for (offset in listOf(-1,1,-2,2)) {
            val shot = session.pages.getOrNull(index+offset) ?: continue
            val saved = session.history(shot).let { if (it.initialized) it.edit else null }
            executor.execute {
                if (token != revision) return@execute
                val reduced = runCatching {
                    val edit = saved ?: if(shot.pdfPage!=null) PageEdit() else PageEdit(cache.detect(shot,cache.read(shot,1600) ?: return@execute) ?: wholePage,tone=initialTone(shot))
                    val size = if (kotlin.math.abs(offset)==2) 480 else reviewSize
                    cache.rendered(shot,edit,size) { requireNotNull(cache.read(shot,size)) }
                }.getOrNull()
                host.runOnUiThread {
                    if (reduced != null && token == revision && stage.parent === ui.root) carousel.bind(offset,reduced)
                }
            }
        }
    }

    private fun switchTo(number: Int) {
        if (number !in session.pages.indices || number == index) return
        val side = number-index
        if (index !in window) (thumbs.getChildAt(index) as ImageView).setImageDrawable(null)
        index = number
        host.selectedPage(number)
        counter.text = str(R.string.cam_count,index+1,session.pages.size)
        page = session.pages[number]
        bookVisibility()
        history = session.history(page)
        original = null
        lastPreview = null
        if (preview) carousel.advance(side) else carousel.clear()
        carousel.contentDescription = counter.text
        photo.visibility = if (preview) View.GONE else View.INVISIBLE
        for (i in session.pages.indices) {
            val item = thumbs.getChildAt(i)
            item.isSelected = i==number
            if (i==number) item.scanReveal()
            (item.background as GradientDrawable).setStroke(if (i==number) dp(2) else 0,Color.rgb(35,148,255))
        }
        strip.smoothScrollTo(index*dp(77)-strip.width/2+dp(36),0)
        action.isEnabled = false
        undo.isEnabled = false
        redo.isEnabled = false
        for (i in 0 until toolbar.childCount) toolbar.getChildAt(i).isEnabled = false
        loadPage()
    }

    private fun loadPage() {
        detecting.visibility = View.GONE
        val needsProposal = !history.initialized && page.pdfPage==null
        val token = ++revision
        val selected = page
        executor.execute {
            if (token != revision) return@execute
            val source = runCatching { cache.read(selected,1600) }.getOrNull()
            val corners = if (needsProposal) source?.let { cache.detect(selected,it) } else null
            host.runOnUiThread {
                if (token != revision || stage.parent !== ui.root) return@runOnUiThread
                if (source == null) {
                    action.isEnabled=true
                    action.setText(R.string.cam_retry)
                    action.setOnClickListener {
                        action.isEnabled=false
                        loadPage()
                    }
                    notice(R.string.cam_review_error)
                    return@runOnUiThread
                }
                action.setOnClickListener {
                    if(preview) host.acceptPage() else { preview=true; refresh() }
                }
                original = source
                if (!history.initialized) {
                    history.apply(PageEdit(corners ?: wholePage,tone=initialTone(selected)))
                    if (corners == null && selected.pdfPage==null) notice(R.string.adjust_crop)
                }
                action.isEnabled = true
                refresh()
                host.restoredAngle?.let {
                    host.restoredAngle = null
                    rotate(it)
                }
                host.restoredTone?.let {
                    host.restoredTone = null
                    openTone(it)
                }
            }
        }
    }
}
