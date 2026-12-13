package com.intellectus.scwn

import android.content.Context
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.core.view.setPadding

internal val Creation.title: Int get() = when (this) {
    Creation.SCAN -> R.string.scan_doc
    Creation.IMAGES -> R.string.images_import
    Creation.PDF -> R.string.pdf_import
    Creation.BLANK -> R.string.blank_doc
    Creation.JOIN -> R.string.join_docs
}

internal val Creation.hint: Int get() = when (this) {
    Creation.SCAN -> R.string.create_scan_hint
    Creation.IMAGES -> R.string.create_images_hint
    Creation.PDF -> R.string.create_pdf_hint
    Creation.BLANK -> R.string.create_blank_hint
    Creation.JOIN -> R.string.create_join_hint
}

internal open class CreateViews(context: Context) : HomeViews(context) {
    val white = android.R.color.white

    fun primary(name: Int, action: () -> Unit) = label(str(name), 16, true, white).apply {
        gravity = Gravity.CENTER
        setPadding(dp(12))
    }.card(R.drawable.home_banner).tap(action)

    fun centered(value: String, heading: Boolean = false) =
        label(value, if (heading) 20 else 15, heading, if (heading) R.color.ink else R.color.muted)
            .apply { gravity = Gravity.CENTER }

    fun picture(res: Int) = ImageView(context).apply {
        setImageResource(res)
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    fun symbol(kind: Creation): View = when (kind) {
        Creation.SCAN -> icon(R.drawable.home_scan, white, 40).apply {
            setPadding(dp(7))
            setBackgroundResource(R.drawable.home_banner)
        }
        Creation.IMAGES -> icon(R.drawable.home_image, R.color.image_icon, 36)
        Creation.PDF -> label(str(R.string.pdf_mark), 12, true, white).apply {
            gravity = Gravity.CENTER
            setPadding(dp(6), dp(10), dp(6), dp(8))
            setBackgroundResource(R.drawable.home_pdf)
        }
        Creation.BLANK -> icon(R.drawable.home_doc, R.color.ink, 36)
        Creation.JOIN -> icon(R.drawable.home_stack, R.color.accent, 36)
    }

    fun menuItem(kind: Creation, action: () -> Unit): LinearLayout = row().card(R.drawable.create_tile).apply {
        elevation = 0f
        setPadding(dp(12), dp(8), dp(12), dp(8))
        put(symbol(kind))
        put(column().apply {
            put(label(str(kind.title), 16, true))
            put(label(str(kind.hint), 13, color = R.color.muted), gap = 1)
        }, 1f, 12)
    }.tap(action)
}
