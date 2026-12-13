package com.intellectus.scwn

import android.os.Bundle
import android.widget.*

internal class ReaderActivity : StudioBase() {
    private var pdf: StoredPdf? = null
    private var index = 0
    private var zoom = 1f
    private var token = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setup()
        val repo = store
        val id = intent.getStringExtra("id")
        job(R.string.files_open, {
            val file = repo.list().first { it.id == id }
            file.copy(count = pageCount(file.file))
        }) {
            pdf = it
            index = prefs.getInt("read:" + it.id,0).coerceIn(0,it.count-1)
            zoom = savedInstanceState?.getFloat("zoom",1f) ?: 1f
            redraw()
        }
    }

    override fun redraw() {
        val doc = pdf ?: return
        val request = ++token
        val position = index
        prefs.edit().putInt("read:" + doc.id,index).apply()
        body.removeAllViews()
        with(ui) {
            body.put(row().apply {
                put(tool(R.drawable.home_back,str(R.string.back_home)) { finish() })
                put(label(doc.file.name,16,true),1f)
                put(tool(R.drawable.files_share,str(R.string.files_share)) { send(doc) })
            })
            body.put(row().apply {
                put(tool(R.drawable.home_back,str(R.string.previous_page)) {
                    if (index>0) { index--; redraw() }
                }.apply { isEnabled = index>0 })
                put(centered(str(R.string.page_index,index+1,doc.count)),1f)
                put(tool(R.drawable.home_next,str(R.string.next_page)) {
                    if (index+1<doc.count) { index++; redraw() }
                }.apply { isEnabled = index+1<doc.count })
            })
            body.put(row().apply {
                put(link(R.string.zoom_less) { zoom = maxOf(1f,zoom-0.5f); redraw() },1f)
                put(link(R.string.zoom_more) { zoom = minOf(3f,zoom+0.5f); redraw() },1f)
                put(link(R.string.external_open) { send(doc,true) },1f)
            })
            val image = ImageView(context).apply {
                adjustViewBounds = true
                scaleType = ImageView.ScaleType.FIT_CENTER
                contentDescription = str(R.string.page_index,index+1,doc.count)
            }
            body.put(HorizontalScrollView(context).apply {
                addView(image,(maxOf(1,resources.displayMetrics.widthPixels-dp(32))*zoom).toInt(),-2)
            })
            val weak = java.lang.ref.WeakReference(this@ReaderActivity)
            val target = java.lang.ref.WeakReference(image)
            val repo = store
            val edge = minOf(2600,(1300*zoom).toInt())
            scanWorker.execute {
                if (weak.get()?.token == request) {
                    val result = runCatching { PageEngine(repo).renderPdf(doc.file,position,edge) }.getOrNull()
                    weak.get()?.runOnUiThread {
                        val reader = weak.get()
                        if (reader == null || reader.isDestroyed || reader.token != request) result?.recycle()
                        else if (result == null) reader.notice(R.string.job_error)
                        else {
                            target.get()?.setImageBitmap(result)
                        }
                    }
                }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putFloat("zoom",zoom)
        super.onSaveInstanceState(outState)
    }
}
