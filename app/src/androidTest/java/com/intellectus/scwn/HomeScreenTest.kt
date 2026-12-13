package com.intellectus.scwn

import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.Espresso.pressBack
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.isSelected
import androidx.test.espresso.matcher.ViewMatchers.withContentDescription
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeScreenTest {
    private fun launchHome() = ActivityScenario.launch(MainActivity::class.java)
        .moveToState(Lifecycle.State.RESUMED)

    @Test fun gridSurvivesRecreationAndSeeAllOpensFiles() {
        launchHome().use { scenario ->
            onView(withId(R.id.home_grid_toggle)).perform(scrollTo(), click())
            scenario.recreate()
            onView(withId(R.id.home_grid_toggle)).check(matches(isSelected()))
            onView(withText(R.string.see_all)).perform(scrollTo(), click())
            onView(withId(R.id.tab_files)).check(matches(isSelected()))
            onView(withId(R.id.files_title)).check(matches(withText(R.string.recents)))
            pressBack()
            onView(withId(R.id.files_title)).check(matches(withText(R.string.files)))
            pressBack()
            onView(withId(R.id.home_grid_toggle)).check(matches(isSelected()))
        }
    }

    @Test fun filterCancellationKeepsQueryAndApplyLimitsResults() {
        launchHome().use {
            onView(withId(R.id.open_search)).perform(scrollTo(), click())
            onView(withId(R.id.search_input)).check(matches(isDisplayed()))
            onView(withId(R.id.search_input)).perform(replaceText("recibo"), closeSoftKeyboard())
            onView(withText("Resultados (2)")).perform(scrollTo()).check(matches(isDisplayed()))
            onView(withContentDescription(R.string.filters)).perform(scrollTo(), click())
            onView(withText(R.string.today)).perform(scrollTo(), click())
            pressBack()
            onView(withId(R.id.search_input)).check(matches(withText("recibo")))
            onView(withText("Resultados (2)")).perform(scrollTo())
            onView(withContentDescription(R.string.filters)).perform(scrollTo(), click())
            onView(withText(R.string.today)).perform(scrollTo(), click())
            onView(withText(R.string.apply_filters)).perform(scrollTo(), click())
            onView(withText(R.string.no_matches)).perform(scrollTo()).check(matches(isDisplayed()))
        }
    }

    @Test fun emptyPreviewCanRestoreSamples() {
        launchHome().use {
            onView(withContentDescription("Opções de Documento 01.pdf")).perform(scrollTo(), click())
            onView(withText(R.string.empty_preview)).perform(click())
            onView(withText(R.string.empty_title)).perform(scrollTo()).check(matches(isDisplayed()))
            onView(withText(R.string.restore_samples)).perform(scrollTo(), click())
            onView(withText("Documento 01.pdf")).perform(scrollTo()).check(matches(isDisplayed()))
        }
    }
}
