package com.intellectus.scwn

import android.graphics.Color
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDragHandleView

internal fun BottomSheetDialog.configurePanel() {
    window?.setDimAmount(0.32f)
    findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
        ?.setBackgroundColor(Color.TRANSPARENT)
    behavior.isDraggable = true
    behavior.skipCollapsed = true
    behavior.state = BottomSheetBehavior.STATE_EXPANDED
}

internal fun HomeViews.showPanel(dialog: BottomSheetDialog, panel: LinearLayout) {
    dialog.setContentView(DragSurface(context).apply {
        orientation = LinearLayout.VERTICAL
        isClickable = true
        movePanel = { translationY = it }
        settle = { dismiss ->
            if (dismiss) dialog.dismiss() else animate().translationY(0f).setDuration(150).start()
        }
        setBackgroundResource(R.drawable.create_panel)
        put(BottomSheetDragHandleView(dialog.context))
        addView(ScrollView(context).apply { isNestedScrollingEnabled = true; addView(panel) },
            LinearLayout.LayoutParams(-1, -2, 1f))
    })
    dialog.show()
    dialog.configurePanel()
}
