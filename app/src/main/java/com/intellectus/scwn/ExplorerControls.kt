package com.intellectus.scwn

import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.PopupMenu
import androidx.core.view.doOnLayout

internal fun HomeViews.typeStrip(
    names: List<String>, initial: Set<Int>, choose: (Int) -> Unit
): View {
    val strip = HorizontalScrollView(context).apply { isHorizontalScrollBarEnabled = false }
    val line = View(context).apply { setBackgroundResource(R.drawable.bg_action) }
    val tabs = row()
    val labels = names.map { title ->
        label(title, 14, true).apply {
            gravity = Gravity.CENTER
            setPadding(dp(8), 0, dp(8), 0)
        }
    }
    fun select(indices: Set<Int>, animate: Boolean) {
        val index = indices.minOrNull() ?: 0
        labels.forEachIndexed { i, tab ->
            tab.isSelected = i in indices
            val check = if (indices.size > 1 && tab.isSelected) {
                context.getDrawable(R.drawable.panel_tick)?.mutate()?.apply {
                    setTint(context.getColor(R.color.accent))
                    setBounds(0, 0, dp(16), dp(16))
                }
            } else null
            tab.setCompoundDrawablesRelative(check, null, null, null)
            tab.setTextColor(context.getColor(if (tab.isSelected) R.color.accent else R.color.muted))
        }
        line.visibility = if (indices.size == 1) View.VISIBLE else View.INVISIBLE
        val tab = labels[index]
        val target = tab.left + (tab.width - dp(36)) / 2f
        line.animate().cancel()
        if (animate) line.animate().translationX(target).setDuration(190).start()
        else line.translationX = target
        strip.smoothScrollTo((target - strip.width / 2 + dp(18)).toInt(), 0)
    }
    labels.forEachIndexed { i, tab ->
        tabs.put(tab.tap { select(setOf(i), true); choose(i) })
        tab.minimumWidth = dp(((resources.configuration.screenWidthDp - 32) / names.size).coerceAtLeast(64))
    }
    strip.addView(FrameLayout(context).apply {
        addView(tabs)
        addView(line, FrameLayout.LayoutParams(dp(36), dp(3), Gravity.BOTTOM))
    })
    strip.doOnLayout { select(initial, false) }
    return strip
}

internal fun HomeViews.orderPopup(anchor: View, order: Int, choose: (Int) -> Unit) {
    val popup = PopupMenu(context, anchor)
    val criterion = order / 2
    val descending = if (criterion == 0) order == 1 else order % 2 == 0
    listOf(R.string.files_name, R.string.sort_date, R.string.sort_size).forEachIndexed { i, title ->
        popup.menu.add(1, i, i, title).isChecked = i == criterion
    }
    popup.menu.add(2, 3, 3, R.string.ascending).isChecked = !descending
    popup.menu.add(2, 4, 4, R.string.descending).isChecked = descending
    popup.menu.setGroupCheckable(1, true, true)
    popup.menu.setGroupCheckable(2, true, true)
    popup.setOnMenuItemClickListener {
        val key = if (it.groupId == 1) it.itemId else criterion
        val reverse = if (it.groupId == 2) it.itemId == 4 else descending
        choose(key * 2 + if (reverse == (key == 0)) 1 else 0)
        true
    }
    popup.show()
}

internal fun HomeViews.storageCard(low: Boolean, toggle: () -> Unit) = column().card().apply {
    setPadding(dp(14), dp(12), dp(14), dp(4))
    put(row().apply {
        put(icon(R.drawable.panel_disk, R.color.accent))
        put(label(str(R.string.files_storage), 15, true), 1f, 8)
    })
    val free = if (low) 2 else 76
    val other = 120 - free
    val segments = listOf(
        Triple(8, R.color.space_docs, str(R.string.storage_documents)),
        Triple(other, R.color.space_other, str(R.string.storage_other, other)),
        Triple(free, if (low) R.color.space_warning else R.color.space_free,
            if (low) str(R.string.storage_warning) else str(R.string.storage_free, free))
    )
    put(row().apply {
        segments.forEach { (amount, tint, _) ->
            put(View(context).apply {
                minimumHeight = dp(8)
                setBackgroundColor(context.getColor(tint))
            }, amount.toFloat())
        }
    }, gap = 12)
    segments.forEachIndexed { i, (_, tint, title) ->
        put(row().apply {
            addView(View(context).apply { setBackgroundColor(context.getColor(tint)) }, dp(10), dp(10))
            val warn = low && i == 2
            put(label(title, 13, warn, if (warn) R.color.destructive_text else R.color.ink), 1f, 8)
        }, gap = 6)
    }
    put(link(if (low) R.string.storage_restore else R.string.storage_simulate, toggle))
}
