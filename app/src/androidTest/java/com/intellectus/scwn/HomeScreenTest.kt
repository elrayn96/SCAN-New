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
import androidx.test.espresso.matcher.RootMatchers.isDialog
import androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom
import androidx.test.espresso.matcher.ViewMatchers.isDescendantOfA
import org.hamcrest.Matchers.allOf
import android.widget.EditText
import android.widget.DatePicker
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
            onView(withId(R.id.home_mode)).perform(scrollTo(), click())
            onView(withText(R.string.grid_mode)).inRoot(androidx.test.espresso.matcher.RootMatchers.isPlatformPopup()).perform(click())
            scenario.recreate()
            onView(withId(R.id.home_mode)).check { view, _ -> org.junit.Assert.assertEquals(1, view.tag) }
            onView(withText(R.string.see_all)).perform(scrollTo(), click())
            onView(withId(R.id.tab_files)).check(matches(isSelected()))
            onView(withId(R.id.files_title)).check(matches(withText(R.string.recents)))
            pressBack()
            onView(withId(R.id.files_title)).check(matches(withText("")))
            pressBack()
            onView(withId(R.id.home_mode)).check { view, _ -> org.junit.Assert.assertEquals(1, view.tag) }
        }
    }

    @Test fun filterCancellationKeepsQueryAndApplyLimitsResults() {
        launchHome().use {
            onView(withId(R.id.open_search)).perform(scrollTo(), click())
            onView(withId(R.id.search_input)).check(matches(isDisplayed()))
            onView(withId(R.id.search_input)).perform(replaceText("recibo"), closeSoftKeyboard())
            onView(withText("Resultados (2)")).perform(scrollTo()).check(matches(isDisplayed()))
            onView(withContentDescription(R.string.filters)).perform(scrollTo(), click())
            onView(withText(R.string.today)).inRoot(isDialog()).perform(scrollTo(), click())
            dismissAndAwaitDialog { pressBack() }
            onView(withId(R.id.search_input)).check(matches(withText("recibo")))
            onView(withText("Resultados (2)")).perform(scrollTo())
            onView(withContentDescription(R.string.filters)).perform(scrollTo(), click())
            onView(withText(R.string.today)).inRoot(isDialog()).perform(scrollTo(), click())
            onView(withText(R.string.apply_filters)).inRoot(isDialog()).perform(scrollTo(), click())
            onView(withText(R.string.no_matches)).perform(scrollTo()).check(matches(isDisplayed()))
        }
    }

    @Test fun emptyPreviewCanRestoreSamples() {
        launchHome().use {
            onView(withContentDescription("Opções de Documento 01.pdf")).perform(scrollTo(), click())
            onView(withText(R.string.empty_preview)).inRoot(isDialog()).perform(scrollTo(), click())
            onView(withText(R.string.empty_title)).perform(scrollTo()).check(matches(isDisplayed()))
            onView(withText(R.string.restore_samples)).perform(scrollTo(), click())
            onView(withText("Documento 01.pdf")).perform(scrollTo()).check(matches(isDisplayed()))
        }
    }

    @Test fun queryAndGridSurvivePreviewAndRecreation() {
        launchHome().use { scenario ->
            onView(withId(R.id.open_search)).perform(click())
            val input = onView(withId(R.id.search_input))
            input.perform(replaceText("recibo"), closeSoftKeyboard())
            onView(withId(R.id.home_mode)).perform(scrollTo(), click())
            onView(withText(R.string.grid_mode)).inRoot(androidx.test.espresso.matcher.RootMatchers.isPlatformPopup()).perform(click())
            onView(withText("Recibo.pdf")).perform(scrollTo(), click())
            scenario.recreate()
            onView(withText(R.string.home_preview)).perform(scrollTo()).check(matches(isDisplayed()))
            pressBack()
            input.check(matches(withText("recibo")))
            onView(withId(R.id.home_mode)).check { view, _ -> org.junit.Assert.assertEquals(1, view.tag) }
            onView(withId(R.id.home_mode)).perform(scrollTo(), click())
            onView(withText(R.string.list_mode)).inRoot(androidx.test.espresso.matcher.RootMatchers.isPlatformPopup()).perform(click())
            onView(withContentDescription(R.string.clear_home)).perform(scrollTo(), click())
            input.check(matches(withText("")))
        }
    }

    @Test fun notificationsAreLocalAndCanBeDismissed() {
        launchHome().use {
            onView(allOf(withContentDescription(R.string.notifications),
                isDescendantOfA(withId(R.id.home_scroll)))).perform(click())
            onView(withText(R.string.home_alerts)).check(matches(isDisplayed()))
            onView(withText(R.string.toggle_alert)).perform(click())
            val notification = onView(withText(R.string.sample_alert))
            fun assertReadState(expected: Int) {
                notification.check { view, _ ->
                    val row = view.parent as android.view.View
                    if (expected == R.string.alert_new) {
                        val surface = row.background as android.graphics.drawable.GradientDrawable
                        val fill = requireNotNull(surface.color).defaultColor
                        val normal = view.context.getColor(R.color.create_glass)
                        org.junit.Assert.assertTrue(android.graphics.Color.luminance(fill) <
                            android.graphics.Color.luminance(normal))
                        org.junit.Assert.assertTrue(row.isClickable)
                    } else {
                        org.junit.Assert.assertFalse(row.isClickable)
                    }
                    org.junit.Assert.assertEquals(view.context.getString(expected),
                        androidx.core.view.ViewCompat.getStateDescription(row)?.toString())
                }
            }
            assertReadState(R.string.alert_new)
            notification.perform(click())
            assertReadState(R.string.alert_read)
            onView(withText(R.string.toggle_alert)).perform(click())
            onView(withText(R.string.home_alerts)).check(matches(isDisplayed()))
            pressBack()
            onView(withId(R.id.title_text)).check(matches(isDisplayed()))
        }
    }

    @Test fun renameThenRestoreFavourite() {
        launchHome().use { scenario ->
            fun menu(name: String) {
                onView(withContentDescription("Opções de $name")).perform(scrollTo(), click())
            }
            menu("Documento 01.pdf")
            onView(withText(R.string.files_rename)).inRoot(isDialog()).perform(scrollTo(), click())
            onView(withText(R.string.pdf_suffix)).inRoot(isDialog()).check(matches(isDisplayed()))
            onView(isAssignableFrom(EditText::class.java)).inRoot(isDialog())
                .perform(replaceText("Aula.pdf"), closeSoftKeyboard())
            onView(isAssignableFrom(EditText::class.java)).inRoot(isDialog()).check(matches(withText("Aula.pdf")))
            dismissAndAwaitDialog { clickNameDialogButton(android.R.id.button1) }
            menu("Aula.pdf")
            onView(withText(R.string.files_like)).inRoot(isDialog()).perform(scrollTo(), click())
            scenario.recreate()
            menu("Aula.pdf")
            onView(withText(R.string.files_unlike)).inRoot(isDialog()).perform(scrollTo())
                .check(matches(isDisplayed()))
        }
    }

    @Test fun rangePickerAndFilterReset() {
        launchHome().use {
            onView(withContentDescription(R.string.filters)).perform(click())
            onView(withText("Intervalo de datas")).inRoot(isDialog()).perform(scrollTo(), click())
            onView(isAssignableFrom(DatePicker::class.java)).inRoot(isDialog()).check(matches(isDisplayed()))
            pressBack()
            onView(withText(R.string.clear_home)).inRoot(isDialog()).perform(scrollTo(), click())
            onView(withText(R.string.apply_filters)).inRoot(isDialog()).perform(scrollTo(), click())
            onView(withText("Qualquer data")).perform(scrollTo()).check(matches(isDisplayed()))
        }
    }

    @Test fun imageShortcutReturnsToHome() {
        launchHome().use {
            onView(withText(R.string.import_action)).perform(scrollTo(), click())
            onView(withText(R.string.import_images_choice))
                .inRoot(androidx.test.espresso.matcher.RootMatchers.isPlatformPopup()).perform(click())
            onView(withId(R.id.creation_heading)).check(matches(withText(R.string.images_import)))
            pressBack()
            onView(withId(R.id.tab_home)).check(matches(isSelected()))
        }
    }
}
