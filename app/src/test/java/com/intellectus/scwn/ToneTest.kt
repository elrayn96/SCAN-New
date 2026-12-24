package com.intellectus.scwn

import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ToneTest {
    @get:Rule val tmp = TemporaryFolder()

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
}
