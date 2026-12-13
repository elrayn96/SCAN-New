package com.intellectus.scwn

import android.content.ClipData
import android.view.DragEvent
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import java.lang.ref.WeakReference

/** GridView recycles cells. Obsolete requests exit before decoding the source. */
internal class PagePicker(
    private val host: StudioActivity,
    pages: List<ScanPage>,
    private val applyOrder: (List<ScanPage>, Int) -> Unit,
    private val extract: (List<ScanPage>) -> Unit
) : BaseAdapter() {
    private val order = pages.indices.toMutableList()
    private val selected = mutableSetOf<Int>()
    private val originals = pages
    private var drag: Int? = null
    private var start = -1

    override fun getCount() = order.size
    override fun getItem(position: Int) = originals[order[position]]
    override fun getItemId(position: Int) = order[position].toLong()
    override fun hasStableIds() = true

    private class Cell(val row: LinearLayout, val preview: ImageView, val title: TextView) {
        @Volatile var request: Any? = null
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val ui = host.ui
        val cell = convertView?.tag as? Cell ?: with(ui) {
            val row = column().card()
            val preview = picture(R.drawable.home_doc)
            row.addView(preview, LinearLayout.LayoutParams(-1,dp(118)))
            val title = centered("")
            row.put(title)
            Cell(row,preview,title).also { row.tag = it }
        }
        val id = order[position]
        cell.row.alpha = if (id == drag) 0.4f else 1f
        cell.row.setBackgroundResource(if (id in selected) R.drawable.bg_badge else R.drawable.bg_panel)
        cell.title.text = host.getString(if (id in selected) R.string.selected_page else R.string.page_index,
            position+1,order.size)
        cell.preview.setImageResource(R.drawable.home_doc)
        val item = getItem(position)
        val token = Any()
        cell.request = token
        val weak = WeakReference(cell)
        val store = host.store
        scanWorker.execute {
            if (weak.get()?.request === token) {
                val bitmap = runCatching { PageEngine(store).render(item,280) }.getOrNull()
                if (bitmap != null) android.os.Handler(android.os.Looper.getMainLooper()).post {
                    val target = weak.get()
                    if (target != null && target.request === token && target.row.isAttachedToWindow)
                        target.preview.setImageBitmap(bitmap)
                    else bitmap.recycle()
                }
            }
        }
        return cell.row
    }

    fun show() {
        val grid = GridView(host).apply {
            numColumns = 2
            horizontalSpacing = host.ui.dp(8)
            verticalSpacing = horizontalSpacing
            adapter = this@PagePicker
        }
        val dialog = AlertDialog.Builder(host).setTitle(R.string.order_pages)
            .setView(grid).setNegativeButton(R.string.files_cancel,null)
            .setPositiveButton(R.string.confirm_demo,null)
            .setNeutralButton(R.string.extract_many,null).show()
        grid.setOnItemClickListener { _,_,_,value ->
            val key = value.toInt()
            if (!selected.add(key)) selected.remove(key)
            notifyDataSetChanged()
        }
        grid.setOnItemLongClickListener { _,view,position,value ->
            start = position
            drag = value.toInt()
            val ok = view.startDragAndDrop(ClipData.newPlainText("page",""),
                View.DragShadowBuilder(view),grid,0)
            if (!ok) drag = null
            ok
        }
        grid.setOnDragListener { _,event ->
            val key = drag
            if (key == null || event.localState !== grid) return@setOnDragListener false
            when (event.action) {
                DragEvent.ACTION_DRAG_LOCATION, DragEvent.ACTION_DROP -> {
                    val target = grid.pointToPosition(event.x.toInt(),event.y.toInt())
                    if (target in order.indices && order[target] != key) {
                        order.remove(key)
                        order.add(target,key)
                        notifyDataSetChanged()
                    }
                    if (event.y < host.ui.dp(36)) grid.smoothScrollBy(-host.ui.dp(42),110)
                    if (event.y > grid.height-host.ui.dp(36)) grid.smoothScrollBy(host.ui.dp(42),110)
                }
                DragEvent.ACTION_DRAG_ENDED -> {
                    if (!event.result) { order.remove(key); order.add(start,key) }
                    drag = null
                    notifyDataSetChanged()
                }
            }
            true
        }
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val position = order.indexOfFirst { it in selected }.coerceAtLeast(0)
            dialog.dismiss()
            applyOrder(order.map { originals[it] },position)
        }
        dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener {
            if (selected.isEmpty()) host.notice(R.string.need_selection)
            else {
                dialog.dismiss()
                extract(order.filter { it in selected }.map { originals[it] })
            }
        }
        dialog.setOnDismissListener {
            for (i in 0 until grid.childCount) (grid.getChildAt(i).tag as? Cell)?.request = null
            grid.adapter = null
        }
    }
}
