package com.intellectus.scwn

import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.Espresso.pressBack
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.*
import androidx.test.espresso.matcher.RootMatchers.isDialog
import androidx.test.espresso.matcher.RootMatchers.isPlatformPopup
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.hamcrest.Matchers.allOf
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RefinementTest {
    private fun files(text: String) =
        onView(allOf(isDescendantOfA(withId(R.id.files_page)), withText(text)))

    @Test fun folderQuerySurvivesRotationAndBackRestoresParentContext() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            onView(withId(R.id.tab_files)).perform(click())
            files("Documentos").perform(click())
            onView(withContentDescription(R.string.files_search)).perform(click())
            onView(withId(R.id.files_query)).perform(replaceText("Recibo"), closeSoftKeyboard())
            scenario.recreate()
            onView(withId(R.id.files_query)).check(matches(withText("Recibo")))
            files("Recibo.pdf").perform(scrollTo()).check(matches(isDisplayed()))
            files("Fotografia.jpg").check(doesNotExist())
            pressBack()
            onView(withId(R.id.files_title)).check(matches(withText("Documentos")))
            files("Contratos").check(matches(isDisplayed()))
        }
    }

    @Test fun typeIndicatorAndStorageExamplesSurviveRecreation() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            onView(withId(R.id.tab_files)).perform(click())
            files("Imagem").perform(click()).check(matches(isSelected()))
            files("Fotografia.jpg").check(matches(isDisplayed()))
            files("Todos").perform(click())
            onView(withText(R.string.storage_simulate)).perform(scrollTo(), click())
            scenario.recreate()
            onView(withText(R.string.storage_warning)).perform(scrollTo()).check(matches(isDisplayed()))
            onView(withText(R.string.storage_restore)).perform(scrollTo(), click())
            onView(withText(R.string.storage_warning)).check(doesNotExist())
        }
    }

    @Test fun settingsSearchRestoresTermAfterOpeningCategory() {
        ActivityScenario.launch(MainActivity::class.java).use {
            onView(withId(R.id.tab_settings)).perform(click())
            onView(withContentDescription(R.string.settings_search)).perform(click())
            onView(withId(R.id.settings_query)).perform(replaceText("tema"), closeSoftKeyboard())
            onView(withText("Aparência")).perform(click())
            pressBack()
            onView(withId(R.id.settings_query)).check(matches(withText("tema")))
            pressBack()
            onView(withId(R.id.tab_settings)).check(matches(isSelected()))
        }
    }

    @Test fun directFolderActionAndCompactDisplayMenu() {
        ActivityScenario.launch(MainActivity::class.java).use {
            onView(withId(R.id.tab_files)).perform(click())
            onView(withContentDescription(R.string.files_new)).perform(click())
            onView(withText(R.string.files_cancel)).inRoot(isDialog()).perform(click())
            onView(withContentDescription(R.string.files_view)).perform(click())
            onView(withText("Detalhes")).inRoot(isPlatformPopup()).perform(click())
            files("Documentos").check(matches(isDisplayed()))
        }
    }

    @Test fun createRotationSettlesAfterBack() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            fun awaitAngle(expected: Float) {
                val deadline = android.os.SystemClock.uptimeMillis() + 4000
                var angle = Float.NaN
                do {
                    scenario.onActivity { angle = it.findViewById<android.view.View>(R.id.create).rotation }
                    if (angle == expected) return
                    android.os.SystemClock.sleep(16)
                } while (android.os.SystemClock.uptimeMillis() < deadline)
                org.junit.Assert.assertEquals(expected, angle, 0.01f)
            }
            onView(withId(R.id.create)).perform(click())
            awaitAngle(135f)
            pressBack()
            awaitAngle(0f)
        }
    }

    @Test fun closingImportPopupKeepsSheetUntilExplicitDismissal() {
        ActivityScenario.launch(MainActivity::class.java).use {
            onView(withId(R.id.create)).perform(click())
            onView(withText(R.string.import_action)).inRoot(isDialog()).perform(click())
            onView(withText(R.string.import_images_choice)).inRoot(isPlatformPopup()).check(matches(isDisplayed()))
            pressBack()
            onView(withId(R.id.close_create)).inRoot(isDialog()).check(matches(withContentDescription(R.string.close)))
                .perform(click())
            onView(withId(R.id.create)).check(matches(withContentDescription(R.string.create)))
            onView(withId(R.id.close_create)).check(doesNotExist())
        }
    }
}
