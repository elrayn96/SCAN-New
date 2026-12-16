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
    parent: LinearLayout, fieldId: Int, prompt: Int, initial: String,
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
        doAfterTextChanged { changed(it.toString()) }
    }
    parent.put(row().card(R.drawable.bg_dock).apply {
        val bar = this
        field.setOnFocusChangeListener { _, active ->
            bar.setBackgroundResource(if (active) R.drawable.bg_badge else R.drawable.bg_dock)
        }
        put(tool(R.drawable.home_back, str(R.string.back_home)) {
            field.keyboard(false)
            cancel()
        })
        put(field, 1f)
        put(tool(R.drawable.ic_close, str(R.string.clear_home)) { field.text.clear() })
        if (filters != null) put(tool(R.drawable.home_filters, str(R.string.filters), action = filters))
    }, gap = 12)
    return field
}
