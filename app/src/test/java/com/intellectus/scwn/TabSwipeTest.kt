package com.intellectus.scwn

import org.junit.Assert.assertEquals
import org.junit.Test

class TabSwipeTest {
    private val swipe = TabSwipe(8, 56f)

    private fun drag(index: Int, dx: Float, dy: Float = 0f): Int {
        swipe.start(0f, 0f)
        swipe.move(dx, dy)
        return swipe.finish(dx, dy, index, 4)
    }

    @Test fun moveOneTabAndStopAtBothEnds() {
        assertEquals(listOf(1, 2, 3, 3), (0..3).map { drag(it, -500f) })
        assertEquals(listOf(0, 0, 1, 2), (0..3).map { drag(it, 500f) })
    }

    @Test fun ignoreTapsShortDragsAndDiagonals() {
        assertEquals(1, drag(1, 0f))
        assertEquals(1, drag(1, -55f))
        assertEquals(1, drag(1, 90f, 80f))
    }

    @Test fun verticalScrollCannotTurnIntoNavigation() {
        swipe.start(0f, 0f)
        swipe.move(1f, 20f)
        swipe.move(150f, 30f)
        assertEquals(2, swipe.finish(150f, 30f, 2, 4))
    }

    @Test fun cancelledGestureDoesNotNavigate() {
        swipe.start(0f, 0f)
        swipe.move(90f, 1f)
        swipe.cancel()
        assertEquals(2, swipe.finish(150f, 0f, 2, 4))
    }

    @Test fun followsFingerAndReversesWithoutChangingTab() {
        swipe.start(200f, 0f)
        swipe.move(100f, 0f)
        assertEquals(-0.25f, swipe.offset(100f, 1, 4, 400), 0.001f)
        assertEquals(0.25f, swipe.offset(300f, 1, 4, 400), 0.001f)
        assertEquals(1, swipe.finish(201f, 0f, 1, 4))
    }

    @Test fun edgesResistAndNeverRevealAnOppositeTab() {
        swipe.start(0f, 0f)
        swipe.move(100f, 0f)
        val edge = swipe.offset(400f, 0, 4, 400)
        assertEquals(true, edge > 0 && edge < 0.06f)
        assertEquals(-edge, swipe.offset(-400f, 3, 4, 400), 0.001f)
        assertEquals(-1f, swipe.offset(-500f, 0, 4, 400), 0.001f)
        assertEquals(0f, swipe.offset(100f, 1, 4, 0), 0.001f)
    }

    @Test fun flickCanCompleteOrReverseADrag() {
        swipe.start(0f, 0f)
        swipe.move(-30f, 0f)
        assertEquals(2, swipe.finish(-30f, 0f, 1, 4, -1000f))
        swipe.start(0f, 0f)
        swipe.move(-150f, 0f)
        assertEquals(1, swipe.finish(-110f, 0f, 1, 4, 900f))
    }
}
