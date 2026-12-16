package com.intellectus.scwn

import android.animation.ValueAnimator
import android.view.MotionEvent
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import androidx.activity.OnBackPressedCallback
import androidx.core.view.doOnLayout
import androidx.core.view.isVisible

/** Rotate only the glyph. The touch target and accessibility bounds stay fixed. */
class CreateButton(context: android.content.Context, attrs: android.util.AttributeSet) :
    androidx.appcompat.widget.AppCompatImageButton(context, attrs) {
    var iconAngle = 0f
        set(value) {
            field = value
            invalidate()
        }

    override fun onDraw(canvas: android.graphics.Canvas) {
        val checkpoint = canvas.save()
        canvas.rotate(iconAngle, width / 2f, height / 2f)
        super.onDraw(canvas)
        canvas.restoreToCount(checkpoint)
    }
}

/** The host ends at the top of the dock, including when system insets change. */
internal class CreateSheet(private val host: MainActivity) {
    private val layer = host.findViewById<FrameLayout>(R.id.creation_layer)
    private val panel = host.layoutInflater.inflate(R.layout.create_sheet, layer, false) as DragSurface
    private val button = host.findViewById<CreateButton>(R.id.create)
    private val dock = host.findViewById<LinearLayout>(R.id.dock)
    private val page = host.findViewById<View>(R.id.page)
    private var motion: ValueAnimator? = null
    private var progress = 0f
    var open = false
        private set
    private val back = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() = show(false)
    }

    init {
        host.onBackPressedDispatcher.addCallback(host, back)
        layer.setOnClickListener { show(false) }
        panel.isClickable = true
        panel.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ -> draw(progress) }
        HomeViews(host).creationActions(panel.findViewById(R.id.create_options)) {
            show(false)
            host.openCreation(it)
        }
        val handle = panel.findViewById<View>(R.id.create_handle)
        handle.setOnClickListener { show(false) }
        panel.movePanel = { distance ->
            motion?.cancel()
            draw((1f - distance / panel.height.coerceAtLeast(1)).coerceIn(0f, 1f))
        }
        panel.settle = { dismiss -> show(!dismiss) }
    }

    private fun draw(value: Float) {
        progress = value
        panel.translationY = panel.height * (1f - value)
        button.iconAngle = 135f * value
        layer.setBackgroundColor(android.graphics.Color.argb((80 * value).toInt(), 0, 0, 0))
        if (!open && value == 0f) {
            layer.isVisible = false
            layer.removeView(panel)
        }
    }

    fun show(visible: Boolean) {
        motion?.cancel()
        open = visible
        back.isEnabled = visible
        if (visible) host.currentFocus?.keyboard(false)
        button.contentDescription = host.getString(if (visible) R.string.close else R.string.create)
        button.tooltipText = button.contentDescription
        val importance = if (visible) View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
            else View.IMPORTANT_FOR_ACCESSIBILITY_AUTO
        page.importantForAccessibility = importance
        dock.importantForAccessibility = importance
        for (i in 0 until dock.childCount) dock.getChildAt(i).isEnabled = !visible
        dock.setOnClickListener(if (visible) View.OnClickListener { show(false) } else null)
        dock.isClickable = visible
        if (panel.parent == null) layer.addView(panel)
        layer.isVisible = true
        if (visible) panel.findViewById<View>(R.id.create_handle).requestFocus()
        else button.requestFocus()
        panel.doOnLayout {
            if (visible != open) return@doOnLayout
            val target = if (visible) 1f else 0f
            if (!ValueAnimator.areAnimatorsEnabled()) draw(target)
            else motion = ValueAnimator.ofFloat(progress, target).apply {
                duration = 200
                addUpdateListener { draw(it.animatedValue as Float) }
                start()
            }
        }
    }
}
