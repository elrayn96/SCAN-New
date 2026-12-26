package com.intellectus.scwn

import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.Espresso.pressBack
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.RootMatchers.isDialog
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.hamcrest.Matchers.allOf
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PanelTest {
    @get:org.junit.Rule val fixture:org.junit.rules.TestRule = ExampleFixture()
    private fun launch(tab: Int) = ActivityScenario.launch(MainActivity::class.java).also {
        onView(withId(tab)).perform(click())
        // Mount the deferred component only in its own regression fixture.
        if (tab == R.id.tab_activity) it.onActivity { host -> host.feed.render() }
    }

    private fun child(page: Int, title: String) =
        onView(allOf(isDescendantOfA(withId(page)), withText(title)))

    private fun feed(title: String) = child(R.id.feed_page, title)
    private fun settings(title: String) = child(R.id.settings_page, title)

    @Test fun pauseRestoreAndCancelWithConfirmation() {
        launch(R.id.tab_activity).use { scenario ->
            feed("Activas").perform(scrollTo(), click())
            feed("Conversão para PDF").perform(scrollTo(), click())
            feed("Pausar").perform(scrollTo(), click())
            scenario.recreate()
            scenario.onActivity { it.feed.render() }
            feed("Em pausa").perform(scrollTo()).check(matches(isDisplayed()))
            feed("Retomar").perform(scrollTo(), click())
            feed("Cancelar").perform(scrollTo(), click())
            onView(withText(R.string.files_cancel)).inRoot(isDialog()).perform(click())
            feed("Pausar").perform(scrollTo()).check(matches(isDisplayed()))
            feed("Cancelar").perform(scrollTo(), click())
            onView(withText(R.string.confirm_demo)).inRoot(isDialog()).perform(click())
            feed("Tentar novamente").perform(scrollTo(), click())
            feed("Em progresso").perform(scrollTo()).check(matches(isDisplayed()))
        }
    }

    @Test fun draftsAndCompletedTasks() {
        launch(R.id.tab_activity).use {
            feed("Rascunhos").perform(scrollTo(), click())
            feed("Documento em edição").perform(scrollTo(), click())
            onView(withId(R.id.feed_title)).check(matches(withText(R.string.draft_detail)))
            pressBack()
            feed("Concluídas").perform(scrollTo(), click())
            feed("Compressão de PDF").perform(scrollTo(), click())
            feed("100%").perform(scrollTo()).check(matches(isDisplayed()))
        }
    }

    @Test fun traverseCategoriesAndReturn() {
        launch(R.id.tab_settings).use { scenario ->
            lateinit var names: Array<String>
            scenario.onActivity { names = it.resources.getStringArray(R.array.categories) }
            for (name in names) {
                settings(name).perform(scrollTo(), click())
                onView(withId(R.id.settings_title)).check(matches(withText(name)))
                pressBack()
                onView(withId(R.id.settings_title)).check(matches(withContentDescription(R.string.settings_search)))
            }
        }
    }

    @Test fun languageAndFormatSurviveTabChanges() {
        launch(R.id.tab_settings).use { scenario ->
            settings("Idioma").perform(scrollTo(), click())
            settings("Changana").perform(scrollTo(), click())
            scenario.recreate()
            settings("Changana").perform(scrollTo()).check(matches(isDisplayed()))
            pressBack()
            settings("Documentos").perform(scrollTo(), click())
            settings("Formato por omissão").perform(scrollTo(), click())
            onView(withText("PNG")).inRoot(isDialog()).perform(click())
            onView(withText(R.string.confirm_demo)).inRoot(isDialog()).perform(click())
            onView(withId(R.id.tab_home)).perform(click())
            onView(withId(R.id.tab_settings)).perform(click())
            settings("PNG").perform(scrollTo()).check(matches(isDisplayed()))
        }
    }

    @Test fun darkPreviewAndColourRollback() {
        launch(R.id.tab_settings).use { scenario ->
            settings("Aparência").perform(scrollTo(), click())
            settings("Escuro").perform(scrollTo(), click())
            settings("Pré-visualização · Escuro").perform(scrollTo()).check(matches(isDisplayed()))
            settings("Cor principal").perform(scrollTo(), click())
            onView(withContentDescription("Violeta")).perform(scrollTo(), click())
            scenario.recreate()
            onView(withContentDescription("Violeta")).check(matches(isSelected()))
            pressBack()
            onView(withContentDescription("Azul")).check(matches(isSelected()))
            settings("Cor principal").perform(scrollTo(), click())
            onView(withContentDescription("Verde")).perform(scrollTo(), click())
            settings("Aplicar").perform(scrollTo(), click())
            onView(withContentDescription("Verde")).check(matches(isSelected()))
        }
    }
}
