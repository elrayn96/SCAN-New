package com.intellectus.scwn

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isSelected
import androidx.test.espresso.matcher.ViewMatchers.withId
import java.io.ByteArrayOutputStream
import java.io.InterruptedIOException
import java.util.zip.ZipInputStream
import org.junit.Assert.*
import org.junit.Test

class MvpTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val store = DocumentStore(context)
    private val engine = PageEngine(store)
    private val blank = ScanPage("blank")
    private val pair = listOf(blank, blank.copy(angle = 90))
    private val options = OutputOptions(0,0,0,12,true)

    @Test fun liveDockRestoresSelection() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            val files = Tab.entries[1].viewId
            onView(withId(files)).perform(click())
            scenario.recreate()
            onView(withId(files)).check(matches(isSelected()))
        }
    }

    @Test fun twoPagesReopenShareRenameAndRestore() {
        val steps = mutableListOf<Int>()
        val doc = engine.export(pair,uniqueId(),options,{ false }) { steps.add(it) }
        val dir = requireNotNull(doc.file.parentFile)
        val bin = java.io.File(context.noBackupFilesDir,"trash-" + doc.id)
        try {
            assertEquals(listOf(1,2),steps)
            assertEquals(2,pageCount(doc.file))
            engine.renderPdf(doc.file,1,100).recycle()
            assertTrue(runCatching { engine.renderPdf(doc.file,2,100) }.isFailure)
            val uri = store.uri(doc)
            assertEquals("content",uri.scheme)
            requireNotNull(context.contentResolver.openInputStream(uri)).use {
                assertArrayEquals(doc.file.readBytes(),it.readBytes())
            }
            val name = uniqueId() + " Moçambique.pdf"
            store.rename(doc,name)
            val renamed = DocumentStore(context).list().single { it.id == doc.id }
            assertEquals(name,renamed.file.name)
            store.trash(renamed)
            assertFalse(renamed.file.exists())
            store.restore(bin)
            assertEquals(2,pageCount(renamed.file))
        } finally {
            dir.deleteRecursively()
            bin.deleteRecursively()
            store.prefs.edit().remove("pages:" + doc.id).apply()
        }
    }

    @Test fun interruptedAfterFirstPage() {
        var pages = 0
        val result = runCatching { engine.export(pair,uniqueId(),options,{ pages > 0 }) { pages = it } }
        assertTrue(result.exceptionOrNull() is InterruptedIOException)
        assertEquals(1,pages)
    }

    @Test fun rejectEmptyExport() {
        assertTrue(runCatching { engine.export(emptyList(),uniqueId(),options,{ false }) {} }.isFailure)
    }

    @Test fun refuseLocalPathsAndSelfImports() {
        for (uri in listOf("file:///empty","content://${context.packageName}.share/example")) {
            assertTrue(runCatching { store.stage(Uri.parse(uri)) { false } }.exceptionOrNull() is IllegalArgumentException)
        }
    }

    @Test fun corruptBytesAreNotAPdfOrImage() {
        val file = store.source(uniqueId())
        try {
            file.writeText("%PDF-broken")
            assertTrue(runCatching { pageCount(file) }.isFailure)
            assertTrue(runCatching { engine.render(ScanPage(file.name),120) }.isFailure)
        } finally { file.delete() }
    }

    @Test fun rotateAndDesaturateSyntheticImage() {
        val file = store.source(uniqueId())
        try {
            val source = Bitmap.createBitmap(120,60,Bitmap.Config.ARGB_8888)
            source.eraseColor(Color.RED)
            file.outputStream().use { assertTrue(source.compress(Bitmap.CompressFormat.PNG,100,it)) }
            source.recycle()
            val image = engine.render(ScanPage(file.name,angle=90,effect=1),160)
            assertEquals(60,image.width)
            assertEquals(120,image.height)
            val pixel = image.getPixel(30,60)
            assertEquals(Color.red(pixel),Color.green(pixel))
            assertEquals(Color.red(pixel),Color.blue(pixel))
            image.recycle()
        } finally { file.delete() }
    }

    @Test fun archiveNamesAndOrientation() {
        val bytes = ByteArrayOutputStream()
        engine.writeImages(pair,ImageOutput.PNG,true,bytes,128) { false }
        ZipInputStream(bytes.toByteArray().inputStream()).use { zip ->
            for (i in 1..2) {
                assertEquals("SCAN-$i.png",zip.nextEntry.name)
                val data = zip.readBytes()
                val bitmap = requireNotNull(BitmapFactory.decodeByteArray(data,0,data.size))
                assertEquals(i == 1,bitmap.height > bitmap.width)
                bitmap.recycle()
            }
            assertNull(zip.nextEntry)
        }
    }

    @Test fun noSilentLossWhenArchiveIsOff() {
        assertTrue(runCatching {
            engine.writeImages(pair,ImageOutput.JPEG,false,ByteArrayOutputStream(),100) { false }
        }.exceptionOrNull() is IllegalArgumentException)
    }
}
