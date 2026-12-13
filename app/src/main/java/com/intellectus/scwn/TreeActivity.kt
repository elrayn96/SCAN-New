package com.intellectus.scwn

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.DocumentsContract as Docs
import android.widget.EditText
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import java.io.InterruptedIOException

/** IDs are opaque to the client. Only the provider supplies descendants. */
internal class TreeActivity : StudioBase() {
    private data class Entry(val id: String, val name: String, val folder: Boolean)
    private val path = mutableListOf<Entry>()
    private lateinit var tree: Uri
    private val up = object : OnBackPressedCallback(true) {
        override fun handleOnBackPressed() {
            if (path.size <= 1) finish() else {
                path.removeAt(path.lastIndex)
                redraw()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setup()
        onBackPressedDispatcher.addCallback(this,up)
        val value = prefs.getString("tree",null)
        if (value == null) { finish(); return }
        tree = Uri.parse(value)
        path.add(Entry(Docs.getTreeDocumentId(tree),getString(R.string.storage_location),true))
        if (savedInstanceState?.getString("root") == value) {
            val names = savedInstanceState.getStringArrayList("names").orEmpty()
            savedInstanceState.getStringArrayList("ids")?.forEachIndexed { i,id ->
                path.add(Entry(id,names[i],true))
            }
        }
        redraw()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        if (::tree.isInitialized) {
            outState.putString("root",tree.toString())
            outState.putStringArrayList("names",ArrayList(path.drop(1).map { it.name }))
            outState.putStringArrayList("ids",ArrayList(path.drop(1).map { it.id }))
        }
        super.onSaveInstanceState(outState)
    }

    override fun redraw() {
        val current = path.last()
        val root = tree
        val resolver = contentResolver
        val children = Docs.buildChildDocumentsUriUsingTree(root,current.id)
        body.removeAllViews()
        body.addView(ui.link(R.string.back_home) { up.handleOnBackPressed() })
        path.forEachIndexed { i,folder ->
            with(ui) {
                body.put(label(folder.name,16,true).tap {
                    if (!busy && i < path.lastIndex) {
                        path.subList(i+1,path.size).clear()
                        redraw()
                    }
                })
            }
        }
        job(R.string.storage_location,{ stop ->
            val entries = mutableListOf<Entry>()
            val columns = arrayOf(Docs.Document.COLUMN_DOCUMENT_ID,Docs.Document.COLUMN_DISPLAY_NAME,
                Docs.Document.COLUMN_MIME_TYPE)
            requireNotNull(resolver.query(children,columns,null,null,null)).use { cursor ->
                while (cursor.moveToNext()) {
                    if (stop()) throw InterruptedIOException()
                    val type = cursor.getString(2)
                    val folder = type == Docs.Document.MIME_TYPE_DIR
                    if (folder || type == "application/pdf")
                        entries.add(Entry(cursor.getString(0),cursor.getString(1).orEmpty(),folder))
                }
            }
            entries.sortedWith(compareByDescending<Entry> { it.folder }.thenBy { it.name.lowercase() })
        }) { entries ->
            with(ui) {
                body.put(link(R.string.new_directory) {
                    val field = EditText(this@TreeActivity).apply { setSingleLine() }
                    AlertDialog.Builder(this@TreeActivity).setTitle(R.string.new_directory).setView(field)
                        .setNegativeButton(R.string.files_cancel,null)
                        .setPositiveButton(R.string.confirm_demo) { _,_ ->
                            val name = field.text.toString().trim()
                            if (name.isBlank() || name.startsWith('.') || name.toByteArray().size > 210 ||
                                name.any { it.isISOControl() || it == '/' || it == '\\' } ||
                                entries.any { it.name.equals(name,true) }) notice(R.string.blank_invalid)
                            else job(R.string.new_directory,{
                                requireNotNull(Docs.createDocument(resolver,
                                    Docs.buildDocumentUriUsingTree(root,current.id),Docs.Document.MIME_TYPE_DIR,name))
                            }) { redraw() }
                        }.show()
                })
                if (entries.isEmpty()) body.put(centered(str(R.string.no_tree_pdfs)))
                entries.forEach { item ->
                    body.put(label(str(if (item.folder) R.string.tree_directory else R.string.tree_import,
                        item.name)).card().tap {
                        if (item.folder) {
                            if (path.none { it.id == item.id }) {
                                path.add(item)
                                redraw()
                            } else notice(R.string.job_error)
                        } else {
                            val uri = Docs.buildDocumentUriUsingTree(root,item.id)
                            startActivity(Intent(this@TreeActivity,StudioActivity::class.java)
                                .putExtra("mode","PDF").putParcelableArrayListExtra("input",arrayListOf(uri)))
                        }
                    },gap=10)
                }
            }
        }
    }
}
