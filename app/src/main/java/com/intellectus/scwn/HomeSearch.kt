package com.intellectus.scwn

import android.app.DatePickerDialog
import android.content.Context
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.CheckBox
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.view.setPadding
import androidx.core.widget.doAfterTextChanged
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private fun RecentFilter.save() = Bundle().apply {
    putIntArray("types", types.map { it.ordinal }.toIntArray())
    putInt("period", period)
    putLong("start", start.toEpochDay())
    putLong("end", end.toEpochDay())
    putInt("order", order)
}

private fun Bundle.filterState() = RecentFilter(
    getIntArray("types")?.toList().orEmpty().map { FileKind.entries[it] }.toSet(),
    getInt("period"), LocalDate.ofEpochDay(getLong("start")),
    LocalDate.ofEpochDay(getLong("end")), getInt("order")
)


internal class HomeSearch(context: Context, state: Bundle?) : HomeViews(context) {
    private val periods = resources.getStringArray(R.array.date_labels)
    private val orders = resources.getStringArray(R.array.sort_labels)
    private val kinds = resources.getStringArray(R.array.kind_labels)
    private var requestRange = false
    private var query = state?.getString("query").orEmpty()
    private var applied = state?.getBundle("applied")?.filterState() ?: RecentFilter()
    private var draft = state?.getBundle("draft")?.filterState() ?: applied

    fun save(out: Bundle) {
        out.putString("query", query)
        out.putBundle("applied", applied.save())
        out.putBundle("draft", draft.save())
    }

    fun beginFilters() { draft = applied }

    private fun selector(title: Int, values: Array<String>, index: Int, select: (Int) -> Unit) =
        row().card().apply {
            setPadding(dp(12), 0, dp(12), 0)
            put(icon(if (title == R.string.period) R.drawable.home_calendar else R.drawable.files_sort))
            put(label(values[index]), 1f, 10)
            put(icon(R.drawable.home_down))
        }.tap {
            AlertDialog.Builder(context).setTitle(title)
                .setSingleChoiceItems(values, index) { dialog, which ->
                    dialog.dismiss()
                    select(which)
                }.show()
        }

    fun search(
        body: LinearLayout, items: List<Sample>, openFilters: () -> Unit,
        showResults: (LinearLayout, List<Sample>) -> Unit
    ) {
        val results = column().apply {
            id = R.id.home_results
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
        }
        fun refresh() {
            results.removeAllViews()
            val matches = applied.results(items, query, LocalDate.now())
            showResults(results, matches)
            if (matches.isEmpty()) results.put(label(str(R.string.no_matches)), gap = 16)
        }
        val field = EditText(context).apply {
            id = R.id.search_input
            isSaveEnabled = false
            hint = str(R.string.search_docs)
            setSingleLine()
            imeOptions = EditorInfo.IME_ACTION_SEARCH
            background = null
            minimumHeight = dp(48)
            setText(query)
            setSelection(text.length)
            doAfterTextChanged {
                query = it.toString()
                refresh()
            }
        }
        body.put(row().card().apply {
            setPadding(dp(12), 0, 0, 0)
            put(icon(R.drawable.home_search))
            put(field, 1f, 8)
            put(tool(R.drawable.ic_close, str(R.string.clear_home)) { field.text.clear() })
        })
        val chips = row()
        val controls = column()
        fun updateControls() {
            chips.removeAllViews()
            val options = listOf(str(R.string.all_types)) + kinds
            options.forEachIndexed { index, name ->
                val kind = FileKind.entries.getOrNull(index - 1)
                val active = if (kind == null) applied.types.isEmpty() else kind in applied.types
                chips.put(label(name, 14, true, if (active) android.R.color.white else R.color.ink).apply {
                    gravity = Gravity.CENTER
                    setPadding(dp(12))
                    isSelected = active
                    if (active) {
                        val check = context.getDrawable(R.drawable.panel_tick)?.mutate()
                        check?.setBounds(0, 0, dp(16), dp(16))
                        setCompoundDrawablesRelative(check, null, null, null)
                        compoundDrawablePadding = dp(4)
                    }
                    setBackgroundResource(if (active) R.drawable.bg_action else R.drawable.bg_badge)
                }.tap {
                    applied = applied.copy(types = setOfNotNull(kind))
                    updateControls()
                }, gap = if (index == 0) 0 else 6)
            }
            controls.removeAllViews()
            controls.put(selector(R.string.period, periods, applied.period) {
                if (it == 4) {
                    draft = applied.copy(period = 4)
                    requestRange = true
                    openFilters()
                } else {
                    applied = applied.copy(period = it)
                    updateControls()
                }
            })
            controls.put(selector(R.string.order_by, orders, applied.order) {
                applied = applied.copy(order = it)
                updateControls()
            }, gap = 6)
            refresh()
        }
        body.put(HorizontalScrollView(context).apply { addView(chips) }, gap = 12)
        body.put(controls, gap = 12)
        body.put(results, gap = 20)
        updateControls()
    }

    fun filters(body: LinearLayout, done: () -> Unit) {
        fun rebuild() {
            body.removeAllViews()
            filters(body, done)
        }
        body.put(label(str(R.string.file_type), 17, true))
        FileKind.entries.forEach { kind ->
            body.put(CheckBox(context).apply {
                text = kinds[kind.ordinal]
                minHeight = dp(48)
                isChecked = kind in draft.types
                setOnCheckedChangeListener { _, checked ->
                    draft = draft.copy(types = if (checked) draft.types + kind else draft.types - kind)
                }
            })
        }
        body.put(label(str(R.string.period), 17, true), gap = 12)
        val range = column()
        fun chooseDate(index: Int) {
            val date = if (index == 0) draft.start else draft.end
            DatePickerDialog(context, { _, year, month, day ->
                val picked = LocalDate.of(year, month + 1, day)
                draft = if (index == 0) draft.copy(start = picked) else draft.copy(end = picked)
                rebuild()
                if (index == 0) chooseDate(1)
            }, date.year, date.monthValue - 1, date.dayOfMonth).show()
        }
        if (requestRange) {
            requestRange = false
            chooseDate(0)
        }
        val group = RadioGroup(context)
        periods.forEachIndexed { index, name ->
            group.addView(RadioButton(context).apply {
                id = View.generateViewId()
                text = name
                minHeight = dp(48)
                isChecked = index == draft.period
                setOnClickListener {
                    draft = draft.copy(period = index)
                    range.visibility = if (index == 4) View.VISIBLE else View.GONE
                    if (index == 4) chooseDate(0)
                }
            })
        }
        body.put(group)
        range.visibility = if (draft.period == 4) View.VISIBLE else View.GONE
        listOf(draft.start, draft.end).forEachIndexed { index, date ->
            val res = if (index == 0) R.string.range_start else R.string.range_end
            range.put(label(str(res, date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))).tap {
                chooseDate(index)
            })
        }
        body.put(range)
        body.put(label(str(R.string.order_by), 17, true), gap = 12)
        body.put(selector(R.string.order_by, orders, draft.order) {
            draft = draft.copy(order = it)
            rebuild()
        }, gap = 8)
        body.put(label(str(R.string.apply_filters), 16, true, android.R.color.white).apply {
            gravity = Gravity.CENTER
        }.card(R.drawable.bg_action).tap {
            if (!draft.valid) {
                Toast.makeText(context, R.string.invalid_range, Toast.LENGTH_SHORT).show()
            } else {
                applied = draft
                done()
            }
        }, gap = 24)
    }

    fun clearDraft() { draft = RecentFilter() }
}
