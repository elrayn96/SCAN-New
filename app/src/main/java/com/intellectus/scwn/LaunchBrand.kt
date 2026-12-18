package com.intellectus.scwn

import android.animation.ValueAnimator
import android.app.Activity
import android.os.Build
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

/** Lay out the complete brand before the first app frame, outside the OS icon mask. */
internal fun Activity.brandLaunch() {
    val root = findViewById<FrameLayout>(android.R.id.content)
    val layer = object : FrameLayout(this) {
        var reveal: (() -> Unit)? = null
        override fun onWindowFocusChanged(hasWindowFocus: Boolean) {
            super.onWindowFocusChanged(hasWindowFocus)
            if (hasWindowFocus) postOnAnimation { reveal?.invoke() }
        }
    }.apply {
        setBackgroundResource(R.color.canvas_base)
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
    }
    with(HomeViews(this)) {
        val mark = column().apply {
            gravity = Gravity.CENTER
            val size = dp(96)
            addView(ImageView(context).apply {
                setImageResource(R.mipmap.ic_launcher)
                scaleType = ImageView.ScaleType.FIT_CENTER
            }, size, size)
            put(label(str(R.string.app_name), 21, true).apply { gravity = Gravity.CENTER }, gap = 8)
        }
        val footer = column().apply {
            put(label(str(R.string.brand_from), 12, color = R.color.muted).apply { gravity = Gravity.CENTER })
            put(label(str(R.string.intellectus), 15, true).apply { gravity = Gravity.CENTER })
        }
        layer.addView(mark, FrameLayout.LayoutParams(-2, -2, Gravity.CENTER))
        mark.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
            mark.translationY = (mark.height - dp(96)) / 2f + (layer.paddingBottom - layer.paddingTop) / 2f
        }
        layer.addView(footer, FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL)
            .apply { bottomMargin = dp(16) })
    }
    ViewCompat.setOnApplyWindowInsetsListener(layer) { view, insets ->
        val safe = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
        view.setPadding(safe.left, safe.top, safe.right, safe.bottom)
        insets
    }
    root.addView(layer)
    fun revealHome() {
        if (layer.reveal == null) return
        layer.reveal = null
        layer.postOnAnimation {
            if (ValueAnimator.areAnimatorsEnabled()) {
                layer.animate().alpha(0f).setDuration(260)
                    .setInterpolator(android.view.animation.AccelerateInterpolator())
                    .withEndAction { root.removeView(layer) }
            } else root.removeView(layer)
        }
    }
    layer.reveal = ::revealHome
    if (Build.VERSION.SDK_INT >= 31) {
        splashScreen.setOnExitAnimationListener { splash ->
            splash.remove()
            revealHome()
        }
    }
}
