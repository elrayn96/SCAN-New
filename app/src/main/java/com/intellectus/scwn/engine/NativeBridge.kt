package com.intellectus.scwn.engine

object NativeBridge {

    init {
        System.loadLibrary("scan_native")
    }

    external fun getEngineVersion(): String

    external fun add(first: Int, second: Int): Int
}