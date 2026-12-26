package com.intellectus.scwn

import android.content.Context
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.LinearLayout
import androidx.core.widget.doAfterTextChanged

internal fun View.keyboard(show: Boolean) {
    val ime = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
    if (show) post {
        if (isShown && requestFocus()) ime.showSoftInput(this, InputMethodManager.SHOW_IMPLICIT)
    } else ime.hideSoftInputFromWindow(windowToken, 0)
}

internal fun HomeViews.searchBar(
    parent: LinearLayout, fieldId: Int, prompt: Int, initial: String, candidates: () -> List<String>,
    cancel: () -> Unit, changed: (String) -> Unit, filters: (() -> Unit)? = null
): EditText {
    val field = EditText(context).apply {
        id = fieldId
        isSaveEnabled = false
        hint = str(prompt)
        setTextColor(context.getColor(R.color.ink))
        setHintTextColor(context.getColor(R.color.muted))
        textSize = 15f
        setSingleLine()
        imeOptions = EditorInfo.IME_ACTION_SEARCH
        background = null
        minimumHeight = dp(48)
        setText(initial)
        setSelection(text.length)
    }
    val prefs = context.getSharedPreferences("local_search", Context.MODE_PRIVATE)
    val key = resources.getResourceEntryName(fieldId)
    fun history() = prefs.getString(key, null)?.lines().orEmpty().filter(String::isNotBlank)
    fun save(values: List<String>) = prefs.edit().putString(key, values.joinToString("\n")).apply()
    val hints = column()
    val scrollPage = parent.parent as? android.widget.ScrollView
    fun submit(value: String) {
        save(submitted(history(), value))
        field.setText(value)
        field.setSelection(field.length())
        field.keyboard(false)
    }
    fun suggest(value: String) {
        hints.removeAllViews()
        val term = value.searchKey()
        val recent = term.isEmpty()
        val options = if (recent) history() else candidates().flatMap {
            it.substringBeforeLast('.').split(' ', '_', '-')
        }.filter { it.searchKey().startsWith(term) && it.searchKey() != term }
            .distinctBy { it.searchKey() }.take(3)
        if (options.isEmpty()) return
        hints.put(row().apply {
            put(label(str(if (recent) R.string.search_history else R.string.suggestions), 13, true), 1f)
            if (recent) put(link(R.string.erase_history) { save(emptyList()); suggest("") })
        })
        options.forEach { option ->
            hints.put(row().apply {
                put(label(option).apply { contentDescription = str(R.string.use_term, option) }.tap { submit(option) }, 1f)
                if (recent) put(tool(R.drawable.ic_close, str(R.string.erase_term, option)) {
                    save(history() - option)
                    suggest("")
                })
            })
        }
    }
    field.setOnEditorActionListener { _, action, _ ->
        if (action != EditorInfo.IME_ACTION_SEARCH) false else {
            submit(field.text.toString().trim())
            true
        }
    }
    field.doAfterTextChanged { scrollPage?.scrollTo(0, 0); suggest(it.toString()); changed(it.toString()) }
    val bar = column().apply {
        translationZ = dp(5).toFloat()
        put(row().apply {
            put(tool(R.drawable.home_back, str(R.string.back_home)) { field.keyboard(false); cancel() })
            put(field, 1f)
            put(tool(R.drawable.ic_close, str(R.string.clear_home)) { field.text.clear() })
            if (filters != null) put(tool(R.drawable.home_filters, str(R.string.filters), action = filters))
        })
        put(View(context).apply { minimumHeight = dp(2); setBackgroundResource(R.color.accent) })
    }
    suggest(initial)
    bar.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
        private var scroll: android.widget.ScrollView? = null
        override fun onViewAttachedToWindow(v: View) {
            if (android.animation.ValueAnimator.areAnimatorsEnabled()) {
                bar.pivotX=0f
                bar.alpha=.65f
                bar.scaleX=.94f
                bar.animate().scaleX(1f).alpha(1f).setDuration(165).start()
            }
            val page = scrollPage ?: return
            scroll = page
            fun pin(y: Int) {
                bar.translationY = y.toFloat()
                bar.setBackgroundResource(if (y > 0) R.color.canvas_base else android.R.color.transparent)
            }
            pin(page.scrollY)
            page.setOnScrollChangeListener { _, _, y, _, _ -> pin(y) }
            if (android.animation.ValueAnimator.areAnimatorsEnabled()) {
                field.translationX = dp(20).toFloat()
                field.animate().translationX(0f).setDuration(160).start()
            }
        }
        override fun onViewDetachedFromWindow(v: View) {
            scroll?.setOnScrollChangeListener(null)
        }
    })
    parent.put(bar)
    parent.put(hints)
    return field
}
