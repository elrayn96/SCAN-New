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

    @Test fun grantedRearCameraStreamsAfterReopening() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assumeTrue(context.checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
        assumeTrue(context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA))
        assumeTrue(File(context.noBackupFilesDir, "manual-camera").listFiles()?.none { it.extension == "jpg" } != false)
        // Avoid triggering automatic captures or modifying an existing draft.
        assumeTrue(context.getSharedPreferences("camera", Context.MODE_PRIVATE).getInt("auto", -1) < 0)
        repeat(2) {
            ActivityScenario.launch(ScanActivity::class.java).use { scenario ->
                val deadline = SystemClock.elapsedRealtime() + 12000
                var streaming = false
                while (!streaming && SystemClock.elapsedRealtime() < deadline) {
                    scenario.onActivity { activity ->
                        val finder = preview(activity.findViewById(R.id.camera_root))
                        streaming = finder?.previewStreamState?.value == PreviewView.StreamState.STREAMING &&
                            activity.findViewById<View>(R.id.camera_shutter)?.isEnabled == true
                    }
                    if (!streaming) SystemClock.sleep(100)
                }
                assertTrue("Expected streaming preview and enabled shutter", streaming)
            }
        }
    }
}
