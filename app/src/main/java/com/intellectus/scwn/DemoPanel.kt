package com.intellectus.scwn

import android.content.Context
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import androidx.appcompat.app.AlertDialog
import androidx.core.view.setPadding

internal abstract class DemoPanel(context: Context, val state: InterfaceState, pageId: Int) :
    CreateViews(context) {
    val body = column().apply { setPadding(dp(16)) }
    val page = ScrollView(context).apply {
        id = pageId
        isSaveEnabled = false
        addView(body)
    }
    fun items(res: Int) = resources.getStringArray(res)
    fun notice(message: Int = R.string.pending_demo) {
        AlertDialog.Builder(context).setTitle(R.string.demo).setMessage(message)
            .setPositiveButton(R.string.close, null).show()
    }

    abstract fun back(): Boolean
    abstract fun render()

    fun heading(title: String, titleId: Int, root: Boolean, end: View? = null) {
        body.removeAllViews()
        page.scrollTo(0, 0)
        body.put(row().apply {
            if (!root) put(tool(R.drawable.home_back, str(R.string.back_home)) { back() })
            else if (titleId == R.id.feed_title) put(icon(R.drawable.ic_activity, R.color.accent, 26))
            put(label(title, if (root) 23 else 20, true).apply {
                id = titleId
                accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            }, 1f, if (root && titleId == R.id.feed_title) 10 else 0)
            if (end != null) put(end)
        })
        body.put(label(str(R.string.temporary), 12, color = R.color.muted), gap = 4)
    }

    fun section(name: String) = body.put(label(name, 17, true), gap = 18)

    fun surface(): LinearLayout = row().card().apply {
        elevation = 0f
        minimumHeight = dp(52)
        setPadding(dp(12), dp(9), dp(12), dp(9))
    }

    fun badge(res: Int, tint: Int = R.color.accent) = icon(res, tint, 36).apply {
        setBackgroundResource(R.drawable.bg_badge)
        setPadding(dp(7))
    }

    fun line(name: String, note: String = "", symbol: Int? = null,
             tint: Int = R.color.accent, action: (() -> Unit)? = null) {
        body.put(surface().apply {
            if (symbol != null) put(badge(symbol, tint))
            put(column().apply {
                put(label(name, 15, true))
                if (note.isNotEmpty()) put(label(note, 13, color = R.color.muted), gap = 2)
            }, 1f, if (symbol == null) 0 else 10)
            if (action != null) {
                put(icon(R.drawable.home_next, size = 18), gap = 6)
                tap(action)
            }
        }, gap = 8)
    }

    fun choices(names: List<String>, selected: Int, choose: (Int) -> Unit) {
        val columns = if (compact || resources.configuration.screenWidthDp < 390) 2 else names.size
        names.indices.chunked(columns).forEach { group ->
            body.put(cardRow().apply {
                for (i in group) {
                    val active = i == selected
                    put(label(names[i], 13, true, if (active) white else R.color.ink).apply {
                        gravity = Gravity.CENTER
                        setPadding(dp(4))
                        isSelected = active
                    }.card(if (active) R.drawable.home_banner else R.drawable.bg_panel)
                        .tap { choose(i) }, 1f, if (i == group.first()) 0 else 4)
                }
            }, gap = 8)
        }
    }
}
