package com.intellectus.scwn

internal object ScanTime {
    @Volatile var enabled=false
    fun bitmap(label: String, value: android.graphics.Bitmap) {
        if (enabled) android.util.Log.d("ScanTiming","$label ${value.width}x${value.height} bytes=${value.allocationByteCount}")
    }
    fun start()=if (enabled) System.nanoTime() else 0L
    fun end(label: String, start: Long) {
        if (enabled && start!=0L) android.util.Log.d("ScanTiming","$label us=${(System.nanoTime()-start)/1000}")
    }
    inline fun <T> measure(label: String, block: () -> T): T {
        val start=start()
        return try { block() } finally { end(label,start) }
    }
}
