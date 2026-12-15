package com.intellectus.scwn

import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.PopupMenu
import androidx.core.view.doOnLayout

internal fun HomeViews.typeStrip(
    names: List<String>, initial: Int, choose: (Int) -> Unit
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
    fun select(index: Int, animate: Boolean) {
        labels.forEachIndexed { i, tab ->
            tab.isSelected = i == index
            tab.setTextColor(context.getColor(if (tab.isSelected) R.color.accent else R.color.muted))
        }
        val tab = labels[index]
        val target = tab.left + (tab.width - dp(36)) / 2f
        line.animate().cancel()
        if (animate) line.animate().translationX(target).setDuration(190).start()
        else line.translationX = target
        strip.smoothScrollTo((target - strip.width / 2 + dp(18)).toInt(), 0)
    }
    labels.forEachIndexed { i, tab ->
        tabs.put(tab.tap { select(i, true); choose(i) })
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
