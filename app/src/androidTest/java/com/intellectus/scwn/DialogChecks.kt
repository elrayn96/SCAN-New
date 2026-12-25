package com.intellectus.scwn

import android.os.SystemClock
import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.UiController
import androidx.test.espresso.ViewAction
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.matcher.RootMatchers.isDialog
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.platform.app.InstrumentationRegistry

/** Avoid tapping the old screen coordinates while the keyboard moves the dialog. */
internal fun clickNameDialogButton(id: Int) {
    val button = onView(withId(id)).inRoot(isDialog())
    button.perform(closeSoftKeyboard(), object : ViewAction {
        override fun getDescription() = "Wait for the name dialog to settle after IME dismissal"
        override fun getConstraints() = isDisplayed()
        override fun perform(controller: UiController, view: View) {
            val deadline = SystemClock.uptimeMillis() + 4000
            val location = IntArray(2)
            var lastY = -1
            var stable = 0
            while (stable < 4) {
                check(SystemClock.uptimeMillis() < deadline) { "Name dialog still moving or IME visible" }
                controller.loopMainThreadForAtLeast(16)
                view.getLocationOnScreen(location)
                val keyboard = ViewCompat.getRootWindowInsets(view)?.isVisible(WindowInsetsCompat.Type.ime())
                stable = if (keyboard != true && view.hasWindowFocus() && view.isEnabled && view.isShown && !view.isLayoutRequested && location[1] == lastY) stable + 1 else 0
                lastY = location[1]
            }
        }
    }, click())
}

/** Wait for actual detachment, including Material's animated back dismissal. */
internal fun dismissAndAwaitDialog(action: () -> Unit) {
    lateinit var decor: View
    onView(androidx.test.espresso.matcher.ViewMatchers.isRoot()).inRoot(isDialog()).check { view, error ->
        if (error != null) throw error
        decor = view.rootView
    }
    action()
    val instrumentation = InstrumentationRegistry.getInstrumentation()
    val deadline = SystemClock.uptimeMillis() + 4000
    var attached = true
    while (attached) {
        instrumentation.runOnMainSync { attached = decor.isAttachedToWindow }
        check(!attached || SystemClock.uptimeMillis() < deadline) { "Dialog stayed open" }
        if (attached) SystemClock.sleep(16)
    }
}
