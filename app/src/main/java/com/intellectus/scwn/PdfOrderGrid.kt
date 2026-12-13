package com.intellectus.scwn

import android.content.ClipData
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.DragEvent
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.core.view.setPadding

/** Keep card identities stable while the surrounding slots shift under the pointer. */
internal class PdfOrderGrid(
    context: Context, private val flow: CreateFlow, private val viewport: ScrollView,
    files: List<DemoEntry>
) : FrameLayout(context) {
    private val ui = CreateViews(context)
    private val gap = ui.dp(10)
    private var cellWidth = 0
    private var cellHeight = 0
    private var dragging: Int? = null
    private var original = -1
    private var pointerX = 0f
    private var pointerY = 0f
    private val cards = files.associate { it.id to tile(it) }

    private val edge = object : Runnable {
        override fun run() {
            val id = dragging ?: return
            val y = pointerY + top + (parent as View).top
            val step = when {
                y < ui.dp(52) -> -ui.dp(6)
                y > viewport.height - ui.dp(52) -> ui.dp(6)
                else -> return
            }
            if (!viewport.canScrollVertically(step)) return
            viewport.scrollBy(0, step)
            shift(id)
            postOnAnimation(this)
        }
    }

    init {
        cards.values.forEach { addView(it.view) }
        refresh()
        setOnDragListener { _, event ->
            val id = dragging
            if (id == null || event.localState !== this) return@setOnDragListener false
            when (event.action) {
                DragEvent.ACTION_DRAG_LOCATION, DragEvent.ACTION_DROP -> {
                    pointerX = event.x
                    pointerY = event.y - viewport.scrollY
                    shift(id)
                    removeCallbacks(edge)
                    if (event.action == DragEvent.ACTION_DRAG_LOCATION) postOnAnimation(edge)
                }
                DragEvent.ACTION_DRAG_EXITED -> removeCallbacks(edge)
                DragEvent.ACTION_DRAG_ENDED -> {
                    removeCallbacks(edge)
                    if (!event.result) relocate(id, original)
                    cards.getValue(id).view.alpha = 1f
                    dragging = null
                }
            }
            true
        }
    }

    private fun shift(id: Int) {
        val row = ((pointerY + viewport.scrollY) / (cellHeight + gap)).toInt()
        val column = if (pointerX < width / 2f) 0 else 1
        relocate(id, (row * 2 + column).coerceIn(0, childCount - 1))
    }

    private fun relocate(id: Int, target: Int) {
        val from = flow.ordered.indexOf(id)
        if (from == target || !flow.moveDocument(id, target)) return
        refresh()
        requestLayout()
    }

    private data class Tile(val view: View, val number: TextView, val up: View, val down: View)

    private fun tile(file: DemoEntry): Tile = with(ui) {
        val number = label("", 14, true, R.color.accent)
        fun arrow(direction: Int): View {
            val up = direction < 0
            return tool(if (up) R.drawable.join_up else R.drawable.join_down,
                str(if (up) R.string.join_up else R.string.join_down, file.name)) {
                relocate(file.id, flow.ordered.indexOf(file.id) + direction)
            }
        }
        val up = arrow(-1)
        val down = arrow(1)
        val card = column().card(R.drawable.create_tile).apply {
            elevation = 0f
            setPadding(dp(8))
            addView(ExamplePage(context, file), android.widget.LinearLayout.LayoutParams(-1, dp(112)))
            put(label(file.name, 14, true).apply {
                maxLines = 2
                ellipsize = android.text.TextUtils.TruncateAt.END
            }, gap = 6)
            put(label(resources.getQuantityString(R.plurals.page_count, file.pages, file.pages),
                12, color = R.color.muted))
            put(row().apply {
                gravity = Gravity.CENTER
                put(number, 1f)
                put(up)
                put(down)
            })
            setOnLongClickListener { source ->
                dragging = file.id
                original = flow.ordered.indexOf(file.id)
                val started = source.startDragAndDrop(ClipData.newPlainText("PDF", ""),
                    View.DragShadowBuilder(source), this@PdfOrderGrid, 0)
                if (started) source.alpha = 0.22f else dragging = null
                started
            }
        }
        Tile(card, number, up, down)
    }

    private fun refresh() {
        val order = flow.ordered
        order.forEachIndexed { i, id ->
            val tile = cards.getValue(id)
            tile.number.text = (i + 1).toString()
            tile.up.isEnabled = i > 0
            tile.down.isEnabled = i < order.lastIndex
            tile.up.alpha = if (tile.up.isEnabled) 1f else 0.25f
            tile.down.alpha = if (tile.down.isEnabled) 1f else 0.25f
        }
    }

    override fun onMeasure(widthSpec: Int, heightSpec: Int) {
        val w = MeasureSpec.getSize(widthSpec)
        cellWidth = ((w - gap) / 2).coerceAtLeast(1)
        val exact = MeasureSpec.makeMeasureSpec(cellWidth, MeasureSpec.EXACTLY)
        cellHeight = cards.values.maxOf { tile ->
            tile.view.measure(exact, MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED))
            tile.view.measuredHeight
        }
        cards.values.forEach {
            it.view.measure(exact, MeasureSpec.makeMeasureSpec(cellHeight, MeasureSpec.EXACTLY))
        }
        setMeasuredDimension(w, ((childCount + 1) / 2) * (cellHeight + gap) - gap)
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        flow.ordered.forEachIndexed { index, id ->
            val card = cards.getValue(id).view
            val left = (index % 2) * (cellWidth + gap)
            val top = (index / 2) * (cellHeight + gap)
            val animate = card.isLaidOut && (card.left != left || card.top != top)
            val x = card.x
            val y = card.y
            card.layout(left, top, left + cellWidth, top + cellHeight)
            if (animate) {
                card.animate().cancel()
                card.translationX = x - left
                card.translationY = y - top
                card.animate().translationX(0f).translationY(0f).setDuration(160).start()
            }
        }
    }
}

/** Synthetic first page. No bitmap allocation or access to storage. */
internal class ExamplePage(context: Context, private val file: DemoEntry) : View(context) {
    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        setMeasuredDimension(MeasureSpec.getSize(widthMeasureSpec), resolveSize(minimumHeight, heightMeasureSpec))
    }
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val title = file.name.substringBeforeLast('.').take(15)
    override fun onDraw(canvas: Canvas) {
        val scale = minOf(width / 90f, height / 112f)
        canvas.save()
        canvas.translate((width - 82 * scale) / 2, 0f)
        canvas.scale(scale, scale)
        paint.color = 0xFFDCE5F7.toInt()
        canvas.drawRoundRect(0f, 0f, 82f, 112f, 4f, 4f, paint)
        paint.color = Color.WHITE
        canvas.drawRoundRect(1f, 1f, 81f, 111f, 4f, 4f, paint)
        paint.color = 0xFF193662.toInt()
        paint.textSize = 6f
        canvas.drawText(title, 7f, 15f, paint)
        paint.color = context.getColor(if (file.id % 2 == 0) R.color.image_icon else R.color.action_end)
        canvas.drawRect(7f, 20f, 74f, 23f, paint)
        paint.color = 0xFFB6C5DA.toInt()
        repeat(10) { i ->
            val y = 30f + 6 * i
            canvas.drawRect(7f, y, 74f - ((i + file.id) % 4) * 6, y + 2, paint)
        }
        paint.color = context.getColor(R.color.pdf_icon)
        if (file.kind == FileKind.PDF) canvas.drawText(context.getString(R.string.pdf_mark), 7f, 102f, paint)
        canvas.restore()
    }
}
