package com.intellectus.scwn

import android.content.Context
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.setPadding

internal open class HomeViews(val context: Context) {
    val resources get() = context.resources
    val compact get() = resources.configuration.screenWidthDp < 340 ||
        resources.configuration.fontScale > 1.15f

    fun dp(value: Int) = (value * resources.displayMetrics.density + 0.5f).toInt()
    fun str(id: Int, vararg args: Any) = context.getString(id, *args)

    fun row() = LinearLayout(context).apply {
        gravity = Gravity.CENTER_VERTICAL
        isBaselineAligned = false
        clipChildren = false
    }

    // First let weighted cells wrap at their actual widths. Only then stretch
    // shorter siblings, so a wrap-content row never depends on its own height.
    fun cardRow(): LinearLayout = object : LinearLayout(context) {
        init {
            isBaselineAligned = false
            clipChildren = false
        }

        override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
            super.onMeasure(widthMeasureSpec, heightMeasureSpec)
            val available = (measuredHeight - paddingTop - paddingBottom).coerceAtLeast(0)
            for (i in 0 until childCount) {
                val cell = getChildAt(i)
                if (cell.visibility == View.GONE || cell.measuredHeight >= available) continue
                cell.measure(
                    View.MeasureSpec.makeMeasureSpec(cell.measuredWidth, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(available, View.MeasureSpec.EXACTLY)
                )
            }
        }
    }

    fun column() = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        clipChildren = false
    }

    fun LinearLayout.put(child: View, weight: Float = 0f, gap: Int = 0) {
        val vertical = orientation == LinearLayout.VERTICAL
        val width = when {
            vertical -> LinearLayout.LayoutParams.MATCH_PARENT
            weight > 0 -> 0
            else -> LinearLayout.LayoutParams.WRAP_CONTENT
        }
        addView(child, LinearLayout.LayoutParams(width, LinearLayout.LayoutParams.WRAP_CONTENT, weight).apply {
            if (vertical) topMargin = dp(gap) else marginStart = dp(gap)
        })
    }

    fun <T : View> T.card(background: Int = R.drawable.bg_panel): T = apply {
        setBackgroundResource(background)
        clipToOutline = true
        elevation = dp(1).toFloat()
    }

    fun <T : View> T.tap(action: () -> Unit): T = apply {
        minimumHeight = dp(48)
        minimumWidth = dp(48)
        isFocusable = true
        val attrs = context.obtainStyledAttributes(intArrayOf(android.R.attr.selectableItemBackground))
        foreground = attrs.getDrawable(0)
        attrs.recycle()
        setOnClickListener { action() }
    }

    fun label(value: String, size: Int = 15, bold: Boolean = false, color: Int = R.color.ink) =
        TextView(context).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(context.getColor(color))
            if (bold) setTypeface(typeface, Typeface.BOLD)
            gravity = Gravity.CENTER_VERTICAL
        }

    fun icon(image: Int, color: Int = R.color.ink, size: Int = 22) =
        ImageView(context).apply {
            setImageResource(image)
            setColorFilter(context.getColor(color))
            adjustViewBounds = true
            minimumWidth = dp(size)
            minimumHeight = dp(size)
            maxWidth = dp(size)
            maxHeight = dp(size)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }

    fun tool(image: Int, name: String, selected: Boolean = false, action: () -> Unit) =
        icon(image, if (selected) R.color.accent else R.color.ink, 48).apply {
            setPadding(dp(13))
            contentDescription = name
            isSelected = selected
            if (selected) setBackgroundResource(R.drawable.bg_badge)
        }.tap(action)

    fun link(name: Int, action: () -> Unit) =
        label(str(name), 14, true, R.color.accent).apply {
            gravity = Gravity.CENTER
            setPadding(dp(6))
        }.tap(action)
}
