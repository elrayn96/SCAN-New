package com.intellectus.scwn

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.StateListAnimator
import android.animation.ValueAnimator
import android.view.View

internal fun View.scanPress() {
    if (!ValueAnimator.areAnimatorsEnabled()) return
    fun scale(target: Float) = AnimatorSet().apply {
        playTogether(ObjectAnimator.ofFloat(this@scanPress, View.SCALE_X,target),
            ObjectAnimator.ofFloat(this@scanPress, View.SCALE_Y,target))
        duration = 95L
    }
    stateListAnimator = StateListAnimator().apply {
        addState(intArrayOf(android.R.attr.state_pressed,android.R.attr.state_enabled),scale(.95f))
        addState(intArrayOf(),scale(1f))
    }
}

internal fun View.scanReveal() {
    animate().cancel()
    alpha = 1f
    if (ValueAnimator.areAnimatorsEnabled()) {
        alpha=.65f
        animate().alpha(1f).setDuration(115).start()
    }
}
