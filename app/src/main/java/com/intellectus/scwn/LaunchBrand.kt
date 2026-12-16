package com.intellectus.scwn

import android.animation.ValueAnimator
import android.app.Activity
import android.os.Build
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import androidx.core.view.doOnPreDraw

/** Decorate the system exit itself. No second launch activity or wait condition. */
internal fun Activity.brandLaunch() {
    if (!ValueAnimator.areAnimatorsEnabled()) return
    val ui = HomeViews(this)
    fun decorate(layer: FrameLayout, logoHeight: Int, remove: () -> Unit) = with(ui) {
        layer.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
        val half = layer.height / 2
        val offset = logoHeight / 2 + dp(6)
        val footer = label(str(R.string.intellectus), 14, true, R.color.muted)
        footer.gravity = Gravity.CENTER
        layer.addView(footer, FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM).apply {
            bottomMargin = dp(32)
        })
        if (half > offset + dp(88)) {
            layer.addView(label(str(R.string.app_name), 21, true), FrameLayout.LayoutParams(
                -2, -2, Gravity.TOP or Gravity.CENTER_HORIZONTAL
            ).apply { topMargin = half + offset })
        } else {
            footer.text = str(R.string.brand_compact, str(R.string.app_name), str(R.string.intellectus))
        }
        layer.animate().alpha(0f).setDuration(260)
            .setInterpolator(android.view.animation.AccelerateInterpolator()).withEndAction { remove() }
    }
    if (Build.VERSION.SDK_INT >= 31) {
        splashScreen.setOnExitAnimationListener { splash ->
            splash.iconView?.let { icon ->
                if (icon.height > 0) {
                    icon.scaleX = ui.dp(88).toFloat() / icon.height
                    icon.scaleY = icon.scaleX
                }
            }
            decorate(splash, ui.dp(88)) { splash.remove() }
        }
    } else {
        val root = findViewById<FrameLayout>(android.R.id.content)
        val layer = FrameLayout(this).apply { setBackgroundResource(R.drawable.start_window) }
        root.addView(layer)
        layer.doOnPreDraw { decorate(layer, ui.dp(88)) { root.removeView(layer) } }
    }
}
