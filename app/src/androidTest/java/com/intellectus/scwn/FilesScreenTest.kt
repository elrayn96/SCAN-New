package com.intellectus.scwn

import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.Espresso.pressBack
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.longClick
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.RootMatchers.isDialog
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FilesScreenTest {
    private fun launchFiles() = ActivityScenario.launch(MainActivity::class.java).also {
        onView(withId(R.id.tab_files)).perform(click())
        onView(withId(R.id.files_title)).check(matches(withText(R.string.files)))
    }

    @Test fun hierarchyAndAncestorNavigation() {
        launchFiles().use {
            onView(withText("Documentos")).perform(scrollTo(), click())
            onView(withText("Recibos")).perform(scrollTo(), click())
            onView(withText("Arquivo")).perform(scrollTo(), click())
            onView(withId(R.id.files_title)).check(matches(withText("Arquivo")))
            onView(withText("Documentos")).perform(click())
            onView(withId(R.id.files_title)).check(matches(withText("Documentos")))
            pressBack()
            onView(withId(R.id.files_title)).check(matches(withText(R.string.files)))
        }
    }

    @Test fun multiSelectionSurvivesRecreationAndCancelPreservesItems() {
        launchFiles().use { scenario ->
            onView(withText("Documentos")).perform(scrollTo(), longClick())
            onView(withText("Trabalho")).perform(scrollTo(), click())
            scenario.recreate()
            onView(withId(R.id.files_title)).check(matches(withText("2 seleccionados")))
            onView(withText(R.string.files_delete)).perform(click())
            onView(withText(R.string.files_cancel)).inRoot(isDialog()).perform(click())
            pressBack()
            onView(withText("Documentos")).check(matches(isDisplayed()))
            onView(withText("Trabalho")).check(matches(isDisplayed()))
        }
    }

    @Test fun gridAndListKeepTheFolder() {
        launchFiles().use {
            onView(withText("Documentos")).perform(scrollTo(), click())
            onView(withId(R.id.files_grid)).perform(click())
            onView(withText("Contratos")).check(matches(isDisplayed()))
            onView(withId(R.id.files_list)).perform(click())
            onView(withId(R.id.files_title)).check(matches(withText("Documentos")))
        }
    }
}
