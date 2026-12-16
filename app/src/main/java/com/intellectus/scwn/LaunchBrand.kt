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
    fun decorate(layer: FrameLayout, remove: () -> Unit) = with(ui) {
        layer.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
        if (layer.height > dp(256)) {
            layer.addView(label(str(R.string.app_name), 21, true), FrameLayout.LayoutParams(
                -2, -2, Gravity.TOP or Gravity.CENTER_HORIZONTAL
            ).apply { topMargin = layer.height / 2 + dp(56) })
        }
        val footer = label(str(R.string.intellectus), 14, true, R.color.muted)
        footer.gravity = Gravity.CENTER
        layer.addView(footer, FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM).apply {
            bottomMargin = dp(32)
        })
        layer.animate().alpha(0f).setDuration(260)
            .setInterpolator(android.view.animation.AccelerateInterpolator()).withEndAction { remove() }
    }
    if (Build.VERSION.SDK_INT >= 31) {
        splashScreen.setOnExitAnimationListener { splash ->
            decorate(splash) { splash.remove() }
        }
    } else {
        val root = findViewById<FrameLayout>(android.R.id.content)
        val layer = FrameLayout(this).apply { setBackgroundResource(R.drawable.start_window) }
        root.addView(layer)
        layer.doOnPreDraw { decorate(layer) { root.removeView(layer) } }
    }
}
