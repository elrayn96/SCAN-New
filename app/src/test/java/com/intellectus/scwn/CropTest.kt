package com.intellectus.scwn

import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class CropTest {
    @get:Rule val tmp = TemporaryFolder()
    @Test fun invalidGeometryRejected() {
        assertFalse(validQuad(listOf(0f,0f,1f,1f,1f,0f,0f,1f)))
        assertFalse(validQuad(List(8) { .5f }))
        assertFalse(validQuad(List(8) { Float.NaN }))
        assertEquals(PageEdit(), PageEdit().move(0,1f,1f))
    }
    @Test fun edgeMovesBothEnds() {
        val edit = PageEdit().move(4,0f,.1f)
        assertEquals(.1f,edit.quad[1])
        assertEquals(.1f,edit.quad[3])
        assertEquals(1f,edit.quad[5])
    }
    @Test fun editsAreIndependentAndRestorable() {
        val path = tmp.newFile()
        val history = EditHistory(path)
        history.apply(PageEdit())
        val next = PageEdit(angle=90,flip=true)
        history.apply(next)
        history.undo()
        assertEquals(PageEdit(),history.edit)
        history.redo()
        assertTrue(history.save())
        assertEquals(next,EditHistory(path).edit)
        history.undo()
        history.apply(PageEdit(angle=40))
        assertFalse(history.canRedo)
    }
    @Test fun rotationMapsPreviewCorners() {
        assertEquals(1f to 0f,upright(0f,0f,90))
        assertEquals(1f to 1f,upright(0f,0f,180))
        assertEquals(0f to 1f,upright(0f,0f,270))
    }
    @Test fun countdownNeedsStableLightAndEdges() {
        val gate = Stability()
        val q = wholePage.toFloatArray()
        val frame = intArrayOf(20)
        for (time in 0L..600L step 100L) assertNull(gate.update(q,frame,true,time,1))
        assertEquals(1,gate.update(q,frame,true,700,1))
        assertNull(gate.update(null,frame,false,800,1))
        assertNull(gate.update(q,frame,true,900,1))
    }
    @Test fun unchangedPageDoesNotTriggerAgain() {
        val gate = Stability()
        val q = wholePage.toFloatArray()
        val frame = intArrayOf(50)
        gate.update(q,frame,true,0,0)
        gate.update(q,frame,true,400,0)
        assertEquals(0,gate.update(q,frame,true,800,0))
        gate.lock()
        for (t in 900L..3000L step 100L) assertNull(gate.update(q,frame,true,t,0))
        for (t in 3100L..4000L step 100L) gate.update(q,intArrayOf(140),true,t,0)
        assertEquals(0,gate.update(q,intArrayOf(140),true,4100,0))
    }
    @Test fun batchChoiceSurvivesRestartAndDeletion() {
        val dir = tmp.newFolder()
        val session = CaptureSession(dir)
        repeat(2) { session.commit(session.reserve().apply { writeText("fixture") },it,1) }
        assertTrue(session.offerBatch)
        session.chooseBatch(true)
        val restored = CaptureSession(dir)
        restored.restore()
        assertTrue(restored.batch)
        assertFalse(restored.offerBatch)
        val last = restored.pages.last()
        assertTrue(restored.remove(0))
        assertEquals(last,restored.pages.single())
        assertTrue(restored.remove(0))
        assertFalse(restored.batch)
    }

    @Test fun repeatedSavesSnapshotCoordinatesPerPage() {
        val a = tmp.newFile()
        val b = tmp.newFile()
        val first = EditHistory(a)
        val second = EditHistory(b)
        val points = wholePage.toMutableList()
        first.apply(PageEdit(points))
        second.apply(PageEdit(angle = 90))
        assertTrue(first.save())
        assertTrue(second.save())
        points[0] = .2f
        first.apply(PageEdit(points))
        points[0] = .4f
        first.undo()
        assertEquals(wholePage, first.edit.quad)
        first.redo()
        assertTrue(first.save())
        assertEquals(.2f, EditHistory(a).edit.quad.first())
        assertEquals(PageEdit(angle = 90), EditHistory(b).edit)
    }

    @Test fun inclinedSideStopsAsOneAtBoundary() {
        val q = listOf(.2f,.2f,.8f,.4f,.8f,.9f,.1f,.8f)
        val edit = PageEdit(q)
        for (dy in listOf(.1f, -5f)) {
            val moved = edit.move(4,0f,dy,2f).quad
            assertTrue(validQuad(moved))
            assertNotEquals(q,moved)
            assertEquals(q.drop(4), moved.drop(4))
            assertEquals(.6f,moved[2]-moved[0],.00001f)
            assertEquals(.2f,moved[3]-moved[1],.00001f)
            assertEquals(0f,(moved[0]-.2f)*2*1.2f+(moved[1]-.2f)*.2f,.00001f)
            if (dy < 0) assertEquals(0f,moved[1],.00001f)
        }
    }

    @Test fun reflectionUsesDisplayAxes() {
        val page = PageEdit(angle=37)
        assertEquals(143,page.mirrored(true).angle)
        assertEquals(323,page.mirrored(false).angle)
        for (vertical in listOf(true,false)) assertEquals(page,page.mirrored(vertical).mirrored(vertical))
    }

    @Test fun dismissedBatchAndDraftAreDurable() {
        val dir = tmp.newFolder()
        val session = CaptureSession(dir)
        repeat(2) { session.commit(session.reserve().apply { writeText("fixture") },it,6) }
        assertTrue(session.chooseBatch(false))
        session.history(session.pages.last()).apply(PageEdit(angle=17))
        assertTrue(session.saveDraft())
        val restored = CaptureSession(dir).apply { restore() }
        assertFalse(restored.offerBatch)
        assertFalse(restored.batch)
        assertEquals(17,restored.history(restored.pages.last()).edit.angle)
        assertTrue(restored.pages.last().file.delete())
        assertFalse(restored.saveDraft())
    }

    @Test fun failedDecisionDoesNotEnableBatch() {
        val session = CaptureSession(tmp.newFile())
        assertFalse(session.chooseBatch(true))
        assertFalse(session.batch)
    }

    @Test fun eachSideAndCornerOnlyMovesItsOwnVertices() {
        val original = PageEdit(listOf(.18f,.16f,.85f,.11f,.88f,.84f,.14f,.91f))
        for (handle in 0..7) {
            val edit = original.move(handle,.04f,.03f,.61f)
            assertTrue(validQuad(edit.quad))
            val changed = (0..3).filter { i ->
                edit.quad[2*i] != original.quad[2*i] || edit.quad[2*i+1] != original.quad[2*i+1]
            }.toSet()
            val a = handle%4
            val b = (a+1)%4
            assertEquals(if (handle<4) setOf(a) else setOf(a,b),changed)
            if (handle>=4) for (axis in 0..1) {
                assertEquals(original.quad[2*a+axis]-original.quad[2*b+axis],
                    edit.quad[2*a+axis]-edit.quad[2*b+axis],.00001f)
            }
        }
    }

    @Test fun asymmetricSelectionSurvivesHistoryAndReload() {
        val file = tmp.newFile()
        val history = EditHistory(file)
        val selection = PageEdit().move(7,.37f,0f).move(2,-.05f,-.09f)
        val result = selection.copy(angle=270).mirrored(true)
        history.apply(selection)
        history.apply(result)
        history.undo()
        assertEquals(selection,history.edit)
        history.redo()
        assertEquals(result,history.edit)
        assertTrue(history.save())
        assertEquals(result,EditHistory(file).edit)
    }
}
