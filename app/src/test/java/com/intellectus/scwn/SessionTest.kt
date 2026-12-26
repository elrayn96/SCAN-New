package com.intellectus.scwn

import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.IOException

class SessionTest {
    @Test fun importedOrderAndPageHistorySurviveReopening() {
        val root=java.nio.file.Files.createTempDirectory("import").toFile()
        try {
            val session=CaptureSession(root.resolve("new"))
            val source=root.resolve("source").apply { writeText("fixture") }
            session.appendSource(source,1,3)
            val chosen=session.pages[1]
            val history=session.history(chosen)
            history.apply(PageEdit())
            history.apply(PageEdit(angle=90))
            assertTrue(session.reorder(session.pages.reversed()))
            assertTrue(session.saveDraft())
            source.delete()
            val restored=CaptureSession(root.resolve("new")).apply { restore() }
            assertEquals(listOf(2,1,0),restored.pages.map { it.pdfPage })
            assertEquals("fixture",restored.pages.first().file.readText())
            assertFalse(restored.reorder(listOf(chosen,chosen,chosen)))
            val edit=restored.history(chosen)
            assertEquals(90,edit.edit.angle)
            edit.undo()
            assertEquals(0,edit.edit.angle)
            edit.redo()
            assertEquals(90,edit.edit.angle)
        } finally { root.deleteRecursively() }
    }

    @Test fun invitationCountsSuccessfulCapturesAndSurvivesRestore() {
        val dir = temporary.newFolder()
        val s = CaptureSession(dir)
        fun shoot() = s.commit(s.reserve().apply { writeText("fixture") },0,1)
        repeat(2) { shoot() }
        assertTrue(s.offerBatch)
        try { s.commit(s.reserve(),0,1); fail() } catch (_: IOException) {}
        repeat(2) { shoot() }
        assertTrue(s.offerBatch)
        shoot()
        assertFalse(s.offerBatch)
        repeat(4) { shoot() }
        assertFalse(s.offerBatch)
        shoot()
        assertTrue(s.offerBatch)
        assertTrue(s.chooseBatch(false))
        shoot()
        assertFalse(CaptureSession(dir).apply { restore() }.offerBatch)
    }
    @get:Rule val temporary = TemporaryFolder()

    @Test fun recoversOrderModeAndExifWithoutIndex() {
        val dir = temporary.newFolder()
        val session = CaptureSession(dir)
        listOf(1, 6, 3, 8).forEachIndexed { i, angle ->
            session.commit(session.reserve().apply { writeBytes(byteArrayOf(4)) }, i, angle)
        }
        assertTrue(dir.resolve("pages.tsv").delete())
        val restored = CaptureSession(dir)
        restored.restore()
        restored.restore()
        assertEquals(session.pages, restored.pages)
        assertEquals(4, restored.pages.map { it.file }.distinct().size)
        assertEquals(listOf(1, 6, 3, 8), restored.pages.map { it.orientation })
    }

    @Test fun incompleteCaptureIsNotACommittedPage() {
        val dir = temporary.newFolder()
        val session = CaptureSession(dir)
        session.reserve().writeText("partial")
        session.restore()
        assertTrue(session.pages.isEmpty())
    }

    @Test fun emptyFileCannotAdvanceCount() {
        val session = CaptureSession(temporary.newFolder())
        assertThrows(IOException::class.java) { session.commit(session.reserve(), 0, 1) }
        assertTrue(session.pages.isEmpty())
    }

    @Test fun discardOnlyDeletesSessionDirectory() {
        val outside = temporary.newFile()
        val session = CaptureSession(temporary.newFolder())
        session.commit(session.reserve().apply { writeText("fixture") }, 0, 1)
        assertTrue(session.discard())
        session.restore()
        assertTrue(session.pages.isEmpty())
        assertTrue(outside.exists())
    }

    @Test fun fixedExtensionSurvivesPasteAndRename() {
        assertEquals(".PDF", suffixOf("Aula.1.PDF", false))
        assertEquals("Aula.PDF", fixedName(" Aula.pdf ", ".PDF"))
        assertEquals("Aula.jpg.pdf", fixedName("Aula.jpg", ".pdf"))
        assertEquals("", fixedName(" .pdf ", ".pdf"))
    }

    @Test fun foldersAndNamesWithoutSuffixRemainEditable() {
        assertEquals("", suffixOf("Aula.1", true))
        assertEquals("", suffixOf("Notas", false))
        assertEquals("", suffixOf(".oculto", false))
        assertEquals("Aula.1", fixedName("Aula.1", ""))
    }

    @Test fun interruptedReplacementPreservesPreviousMetadata() {
        val dir = temporary.newFolder()
        val target = dir.resolve("pages.tsv")
        target.writeText("original")
        try {
            target.replaceMetadata {
                it.writeText("partial")
                throw IOException("interrupted")
            }
            fail("Expected write failure")
        } catch (error: IOException) {
            assertEquals("interrupted", error.message)
        }
        assertEquals("original", target.readText())
        assertEquals(listOf(target), dir.listFiles()!!.toList())
        repeat(3) { revision ->
            target.replaceMetadata { it.writeText(revision.toString()) }
            assertEquals(revision.toString(), target.readText())
        }
    }
    @Test fun discardedSessionHasBoundedRecovery() {
        val s=CaptureSession(temporary.newFolder())
        s.commit(s.reserve().apply { writeText("A") },1,1)
        s.history(s.pages.first()).apply(PageEdit(angle=90))
        assertTrue(s.discard(1000))
        val file=requireNotNull(s.recoverable(600999))
        assertTrue(s.recover(file,600999))
        assertEquals(90,s.history(s.pages.first()).edit.angle)
        assertTrue(s.discard(700000))
        assertTrue(s.recoverable(1300000)==null)
    }
}
