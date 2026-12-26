package com.intellectus.scwn

import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.Espresso.pressBack
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.pressKey
import android.view.KeyEvent
import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import androidx.test.espresso.UiController
import androidx.test.espresso.ViewAction
import androidx.test.espresso.action.CoordinatesProvider
import androidx.test.espresso.action.GeneralSwipeAction
import androidx.test.espresso.action.Press
import androidx.test.espresso.action.Swipe
import org.hamcrest.Matchers.allOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import androidx.test.espresso.assertion.ViewAssertions.doesNotExist
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.RootMatchers.isDialog
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.isSelected
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.hamcrest.Matchers.not
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NavigationShellTest {
    private val tabs = listOf(
        R.id.tab_home to R.string.home,
        R.id.tab_files to R.string.files,
        R.id.tab_activity to R.string.activity_label,
        R.id.tab_settings to R.string.settings
    )

    // Start well inside the app so the system's edge gesture does not take ownership.
    private fun point(fraction: Float) = CoordinatesProvider { page ->
        val xy = IntArray(2)
        page.getLocationOnScreen(xy)
        floatArrayOf(xy[0] + page.width * fraction, xy[1] + page.height * 0.5f)
    }

    private fun drag(from: Float, to: Float) =
        GeneralSwipeAction(Swipe.FAST, point(from), point(to), Press.FINGER)

    private fun checkTab(selected: Int) {
        val index = tabs.indexOfFirst { it.first == selected }
        onView(withId(R.id.page)).perform(object : ViewAction {
            override fun getConstraints() = isDisplayed()
            override fun getDescription() = "Wait for page $index to settle"
            override fun perform(controller: UiController, view: View) {
                val page = (view as ViewGroup).getChildAt(index)
                val deadline = SystemClock.uptimeMillis() + 3000
                while (page.visibility != View.VISIBLE || page.translationX != 0f) {
                    check(SystemClock.uptimeMillis() < deadline) { "Page $index did not settle" }
                    controller.loopMainThreadForAtLeast(16)
                }
            }
        })
        for ((id, title) in tabs) {
            if (id == selected) {
                onView(withId(id)).check(matches(isSelected()))
                onView(withId(id)).check(matches(
                    androidx.test.espresso.matcher.ViewMatchers.withContentDescription(title)))
            } else {
                onView(withId(id)).check(matches(not(isSelected())))
            }
        }
        if (selected == R.id.tab_files) {
            onView(withId(R.id.files_page)).check(matches(isDisplayed()))
            onView(withId(R.id.files_mode)).check(matches(isDisplayed()))
            onView(allOf(withText("Documentos"),
                androidx.test.espresso.matcher.ViewMatchers.isDescendantOfA(withId(R.id.files_page))))
                .check(matches(isDisplayed()))
            return
        }
        val body = when (selected) {
            R.id.tab_home -> R.string.documents_demo
            R.id.tab_activity -> R.string.activity_label
            else -> R.string.temporary
        }
        onView(allOf(withText(body), isDisplayed())).check(matches(isDisplayed()))
    }

    @Test
    fun homeIsDefaultAndBackReturnsHome() {
        ActivityScenario.launch(MainActivity::class.java).use {
            checkTab(R.id.tab_home)
            for ((id, _) in tabs.drop(1)) {
                onView(withId(id)).perform(click())
                checkTab(id)
                pressBack()
                checkTab(R.id.tab_home)
            }
        }
    }

    @Test
    fun closeCreationFromEveryTab() {
        ActivityScenario.launch(MainActivity::class.java).use {
            for ((id, _) in tabs) {
                onView(withId(id)).perform(click())
                onView(withId(R.id.create)).perform(click())
                awaitCreationSheet()
                onView(withText(R.string.create_hint)).check(matches(isDisplayed()))
                onView(withId(R.id.create)).perform(click())
                onView(withId(R.id.create)).check(matches(androidx.test.espresso.matcher.ViewMatchers.withContentDescription(R.string.create)))
                checkTab(id)
            }
        }
    }

    @Test
    fun recreateWithSheetAndDismissToPreviousTab() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            onView(withId(R.id.tab_activity)).perform(click())
            onView(withId(R.id.create)).perform(click())
            awaitCreationSheet()
            onView(withId(R.id.create_handle)).check(matches(isDisplayed()))
            scenario.recreate()
            awaitCreationSheet()
            onView(withId(R.id.create_handle)).check(matches(isDisplayed()))
            onView(withId(R.id.create))
                .perform(pressKey(KeyEvent.KEYCODE_BACK))
            onView(withId(R.id.tab_activity)).inRoot(not(isDialog()))
                .check(matches(isSelected()))
            onView(withId(R.id.create)).check(matches(androidx.test.espresso.matcher.ViewMatchers.withContentDescription(R.string.create)))
            checkTab(R.id.tab_activity)
            scenario.recreate()
            checkTab(R.id.tab_activity)
        }
    }

    @Test
    fun swipesSkipCreateAndStopAtBothEnds() {
        ActivityScenario.launch(MainActivity::class.java).use {
            for (index in listOf(1, 2, 3, 3)) {
                onView(withId(R.id.page)).perform(drag(0.8f, 0.2f))
                checkTab(tabs[index].first)
            }
            for (index in listOf(2, 1, 0, 0)) {
                onView(withId(R.id.page)).perform(drag(0.2f, 0.8f))
                checkTab(tabs[index].first)
            }
        }
    }

    @Test
    fun adjacentPageTracksFingerAndCancelRestoresHome() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            checkTab(R.id.tab_home)
            scenario.onActivity { activity ->
                val pager = activity.findViewById<TabPage>(R.id.page)
                val start = SystemClock.uptimeMillis()
                fun touch(action: Int, fraction: Float) {
                    val event = MotionEvent.obtain(start, SystemClock.uptimeMillis(), action,
                        pager.width * fraction, pager.height / 2f, 0)
                    try {
                        pager.dispatchTouchEvent(event)
                    } finally {
                        event.recycle()
                    }
                }
                touch(MotionEvent.ACTION_DOWN, 0.75f)
                try {
                    touch(MotionEvent.ACTION_MOVE, 0.25f)
                    val home = pager.getChildAt(0)
                    val files = pager.getChildAt(1)
                    assertTrue(home.isShown && files.isShown)
                    assertEquals(-pager.width / 2f, home.translationX, 1f)
                    assertEquals(pager.width / 2f, files.translationX, 1f)
                    assertTrue(activity.findViewById<View>(R.id.tab_home).isSelected)
                } finally {
                    touch(MotionEvent.ACTION_CANCEL, 0.25f)
                }
            }
            checkTab(R.id.tab_home)
        }
    }
}
