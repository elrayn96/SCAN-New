package com.intellectus.scwn

import android.os.SystemClock
import android.view.View
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.UiController
import androidx.test.espresso.ViewAction
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId

/** Espresso can become idle before the panel finishes translating into the window. */
internal fun awaitCreationSheet() {
    onView(withId(R.id.create)).perform(object : ViewAction {
        override fun getConstraints() = isDisplayed()
        override fun getDescription() = "Wait for the open creation panel and its handle"
        override fun perform(controller: UiController, view: View) {
            val deadline = SystemClock.uptimeMillis() + 4000
            while (view.rotation != 135f ||
                !isDisplayed().matches(view.rootView.findViewById<View>(R.id.create_handle))) {
                check(SystemClock.uptimeMillis() < deadline) {
                    "Creation panel did not open, button rotation=${view.rotation}"
                }
                controller.loopMainThreadForAtLeast(16)
            }
        }
    })
}
