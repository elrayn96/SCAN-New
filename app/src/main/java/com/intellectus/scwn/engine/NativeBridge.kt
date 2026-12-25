package com.intellectus.scwn.engine

object NativeBridge {

    init {
        System.loadLibrary("scan_native")
    }

    external fun process(bitmap: android.graphics.Bitmap, args: IntArray): Boolean

    external fun getEngineVersion(): String

    external fun detect(data: ByteArray, width: Int, height: Int): FloatArray?

    external fun add(first: Int, second: Int): Int
}