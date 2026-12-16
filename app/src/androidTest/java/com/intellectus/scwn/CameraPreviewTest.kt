package com.intellectus.scwn

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.SystemClock
import android.view.View
import android.view.ViewGroup
import androidx.camera.view.PreviewView
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File

class CameraPreviewTest {
    private fun preview(view: View): PreviewView? {
        if (view is PreviewView) return view
        if (view is ViewGroup) {
            for (i in 0 until view.childCount) preview(view.getChildAt(i))?.let { return it }
        }
        return null
    }

    @Test fun cameraGapsLeaveHeightForPreviewWithoutCameraPermission() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                with(HomeViews(activity)) {
                    val screen = column()
                    val bar = row().apply {
                        addView(View(activity), 90, 90)
                        cameraGap()
                        cameraGap()
                    }
                    screen.put(bar)
                    val stage = android.widget.FrameLayout(activity)
                    val finder = PreviewView(activity)
                    stage.addView(finder, -1, -1)
                    screen.addView(stage, android.widget.LinearLayout.LayoutParams(-1, 0, 1f))
                    for ((w, h) in listOf(720 to 1600, 1600 to 720)) {
                        screen.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                            View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY))
                        screen.layout(0, 0, w, h)
                        org.junit.Assert.assertEquals(90, bar.height)
                        org.junit.Assert.assertEquals(h - 90, finder.height)
                        org.junit.Assert.assertEquals(w, finder.width)
                    }
                }
            }
        }
    }

    @Test fun grantedRearCameraStreamsAfterReopening() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assumeTrue(context.checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
        assumeTrue(context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA))
        assumeTrue(File(context.noBackupFilesDir, "manual-camera").listFiles()?.none { it.extension == "jpg" } != false)
        // Avoid triggering automatic captures or modifying an existing draft.
        assumeTrue(context.getSharedPreferences("camera", Context.MODE_PRIVATE).getInt("auto", -1) < 0)
        repeat(2) { attempt ->
            ActivityScenario.launch(ScanActivity::class.java).use { scenario ->
                val deadline = SystemClock.elapsedRealtime() + 12000
                var streaming = false
                var details = "No activity frame"
                while (!streaming && SystemClock.elapsedRealtime() < deadline) {
                    scenario.onActivity { activity ->
                        val finder = preview(activity.findViewById(R.id.camera_root))
                        val stream = finder?.previewStreamState?.value
                        val enabled = activity.findViewById<View>(R.id.camera_shutter)?.isEnabled
                        streaming = stream == PreviewView.StreamState.STREAMING && enabled == true
                        if (!streaming) {
                            val root = activity.findViewById<ViewGroup>(R.id.camera_root)
                            val message = (root.getChildAt(0) as? android.widget.TextView)?.text
                            details = "open=${attempt + 1}, stream=$stream, shutter=$enabled, " +
                                "size=${finder?.width}x${finder?.height}, attached=${finder?.isAttachedToWindow}, " +
                                "lifecycle=${activity.lifecycle.currentState}, message=$message"
                        }
                    }
                    if (!streaming) SystemClock.sleep(100)
                }
                assertTrue("Expected streaming preview and enabled shutter. $details", streaming)
            }
        }
    }
}
