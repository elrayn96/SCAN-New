package com.intellectus.scwn

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import org.json.JSONObject

internal data class PublishedPdf(val uri:String,val name:String,val pages:Int,val bytes:Long,val time:Long)

internal fun Context.publishedPdfs() = getSharedPreferences("pdf-index",Context.MODE_PRIVATE).all
    .mapNotNull { (uri,raw) ->
        runCatching {
            val item=JSONObject(raw as String)
            PublishedPdf(uri,item.getString("name"),item.getInt("pages"),item.getLong("bytes"),item.getLong("time"))
        }.getOrNull()
    }.sortedByDescending { it.time }

internal fun Context.viewPublished(uri:String) {
    runCatching {
        startActivity(Intent(Intent.ACTION_VIEW).setDataAndType(Uri.parse(uri),"application/pdf")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION))
    }.onFailure { Toast.makeText(this,R.string.work_error,Toast.LENGTH_LONG).show() }
}
