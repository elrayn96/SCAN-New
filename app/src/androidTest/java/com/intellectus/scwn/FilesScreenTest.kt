package com.intellectus.scwn

import android.view.View
import androidx.test.espresso.matcher.ViewMatchers.isDescendantOfA
import org.hamcrest.Matchers.allOf
import android.widget.TextView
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
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FilesScreenTest {
    @get:org.junit.Rule val fixture:org.junit.rules.TestRule = ExampleFixture()
    private fun launchFiles() = ActivityScenario.launch(MainActivity::class.java).also {
        onView(withId(R.id.tab_files)).perform(click())
        onView(withId(R.id.files_title)).check(matches(withText("")))
    }

    @Test fun hierarchyAndAncestorNavigation() {
        launchFiles().use {
            onView(allOf(withText("Documentos"), isDescendantOfA(withId(R.id.files_page)))).perform(scrollTo(), click())
            onView(withText("Recibos")).perform(scrollTo(), click())
            onView(withText("Arquivo")).perform(scrollTo(), click())
            onView(withId(R.id.files_title)).check(matches(withText("Arquivo")))
            onView(allOf(withText("Documentos"), isDescendantOfA(withId(R.id.files_page)))).perform(click())
            onView(withId(R.id.files_title)).check(matches(withText("Documentos")))
            pressBack()
            onView(withId(R.id.files_title)).check(matches(withText("")))
        }
    }

    @Test fun multiSelectionSurvivesRecreationAndCancelPreservesItems() {
        launchFiles().use { scenario ->
            onView(allOf(withText("Documentos"), isDescendantOfA(withId(R.id.files_page)))).perform(scrollTo(), longClick())
            onView(withText("Trabalho")).perform(scrollTo(), click())
            scenario.recreate()
            onView(withId(R.id.files_title)).check(matches(withText("2 seleccionados")))
            onView(withText(R.string.files_delete)).perform(click())
            onView(withText(R.string.files_cancel)).inRoot(isDialog()).perform(click())
            pressBack()
            onView(allOf(withText("Documentos"), isDescendantOfA(withId(R.id.files_page)))).check(matches(isDisplayed()))
            onView(withText("Trabalho")).check(matches(isDisplayed()))
        }
    }

    @Test fun gridAndListKeepTheFolder() {
        launchFiles().use {
            onView(allOf(withText("Documentos"), isDescendantOfA(withId(R.id.files_page)))).perform(scrollTo(), click())
            onView(withId(R.id.files_mode)).perform(scrollTo(), click())
            onView(withText(R.string.grid_mode)).inRoot(androidx.test.espresso.matcher.RootMatchers.isPlatformPopup())
                .perform(click())
            onView(withText("Contratos")).check(matches(isDisplayed()))
            onView(withText("Formulários")).check(matches(isDisplayed()))
            onView(allOf(withText("Relatório.pdf"), isDescendantOfA(withId(R.id.files_page)))).perform(scrollTo()).check(matches(isDisplayed()))
            onView(withId(R.id.files_mode)).perform(scrollTo(), click())
            onView(withText(R.string.list_mode)).inRoot(androidx.test.espresso.matcher.RootMatchers.isPlatformPopup())
                .perform(click())
            onView(withText("Contratos")).check(matches(isDisplayed()))
            onView(withId(R.id.files_title)).check(matches(withText("Documentos")))
        }
    }

    @Test fun weightedCardsKeepWrappedLabelsAndEqualHeights() {
        launchFiles().use { scenario ->
            scenario.onActivity { activity ->
                with(HomeViews(activity)) {
                    val row = cardRow()
                    val short = label("Contratos")
                    val long = label("Formulários\nDocumentos\nArquivo")
                    val first = column().card().apply {
                        put(View(activity).apply { minimumHeight = dp(48) })
                        put(short, gap = 4)
                    }
                    val second = column().card().apply { put(long) }
                    row.put(first, 1f)
                    row.put(second, 1f, 8)
                    row.measure(
                        View.MeasureSpec.makeMeasureSpec(dp(344), View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
                    )
                    row.layout(0, 0, row.measuredWidth, row.measuredHeight)
                    assertEquals(first.height, second.height)
                    for (text in listOf<TextView>(short, long)) {
                        assertTrue(text.height > 0)
                        assertTrue(text.height >= requireNotNull(text.layout).height)
                    }
                }
            }
        }
    }
}
