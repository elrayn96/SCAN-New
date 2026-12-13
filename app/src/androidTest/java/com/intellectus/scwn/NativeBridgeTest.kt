package com.intellectus.scwn

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.intellectus.scwn.engine.NativeBridge
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NativeBridgeTest {

    @Test
    fun nativeLibraryLoads() {
        assertEquals(
            "0.0.1-alpha",
            NativeBridge.getEngineVersion()
        )
    }

    @Test
    fun nativeCalculationWorks() {
        assertEquals(
            42,
            NativeBridge.add(20, 22)
        )
    }
}