package com.intellectus.scwn

import org.junit.Assert.assertEquals
import org.junit.Test

class ScanPaperTest {
    @Test fun physicalSizesRespectOrientation() {
        assertEquals(595 to 842, ScanPaper.A4.dimensions(200, 300, 0))
        assertEquals(595 to 842, ScanPaper.A4.dimensions(300, 200, 1))
        assertEquals(595 to 420, ScanPaper.A5.dimensions(200, 300, 2))
        assertEquals(792 to 612, ScanPaper.LETTER.dimensions(300, 200, 0))
    }

    @Test fun autoPreservesAspectRatioAndLeavesRoomForMargins() {
        assertEquals(842 to 421, ScanPaper.AUTO.dimensions(1000, 500, 0))
        assertEquals(421 to 842, ScanPaper.AUTO.dimensions(1000, 500, 1))
        assertEquals(49 to 842, ScanPaper.AUTO.dimensions(1, 200, 0))
    }
}
