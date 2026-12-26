package com.intellectus.scwn

import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ToneTest {
    @get:Rule val tmp = TemporaryFolder()

    @Test fun mixedOperationsBranchAndStayLocal() {
        val a = EditHistory(tmp.newFile())
        val b = EditHistory(tmp.newFile())
        val crop = PageEdit().move(0,.1f,.1f)
        val rotated = crop.copy(angle=120)
        val filtered = rotated.copy(tone=Tone(1))
        listOf(crop,rotated,filtered,filtered.copy(tone=Tone(1,12,10,5,20,60))).forEach(a::apply)
        a.undo()
        assertEquals(filtered,a.edit)
        a.undo()
        assertEquals(rotated,a.edit)
        a.undo()
        assertEquals(crop,a.edit)
        a.redo()
        a.apply(a.edit.copy(angle=30))
        assertFalse(a.canRedo)
        assertFalse(b.initialized)
        assertTrue(a.save())
    }

    @Test fun oldDraftAndHistory() {
        val file = tmp.newFile()
        file.writeText(wholePage.joinToString(",")+",270,false")
        val h = EditHistory(file)
        assertEquals(PageEdit(angle=270),h.edit)
        val next = h.edit.copy(tone=Tone(4,-5,22,11,18,77),curve=-12)
        h.apply(next)
        h.apply(next.move(0,.09f,.04f))
        assertEquals(next.tone,h.edit.tone)
        h.undo()
        assertEquals(next,h.edit)
        h.undo()
        assertEquals(Tone(),h.edit.tone)
        h.redo()
        assertTrue(h.save())
        assertEquals(next,EditHistory(file).edit)
    }

    @Test fun malformedPresetCannotChangeCrop() {
        val file = tmp.newFile()
        file.writeText(wholePage.joinToString(",")+",90,true,99,0,0,0,0,100")
        assertEquals(PageEdit(angle=90,flip=true),EditHistory(file).edit)
    }

    @Test fun bookHalvesSurviveRestorationAndIndependentRemoval() {
        val dir=tmp.newFolder()
        val session=CaptureSession(dir)
        for (mode in listOf(9,1)) session.commit(session.reserve().apply { writeText("test") },mode,1)
        val h=session.history(session.pages.first())
        h.apply(PageEdit(tone=Tone(5)))
        assertTrue(session.splitBook(0))
        val restored=CaptureSession(dir)
        restored.restore()
        assertEquals(listOf(9,9,1),restored.pages.map { it.mode })
        assertEquals(.5f,restored.history(restored.pages[0]).edit.quad[2])
        val right=restored.pages[1]
        assertEquals(.5f,restored.history(right).edit.quad[0])
        assertEquals(Tone(5),restored.history(right).edit.tone)
        assertTrue(restored.remove(0))
        assertEquals("test",right.file.readText())
    }
}
