package com.intellectus.scwn

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.SystemClock
import android.view.View
import android.widget.ImageView
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.matcher.ViewMatchers.withContentDescription
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File

class CameraDeviceTest {
    // Explicit fixture flag prevents accidental photography in ordinary regression runs.
    @Test fun captureReviewRotateAndResume() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assumeTrue(InstrumentationRegistry.getArguments().getString("cameraFixture") == "true")
        assumeTrue(context.checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
        val dir = File(context.noBackupFilesDir, "manual-camera")
        assumeTrue(dir.listFiles().isNullOrEmpty())
        ActivityScenario.launch(ScanActivity::class.java).use { scenario ->
            fun await(predicate: (ScanActivity) -> Boolean) {
                val deadline = SystemClock.elapsedRealtime() + 15000
                while (SystemClock.elapsedRealtime() < deadline) {
                    var ready = false
                    scenario.onActivity { ready = predicate(it) }
                    if (ready) return
                    SystemClock.sleep(80)
                }
                fail("Camera did not reach the expected state")
            }
            fun reviewed(activity: ScanActivity) =
                activity.findViewById<ImageView>(R.id.camera_review)?.drawable != null
            await { it.findViewById<View>(R.id.camera_shutter)?.isEnabled == true }
            onView(withId(R.id.camera_shutter)).perform(click())
            await(::reviewed)
            onView(withContentDescription(R.string.redetect)).perform(click())
            await { it.findViewById<View>(R.id.scan_detect_progress)?.visibility == View.GONE && reviewed(it) }
            onView(withText(R.string.crop_review)).perform(click())
            onView(withText(R.string.pdf_finalize)).check(matches(isDisplayed()))
            onView(withContentDescription(R.string.crop_rotate)).perform(click())
            onView(withContentDescription(R.string.turn_right)).perform(click())
            onView(withText(context.getString(R.string.angle_value,90))).check(matches(isDisplayed()))
            onView(withContentDescription(R.string.turn_left)).perform(click())
            onView(withText(context.getString(R.string.angle_value,0))).check(matches(isDisplayed()))
            onView(withText(R.string.cam_keep)).perform(click())
            await(::reviewed)
            scenario.onActivity { it.closeSession() }
            onView(withText(R.string.save_draft)).check(matches(isDisplayed()))
            onView(withText(R.string.cam_discard)).check(matches(isDisplayed()))
            onView(withText(R.string.cam_keep)).perform(click())
            await(::reviewed)
            scenario.recreate()
            await(::reviewed)
            assertEquals(1, dir.listFiles().orEmpty().count { it.extension == "jpg" && it.length() > 0 })
            scenario.onActivity { it.review(-1) }
            await { it.findViewById<View>(R.id.camera_shutter)?.isEnabled == true }
        }
    }
}
