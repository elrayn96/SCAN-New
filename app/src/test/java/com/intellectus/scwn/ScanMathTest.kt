package com.intellectus.scwn

import org.junit.Assert.*
import org.junit.Test

class ScanMathTest {
    @Test fun principalSizesRequireCameraAndStreamSupport() {
        val standard = 4000 to 3000
        val large = 8000 to 6000
        val outputs = listOf(standard,standard,1920 to 1080,0 to 0)
        val groups = listOf(outputs,listOf(large))
        assertEquals(listOf(standard),principalSizes(emptyList(),emptyList(),standard))
        assertEquals(listOf(standard),principalSizes(outputs,groups,standard))
        assertEquals(listOf(large,standard),principalSizes(outputs+listOf(large),groups,standard))
    }
    @Test fun jitterAndOneDropDoNotMoveTheOverlay() {
        val tracker = OutlineTracker()
        val q = floatArrayOf(.1f,.1f,.6f,.1f,.6f,.7f,.1f,.7f)
        assertNull(tracker.display(q,0,.8f))
        assertArrayEquals(q,tracker.display(q.map { it+.002f }.toFloatArray(),80,.8f),.0001f)
        assertArrayEquals(q,tracker.display(null,160,0f),.0001f)
        assertNull(tracker.display(null,260,0f))
    }
    @Test fun sizesUsePixelsAndKeepHardwareFallback() {
        assertEquals(12.0,megapixels(4000,3000),.001)
        assertEquals(0,resolutionPriority(1920,1080,"1920x1080"))
        assertEquals(1,resolutionPriority(1920,1080,"4000x3000"))
        assertEquals(1,resolutionPriority(1920,1080,""))
    }
    @Test fun familiesCoverEachStoredModeExactlyOnce() {
        assertEquals((0..9).toList(), scanFamilies.flatten().sorted())
        assertEquals(listOf(2,3,4),scanFamilies[0])
        assertEquals(listOf(5,8),scanFamilies[2])
        assertEquals(1,nearestFamily(listOf(48,180,300,430),121))
        assertEquals(2,nearestFamily(listOf(48,180,300,430),241))
    }
    @Test fun circularScaleAndLabels() {
        assertEquals(359,degrees(-1))
        assertEquals(0,degrees(360))
        for (a in -1080..1080) assertEquals(degrees(a),degrees(a+360))
        assertEquals(listOf(0,30,45,60,90,120,135,150,180,210,225,240,270,300,315,330),
            (0..359).filter(::notable))
    }

    @Test fun exposureNeutralAndAsymmetricSteps() {
        assertEquals(listOf(-6,-3,0,2,4), (0..200 step 50).map { exposureIndex(it,-6,4) })
        assertEquals(0,exposureIndex(200,0,0))
        assertEquals(0,exposureIndex(100,-8,0))
    }

    @Test fun motionNeedsConfirmationAndLossClearsImmediately() {
        val tracker = OutlineTracker()
        val q = floatArrayOf(.1f,.1f,.6f,.1f,.6f,.7f,.1f,.7f)
        assertNull(tracker.update(q,0))
        val next = q.copyOf().apply { this[0]+=.01f }
        val x = requireNotNull(tracker.update(next,80))[0]
        assertTrue(x>q[0] && x<next[0])
        val jumped = FloatArray(8) { q[it]+.2f }
        assertNull(tracker.update(jumped,160))
        assertArrayEquals(jumped,tracker.update(jumped,240),.0001f)
        assertNull(tracker.update(null,320))
        assertNull(tracker.update(q,400))
        assertNull(tracker.update(q,850))
    }
}
