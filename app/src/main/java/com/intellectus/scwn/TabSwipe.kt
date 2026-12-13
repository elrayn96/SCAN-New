package com.intellectus.scwn

import kotlin.math.abs

/** Lock the first significant movement to one axis for the entire gesture. */
internal class TabSwipe(private val slop: Int, private val distance: Float) {
    private var startX = 0f
    private var startY = 0f
    private var tracking = false
    var horizontal = false
        private set

    fun start(x: Float, y: Float) {
        startX = x
        startY = y
        tracking = true
        horizontal = false
    }

    fun move(x: Float, y: Float) {
        if (!tracking || horizontal) return
        val dx = abs(x - startX)
        val dy = abs(y - startY)
        if (maxOf(dx, dy) <= slop) return
        horizontal = dx > dy * 1.5f
        tracking = horizontal
    }

    fun cancel() {
        tracking = false
        horizontal = false
    }

    fun finish(x: Float, y: Float, index: Int, count: Int): Int {
        val dx = x - startX
        val accepted = horizontal && abs(dx) >= distance && abs(dx) > abs(y - startY) * 1.5f
        cancel()
        if (!accepted) return index
        return (index + if (dx < 0) 1 else -1).coerceIn(0, count - 1)
    }
}
