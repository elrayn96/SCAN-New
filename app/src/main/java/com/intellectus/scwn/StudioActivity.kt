package com.intellectus.scwn

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import java.io.InterruptedIOException
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

internal class StudioActivity : StudioBase() {
    private var history = PageHistory(emptyList())
    private var current = 0
    private val pages get() = history.pages
    private var generation = 0
    private var mode = ""
    private var awaitingRestore: (() -> Unit)? = null
    private fun whenReady(action: () -> Unit) {
        if (busy) awaitingRestore = action else action()
    }
    private var imageChoice = 0
    private val imagePicker = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val uri = result.data?.data
        if (result.resultCode == RESULT_OK && uri != null) whenReady {
            val repo = store
            val index = current
            val snapshot = pages
            val archive = imageChoice >= 3
            val format = ImageOutput.entries[imageChoice % 3]
            val edge = OutputOptions(0,0,prefs.getInt("quality",2),0,false).edge
            job(R.string.export_images, { stop ->
                val saved = repo.load()
                check(saved.isNotEmpty() && saved == snapshot)
                repo.saveImages(uri,if (archive) saved else listOf(saved[index]),format,archive,edge,stop)
            }) { notice(R.string.images_written) }
        }
    }

    private fun exportImages() {
        AlertDialog.Builder(this).setTitle(R.string.export_images).setItems(R.array.image_outputs) { _, i ->
            imageChoice = i
            val format = ImageOutput.entries[i%3]
            val mime = if (i>=3) "application/zip" else format.mime
            val ext = if (i>=3) "zip" else format.extension
            val target = Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                .setType(mime).putExtra(Intent.EXTRA_TITLE,"SCAN-${System.currentTimeMillis()}.$ext")
            try { imagePicker.launch(target) } catch (_: Exception) { notice(R.string.no_handler) }
        }.show()
    }
    private val camera = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (it.resultCode == RESULT_OK) whenReady { reload(true) }
    }
    private val picker = registerForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        if (uris.isNotEmpty()) whenReady { accept(uris) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setup()
        mode = savedInstanceState?.getString("mode") ?: intent.getStringExtra("mode").orEmpty()
        imageChoice = savedInstanceState?.getInt("imageChoice") ?: 0
        current = savedInstanceState?.getInt("page") ?: 0
        reload(false, savedInstanceState == null)
    }

    private fun reload(last: Boolean, launch: Boolean = false) {
        val repo = store
        job(R.string.editor, { repo.load() }) { restored ->
            if (last) history.change(restored) else history = PageHistory(restored)
            if (last) current = pages.lastIndex
            redraw()
            val pending = awaitingRestore
            awaitingRestore = null
            if (pending != null) pending() else if (launch) {
                @Suppress("DEPRECATION")
                val streams = intent.getParcelableArrayListExtra<Uri>("input")
                val id = intent.getStringExtra("privatePdf")
                if (id != null) appendPrivateCopy(id)
                else if (!streams.isNullOrEmpty()) accept(streams)
                else when (mode) {
                    "SCAN" -> capture()
                    "BLANK" -> add(listOf(ScanPage("blank")))
                    "PDF","JOIN","IMAGES" -> pick(mode)
                }
            }
        }
    }

    private fun appendPrivateCopy(id: String) {
        val repo = store
        val prior = pages
        job(R.string.edit_copy,{ stop ->
            val file = repo.list().single { it.id == id }.file
            val copy = repo.source(uniqueId())
            try {
                file.inputStream().use { input ->
                    copy.outputStream().use { output ->
                        val buffer = ByteArray(65536)
                        while (true) {
                            if (stop()) throw InterruptedIOException()
                            val n = input.read(buffer)
                            if (n < 0) break
                            output.write(buffer,0,n)
                        }
                        output.fd.sync()
                    }
                }
                val added = List(pageCount(copy)) { ScanPage(copy.name,it) }
                if (stop()) throw InterruptedIOException()
                repo.save(prior + added)
                added
            } catch (failure: Throwable) {
                copy.delete()
                throw failure
            }
        }) { add(it,false) }
    }

    private fun capture() = camera.launch(Intent(this, CaptureActivity::class.java))

    private fun pick(type: String) {
        mode = type
        try { picker.launch(arrayOf(if (type == "IMAGES") "image/*" else "application/pdf")) }
        catch (_: Exception) { notice(R.string.no_handler) }
    }

    private fun accept(uris: List<Uri>) {
        if (mode == "JOIN") confirm(R.string.join_docs,getString(R.string.raster_warning)) {
            importFiles(uris, true)
        } else importFiles(uris, false)
    }

    private fun importFiles(uris: List<Uri>, flatten: Boolean) {
        val repo = store
        val pdf = mode != "IMAGES"
        val original = pages
        job(R.string.import_files, { cancel ->
            val added = mutableListOf<ScanPage>()
            val engine = PageEngine(repo)
            val saved = mutableListOf<StoredPdf>()
            val owned = mutableListOf<java.io.File>()
            try {
                for (uri in uris) {
                    if (cancel()) throw InterruptedIOException()
                    val file = repo.stage(uri,pdf,cancel)
                    owned.add(file)
                    if (pdf) {
                        val count = pageCount(file)
                        if (flatten) {
                            for (i in 0 until count) added.add(ScanPage(file.name,i))
                        } else {
                            val name = "PDF-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"))
                            saved.add(repo.commit(file,name,count))
                        }
                    } else {
                        val page = ScanPage(file.name)
                        engine.render(page,400).recycle()
                        added.add(page)
                    }
                }
                if (cancel()) throw InterruptedIOException()
                if (added.isNotEmpty()) repo.save(original + added)
                owned.clear()
                added to saved
            } finally { owned.forEach { it.delete() } }
        }) { (added,saved) ->
            if (saved.isNotEmpty()) {
                Toast.makeText(this,getString(R.string.imported_count,saved.size),Toast.LENGTH_LONG).show()
                finish()
            } else add(added, false)
        }
    }

    private fun add(items: List<ScanPage>, persist: Boolean = true) {
        current = pages.size
        history.change(pages + items)
        if (persist) checkpoint() else redraw()
    }

    private fun checkpoint() {
        val snapshot = pages
        val repo = store
        val weak = java.lang.ref.WeakReference(this)
        scanWorker.execute {
            if (runCatching { repo.save(snapshot) }.isFailure) {
                weak.get()?.runOnUiThread { weak.get()?.notice(R.string.save_error) }
            }
        }
        redraw()
    }

    private fun edit(page: ScanPage) {
        history.change(pages.toMutableList().apply { set(current,page) })
        checkpoint()
    }

    private fun move(delta: Int) {
        val next = current + delta
        if (next !in pages.indices) return
        history.move(current,next)
        current = next
        checkpoint()
    }

    private fun tools(vararg commands: Pair<Int, () -> Unit>) = with(ui) {
        val strip = row()
        commands.forEach { (title, action) ->
            val iconId = when (title) {
                R.string.files_delete -> R.drawable.files_delete
                R.string.rotate_page -> R.drawable.studio_rotate
                R.string.move_left -> R.drawable.home_back
                R.string.move_right -> R.drawable.home_next
                else -> null
            }
            val command = if (iconId == null) link(title,action) else tool(iconId,str(title),action=action)
            strip.put(command.card(),gap = 5)
        }
        body.put(HorizontalScrollView(this@StudioActivity).apply { addView(strip) }, gap = 8)
    }

    override fun redraw() {
        val token = ++generation
        body.removeAllViews()
        current = current.coerceIn(0,maxOf(0,pages.lastIndex))
        with(ui) {
            body.put(row().apply {
                put(tool(R.drawable.home_back,str(R.string.back_home)) { finish() })
                put(label(str(R.string.editor),21,true),1f)
                put(tool(R.drawable.studio_undo,str(R.string.undo_edit)) {
                    history.undo(); checkpoint()
                }.apply { isEnabled = history.canUndo; alpha = if (isEnabled) 1f else 0.3f })
                put(tool(R.drawable.studio_redo,str(R.string.redo_edit)) {
                    history.redo(); checkpoint()
                }.apply { isEnabled = history.canRedo; alpha = if (isEnabled) 1f else 0.3f })
            })
            tools(R.string.take_page to { capture() },R.string.images_import to { pick("IMAGES") },
                R.string.pdf_pages to { pick("JOIN") },R.string.blank_doc to { add(listOf(ScanPage("blank"))) })
            if (pages.isEmpty()) {
                body.put(centered(str(R.string.empty_draft)),gap = 28)
                return
            }
            val item = pages[current]
            val image = ImageView(context).apply {
                scaleType = ImageView.ScaleType.FIT_CENTER
                contentDescription = str(R.string.page_index,current+1,pages.size)
            }
            body.addView(image,LinearLayout.LayoutParams(-1,dp(300)))
            val repo = store
            val weak = java.lang.ref.WeakReference(this@StudioActivity)
            val target = java.lang.ref.WeakReference(image)
            scanWorker.execute {
                if (weak.get()?.generation == token) {
                    val bitmap = runCatching { PageEngine(repo).render(item,1000) }.getOrNull()
                    weak.get()?.runOnUiThread {
                        if (weak.get()?.generation == token) {
                            if (bitmap == null) weak.get()?.notice(R.string.job_error)
                            else target.get()?.setImageBitmap(bitmap)
                        } else bitmap?.recycle()
                    }
                }
            }
            body.put(row().apply {
                put(tool(R.drawable.home_back,str(R.string.previous_page)) {
                    current--; redraw()
                }.apply { isEnabled = current > 0 })
                put(centered(str(R.string.page_index,current+1,pages.size)),1f)
                put(tool(R.drawable.home_next,str(R.string.next_page)) {
                    current++; redraw()
                }.apply { isEnabled = current < pages.lastIndex })
            })
            tools(R.string.crop_page to { crop(item) },
                R.string.rotate_page to { edit(item.copy(angle=(item.angle+90)%360)) },
                R.string.mirror_page to { edit(item.copy(flip=!item.flip)) },
                R.string.filters to { filters(item) }, R.string.adjust_page to { adjust(item) })
            body.put(link(R.string.page_grid) {
                PagePicker(this@StudioActivity,pages,{ order, index ->
                    current = index
                    history.change(order)
                    checkpoint()
                },::exportDialog).show()
            })
            tools(R.string.move_left to { move(-1) }, R.string.move_right to { move(1) },
                R.string.duplicate_page to { add(listOf(item)) },
                R.string.reverse_pages to { history.change(pages.reversed()); checkpoint() },
                R.string.files_delete to {
                    confirm(R.string.files_delete,str(R.string.delete_page)) {
                        history.change(pages.toMutableList().apply { removeAt(current) }); checkpoint()
                    }
                })
            body.put(primary(R.string.make_pdf) { exportDialog(pages) },gap = 14)
            body.put(link(R.string.extract_page) { exportDialog(listOf(item)) })
            body.put(link(R.string.export_images) { exportImages() })
            body.put(link(R.string.clear_draft) {
                confirm(R.string.clear_draft,str(R.string.clear_warning)) {
                    history.change(emptyList()); checkpoint()
                }
            })
        }
    }

    private fun crop(item: ScanPage) {
        val repo = store
        job(R.string.crop_page, { PageEngine(repo).render(ScanPage(item.source,item.number),1200) }) { bitmap ->
            val view = CropImage(this,bitmap).apply { points = item.corners }
            AlertDialog.Builder(this).setTitle(R.string.crop_help).setView(view)
                .setNegativeButton(R.string.files_cancel,null)
                .setNeutralButton(R.string.whole_page) { _,_ -> edit(item.copy(corners=fullPage)) }
                .setPositiveButton(R.string.confirm_demo) { _,_ -> edit(item.copy(corners=view.points)) }
                .show().setOnDismissListener { bitmap.recycle() }
        }
    }

    private fun filters(item: ScanPage) {
        var index = item.effect
        AlertDialog.Builder(this).setTitle(R.string.filters)
            .setSingleChoiceItems(R.array.page_effects,index) { _,i -> index = i }
            .setNegativeButton(R.string.files_cancel,null)
            .setNeutralButton(R.string.apply_all) { _,_ ->
                history.change(pages.map { it.copy(effect=index) }); checkpoint()
            }
            .setPositiveButton(R.string.confirm_demo) { _,_ -> edit(item.copy(effect=index)) }.show()
    }

    private fun adjust(item: ScanPage) {
        val panel = ui.column()
        fun slider(title: Int, value: Int, range: Int): SeekBar {
            panel.addView(ui.label(getString(title)))
            return SeekBar(this).apply {
                max = range*2
                progress = value+range
                panel.addView(this)
            }
        }
        val light = slider(R.string.brightness,item.light,100)
        val contrast = slider(R.string.contrast,item.contrast,90)
        val angle = slider(R.string.angle,if (item.angle>180) item.angle-360 else item.angle,180)
        AlertDialog.Builder(this).setTitle(R.string.adjust_page).setView(panel)
            .setNegativeButton(R.string.files_cancel,null)
            .setPositiveButton(R.string.confirm_demo) { _,_ ->
                edit(item.copy(light=light.progress-100,contrast=contrast.progress-90,angle=angle.progress-180))
            }.show()
    }

    private fun exportDialog(snapshot: List<ScanPage>) {
        val form = ui.column()
        val field = EditText(this).apply {
            setSingleLine()
            setText("SCAN-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")))
        }
        form.addView(field)
        fun option(title: Int, values: Int, index: Int): Spinner {
            form.addView(ui.label(getString(title)))
            return Spinner(this).apply {
                adapter = ArrayAdapter.createFromResource(this@StudioActivity,values,
                    android.R.layout.simple_spinner_dropdown_item)
                setSelection(index)
                form.addView(this)
            }
        }
        val size = option(R.string.scan_size,R.array.create_sizes,prefs.getInt("quality",2))
        val paper = option(R.string.paper,R.array.papers,0)
        val direction = option(R.string.orientation_label,R.array.orientations,0)
        val margin = CheckBox(this).apply { setText(R.string.page_margin); isChecked = true }
        val number = CheckBox(this).apply { setText(R.string.page_numbers) }
        form.addView(margin)
        form.addView(number)
        form.addView(ui.label(getString(R.string.private_notice),13))
        val dialog = AlertDialog.Builder(this).setTitle(R.string.make_pdf)
            .setView(ScrollView(this).apply { addView(form) })
            .setNegativeButton(R.string.files_cancel,null).setPositiveButton(R.string.make_pdf,null).show()
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val name = runCatching { PdfNames.clean(field.text.toString()) }.getOrNull()
            if (name == null) { field.error = getString(R.string.blank_invalid); return@setOnClickListener }
            val options = OutputOptions(paper.selectedItemPosition,direction.selectedItemPosition,
                size.selectedItemPosition,if (margin.isChecked) 24 else 0,number.isChecked)
            dialog.dismiss()
            val repo = store
            job(R.string.make_pdf, { stop ->
                PageEngine(repo).export(snapshot,name,options,stop) {}
            }) { pdf ->
                AlertDialog.Builder(this).setTitle(pdf.file.name).setMessage(R.string.private_saved)
                    .setNegativeButton(R.string.close,null)
                    .setNeutralButton(R.string.files_share) { _,_ -> send(pdf) }
                    .setPositiveButton(R.string.export_folder) { _,_ -> publish(pdf.id) }.show()
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt("imageChoice",imageChoice)
        outState.putInt("page",current)
        outState.putString("mode",mode)
        super.onSaveInstanceState(outState)
    }
}
