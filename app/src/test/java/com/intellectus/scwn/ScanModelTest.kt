package com.intellectus.scwn

import org.junit.Assert.*
import org.junit.Test

class ScanModelTest {
    private val first = ScanPage("blank")
    private val second = first.copy(angle = 90)
    private val third = first.copy(angle = 180)
    private val source = "01234567-89ab-cdef-0123-456789abcdef"

    @Test fun rejectsTraversalAndUnusableNames() {
        for (name in listOf("","  ",".","..",".pdf","../x","a/b","a\\b","f:ile","a?b",
            "a*b","a|b","a<b","a>b","a\"b","a\u0000b","a\nb","x.","a".repeat(211),"á".repeat(106))) {
            assertTrue(name,runCatching { PdfNames.clean(name) }.isFailure)
        }
    }
    @Test fun supportsUnicodeAndTrimming() {
        assertEquals("Declaração de férias.pdf",PdfNames.clean(" Declaração de férias.PDF "))
        assertEquals("中文.pdf",PdfNames.clean("中文"))
    }
    @Test fun duplicatesAreCaseInsensitive() {
        assertEquals("A (4).pdf",PdfNames.available("A.pdf",listOf("a.PDF","A (2).pdf","a (3).Pdf")))
    }
    @Test fun numberedNamesRemainDistinct() {
        val names = mutableSetOf<String>()
        repeat(200) { assertTrue(names.add(PdfNames.available("relatório",names))) }
    }
    @Test fun permitsIdentity() = assertTrue(validQuad(fullPage))
    @Test fun rejectsMirroredAndCrossedCrops() {
        assertFalse(validQuad(fullPage.reversed()))
        assertFalse(validQuad(listOf(fullPage[0],fullPage[2],fullPage[1],fullPage[3])))
    }
    @Test fun rejectsDegenerateAndMissingCorners() {
        assertFalse(validQuad(List(4) { fullPage[0] }))
        assertFalse(validQuad(fullPage.take(3)))
        assertFalse(validQuad(fullPage+fullPage))
    }
    @Test fun rejectsOffscreenAndNonFinite() {
        for (value in listOf(-1f,1.1f, Float.NaN,Float.NEGATIVE_INFINITY,Float.POSITIVE_INFINITY)) {
            assertFalse(validQuad(listOf(Corner(value,0f))+fullPage.drop(1)))
        }
    }
    @Test fun recoverEveryFilterAndRotation() {
        for (effect in 0..3) for (angle in -180..270 step 5) {
            val page = ScanPage(source,17,angle,true,effect,30,-40,
                listOf(Corner(.1f,.1f))+fullPage.drop(1))
            assertEquals(page,ScanPage.decode(page.encode()))
        }
    }
    @Test fun invalidCheckpointIsRejected() {
        for (value in listOf("",first.encode().dropLast(2)+"x",first.encode()+"|bad",
            first.encode().replace("false","false?"),first.encode().replace("blank","../private"))) {
            assertTrue(runCatching { ScanPage.decode(value) }.isFailure)
        }
    }
    @Test fun invalidTransformationIsRejected() {
        assertThrows(IllegalArgumentException::class.java) { first.copy(effect=4) }
        assertThrows(IllegalArgumentException::class.java) { first.copy(contrast = -100) }
        assertThrows(IllegalArgumentException::class.java) { first.copy(light=101) }
        assertThrows(IllegalArgumentException::class.java) { first.copy(number= -2) }
    }
    @Test fun undoRedoPreservesOrder() {
        val initial = listOf(first,second,third)
        val history = PageHistory(initial)
        history.move(2,0)
        assertEquals(listOf(third,first,second),history.pages)
        history.undo()
        assertEquals(initial,history.pages)
        history.redo()
        assertEquals(third,history.pages.first())
    }
    @Test fun allMovePairsRetainEveryPage() {
        val initial = (0..19).map { ScanPage(source,it) }
        for (from in initial.indices) for (to in initial.indices) {
            val history = PageHistory(initial)
            history.move(from,to)
            assertEquals(initial[from],history.pages[to])
            assertEquals(initial.toSet(),history.pages.toSet())
            history.undo()
            assertEquals(initial,history.pages)
        }
    }
    @Test fun deletingLastPageCanBeUndone() {
        val history = PageHistory(listOf(first))
        history.change(emptyList())
        assertTrue(history.pages.isEmpty())
        history.undo()
        assertEquals(listOf(first),history.pages)
    }
    @Test fun newEditInvalidatesRedo() {
        val history = PageHistory(listOf(first))
        history.change(listOf(second))
        history.undo()
        history.change(listOf(third))
        history.redo()
        assertFalse(history.canRedo)
        assertEquals(third,history.pages.single())
    }
    @Test fun invalidMoveDoesNotMutate() {
        val history = PageHistory(listOf(first))
        assertThrows(IllegalArgumentException::class.java) { history.move(0,1) }
        assertThrows(IllegalArgumentException::class.java) { history.move(-1,0) }
        assertFalse(history.canUndo)
    }
    @Test fun noOpDoesNotPolluteHistory() {
        val history = PageHistory(listOf(first))
        history.move(0,0)
        assertFalse(history.canUndo)
        history.undo()
        history.redo()
        assertEquals(first,history.pages.single())
    }
    @Test fun boundedUndoStack() {
        val history = PageHistory(listOf(first))
        repeat(80) { history.change(listOf(first.copy(angle=it+1))) }
        repeat(32) { history.undo() }
        assertFalse(history.canUndo)
        assertEquals(48,history.pages.first().angle)
    }
    @Test fun standardPaperDimensions() {
        assertEquals(Paper(595,842),Paper.choose(0,0,210,297))
        assertEquals(Paper(595,420),Paper.choose(1,0,297,210))
        assertEquals(Paper(612,792),Paper.choose(2,1,1000,100))
        assertEquals(Paper(842,421),Paper.choose(3,2,200,100))
    }
    @Test fun fitAlwaysStaysInsideMargins() {
        for (format in 0..3) for (orientation in 0..2) for (w in listOf(50,300,800,4000))
            for (h in listOf(80,200,750,2600)) {
                val paper = Paper.choose(format,orientation,w,h)
                val margin = minOf(24,(minOf(paper.width,paper.height)-1)/2)
                val scale = paper.fit(w,h,margin)
                assertTrue(scale>0 && w*scale+2*margin<=paper.width+.01f && h*scale+2*margin<=paper.height+.01f)
            }
    }
    @Test fun invalidPaperFails() {
        assertThrows(IllegalArgumentException::class.java) { Paper(0,20) }
        assertThrows(IllegalArgumentException::class.java) { Paper(10,20).fit(2,2,5) }
        assertThrows(IllegalArgumentException::class.java) { Paper.choose(0,0,0,12) }
    }
}
