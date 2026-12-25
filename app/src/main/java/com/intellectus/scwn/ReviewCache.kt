package com.intellectus.scwn

import android.graphics.Bitmap
import android.util.LruCache

/** One session, immutable JPEGs. Never recycle a bitmap still being drawn. */
internal class ReviewCache {
    private data class Key(val page: Shot, val edit: PageEdit?, val size: Int)
    private val bytes = (Runtime.getRuntime().maxMemory()/8).coerceAtMost(24L*1024*1024).toInt()
    private val images = object : LruCache<Key,Bitmap>(bytes) {
        override fun sizeOf(key: Key, value: Bitmap) = value.allocationByteCount
    }
    private data class Proposal(val corners: List<Float>?)
    private val proposals = LruCache<Shot,Proposal>(256)

    // The decoder is serial. Memoise misses too, separately from manual edits.
    fun detect(page: Shot, source: Bitmap): List<Float>? {
        val known = proposals.get(page)
        if (known != null) return known.corners
        return PageImage.detect(source).also { proposals.put(page,Proposal(it)) }
    }
    private fun hit(key:Key):Bitmap? = images.get(key)?.also {
        if(ScanTime.enabled) android.util.Log.d("ScanTiming","cacheHit size=${key.size} edited=${key.edit!=null}")
    }
    fun read(page: Shot, size: Int): Bitmap? {
        val key = Key(page,null,size)
        return hit(key) ?: PageImage.read(page,size)?.also { images.put(key,it) }
    }
    fun rendered(page: Shot, edit: PageEdit, size: Int, source: () -> Bitmap): Bitmap {
        val key = Key(page,edit,size)
        return hit(key) ?: ScanTime.measure(if (size<=180) "thumbnail" else "render") { PageImage.rectify(source(),edit) }.also { images.put(key,it) }
    }
    fun clear() = images.evictAll()
}
