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
    @get:org.junit.Rule val fixture:org.junit.rules.TestRule = ExampleFixture()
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

    @Test fun typeIndicatorAndRealStorageSurviveRecreation() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            onView(withId(R.id.tab_files)).perform(click())
            files("Imagem").perform(click()).check(matches(isSelected()))
            files("Fotografia.jpg").check(matches(isDisplayed()))
            files("Todos").perform(click())
            onView(withText(R.string.storage_simulate)).check(doesNotExist())
            scenario.recreate()
            files(androidx.test.platform.app.InstrumentationRegistry.getInstrumentation()
                .targetContext.getString(R.string.scan_real_storage)).perform(scrollTo()).check(matches(isDisplayed()))
            onView(withText(R.string.storage_restore)).check(doesNotExist())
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
            onView(withId(android.R.id.button2)).inRoot(isDialog()).check(matches(withText(R.string.files_cancel)))
            dismissAndAwaitDialog { clickNameDialogButton(android.R.id.button2) }
            onView(withId(R.id.files_mode)).perform(click())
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
                    scenario.onActivity { angle = it.findViewById<CreateButton>(R.id.create).iconAngle }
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
            awaitCreationSheet()
            onView(org.hamcrest.Matchers.allOf(withText(R.string.import_action), androidx.test.espresso.matcher.ViewMatchers.isDescendantOfA(withId(R.id.create_options)))).perform(click())
            onView(withText(R.string.import_images_choice)).inRoot(isPlatformPopup()).check(matches(isDisplayed()))
            pressBack()
            onView(withId(R.id.create)).check(matches(withContentDescription(R.string.close)))
                .perform(click())
            onView(withId(R.id.create)).check(matches(withContentDescription(R.string.create)))
            onView(withId(R.id.create)).check(matches(androidx.test.espresso.matcher.ViewMatchers.withContentDescription(R.string.create)))
        }
    }

    @Test fun submittedTermCanBeRecalledAndRemoved() {
        ActivityScenario.launch(MainActivity::class.java).use {
            onView(withId(R.id.open_search)).perform(click())
            val input = onView(withId(R.id.search_input))
            input.perform(replaceText("rec"), closeSoftKeyboard())
            onView(withText(R.string.suggestions)).check(matches(isDisplayed()))
            input.perform(replaceText("Recibo-02J"), pressImeActionButton(), closeSoftKeyboard())
            onView(withContentDescription(R.string.clear_home)).perform(click())
            onView(withText("Recibo-02J")).perform(click())
            input.check(matches(withText("Recibo-02J")))
            onView(withContentDescription(R.string.clear_home)).perform(click())
            onView(withContentDescription("Remover pesquisa Recibo-02J")).perform(click())
            onView(withText("Recibo-02J")).check(doesNotExist())
        }
    }

    @Test fun draggingContentDismissesWithoutLaunchingAnAction() {
        ActivityScenario.launch(MainActivity::class.java).use {
            onView(withId(R.id.create)).perform(click())
            onView(withId(R.id.create_options)).perform(swipeDown())
            onView(withId(R.id.create)).check(matches(withContentDescription(R.string.create)))
            onView(withId(R.id.tab_home)).check(matches(isSelected()))
        }
    }

    @Test fun handleClosesWithoutMovingDock() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            var y = 0
            fun buttonTop(activity: MainActivity): Int {
                val xy = IntArray(2)
                activity.findViewById<android.view.View>(R.id.create).getLocationOnScreen(xy)
                return xy[1]
            }
            scenario.onActivity { y = buttonTop(it) }
            onView(withId(R.id.create)).perform(click())
            awaitCreationSheet()
            scenario.onActivity { org.junit.Assert.assertEquals(y, buttonTop(it)) }
            onView(withId(R.id.create_handle)).perform(swipeDown())
            scenario.onActivity { org.junit.Assert.assertEquals(y, buttonTop(it)) }
            onView(withId(R.id.create)).check(matches(withContentDescription(R.string.create)))
        }
    }
}
