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
        Creation.BLANK -> icon(R.drawable.action_blank, R.color.ink, 36)
        Creation.JOIN -> icon(R.drawable.action_merge, R.color.accent, 36)
    }
}

internal fun HomeViews.importChoices(anchor: View, launch: (Creation) -> Unit) {
    androidx.appcompat.widget.PopupMenu(context, anchor).apply {
        menu.add(0, 1, 0, R.string.import_images_choice).setIcon(context.getDrawable(R.drawable.home_image)?.mutate()?.apply { setTint(context.getColor(R.color.import_photo)) })
        menu.add(0, 2, 1, R.string.pdf_mark).setIcon(context.getDrawable(R.drawable.import_pdf)?.mutate()?.apply { setTint(context.getColor(R.color.import_pdf)) })
        setForceShowIcon(true)
        setOnMenuItemClickListener {
            launch(if (it.itemId == 1) Creation.IMAGES else Creation.PDF)
            true
        }
        show()
    }
}

internal fun HomeViews.creationActions(parent: LinearLayout, launch: (Creation) -> Unit) {
    val choices = listOf(
        Triple(Creation.SCAN, R.drawable.home_scan, R.color.accent),
        Triple(null, R.drawable.action_import, R.color.image_icon),
        Triple(Creation.BLANK, R.drawable.action_blank, R.color.ink),
        Triple(Creation.JOIN, R.drawable.action_merge, R.color.merge_icon)
    )
    choices.chunked(if (compact || resources.configuration.screenWidthDp < 380) 2 else 4).forEach { group ->
        parent.put(cardRow().apply {
            group.forEachIndexed { i, (action, image, tint) ->
                val tile = column().card(R.drawable.create_tile).apply {
                    elevation = 0f
                    gravity = Gravity.CENTER
                    setPadding(dp(4), dp(10), dp(4), dp(10))
                    put(icon(image, tint, 26))
                    put(label(str(action?.title ?: R.string.import_action), 12, true).apply {
                        gravity = Gravity.CENTER
                    }, gap = 5)
                }
                put(tile.tap {
                    if (action == null) importChoices(tile, launch) else launch(action)
                }, 1f, if (i == 0) 0 else 6)
            }
        }, gap = 10)
    }
}
