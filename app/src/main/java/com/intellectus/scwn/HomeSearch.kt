package com.intellectus.scwn

import android.app.DatePickerDialog
import android.content.Context
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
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

    fun reset() { query = ""; applied = RecentFilter(); beginFilters() }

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
        body: LinearLayout, items: List<Sample>, openFilters: () -> Unit, cancel: () -> Unit,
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
        searchBar(body, R.id.search_input, R.string.search_docs, query, { items.map { it.name } }, cancel, {
            query = it
            refresh()
        }) { beginFilters(); openFilters() }
        val options = listOf(str(R.string.all_types)) + kinds
        val selected = if (applied.types.isEmpty()) setOf(0) else applied.types.map { it.ordinal + 1 }.toSet()
        body.put(typeStrip(options, selected) { index ->
            applied = applied.copy(types = setOfNotNull(FileKind.entries.getOrNull(index - 1)))
            refresh()
        })
        val controls = if (compact) column() else row()
        val weight = if (compact) 0f else 1f
        fun updateControls() {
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
            }, weight)
            controls.put(selector(R.string.order_by, orders, applied.order) {
                applied = applied.copy(order = it)
                updateControls()
            }, weight, gap = 6)
            refresh()
        }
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
        FileKind.entries.chunked(if (compact) 1 else 3).forEach { group ->
            body.put(row().apply {
                group.forEach { kind ->
                    put(CheckBox(context).apply {
                        text = kinds[kind.ordinal]
                        minHeight = dp(48)
                        isChecked = kind in draft.types
                        setOnCheckedChangeListener { _, checked ->
                            draft = draft.copy(types = if (checked) draft.types + kind else draft.types - kind)
                        }
                    }, 1f)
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
            body.post { if (body.isShown) chooseDate(0) }
        }
        periods.indices.chunked(if (compact) 1 else 2).forEach { indices ->
            body.put(row().apply {
                indices.forEach { index ->
                    put(RadioButton(context).apply {
                        text = periods[index]
                        minHeight = dp(48)
                        isChecked = index == draft.period
                        setOnClickListener {
                            draft = draft.copy(period = index)
                            rebuild()
                            if (index == 4) chooseDate(0)
                        }
                    }, 1f)
                }
            })
        }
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
        }, gap = 12)
    }

    fun clearDraft() { draft = RecentFilter() }
}
