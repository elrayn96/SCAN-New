package com.intellectus.scwn

import android.content.*
import android.net.Uri
import android.os.Bundle
import android.provider.DocumentsContract as DC
import android.provider.DocumentsContract.Document as Doc
import android.view.*
import android.widget.*
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import java.util.concurrent.Executors

internal const val scanRoot="primary:Documents/SCAN - New"
internal fun validScanName(value:String)=value.isNotBlank() && value.length<=120 &&
    value!="." && value!=".." && value.none { it.isISOControl() || it in "/\\:*?\"<>|" }

class ScanFolder:AppCompatActivity() {
    private val ui by lazy { HomeViews(this) }
    private val prefs by lazy { getSharedPreferences("pdf-destination",MODE_PRIVATE) }
    private val saving by lazy { intent.getBooleanExtra("destination",false) }
    private val stack=mutableListOf<Pair<String,String>>()
    private val chosen=linkedSetOf<Uri>()
    private val io=Executors.newSingleThreadExecutor()
    private lateinit var root:LinearLayout
    private lateinit var list:LinearLayout
    private lateinit var confirm:View
    private lateinit var field:EditText
    private var tree:Uri?=null
    private var loading=false
    private var ticket=0
    private var query:String?=null
    private data class Entry(val id:String,val name:String,val folder:Boolean)
    private var entries=listOf<Entry>()
    private val parentId get()=stack.lastOrNull()?.first ?: scanRoot
    private fun toast(id:Int)=Toast.makeText(this,id,Toast.LENGTH_LONG).show()
    private fun allowed(value:Uri)=runCatching {
        value.authority=="com.android.externalstorage.documents" && DC.getTreeDocumentId(value)==scanRoot &&
            contentResolver.persistedUriPermissions.any { it.uri==value && it.isReadPermission && it.isWritePermission }
    }.getOrDefault(false)
    private val grant=registerForActivityResult(ActivityResultContracts.OpenDocumentTree()) { value ->
        if(value!=null) {
            val ok=runCatching {
                require(value.authority=="com.android.externalstorage.documents" && DC.getTreeDocumentId(value)==scanRoot)
                contentResolver.takePersistableUriPermission(value,Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
                check(allowed(value))
            }.isSuccess
            if(ok) {
                tree=value
                stack.clear()
                prefs.edit().putString("tree",value.toString()).apply()
                load()
            } else toast(R.string.scan_wrong_root)
        }
    }
    private val other=registerForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { files ->
        if(files.isNotEmpty()) { chosen.addAll(files); submit() }
    }

    override fun onCreate(state:Bundle?) {
        super.onCreate(state)
        root=ui.column()
        setContentView(root)
        ViewCompat.setOnApplyWindowInsetsListener(root) { view,ins ->
            val p=ins.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime() or WindowInsetsCompat.Type.displayCutout())
            view.setPadding(p.left+ui.dp(14),p.top,p.right+ui.dp(14),p.bottom)
            ins
        }
        field=EditText(this).apply {
            setSingleLine()
            setSelectAllOnFocus(true)
            setText(state?.getString("name") ?: intent.getStringExtra("name")?.ifBlank { null } ?: getString(R.string.blank_default))
            hint=getString(R.string.pdf_name)
            doAfterTextChanged { update() }
        }
        tree=prefs.getString("tree",null)?.let { Uri.parse(it) }?.takeIf(::allowed)
        if(tree!=null) state?.getStringArrayList("path")?.chunked(2)?.forEach { stack.add(it[0] to it[1]) }
        state?.getStringArrayList("selected")?.forEach { chosen.add(Uri.parse(it)) }
        onBackPressedDispatcher.addCallback(this,object:OnBackPressedCallback(true) {
            override fun handleOnBackPressed()=back()
        })
        load()
    }

    override fun onSaveInstanceState(out:Bundle) {
        out.putString("name",field.text.toString())
        out.putStringArrayList("path",ArrayList(stack.flatMap { listOf(it.first,it.second) }))
        out.putStringArrayList("selected",ArrayList(chosen.map { it.toString() }))
        super.onSaveInstanceState(out)
    }
    override fun onDestroy() { ticket++; io.shutdownNow(); super.onDestroy() }
    private fun result()=Intent().putExtra("destination",saving).putExtra("name",field.text.toString())
    private fun back() {
        when {
            query!=null -> { root.keyboard(false); query=null; layout() }
            !saving && stack.isNotEmpty() -> { stack.removeAt(stack.lastIndex); load() }
            else -> { setResult(RESULT_CANCELED,result()); finish() }
        }
    }
    private fun load() {
        val token=++ticket
        val base=tree
        entries=emptyList()
        query=null
        loading=base!=null
        layout()
        if(base==null) return
        val uri=DC.buildChildDocumentsUriUsingTree(base,parentId)
        io.execute {
            val data=runCatching {
                requireNotNull(contentResolver.query(uri,arrayOf(Doc.COLUMN_DOCUMENT_ID,Doc.COLUMN_DISPLAY_NAME,Doc.COLUMN_MIME_TYPE),null,null,null)).use { cursor ->
                    buildList<Entry> {
                        while(cursor.moveToNext()) {
                            val dir=cursor.getString(2)==Doc.MIME_TYPE_DIR
                            add(Entry(cursor.getString(0),cursor.getString(1),dir))
                        }
                    }.sortedWith(compareByDescending<Entry> { it.folder }.thenBy { it.name.lowercase() })
                }
            }
            runOnUiThread {
                if(token!=ticket || isFinishing) return@runOnUiThread
                loading=false
                data.onSuccess { entries=it }.onFailure { tree=null; stack.clear(); toast(R.string.work_error) }
                layout()
            }
        }
    }

    private fun createFolder() {
        val base=tree ?: return
        val parent=DC.buildDocumentUriUsingTree(base,parentId)
        val name=EditText(this).apply { setSingleLine() }
        val dialog=AlertDialog.Builder(this).setTitle(R.string.pdf_new_folder).setView(name)
            .setPositiveButton(android.R.string.ok,null).setNegativeButton(R.string.cam_keep,null).show()
        dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
            val value=name.text.toString().trim()
            if(!validScanName(value) || entries.any { it.name.equals(value,true) }) {
                name.error=getString(R.string.work_invalid)
                return@setOnClickListener
            }
            dialog.dismiss()
            loading=true
            layout()
            io.execute {
                val ok=runCatching { DC.createDocument(contentResolver,parent,Doc.MIME_TYPE_DIR,value)!=null }.getOrDefault(false)
                runOnUiThread { if(!isDestroyed && !isFinishing) { if(!ok) toast(R.string.work_error); load() } }
            }
        }
    }
    private fun filename():String {
        var base=field.text.toString().trim()
        while(base.endsWith(".pdf",true)) base=base.dropLast(4).trimEnd()
        return if(validScanName(base)) "$base.pdf" else ""
    }
    private fun update() {
        if(!::confirm.isInitialized) return
        confirm.isEnabled=!loading && if(saving) tree!=null && filename().isNotEmpty() && query==null else chosen.isNotEmpty()
        confirm.alpha=if(confirm.isEnabled) 1f else .38f
    }
    private fun submit() {
        val output=result()
        if(saving) {
            val base=tree ?: return
            val name=filename()
            if(name.isEmpty() || loading) return
            if(entries.any { it.name.equals(name,true) }) {
                field.setText(generateSequence(2) { it+1 }.map { "${name.dropLast(4)} ($it)" }
                    .first { candidate -> entries.none { it.name.equals("$candidate.pdf",true) } })
                field.error=getString(R.string.work_conflict)
                return
            }
            output.putExtra("name",name.dropLast(4))
            output.data=DC.buildDocumentUriUsingTree(base,parentId)
        } else {
            if(chosen.isEmpty()) return
            output.clipData=ClipData.newRawUri(null,chosen.first()).apply { chosen.drop(1).forEach { addItem(ClipData.Item(it)) } }
            output.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        setResult(RESULT_OK,output)
        finish()
    }
    private fun layout() {
        with(ui) {
            (field.parent as? ViewGroup)?.removeView(field)
            root.removeAllViews()
            root.put(row().apply {
                put(tool(R.drawable.home_back,str(R.string.back_home)) { back() })
                put(label(str(if(saving) R.string.scan_save_document else R.string.pdf_import),18,true),1f)
                confirm=tool(R.drawable.create_check,str(if(saving) R.string.pdf_save else R.string.tone_apply)) { submit() }
                put(confirm)
            })
            if(query==null) root.put(row().apply {
                put(label(str(R.string.app_name),15,true),1f)
                if(saving && tree!=null && !loading) put(tool(R.drawable.files_add_folder,str(R.string.pdf_new_folder)) { createFolder() })
                if(!loading) put(tool(R.drawable.home_search,str(R.string.files_search)) { query=""; layout() })
            }) else searchBar(root,R.id.scan_manager_search,R.string.files_search,query.orEmpty(),
                { entries.map { it.name } },{ back() },{ query=it; rows() }).keyboard(true)
            val path=row()
            path.put(link(R.string.scan_root) { stack.clear(); load() })
            stack.forEachIndexed { index,item ->
                path.put(label(" / "+item.second).tap {
                    while(stack.size>index+1) stack.removeAt(stack.lastIndex)
                    load()
                })
            }
            root.put(HorizontalScrollView(context).apply { addView(path) })
            list=column()
            root.addView(ScrollView(context).apply { addView(list) },LinearLayout.LayoutParams(-1,0,1f))
            if(saving) {
                root.put(label(str(R.string.pdf_name),13))
                root.put(row().apply { put(field,1f); put(label(".pdf")) })
            } else root.put(link(R.string.scan_other) { other.launch(arrayOf("application/pdf")) })
            rows()
        }
    }
    private fun rows() {
        with(ui) {
            list.removeAllViews()
            if(loading) list.put(ProgressBar(context))
            else if(tree==null) list.put(link(R.string.scan_access) {
                grant.launch(DC.buildDocumentUri("com.android.externalstorage.documents",scanRoot))
            }) else {
                for(e in entries) {
                    if(!e.name.contains(query.orEmpty(),true) || (!e.folder && !e.name.endsWith(".pdf",true))) continue
                    val uri=DC.buildDocumentUriUsingTree(requireNotNull(tree),e.id)
                    val tile=row().card()
                    tile.put(icon(if(e.folder) R.drawable.files_folder else R.drawable.home_pdf))
                    tile.put(label(e.name),1f,10)
                    if(uri in chosen) tile.put(icon(R.drawable.create_check,R.color.accent))
                    if(e.folder || !saving) tile.tap {
                        if(e.folder) { stack.add(e.id to e.name); load() }
                        else { if(!chosen.add(uri)) chosen.remove(uri); rows() }
                    }
                    list.put(tile,gap=6)
                }
                if(list.childCount==0) list.put(label(str(R.string.scan_no_files)))
            }
            update()
        }
    }
}
