package com.intellectus.scwn

import android.content.res.Configuration
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.LinearLayout
import androidx.core.view.setPadding

/** Render an isolated sample, leaving the device theme and real documents untouched. */
internal class Appearance(private val panel: SettingsPanel) {
    companion object {
        private val colours = listOf("#2563EB", "#00869C", "#008574", "#7547CE", "#DC6900", "#CC143B",
            "#D52A81", "#405BA8", "#009FC6", "#91AC13", "#97634C", "#475569")

        fun accent(index: Int) = Color.parseColor(colours[index])
    }

    private fun shape(fill: Int, radius: Int) = GradientDrawable().apply {
        setColor(fill)
        cornerRadius = panel.dp(radius).toFloat()
    }

    fun show() = with(panel) {
        val themes = items(R.array.themes)
        val picking = state.colourPicker
        val selected = if (picking) state.pendingColour else state.colour
        val accent = Color.parseColor(colours[selected])
        val names = items(R.array.colour_names)
        if (!picking) {
            section(str(R.string.appearance_theme))
            val symbols = listOf(R.drawable.panel_sun, R.drawable.panel_moon, R.drawable.panel_phone)
            body.put(cardRow().apply {
                themes.forEachIndexed { i, title ->
                    val active = state.theme == i
                    put(column().apply {
                        gravity = Gravity.CENTER
                        isSelected = active
                        setPadding(dp(6))
                        background = shape(context.getColor(R.color.card_glass), 14).apply {
                            if (active) setStroke(dp(2), accent)
                        }
                        put(icon(symbols[i], if (active) R.color.accent else R.color.ink, 26))
                        put(label(title, 13, active).apply { gravity = Gravity.CENTER }, gap = 5)
                    }.tap { state.theme = i; render() }, 1f, if (i == 0) 0 else 6)
                }
            }, gap = 10)
        }
        val dark = state.theme == 1 || (state.theme == 2 &&
            (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES)
        if (picking) preview(dark, accent)
        val description = names[selected] + " · " + colours[selected]
        if (picking) line(str(R.string.appearance_colour), description)
        else line(str(R.string.appearance_colour), description, R.drawable.panel_palette) {
            state.pendingColour = state.colour
            state.colourPicker = true
            render()
        }
        val count = if (compact) 4 else 6
        colours.indices.chunked(count).forEach { group ->
            body.put(row().apply {
                group.forEach { index ->
                    val colour = Color.parseColor(colours[index])
                    val chosen = selected == index
                    put(android.widget.FrameLayout(context).apply {
                        isSelected = chosen
                        contentDescription = names[index]
                        val dot = picture(R.drawable.panel_tick).apply {
                            background = shape(colour, 22)
                            setPadding(dp(7))
                            if (!chosen) setImageDrawable(null)
                            else setColorFilter(if (Color.luminance(colour) > 0.18f) Color.BLACK else Color.WHITE)
                        }
                        addView(dot, android.widget.FrameLayout.LayoutParams(dp(36), dp(36), Gravity.CENTER))
                    }.tap {
                        state.selectColour(index)
                        if (!picking) state.closePicker(true)
                        render()
                    }, 1f)
                }
            }, gap = 4)
        }
        if (picking) body.put(primary(R.string.colour_apply) {
            state.closePicker(true)
            render()
        }, gap = 14)
        else {
            preview(dark, accent)
            body.put(label(str(R.string.theme_hint), 13, color = R.color.muted), gap = 10)
            body.put(label(str(R.string.proposal), 13, color = R.color.muted), gap = 6)
        }
    }

    private fun preview(dark: Boolean, accent: Int) = with(panel) {
        val ink = if (dark) Color.WHITE else 0xff172033.toInt()
        val surface = if (dark) 0xff202D40.toInt() else Color.WHITE
        section(str(R.string.preview_title, items(R.array.themes)[if (dark) 1 else 0]))
        val sample = column().apply {
            setPadding(dp(12))
            background = shape(if (dark) 0xff101827.toInt() else 0xffE6EBFF.toInt(), 20)
            put(row().apply {
                put(icon(R.drawable.home_doc, size = 36).apply {
                    clearColorFilter()
                    setImageResource(R.mipmap.ic_launcher)
                })
                put(label(str(R.string.app_name), 17, true).apply { setTextColor(ink) }, 1f, 8)
                put(icon(R.drawable.home_bell).apply { setColorFilter(ink) })
            })
            put(label(str(R.string.search_docs), 13).apply {
                setPadding(dp(10))
                setTextColor(ink)
                background = shape(surface, 24)
            }, gap = 10)
            put(row().apply {
                background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                    intArrayOf(accent, 0xff0649E8.toInt())).apply { cornerRadius = dp(14).toFloat() }
                setPadding(dp(14))
                put(icon(R.drawable.home_scan, white, 28))
                put(label(str(R.string.scan_doc), 15, true, white), 1f, 8)
            }, gap = 10)
            put(label(str(R.string.recents), 15, true).apply { setTextColor(ink) }, gap = 10)
            put(row().apply {
                background = shape(surface, 14)
                setPadding(dp(8))
                put(symbol(Creation.PDF))
                put(label(items(R.array.task_files)[0], 13).apply { setTextColor(ink) }, 1f, 8)
            }, gap = 6)
            put(row().apply {
                background = shape(surface, 24)
                setPadding(dp(9))
                listOf(R.drawable.ic_home, R.drawable.ic_files, R.drawable.ic_create,
                    R.drawable.ic_activity, R.drawable.ic_settings).forEachIndexed { i, res ->
                    put(icon(res, size = 24).apply {
                        setColorFilter(if (i == 0 || i == 2) accent else ink)
                    }, 1f)
                }
            }, gap = 10)
        }
        body.put(sample, gap = 8)
    }
}
