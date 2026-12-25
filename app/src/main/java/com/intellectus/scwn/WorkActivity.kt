package com.intellectus.scwn

import android.app.Activity
import android.content.*
import android.graphics.*
import android.net.Uri
import android.os.Bundle
import android.provider.DocumentsContract
import android.provider.DocumentsContract.Document
import android.view.*
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.io.File
import java.util.concurrent.Executors

internal fun Context.work(action:String="list",title:String?=null) {
    startActivity(Intent(this,WorkActivity::class.java).putExtra("operation",action).putExtra("title",title))
}

class WorkActivity : AppCompatActivity() {
    private companion object {
        val exporting = java.util.concurrent.ConcurrentHashMap.newKeySet<String>()
    }

    private val ui by lazy { HomeViews(this) }
    private val store by lazy { WorkStore(this) }
    private val worker = Executors.newSingleThreadExecutor()
    private lateinit var doc:WorkDocument
    private val pages get()=doc.now.pages
    private val current get()=pages.getOrNull(doc.now.index)
    private lateinit var root:LinearLayout
    private val selected=linkedSetOf<String>()
    private var temporary=emptySet<String>()
    private var insertion=0
    private var replacing=false
    private var bridge:String?=null
    private var editing:String?=null
    private var busy=false
    private var ordering=false
    @Volatile private var generation=0
    @Volatile private var cancelled=false
    private val pdfPreferences by lazy { getSharedPreferences("pdf-destination", MODE_PRIVATE) }
    private val destinationPicker = registerForActivityResult(ActivityResultContracts.OpenDocumentTree()) { tree ->
        if (tree != null) {
            runCatching {
                contentResolver.takePersistableUriPermission(
                    tree, Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
                pdfPreferences.edit().putString("tree", tree.toString()).apply()
                chooseDestination(tree)
            }.onFailure { message(R.string.work_error) }
        }
    }

    private fun chooseDestination(tree: Uri, path: List<Pair<String, String>> = emptyList()) {
        val id = path.lastOrNull()?.first ?: DocumentsContract.getTreeDocumentId(tree)
        val parent = DocumentsContract.buildDocumentUriUsingTree(tree, id)
        val contents = DocumentsContract.buildChildDocumentsUriUsingTree(tree, id)
        task({
            val columns = arrayOf(Document.COLUMN_DOCUMENT_ID, Document.COLUMN_DISPLAY_NAME, Document.COLUMN_MIME_TYPE)
            requireNotNull(contentResolver.query(contents, columns, null, null, null)).use { rows ->
                buildList {
                    while (rows.moveToNext()) add(Triple(rows.getString(0), rows.getString(1), rows.getString(2)))
                }
            }
        }) { entries ->
            val folders = entries.filter { it.third == Document.MIME_TYPE_DIR }.sortedBy { it.second.lowercase() }
            val actions = listOf(
                getString(R.string.pdf_use_folder), getString(R.string.pdf_new_folder),
                getString(R.string.pdf_other_folder)
            )
            val title = path.joinToString(" / ") { it.second }.ifEmpty { getString(R.string.pdf_destination) }
            val dialog = AlertDialog.Builder(this).setTitle(title)
                .setItems((actions + folders.map { it.second }).toTypedArray()) { _, choice ->
                    when (choice) {
                        0 -> pdfOptions(parent, entries.map { it.second })
                        1 -> input(R.string.pdf_new_folder, "") { name ->
                            if (!validPdfName(name)) false
                            else {
                                task({
                                    requireNotNull(DocumentsContract.createDocument(
                                        contentResolver, parent, Document.MIME_TYPE_DIR, name
                                    ))
                                }) { uri ->
                                    chooseDestination(tree, path + (DocumentsContract.getDocumentId(uri) to name))
                                }
                                true
                            }
                        }
                        2 -> destinationPicker.launch(tree)
                        else -> {
                            val folder = folders[choice - actions.size]
                            chooseDestination(tree, path + (folder.first to folder.second))
                        }
                    }
                }
            if (path.isNotEmpty()) dialog.setNeutralButton(R.string.pdf_parent) { _, _ ->
                chooseDestination(tree, path.dropLast(1))
            }
            dialog.setNegativeButton(R.string.cam_keep, null).show()
        }
    }

    private fun validPdfName(name: String): Boolean =
        name.isNotBlank() && name != "." && name != ".." &&
            name.none { it in "/\\:*?\"<>|" || it.isISOControl() }

    private fun finalizePdf() {
        if (busy || pages.isEmpty()) return
        if (doc.id in exporting) { message(R.string.pdf_saving); return }
        if (pages.any { it.kind == Origin.PDF }) {
            AlertDialog.Builder(this).setMessage(R.string.pdf_native_required)
                .setPositiveButton(android.R.string.ok, null).show()
            return
        }
        val tree = pdfPreferences.getString("tree", null)?.let(Uri::parse)
        if (tree != null && contentResolver.persistedUriPermissions.any { it.uri == tree && it.isWritePermission }) {
            chooseDestination(tree)
        } else destinationPicker.launch(null)
    }

    private fun pdfOptions(parent: Uri, existing: List<String>) {
        val panel = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(ui.dp(20), 0, ui.dp(20), 0) }
        val filename = EditText(this).apply {
            setSingleLine()
            hint = getString(R.string.pdf_name)
            setText(doc.name)
            selectAll()
        }
        panel.addView(filename)
        fun select(label: Int, options: List<String>, initial: Int): Spinner {
            panel.addView(TextView(this).apply { setText(label) })
            return Spinner(this).apply {
                adapter = ArrayAdapter(this@WorkActivity, android.R.layout.simple_spinner_dropdown_item, options)
                setSelection(initial)
                contentDescription = getString(label)
                panel.addView(this)
            }
        }
        val paper = select(R.string.pdf_paper, resources.getStringArray(R.array.pdf_papers).toList(), 1)
        val direction = select(R.string.pdf_orientation, resources.getStringArray(R.array.pdf_directions).toList(), 0)
        val size = select(R.string.pdf_size, resources.getStringArray(R.array.pdf_sizes).toList(), 2)
        val dialog = AlertDialog.Builder(this).setTitle(R.string.pdf_finalize).setView(panel)
            .setNegativeButton(R.string.cam_keep, null).setPositiveButton(R.string.pdf_save, null).show()
        dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
            val name = fixedName(filename.text.toString(), ".pdf")
            if (!validPdfName(name) || name.length > 120) {
                filename.error = getString(R.string.work_invalid)
            } else if (existing.any { it.equals(name, true) }) {
                val base = name.dropLast(4)
                val available = generateSequence(2) { it + 1 }.map { "$base ($it).pdf" }
                    .first { candidate -> existing.none { it.equals(candidate, true) } }
                filename.setText(available)
                filename.error = getString(R.string.work_conflict)
            } else {
                dialog.dismiss()
                writePdf(parent, name, ScanPaper.entries[paper.selectedItemPosition],
                    direction.selectedItemPosition, size.selectedItemPosition)
            }
        }
    }

    private fun writePdf(parent: Uri, name: String, paper: ScanPaper, direction: Int, size: Int) {
        val snapshot = doc
        if (!exporting.add(snapshot.id)) { message(R.string.pdf_saving); return }
        val progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = snapshot.now.pages.size
        }
        val dialog = AlertDialog.Builder(this).setTitle(R.string.pdf_saving).setView(progress)
            .setCancelable(false).show()
        busy = true
        worker.execute {
            val result = runCatching {
                store.save(snapshot)
                val pending = File.createTempFile("scan-pdf-", ".tmp", cacheDir)
                try {
                    ScanPdf(store, contentResolver).save(snapshot.now.pages, pending, parent, name, paper, direction, size) { count ->
                        runOnUiThread { if (!isDestroyed) progress.progress = count }
                    }
                } finally {
                    pending.delete()
                }
            }
            exporting.remove(snapshot.id)
            runOnUiThread {
                busy = false
                if (isDestroyed || isFinishing) return@runOnUiThread
                dialog.dismiss()
                message(if (result.isSuccess) R.string.pdf_saved else R.string.work_error)
            }
        }
    }

    private val imagePicker = registerForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia()
    ) { uris ->
        if (uris.isNotEmpty()) importFiles(uris.distinct(), direct = true)
    }
    private val pdfPicker = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) importFiles(listOf(uri), direct = true)
    }
    private fun pickImages() {
        imagePicker.launch(androidx.activity.result.PickVisualMediaRequest(
            ActivityResultContracts.PickVisualMedia.ImageOnly
        ))
    }
    private fun pickImport() {
        choose(R.string.work_import, listOf(getString(R.string.work_image_source), "PDF")) { choice ->
            if (choice == 0) pickImages() else pdfPicker.launch(arrayOf("application/pdf"))
        }
    }
    private val scanner=registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val key=bridge ?: return@registerForActivityResult
        val folder=File(noBackupFilesDir,"bridge-$key")
        bridge=null
        val id=editing
        editing=null
        if(result.resultCode!=Activity.RESULT_OK) {
            worker.execute { folder.deleteRecursively() }
            return@registerForActivityResult
        }
        task({
            val session=CaptureSession(folder).apply { restore() }
            val shot=session.pages.single()
            val edit=session.history(shot).edit
            if(id!=null) pages.first { it.id==id }.copy(edit=edit) else store.fromScan(shot,edit)
        }) { leaf ->
            if(id==null) insert(listOf(leaf)) else change(doc.now.copy(pages=pages.map { if(it.id==id) leaf else it }))
            worker.execute { folder.deleteRecursively() }
        }
    }

    private fun message(id:Int) = Toast.makeText(this,id,Toast.LENGTH_LONG).show()
    private fun confirm(title:Int, yes:()->Unit) {
        AlertDialog.Builder(this).setMessage(title).setNegativeButton(R.string.cam_keep,null)
            .setPositiveButton(android.R.string.ok) { _,_->yes() }.show()
    }
    private fun choose(title:Int,labels:List<String>,run:(Int)->Unit) {
        AlertDialog.Builder(this).setTitle(title).setItems(labels.toTypedArray()) { _,i->run(i) }
            .setNegativeButton(R.string.cam_keep,null).show()
    }
    private fun input(title:Int,initial:String,numeric:Boolean=false,accept:(String)->Boolean) {
        val field=EditText(this).apply {
            setSingleLine()
            if(numeric) inputType=android.text.InputType.TYPE_CLASS_NUMBER
            setText(initial); selectAll()
        }
        val d=AlertDialog.Builder(this).setTitle(title).setView(field)
            .setNegativeButton(R.string.cam_keep,null).setPositiveButton(android.R.string.ok,null).show()
        d.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
            val value=field.text.toString().trim()
            if(value.isNotEmpty() && value.length<=120 && accept(value)) d.dismiss()
            else field.error=getString(R.string.work_invalid)
        }
    }
    private fun <T> task(block:()->T,success:(T)->Unit) {
        if(busy) return
        busy=true
        val spinner=ProgressBar(this)
        val d=AlertDialog.Builder(this).setView(spinner).setCancelable(false).show()
        worker.execute {
            val result=runCatching(block)
            runOnUiThread {
                busy=false
                if(isDestroyed || isFinishing) return@runOnUiThread
                d.dismiss()
                result.onSuccess(success).onFailure { message(R.string.work_error) }
            }
        }
    }
    private fun persist(next:WorkDocument,after:()->Unit={}) {
        task({ store.save(next) }) {
            doc=next
            selected.clear()
            draw()
            after()
        }
    }
    private fun change(next:Spread)=persist(doc.apply(next))
    private fun insert(items:List<Leaf>, after: () -> Unit = {}) {
        if(items.isEmpty()) return
        if(insertion !in 0..pages.size || (replacing && insertion !in pages.indices)) {
            message(R.string.work_error)
            return
        }
        val action={
            temporary=temporary-items.map { it.source }.toSet()
            dropStaged()
            persist(doc.apply(doc.now.insert(insertion,items,replacing)), after)
        }
        if(replacing) AlertDialog.Builder(this).setMessage(R.string.work_replace_confirm)
            .setPositiveButton(android.R.string.ok) { _,_->action() }
            .setNegativeButton(R.string.cam_keep) { _,_->dropStaged() }
            .setOnCancelListener { dropStaged() }.show()
        else action()
    }
    private fun newName()=getString(R.string.work_name,System.currentTimeMillis())
    private fun saved(merge:Boolean=false,replace:Boolean=false,opened:()->Unit={}) {
        task({store.list().filter { !(merge || replace) || it.first!=doc.id }}) { rows ->
            val names=rows.map { it.second }
            if((merge || replace) && names.isEmpty()) { message(R.string.work_empty); return@task }
            choose(R.string.work_library,if(merge || replace) names else listOf(getString(R.string.work_new))+names) { i ->
                if(!merge && !replace && i==0) {
                    doc=WorkDocument(newName()); selected.clear(); draw(); opened()
                } else {
                    val id=rows[if(merge || replace) i else i-1].first
                    if(replace) confirm(R.string.work_overwrite) {
                        task({store.read(id)}) { target -> persist(target.apply(doc.now)) }
                    } else task({store.read(id)}) { other ->
                        if(merge) confirmImport(other.now.pages.map { it.duplicate() })
                        else { doc=other; selected.clear(); draw(); opened() }
                    }
                }
            }
        }
    }

    override fun onCreate(state:Bundle?) {
        super.onCreate(state)
        root=ui.column()
        setContentView(root)
        onBackPressedDispatcher.addCallback(this, object : androidx.activity.OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (ordering) draw() else finish()
            }
        })
        ViewCompat.setOnApplyWindowInsetsListener(root) { view,ins ->
            val safe=ins.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            view.setPadding(safe.left,safe.top,safe.right,safe.bottom)
            ins
        }
        val operation=intent.getStringExtra("operation")
        doc=WorkDocument(intent.getStringExtra("title") ?: newName())
        insertion=state?.getInt("at") ?: 0
        replacing=state?.getBoolean("replace") ?: false
        bridge=state?.getString("bridge")
        editing=state?.getString("editing")
        selected.addAll(state?.getStringArrayList("selected").orEmpty())
        val key=state?.getString("doc")
        if(key!=null) {
            doc=runCatching { store.read(key) }.getOrElse { message(R.string.work_error); finish(); return }
            draw()
            return
        }
        draw()
        if(state!=null) return
        when(operation) {
            "list" -> saved()
            "share" -> saved {
                insertion=pages.size
                importFiles(intent.clipData?.let { clip -> (0 until clip.itemCount).mapNotNull { clip.getItemAt(it).uri } }.orEmpty().distinct())
            }
            "scan" -> task({
                val session=CaptureSession(File(noBackupFilesDir,"manual-camera")).apply { restore() }
                session.pages.map { store.fromScan(it,session.history(it).takeIf { h->h.initialized }?.edit) }
            }) { items -> insert(items, ::finalizePdf) }
            "join" -> source()
            "pictures" -> pickImages()
            "pdf" -> pdfPicker.launch(arrayOf("application/pdf"))
            "blank" -> blank()
        }
    }
    override fun onSaveInstanceState(out:Bundle) {
        if(File(noBackupFilesDir,"works5/${doc.id}.work").exists()) out.putString("doc",doc.id)
        out.putStringArrayList("selected",ArrayList(selected))
        out.putInt("at",insertion); out.putBoolean("replace",replacing)
        out.putString("bridge",bridge); out.putString("editing",editing)
        super.onSaveInstanceState(out)
    }
    override fun onDestroy() { cancelled=true; generation++; worker.shutdown(); super.onDestroy() }
    override fun onTrimMemory(level:Int) { super.onTrimMemory(level); store.clear() }

    private fun blank() {
        choose(R.string.work_blank,resources.getStringArray(R.array.work_sizes).toList()) { i ->
            val w=if(i<2) 595 else 420
            val h=if(i<2) 842 else 595
            insert(listOf(Leaf("",Origin.BLANK,width=if(i%2==0) w else h,height=if(i%2==0) h else w)))
        }
    }
    private fun source() {
        choose(R.string.cam_add,resources.getStringArray(R.array.work_sources).toList()) { i ->
            when(i) {
                0 -> pickImport()
                1 -> launchScan(null)
                2 -> blank()
                3 -> saved(merge=true)
            }
        }
    }
    private fun launchScan(leaf:Leaf?) {
        val id=workId()
        val folder=File(noBackupFilesDir,"bridge-$id")
        fun start() {
            bridge=id
            editing=leaf?.id
            scanner.launch(Intent(this,ScanActivity::class.java).putExtra("bridge",id).putExtra("edit",leaf!=null))
        }
        if(leaf==null) { start(); return }
        fun prepare() {
            task({
                val s=CaptureSession(folder)
                val temp=s.reserve()
                val native=leaf.kind==Origin.IMAGE || leaf.kind==Origin.PHOTO
                if(native) store.file(leaf.source).copyTo(temp,overwrite=true)
                else temp.outputStream().use { check(store.raw(leaf,1600).compress(Bitmap.CompressFormat.PNG,100,it)) }
                s.commit(temp,0,if(native) leaf.exif else 1)
                val history=s.history(s.pages.first())
                history.apply(leaf.edit ?: PageEdit())
                check(history.save())
            }) { start() }
        }
        if(leaf.kind==Origin.PDF) confirm(R.string.work_raster,::prepare) else prepare()
    }

    private fun unlock(key:String,ok:()->Unit,skip:()->Unit) {
        if(android.os.Build.VERSION.SDK_INT<35) { message(R.string.work_locked); skip(); return }
        val field=EditText(this).apply {
            isSaveEnabled=false
            importantForAutofill=View.IMPORTANT_FOR_AUTOFILL_NO
            inputType=android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
        }
        val panel=LinearLayout(this).apply {
            orientation=LinearLayout.VERTICAL
            addView(field)
            addView(CheckBox(context).apply {
                setText(R.string.work_show)
                setOnCheckedChangeListener { _,yes ->
                    field.transformationMethod=if(yes) null else android.text.method.PasswordTransformationMethod.getInstance()
                }
            })
        }
        val d=AlertDialog.Builder(this).setTitle(R.string.work_password).setView(panel)
            .setNegativeButton(R.string.cam_keep) { _,_->skip() }.setOnCancelListener { skip() }
            .setPositiveButton(android.R.string.ok,null).create()
        d.window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        d.show()
        d.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
            val pass=field.text.toString()
            field.text.clear()
            task({runCatching { store.unlock(key,pass) }.isSuccess}) { success ->
                if(success) { d.dismiss(); ok() } else field.error=getString(R.string.work_wrong)
            }
        }
    }

    private fun importFiles(uris:List<Uri>,prior:List<Leaf> = emptyList(), direct:Boolean = false) {
        fun accept(items: List<Leaf>) {
            if (direct && items.isNotEmpty()) insert(items) else confirmImport(items)
        }
        val accepted=prior.toMutableList()
        val failures=mutableListOf<Uri>()
        var index=0
        cancelled=false
        val progress=ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal).apply { max=uris.size }
        val dialog=AlertDialog.Builder(this).setTitle(R.string.work_import).setView(progress)
            .setNegativeButton(R.string.cam_keep) { _,_->cancelled=true }.setCancelable(false).show()
        fun advance() {
            if(isDestroyed || isFinishing) return
            progress.progress=index
            if(cancelled || index==uris.size) {
                dialog.dismiss()
                if(cancelled) {
                    val keys=accepted.map { it.source }.distinct()
                    worker.execute { keys.forEach { store.file(it).delete() } }
                    return
                }
                temporary=accepted.map { it.source }.toSet()
                if(failures.isEmpty()) accept(accepted)
                else AlertDialog.Builder(this).setMessage(getString(R.string.work_failed,failures.size))
                    .setPositiveButton(R.string.cam_retry) { _,_->importFiles(failures,accepted,direct) }
                    .setNegativeButton(R.string.work_continue) { _,_->accept(accepted) }.show()
                return
            }
            val uri=uris[index++]
            fun inspect(existing:String?) {
                worker.execute {
                    var key=existing
                    val result=runCatching {
                        val source=existing ?: store.copy(uri) { cancelled }
                        key=source
                        store.inspect(source)
                    }
                    runOnUiThread {
                        if(isDestroyed || isFinishing) return@runOnUiThread
                        val source=key
                        when {
                            cancelled -> { source?.let { store.file(it).delete() }; advance() }
                            result.isSuccess -> { accepted.addAll(result.getOrThrow()); advance() }
                            result.exceptionOrNull() is SecurityException && source!=null ->
                                unlock(source,{inspect(source)},{ store.file(source).delete(); advance() })
                            else -> { source?.let { store.file(it).delete() }; failures.add(uri); advance() }
                        }
                    }
                }
            }
            inspect(null)
        }
        advance()
    }
    private fun dropStaged() {
        val keys=temporary
        temporary=emptySet()
        if(keys.isNotEmpty() && !worker.isShutdown) worker.execute { keys.forEach { store.file(it).delete() } }
    }
    private fun confirmImport(items:List<Leaf>) {
        if(items.isEmpty()) { message(R.string.work_empty); return }
        arrange(items,true)
    }

    private fun load(p:Leaf,size:Int,failed:()->Unit={},done:(Bitmap)->Unit) {
        store.cached(p,size)?.let { done(it); return }
        val ticket=generation
        if(worker.isShutdown) return
        worker.execute {
            if(ticket!=generation) return@execute
            val result=runCatching { store.preview(p,size) }
            runOnUiThread {
                if(ticket==generation && !isFinishing && !isDestroyed) {
                    result.onSuccess(done).onFailure {
                        failed()
                        if(size>=1000 && p==current) {
                            if(it is SecurityException) unlock(p.source,{draw()},{})
                            else message(R.string.work_error)
                        }
                    }
                }
            }
        }
    }

    private fun tile(p:Leaf,i:Int,height:Int,checked:Boolean,request:Boolean=true):View {
        val box=FrameLayout(this)
        val image=androidx.appcompat.widget.AppCompatImageView(this)
        box.addView(image,ui.dp(if(height==72) 62 else if(height==80) 110 else 260),ui.dp(height))
        val caption=getString(R.string.crop_page,i+1)
        box.contentDescription=caption
        box.isSelected=checked
        box.setBackgroundColor(if(checked) 0x664696ff else 0x22000000)
        box.addView(ui.label((i+1).toString(),13,true).apply {
            setTextColor(Color.WHITE)
            setPadding(8,3,8,3)
            setBackgroundColor(if(checked) 0xff0762bb.toInt() else 0xaa000000.toInt())
        },FrameLayout.LayoutParams(-2,-2,Gravity.BOTTOM or Gravity.START))
        if(request) load(p,if(height>80) 800 else 192) { image.setImageBitmap(it) }
        return box
    }

    private fun reorder() {
        ordering = true
        generation++
        val original = doc.now
        var order = original
        val past = ArrayDeque<Spread>()
        val future = ArrayDeque<Spread>()
        var dragging: Spread? = null
        val top = ui.row()
        val grid = GridView(this).apply {
            numColumns = if (resources.configuration.screenWidthDp >= 600) 3 else 2
            verticalSpacing = ui.dp(8)
            horizontalSpacing = ui.dp(8)
            stretchMode = GridView.STRETCH_COLUMN_WIDTH
        }
        lateinit var undo: View
        lateinit var redo: View
        lateinit var adapter: BaseAdapter
        fun refresh() {
            adapter.notifyDataSetChanged()
            undo.isEnabled = past.isNotEmpty() && dragging == null
            redo.isEnabled = future.isNotEmpty() && dragging == null
        }
        fun record(before: Spread) {
            if (before != order) {
                past.addLast(before)
                future.clear()
            }
        }
        fun move(id: String, destination: Int) {
            if (destination !in order.pages.indices || order.pages[destination].id == id) return
            val before = order
            order = order.move(id, destination)
            if (dragging == null) record(before)
            refresh()
        }
        adapter = object : BaseAdapter() {
            override fun getCount() = order.pages.size
            override fun getItem(position: Int) = order.pages[position]
            override fun getItemId(position: Int) = original.pages.indexOfFirst { it.id == getItem(position).id }.toLong()
            override fun hasStableIds() = true
            override fun getView(position: Int, recycled: View?, parent: ViewGroup): View {
                val leaf = getItem(position)
                val picture = ImageView(this@WorkActivity).apply { scaleType = ImageView.ScaleType.FIT_CENTER }
                return ui.column().apply {
                    isFocusable = true
                    contentDescription = getString(R.string.crop_page, position + 1)
                    if (leaf.id == order.active) setBackgroundColor(0x224696ff)
                    addView(picture, LinearLayout.LayoutParams(-1, ui.dp(144)))
                    addView(ui.label((position + 1).toString(), 13, true).apply { gravity = Gravity.CENTER })
                    load(leaf, 192) { picture.setImageBitmap(it) }
                    setOnLongClickListener { card ->
                        dragging = order
                        val started = card.startDragAndDrop(ClipData.newPlainText("", ""), View.DragShadowBuilder(card), leaf.id, 0)
                        if (!started) dragging = null
                        else card.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                        started
                    }
                    val actions = listOf(R.string.pdf_move_before to -1, R.string.pdf_move_after to 1)
                    for ((label, offset) in actions) {
                        if (position + offset in order.pages.indices) {
                            androidx.core.view.ViewCompat.addAccessibilityAction(this, getString(label)) { _, _ ->
                                move(leaf.id, order.pages.indexOfFirst { it.id == leaf.id } + offset)
                                true
                            }
                        }
                    }
                    setOnKeyListener { _, key, event ->
                        if (!event.isAltPressed || event.action != KeyEvent.ACTION_DOWN) false
                        else when (key) {
                            KeyEvent.KEYCODE_DPAD_LEFT -> { move(leaf.id, position - 1); true }
                            KeyEvent.KEYCODE_DPAD_RIGHT -> { move(leaf.id, position + 1); true }
                            else -> false
                        }
                    }
                }
            }
        }
        grid.adapter = adapter
        undo = ui.tool(R.drawable.edit_undo, getString(R.string.crop_undo)) {
            if (dragging == null && past.isNotEmpty()) {
                future.addLast(order)
                order = past.removeLast()
                refresh()
            }
        }
        redo = ui.tool(R.drawable.edit_redo, getString(R.string.crop_redo)) {
            if (dragging == null && future.isNotEmpty()) {
                past.addLast(order)
                order = future.removeLast()
                refresh()
            }
        }
        grid.setOnDragListener { _, event ->
            val id = event.localState as? String ?: return@setOnDragListener false
            val before = dragging ?: return@setOnDragListener false
            when (event.action) {
                DragEvent.ACTION_DRAG_LOCATION -> {
                    val y = event.y.toInt()
                    move(id, grid.pointToPosition(event.x.toInt(), y))
                    when {
                        y < ui.dp(36) -> grid.smoothScrollBy(-ui.dp(55), 100)
                        y > grid.height - ui.dp(36) -> grid.smoothScrollBy(ui.dp(55), 100)
                    }
                }
                DragEvent.ACTION_DRAG_ENDED -> {
                    dragging = null
                    if (event.result) record(before) else order = before
                    refresh()
                }
            }
            true
        }
        with(ui) {
            top.put(tool(R.drawable.home_back, str(R.string.close)) { draw() })
            top.put(label(str(R.string.work_order), 16, true), 1f)
            top.put(undo)
            top.put(redo)
            top.put(tool(R.drawable.create_check, str(R.string.tone_apply)) {
                if (dragging == null) change(order)
            })
        }
        root.removeAllViews()
        root.addView(top)
        root.addView(grid, LinearLayout.LayoutParams(-1, 0, 1f))
        refresh()
    }

    private fun arrange(items:List<Leaf>,importing:Boolean) {
        val order=items.toMutableList()
        val included=items.mapTo(mutableSetOf()) { it.id }
        val list=ListView(this).apply { dividerHeight=ui.dp(4) }
        val panel=ui.column()
        val title=ui.label("",16,true)
        val adapter=object:BaseAdapter() {
            override fun getCount()=order.size
            override fun getItem(position:Int)=order[position]
            override fun getItemId(position:Int)=position.toLong()
            override fun getView(position:Int,convertView:View?,parent:ViewGroup):View {
                val item=order[position]
                val row=ui.row()
                val handle=tile(item,position,80,item.id in included)
                handle.contentDescription=getString(R.string.work_move)
                handle.setOnLongClickListener {
                    it.startDragAndDrop(null,View.DragShadowBuilder(it),item,0)
                }
                handle.setOnClickListener {
                    input(R.string.work_move,(position+1).toString(),true) { value ->
                        val dest=(value.toIntOrNull() ?: 0)-1
                        if(dest !in order.indices) false else {
                            order.remove(item); order.add(dest,item); notifyDataSetChanged()
                            list.setSelection(dest); true
                        }
                    }
                }
                row.addView(handle)
                val label=getString(R.string.crop_page,if(item.kind==Origin.PDF) item.ordinal+1 else items.indexOf(item)+1)
                row.addView(CheckBox(this@WorkActivity).apply {
                    text=label
                    isChecked=item.id in included
                    isEnabled=importing
                    setOnCheckedChangeListener { _,yes ->
                        if(yes) included.add(item.id) else included.remove(item.id)
                        title.text=getString(R.string.work_count,included.size,items.size)
                    }
                })
                return row
            }
        }
        list.adapter=adapter
        list.setOnDragListener { _,event ->
            val item=event.localState as? Leaf ?: return@setOnDragListener false
            val y=event.y.toInt()
            when(event.action) {
                DragEvent.ACTION_DRAG_LOCATION -> {
                    if(y<ui.dp(44)) list.smoothScrollBy(-ui.dp(80),120)
                    else if(y>list.height-ui.dp(44)) list.smoothScrollBy(ui.dp(80),120)
                }
                DragEvent.ACTION_DROP -> {
                    val dest=list.pointToPosition(list.width/2,y)
                    if(dest in order.indices) {
                        order.remove(item); order.add(dest,item); adapter.notifyDataSetChanged()
                    }
                }
            }
            true
        }
        fun refresh() {
            title.text=getString(R.string.work_count,included.size,items.size)
            adapter.notifyDataSetChanged()
        }
        refresh()
        panel.addView(title)
        if(importing) panel.addView(ui.link(R.string.work_all) {
            if(included.size==items.size) included.clear() else included.addAll(items.map { it.id })
            refresh()
        })
        panel.addView(list,LinearLayout.LayoutParams(-1,ui.dp(280)))
        val d=AlertDialog.Builder(this).setTitle(R.string.work_order).setView(panel)
            .setOnCancelListener { if(importing) dropStaged() }
            .setNegativeButton(R.string.cam_keep) { _,_->if(importing) dropStaged() }.setPositiveButton(R.string.tone_apply,null).show()
        d.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
            if(included.isEmpty()) message(R.string.work_empty)
            else {
                d.dismiss()
                if(importing) insert(order.filter { it.id in included }) else change(doc.now.copy(pages=order.toList()))
            }
        }
    }

    private fun split() {
        input(R.string.work_split,"1",true) { value ->
            val at=value.toIntOrNull() ?: 0
            if(at !in 1 until pages.size) false else {
                val a=doc.extract(doc.name+" (1–$at)",pages.take(at).map { it.id }.toSet())
                val b=doc.extract(doc.name+" ("+(at+1)+"–"+pages.size+")",pages.drop(at).map { it.id }.toSet())
                AlertDialog.Builder(this).setMessage(a.name+"\n"+b.name)
                    .setNegativeButton(R.string.cam_keep,null).setPositiveButton(android.R.string.ok) { _,_ ->
                        task({ store.savePair(a,b) }) { message(R.string.work_done) }
                    }.show()
                true
            }
        }
    }
    private fun options() {
        val ids=selected.ifEmpty { setOfNotNull(current?.id) }.toSet()
        choose(R.string.work_actions,resources.getStringArray(R.array.work_actions).toList()) { i ->
            if(ids.isEmpty() && i>2) { message(R.string.work_empty); return@choose }
            when(i) {
                0 -> saved()
                1 -> persist(doc.copy(continuous=!doc.continuous))
                2 -> input(R.string.work_save,doc.name) { value ->
                    val copy=doc.copy(name=value,id=workId())
                    task({store.list().any { it.second.equals(value,true) }}) { exists ->
                        if(exists) message(R.string.work_conflict) else persist(copy)
                    }; true
                }
                3 -> {
                    if(selected.size==pages.size) selected.clear() else selected.addAll(pages.map { it.id })
                    draw()
                }
                4 -> change(doc.now.insert(pages.indexOfLast { it.id in ids }+1,pages.filter { it.id in ids }.map { it.duplicate() }))
                5 -> { insertion=doc.now.index; replacing=true; source() }
                6 -> change(doc.now.copy(pages=pages.reversed()))
                7 -> confirm(R.string.work_delete) { change(doc.now.remove(ids)) }
                8 -> input(R.string.work_extract,newName()) { value ->
                    val part=doc.extract(value,ids)
                    task({ store.save(part) }) { message(R.string.work_done) }; true
                }
                9 -> split()
                10 -> saved(replace=true)
                11 -> { insertion=pages.size; replacing=false; saved(merge=true) }
            }
        }
    }

    private fun draw() {
        ordering = false
        generation++
        root.removeAllViews()
        val at=doc.now.index
        fun go(i:Int) {
            val p=pages.getOrNull(i) ?: return
            doc=doc.copy(now=doc.now.copy(active=p.id))
            val snapshot=doc
            worker.execute { runCatching { store.save(snapshot) }.onFailure { runOnUiThread { if(!isDestroyed) message(R.string.work_error) } } }
            draw()
        }
        fun toggle(p:Leaf) {
            if(!selected.add(p.id)) selected.remove(p.id)
            draw()
        }
        with(ui) {
            val top=row()
            top.put(tool(R.drawable.home_back,str(R.string.close)) { finish() })
            top.put(label(doc.name,15,true).apply { maxLines=2 },1f)
            top.put(tool(R.drawable.edit_undo,str(R.string.crop_undo)) { persist(doc.undo()) }.apply { isEnabled=doc.past.isNotEmpty() })
            top.put(tool(R.drawable.edit_redo,str(R.string.crop_redo)) { persist(doc.redo()) }.apply { isEnabled=doc.future.isNotEmpty() })
            top.put(tool(R.drawable.home_more,str(R.string.work_actions)) { options() })
            root.put(top)
            root.put(label(if(selected.isEmpty()) (if(pages.isEmpty()) 0 else at+1).toString()+" / "+pages.size
                else str(R.string.work_count,selected.size,pages.size),14,true).apply { gravity=Gravity.CENTER })
            val main:View=when {
                pages.isEmpty() -> label(str(R.string.work_empty)).apply { gravity=Gravity.CENTER }
                doc.continuous -> ListView(context).also { list ->
                    list.adapter=object:BaseAdapter() {
                        override fun getCount()=pages.size
                        override fun getItem(position:Int)=pages[position]
                        override fun getItemId(position:Int)=position.toLong()
                        override fun getView(position:Int,convertView:View?,parent:ViewGroup):View {
                            val p=pages[position]
                            return tile(p,position,350,p.id in selected || position==at).apply {
                                setOnLongClickListener { toggle(p); true }
                                setOnClickListener { if(selected.isEmpty()) go(position) else toggle(p) }
                            }
                        }
                    }
                    list.setSelection(at)
                }
                else -> {
                    lateinit var strip:ReviewStrip
                    strip=ReviewStrip(context,{ current?.let { p -> load(p,1800) { strip.bind(0,it) } } },{ go(at+it) })
                    val stage=FrameLayout(context)
                    stage.addView(strip)
                    val loading=LoadingPage(context)
                    val active=pages[at]
                    if(store.cached(active,1200)==null) {
                        val small=store.cached(active,640) ?: store.cached(active,192)
                        if(small!=null) strip.bind(0,small)
                        else stage.addView(loading,FrameLayout.LayoutParams(dp(190),dp(255),Gravity.CENTER))
                    }
                    for(offset in listOf(0,-1,1,-2,2)) pages.getOrNull(at+offset)?.let { p ->
                        load(p,if(offset==0) 1200 else 640,{ if(offset==0) stage.removeView(loading) }) {
                            if(offset==0) stage.removeView(loading)
                            strip.bind(offset,it)
                        }
                    }
                    stage
                }
            }
            root.addView(main,LinearLayout.LayoutParams(-1,0,1f))
            val bar=row()
            val scroll=HorizontalScrollView(context)
            scroll.addView(bar)
            for((i,p) in pages.withIndex()) {
                bar.put(tile(p,i,72,if(selected.isEmpty()) at==i else p.id in selected,false).apply {
                    setOnClickListener { if(selected.isEmpty()) go(i) else toggle(p) }
                    setOnLongClickListener { toggle(p); true }
                },gap=4)
            }
            val snapshot=pages
            val epoch=generation
            var visible=IntRange.EMPTY
            fun updateThumbs() {
                if(epoch!=generation || scroll.width==0) return
                val range=maxOf(0,scroll.scrollX/dp(66)-1)..minOf(snapshot.lastIndex,(scroll.scrollX+scroll.width)/dp(66)+1)
                val old=visible
                visible=range
                fun view(i:Int)=(bar.getChildAt(i) as FrameLayout).getChildAt(0) as ImageView
                for(i in old) if(i !in range) view(i).setImageDrawable(null)
                for(i in range) if(i !in old) load(snapshot[i],192) { if(i in visible) view(i).setImageBitmap(it) }
            }
            scroll.setOnScrollChangeListener { _,_,_,_,_-> updateThumbs() }
            scroll.post { scroll.scrollTo(dp(66)*at-scroll.width/2+dp(33),0); updateThumbs() }
            root.put(scroll)
            val bottom=row()
            bottom.gravity=Gravity.CENTER
            bottom.put(tool(R.drawable.add_page,str(R.string.cam_add)) {
                replacing=false
                if(pages.isEmpty()) { insertion=0; source() }
                else choose(R.string.cam_add,resources.getStringArray(R.array.work_insert).toList()) { i ->
                    insertion=listOf(at,at+1,pages.size)[i]; source()
                }
            })
            if(current!=null) {
                bottom.put(tool(R.drawable.edit_adjust,str(R.string.crop_review)) { launchScan(current) })
                bottom.put(tool(R.drawable.home_grid,str(R.string.work_order)) { reorder() })
                bottom.put(tool(R.drawable.edit_delete,str(R.string.crop_remove)) {
                    val ids=selected.ifEmpty { setOfNotNull(current?.id) }.toSet()
                    confirm(R.string.work_delete) { change(doc.now.remove(ids)) }
                })
            }
            root.put(bottom)
            if (pages.isNotEmpty()) root.put(link(R.string.pdf_finalize, ::finalizePdf))
        }
    }
}
