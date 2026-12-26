package com.intellectus.scwn

import org.junit.Assert.*
import org.junit.Test
import java.io.*

class WorkDocumentTest {
    @Test fun reorderEditUndoRestoreAndBranch() {
        val pages=List(25) { Leaf("source",Origin.PDF,it) }
        val a=WorkDocument("A").apply(Spread(pages,pages.first().id))
        val moved=a.apply(a.now.move(pages.first().id,24))
        assertEquals(24,moved.now.index)
        val b=moved.apply(moved.now.insert(0,listOf(pages.last().duplicate().copy(edit=PageEdit(angle=30))),true))
        val bytes=ByteArrayOutputStream()
        DataOutputStream(bytes).use { b.undo().write(it) }
        val restored=WorkDocument.read(DataInputStream(bytes.toByteArray().inputStream()))
        assertEquals(b,restored.redo())
        assertEquals(a.now,restored.undo().now)
        val empty=restored.apply(restored.now.remove(pages.map { it.id }.toSet()))
        assertNull(empty.now.active)
        assertTrue(empty.future.isEmpty())
        assertEquals(moved.now,empty.undo().now)
        val extracted=a.extract("B",setOf(pages.last().id,pages.first().id))
        assertEquals(listOf(0,24),extracted.now.pages.map { it.ordinal })
        assertNotEquals(pages.first().id,extracted.now.active)
    }
}
