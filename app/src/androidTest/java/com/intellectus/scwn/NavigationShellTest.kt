package com.intellectus.scwn

import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.Espresso.pressBack
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.pressKey
import android.view.KeyEvent
import androidx.test.espresso.action.ViewActions.swipeLeft
import androidx.test.espresso.action.ViewActions.swipeRight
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
        R.id.tab_home to R.string.app_name,
        R.id.tab_files to R.string.files,
        R.id.tab_activity to R.string.activity_label,
        R.id.tab_settings to R.string.settings
    )

    private fun checkTab(selected: Int) {
        for ((id, title) in tabs) {
            if (id == selected) {
                onView(withId(id)).check(matches(isSelected()))
                onView(withId(if (id == R.id.tab_home) R.id.title_text else R.id.other_title)).check(matches(withText(title)))
            } else {
                onView(withId(id)).check(matches(not(isSelected())))
            }
        }
        onView(withText(if (selected == R.id.tab_home) R.string.documents_demo else R.string.placeholder)).check(matches(isDisplayed()))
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
                onView(withText(R.string.create_hint)).check(matches(isDisplayed()))
                onView(withId(R.id.close_create)).perform(click())
                onView(withId(R.id.close_create)).check(doesNotExist())
                checkTab(id)
            }
        }
    }

    @Test
    fun recreateWithSheetAndDismissToPreviousTab() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            onView(withId(R.id.tab_activity)).perform(click())
            onView(withId(R.id.create)).perform(click())
            onView(withId(R.id.close_create)).inRoot(isDialog()).check(matches(isDisplayed()))
            scenario.recreate()
            // The restored sheet owns focus while the activity window is behind it.
            onView(withId(R.id.close_create)).inRoot(isDialog()).check(matches(isDisplayed()))
            onView(withId(R.id.close_create)).inRoot(isDialog())
                .perform(pressKey(KeyEvent.KEYCODE_BACK))
            onView(withId(R.id.tab_activity)).inRoot(not(isDialog()))
                .check(matches(isSelected()))
            onView(withId(R.id.close_create)).check(doesNotExist())
            checkTab(R.id.tab_activity)
            scenario.recreate()
            checkTab(R.id.tab_activity)
        }
    }

    @Test
    fun swipesSkipCreateAndStopAtBothEnds() {
        ActivityScenario.launch(MainActivity::class.java).use {
            for (index in listOf(1, 2, 3, 3)) {
                onView(withId(R.id.page)).perform(swipeLeft())
                checkTab(tabs[index].first)
            }
            for (index in listOf(2, 1, 0, 0)) {
                onView(withId(R.id.page)).perform(swipeRight())
                checkTab(tabs[index].first)
            }
        }
    }
}
