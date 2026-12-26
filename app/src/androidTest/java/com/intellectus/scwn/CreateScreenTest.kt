package com.intellectus.scwn

import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.Espresso.pressBack
import androidx.test.espresso.UiController
import androidx.test.espresso.ViewAction
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.RootMatchers.isDialog
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.runners.AndroidJUnit4
import android.os.SystemClock
import android.view.View
import android.widget.TextView
import org.hamcrest.Matchers.not
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CreateScreenTest {
    private fun launch(action: Creation): ActivityScenario<CreateActivity> {
        val tree = DemoFiles()
        val files = tree.pdfExamples()
        val docs = files.filter { tree.inDocuments(it.id) }.map { it.id }.toIntArray()
        return ActivityScenario.launch<CreateActivity>(
            CreateActivity.intent(ApplicationProvider.getApplicationContext(), action, files, docs)
        )
    }

    @Test fun everyMenuEntryReturnsToFiles() {
        ActivityScenario.launch(MainActivity::class.java).use {
            onView(withId(R.id.tab_files)).perform(click())
            val context = ApplicationProvider.getApplicationContext<android.content.Context>()
            val prefs = context.getSharedPreferences("camera", android.content.Context.MODE_PRIVATE)
            val asked = prefs.getBoolean("asked", false)
            val instrumentation=androidx.test.platform.app.InstrumentationRegistry.getInstrumentation()
            val picker=object:android.app.Instrumentation.ActivityMonitor() {
                var seen=false
                override fun onStartActivity(intent:android.content.Intent):android.app.Instrumentation.ActivityResult? {
                    if(intent.action?.contains("PICK_IMAGES")==true || intent.action==android.content.Intent.ACTION_OPEN_DOCUMENT ||
                        intent.action?.contains("PICK_VISUAL_MEDIA")==true) {
                        org.junit.Assert.assertTrue(intent.getBooleanExtra(android.content.Intent.EXTRA_ALLOW_MULTIPLE,false) ||
                            intent.action!=android.content.Intent.ACTION_OPEN_DOCUMENT)
                        seen=true
                        return android.app.Instrumentation.ActivityResult(android.app.Activity.RESULT_CANCELED,null)
                    }
                    return null
                }
            }
            instrumentation.addMonitor(picker)
            // Exercise the denial screen without opening a system permission prompt.
            prefs.edit().putBoolean("asked", true).apply()
            try {
            for (kind in Creation.entries.sortedBy { it == Creation.SCAN }) {
                onView(withId(R.id.create)).perform(click())
                if (kind == Creation.IMAGES || kind == Creation.PDF) {
                    onView(org.hamcrest.Matchers.allOf(withText(R.string.import_action), androidx.test.espresso.matcher.ViewMatchers.isDescendantOfA(withId(R.id.create_options)))).perform(scrollTo(), click())
                    val choice = if (kind == Creation.PDF) R.string.pdf_mark else R.string.import_images_choice
                    onView(withText(choice)).inRoot(androidx.test.espresso.matcher.RootMatchers.isPlatformPopup())
                        .perform(click())
                } else {
                    onView(org.hamcrest.Matchers.allOf(withText(kind.title), androidx.test.espresso.matcher.ViewMatchers.isDescendantOfA(withId(R.id.create_options)))).perform(scrollTo(), click())
                }
                if (kind == Creation.SCAN) {
                    onView(withId(R.id.camera_root)).check(matches(isDisplayed()))
                    if (context.checkSelfPermission(android.Manifest.permission.CAMERA) !=
                        android.content.pm.PackageManager.PERMISSION_GRANTED) {
                        onView(withText(R.string.cam_permission)).check(matches(isDisplayed()))
                    }
                } else if (kind==Creation.PDF) {
                    onView(withText(R.string.scan_other)).check(matches(isDisplayed()))
                } else if (kind==Creation.IMAGES) {
                    instrumentation.waitForIdleSync()
                    org.junit.Assert.assertTrue(picker.seen)
                    onView(withId(R.id.tab_files)).check(matches(isSelected()))
                    continue
                } else onView(withId(R.id.creation_heading)).check(matches(withText(kind.title)))
                if (kind == Creation.BLANK) androidx.test.espresso.Espresso.closeSoftKeyboard()
                pressBack()
                if (kind == Creation.SCAN && java.io.File(context.noBackupFilesDir, "manual-camera")
                        .listFiles()?.any { it.extension == "jpg" } == true) {
                    onView(withText(R.string.cam_keep)).inRoot(isDialog()).perform(click())
                    return@use
                }
                onView(withId(R.id.tab_files)).check(matches(isSelected()))
            }
            } finally {
                instrumentation.removeMonitor(picker)
                prefs.edit().putBoolean("asked", asked).apply()
            }
        }
    }

    @Test fun blankStartsWithSelectedNameAndA4Preview() {
        launch(Creation.BLANK).use { scenario ->
            onView(withText(R.string.pdf_suffix)).perform(scrollTo()).check(matches(isDisplayed()))
            scenario.onActivity { activity ->
                val name = activity.findViewById<android.widget.EditText>(R.id.creation_name)
                org.junit.Assert.assertEquals(0, name.selectionStart)
                org.junit.Assert.assertEquals(name.length(), name.selectionEnd)
                val sheet = activity.findViewById<android.view.View>(R.id.blank_page)
                org.junit.Assert.assertEquals(sheet.width * 297 / 210, sheet.height)
            }
        }
    }

    @Test fun blankNameSurvivesRecreation() {
        launch(Creation.BLANK).use { scenario ->
            onView(withId(R.id.creation_name)).perform(scrollTo(), replaceText("Aula"), closeSoftKeyboard())
            scenario.recreate()
            onView(withId(R.id.creation_name)).check(matches(withText("Aula")))
        }
    }

    @Test fun scanOpensViewfinderAndDefersOptionsUntilExport() {
        launch(Creation.SCAN).use {
            onView(withText(R.string.demo_camera)).check(matches(isDisplayed()))
            onView(withText(R.string.scan_format)).check(androidx.test.espresso.assertion.ViewAssertions.doesNotExist())
            onView(withText(R.string.scan_size)).check(androidx.test.espresso.assertion.ViewAssertions.doesNotExist())
            onView(withId(R.id.creation_primary)).perform(click())
            onView(withText(R.string.scan_format)).perform(scrollTo()).check(matches(isDisplayed()))
            onView(withText(R.string.scan_size)).perform(scrollTo()).check(matches(isDisplayed()))
            pressBack()
            onView(withText(R.string.demo_camera)).check(matches(isDisplayed()))
        }
    }

    @Test fun importsStopAtDemoNotice() {
        for (kind in listOf(Creation.IMAGES, Creation.PDF)) {
            launch(kind).use {
                onView(withId(R.id.creation_primary)).perform(scrollTo())
                onView(withId(R.id.creation_primary)).perform(click())
                val notice = R.string.demo_picker
                onView(withText(notice)).inRoot(isDialog()).check(matches(isDisplayed()))
                onView(withText(R.string.close)).inRoot(isDialog()).perform(click())
            }
        }
    }

    @Test fun twoPdfsCanBeReorderedAndSimulated() {
        launch(Creation.JOIN).use { scenario ->
            val next = onView(withId(R.id.creation_primary))
            next.perform(click())
            onView(withText("Documento 01.pdf")).perform(scrollTo(), click())
            next.check(matches(not(isEnabled())))
            onView(withText("Recibo.pdf")).perform(scrollTo(), click())
            next.check(matches(isEnabled())).perform(click())
            onView(withContentDescription("Subir Documento 01.pdf")).check(matches(not(isEnabled())))
            onView(withContentDescription("Subir Recibo.pdf")).check(matches(isEnabled()))
            onView(withContentDescription("Subir Recibo.pdf")).perform(scrollTo(), click())
            onView(withContentDescription("Subir Recibo.pdf")).check(matches(not(isEnabled())))
            onView(withContentDescription("Subir Documento 01.pdf")).check(matches(isEnabled()))
            scenario.recreate()
            onView(withContentDescription("Subir Recibo.pdf")).check(matches(not(isEnabled())))
            onView(withContentDescription("Descer Documento 01.pdf")).check(matches(not(isEnabled())))
            onView(withContentDescription("Descer Recibo.pdf")).perform(scrollTo(), click())
            onView(withContentDescription("Descer Recibo.pdf")).check(matches(not(isEnabled())))
            onView(withContentDescription("Subir Documento 01.pdf")).check(matches(not(isEnabled())))
            next.perform(click())
            onView(withId(R.id.creation_root)).perform(object : ViewAction {
                override fun getDescription() = "Wait for the simulated result"
                override fun getConstraints() = isDisplayed()
                override fun perform(controller: UiController, view: View) {
                    val deadline = SystemClock.uptimeMillis() + 30000
                    val done = view.context.getString(R.string.join_finish)
                    while (view.findViewById<TextView>(R.id.creation_primary)?.text != done) {
                        check(SystemClock.uptimeMillis() < deadline) { "Missing simulation result" }
                        controller.loopMainThreadForAtLeast(50)
                    }
                }
            })
            onView(withText(R.string.join_result)).perform(scrollTo()).check(matches(isDisplayed()))
            onView(withContentDescription(R.string.files_share)).perform(scrollTo())
                .check(matches(isClickable())).perform(click())
            onView(withText(R.string.join_unavailable)).inRoot(isDialog()).check(matches(isDisplayed()))
            pressBack()
            onView(withId(R.id.creation_primary)).check(matches(withText(R.string.join_finish)))
        }
    }
}
