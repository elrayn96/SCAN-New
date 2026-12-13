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

    // Return a signed offset in page widths. At an edge, approach 6% asymptotically.
    fun offset(x: Float, index: Int, count: Int, width: Int): Float {
        if (!horizontal || width <= 0) return 0f
        val delta = (x - startX) / width
        val outside = (index == 0 && delta > 0) || (index == count - 1 && delta < 0)
        return if (outside) delta / (4f + abs(delta) / 0.06f) else delta.coerceIn(-1f, 1f)
    }

    fun finish(x: Float, y: Float, index: Int, count: Int, velocity: Float = 0f): Int {
        val dx = x - startX
        // Velocity is measured in dp/s. A strong reverse flick cancels the change.
        val flick = abs(velocity) >= 800f && abs(dx) >= 2 * slop
        val farEnough = if (flick) velocity * dx > 0 else abs(dx) >= distance
        val accepted = horizontal && farEnough && abs(dx) > abs(y - startY) * 1.5f
        cancel()
        if (!accepted) return index
        return (index + if (dx < 0) 1 else -1).coerceIn(0, count - 1)
    }
}
