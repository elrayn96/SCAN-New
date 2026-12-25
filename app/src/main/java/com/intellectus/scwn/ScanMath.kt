package com.intellectus.scwn

import kotlin.math.abs
import kotlin.math.roundToInt

internal class OutlineTracker {
    private var previous: FloatArray? = null
    private var lastTime = 0L

    fun update(candidate: FloatArray?, time: Long): FloatArray? {
        val old = previous
        previous = candidate
        val elapsed = time-lastTime
        lastTime = time
        if (candidate == null || old == null || elapsed > 300) return null
        val motion = candidate.indices.maxOf { abs(candidate[it]-old[it]) }
        if (motion > .12f) return null
        val weight = (.24f + motion*12).coerceAtMost(.95f)
        return FloatArray(8) { old[it]+weight*(candidate[it]-old[it]) }.also { previous = it }
    }
}

internal fun exposureIndex(position: Int, low: Int, high: Int): Int {
    val neutral = 0.coerceIn(low,high)
    val limit = if (position < 100) low else high
    return neutral + ((limit-neutral)*abs(position-100)/100f).roundToInt()
}

internal fun degrees(value: Int) = Math.floorMod(value,360)
internal fun notable(value: Int) = value%30 == 0 || value%45 == 0

// Persist the original cam_modes indices, including existing drafts.
internal val scanFamilies = listOf(listOf(2,3,4),listOf(0,1,9,6),listOf(5,8),listOf(7))
internal fun nearestFamily(centres: List<Int>, x: Int) = centres.indices.minBy { abs(centres[it]-x) }

internal fun megapixels(width: Int, height: Int): Double {
    require(width>0 && height>0)
    return width.toLong()*height/1_000_000.0
}

internal fun resolutionPriority(width: Int, height: Int, request: String): Int =
    if ("${width}x${height}"==request) 0 else 1
