package com.intellectus.scwn

import android.app.Activity
import android.content.ClipData
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast

class ShareActivity : Activity() {
    override fun onCreate(savedInstanceState:Bundle?) {
        super.onCreate(savedInstanceState)
        receive(intent)
    }
    override fun onNewIntent(intent:Intent) {
        super.onNewIntent(intent)
        receive(intent)
    }
    @Suppress("DEPRECATION")
    private fun receive(input:Intent) {
        val uris=runCatching {
            when(input.action) {
                Intent.ACTION_VIEW -> listOfNotNull(input.data)
                Intent.ACTION_SEND -> listOfNotNull(input.getParcelableExtra<Uri>(Intent.EXTRA_STREAM))
                Intent.ACTION_SEND_MULTIPLE -> input.getParcelableArrayListExtra<Uri>(Intent.EXTRA_STREAM).orEmpty()
                else -> emptyList()
            }.filter { it.scheme=="content" && !it.authority.isNullOrBlank() }.distinct()
        }.getOrDefault(emptyList())
        if(uris.isEmpty()) Toast.makeText(this,R.string.work_error,Toast.LENGTH_LONG).show()
        else startActivity(Intent(this,WorkActivity::class.java).apply {
            putExtra("operation","share")
            clipData=ClipData.newRawUri(null,uris.first()).apply {
                uris.drop(1).forEach { addItem(ClipData.Item(it)) }
            }
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        })
        finish()
    }
}
