package com.intellectus.scwn

import android.content.res.Configuration
import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.HorizontalScrollView
import androidx.core.graphics.ColorUtils
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import org.hamcrest.Matchers.allOf
import org.junit.Assert.*
import org.junit.Test

class IntegratedUiTest {
    @Test fun filteredRootHasBackControlAndSelectionHasDistinctCancel() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            onView(withId(R.id.tab_files)).perform(click())
            val page = isDescendantOfA(withId(R.id.files_page))
            onView(allOf(page,withText("Imagem"))).perform(scrollTo(),click())
            scenario.recreate()
            onView(allOf(page,withContentDescription(R.string.back_home))).perform(scrollTo(),click())
            val folder = onView(allOf(page,withText("Documentos")))
            folder.perform(scrollTo(),longClick())
            onView(allOf(page,withContentDescription(R.string.files_cancel_selection))).perform(click())
            onView(withId(R.id.tab_files)).check(matches(isSelected()))
            folder.check(matches(isDisplayed()))
        }
    }

    @Test fun destructiveLabelsMeetContrastOnBothThemes() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { host ->
                for (mode in listOf(Configuration.UI_MODE_NIGHT_NO,Configuration.UI_MODE_NIGHT_YES)) {
                    val config = Configuration(host.resources.configuration)
                    config.uiMode = (config.uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or mode
                    val ctx = host.createConfigurationContext(config)
                    val label = ctx.getColor(R.color.destructive_text)
                    for (background in listOf(R.color.surface,R.color.canvas_base,R.color.canvas_glow)) {
                        assertTrue(ColorUtils.calculateContrast(label,ctx.getColor(background)) >= 4.5)
                    }
                }
            }
        }
    }

    @Test fun overflowingStripConsumesDragBeforePager() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { host ->
                val pager = host.findViewById<TabPage>(R.id.page)
                val first = pager.getChildAt(0)
                val strip = HorizontalScrollView(host)
                // HorizontalScrollView measures its child with an unspecified width.
                // Give the fixture intrinsic width, as a real row of chips would have.
                val content = View(host).apply { minimumWidth = pager.width * 3 }
                strip.addView(content, ViewGroup.LayoutParams.WRAP_CONTENT, 200)
                pager.addView(strip)
                try {
                    strip.measure(View.MeasureSpec.makeMeasureSpec(pager.width,View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(200,View.MeasureSpec.EXACTLY))
                    strip.layout(0,0,pager.width,200)
                    pager.showPage(pager.childCount-1,false)
                    assertTrue("The strip must overflow before the gesture", content.width > strip.width)
                    strip.scrollTo(pager.width,0)
                    val initialScroll = strip.scrollX
                    assertEquals(pager.width, initialScroll)
                    assertTrue(strip.canScrollHorizontally(-1))
                    assertTrue(strip.canScrollHorizontally(1))
                    val start = SystemClock.uptimeMillis()
                    fun send(action: Int, x: Float) {
                        val event = MotionEvent.obtain(start,SystemClock.uptimeMillis(),action,
                            pager.width*x,100f,0)
                        try { pager.dispatchTouchEvent(event) } finally { event.recycle() }
                    }
                    send(MotionEvent.ACTION_DOWN,0.2f)
                    send(MotionEvent.ACTION_MOVE,0.4f)
                    send(MotionEvent.ACTION_MOVE,0.8f)
                    assertEquals(0f,strip.translationX,0f)
                    assertTrue(strip.scrollX < initialScroll)
                    send(MotionEvent.ACTION_CANCEL,0.8f)
                } finally {
                    pager.showPage(0,false)
                    pager.removeView(strip)
                    assertEquals(View.VISIBLE,first.visibility)
                }
            }
        }
    }
}
