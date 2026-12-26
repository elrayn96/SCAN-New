package com.intellectus.scwn

import android.app.job.*
import android.content.*
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import java.io.*
import java.nio.file.Files
import java.util.concurrent.Executors

/** Single private snapshot. Never replay a provider creation with uncertain outcome. */
class PdfJob : JobService() {
    companion object {
        private const val ID = 5102
        private val serial = Executors.newSingleThreadExecutor()
        private fun ticket(c:Context) = File(c.noBackupFilesDir,"scan-export")
        private fun options(c:Context) = c.getSharedPreferences("pdf-destination",Context.MODE_PRIVATE)
        private fun schedule(c:Context) {
            val scheduler = c.getSystemService(JobScheduler::class.java)!!
            val job = JobInfo.Builder(ID, ComponentName(c,PdfJob::class.java)).setMinimumLatency(0).build()
            check(scheduler.schedule(job)==JobScheduler.RESULT_SUCCESS)
        }
        fun cancel(c:Context) {
            if(ticket(c).exists()) options(c).edit().putBoolean("cancel",true).apply()
        }
        fun recover(c:Context) {
            if(ticket(c).exists() && c.getSystemService(JobScheduler::class.java)?.getPendingJob(ID)==null)
                runCatching { schedule(c) }
        }
        @Synchronized internal fun submit(c:Context,session:CaptureSession,parent:Uri,name:String):Int {
            if(ticket(c).exists()) { recover(c); return R.string.pdf_saving }
            val prefs=options(c)
            val paper=prefs.getInt("paper",0)
            val orientation=prefs.getInt("orientation",0)
            val size=prefs.getInt("size",2)
            val pages=session.pages.toList()
            if(pages.any { it.mode in listOf(2,3,8) }) return R.string.scan_card_unknown
            if(pages.any { it.pdfPage!=null } && (paper!=0 || orientation!=0 ||
                pages.withIndex().any { (i,p) -> p.pdfPage!=i || session.history(p).edit!=PageEdit() ||
                    !Files.isSameFile(p.file.toPath(),pages.first().file.toPath()) })) return R.string.pdf_native_required
            val store=WorkStore(c)
            val links=mutableListOf<File>()
            return try {
                val leaves=pages.map { p ->
                    val id=workId()
                    val file=store.file(id)
                    Files.createLink(file.toPath(),p.file.toPath())
                    links.add(file)
                    Leaf(id,if(p.pdfPage==null) Origin.PHOTO else Origin.PDF,p.pdfPage ?: p.mode,
                        p.orientation,edit=session.history(p).edit)
                }
                val doc=WorkDocument(name,Spread(leaves,leaves.first().id))
                ticket(c).replaceMetadata { f ->
                    DataOutputStream(f.outputStream().buffered()).use { out ->
                        out.writeUTF(parent.toString())
                        out.writeInt(paper); out.writeInt(orientation); out.writeInt(size)
                        doc.write(out)
                    }
                }
                check(prefs.edit().putBoolean("cancel",false).putString("progress","0/${pages.size}").commit())
                schedule(c)
                R.string.pdf_saving
            } catch(_:Exception) {
                prefs.edit().remove("progress").apply()
                ticket(c).delete()
                links.forEach { it.delete() }
                R.string.work_error
            }
        }
    }

    private var running:JobParameters?=null
    @Volatile private var stopped:JobParameters?=null
    override fun onStopJob(params:JobParameters):Boolean {
        stopped=running
        running=null
        return true
    }
    override fun onStartJob(params:JobParameters):Boolean {
        if(!ticket(this).exists()) return false
        running=params
        serial.execute {
            val pending=ticket(this)
            val staging=File(noBackupFilesDir,"scan-export.tmp.pdf")
            val marker=File(noBackupFilesDir,"scan-publishing")
            val store=WorkStore(this)
            val prefs=options(this)
            var pages=emptyList<Leaf>()
            val result=runCatching {
                DataInputStream(pending.inputStream().buffered()).use { input ->
                    val parent=Uri.parse(input.readUTF())
                    val paper=ScanPaper.entries[input.readInt()]
                    val direction=input.readInt()
                    val size=input.readInt()
                    val doc=WorkDocument.read(input)
                    pages=doc.now.pages
                    check(!marker.exists())
                    val uri=ScanPdf(store,contentResolver).save(pages,staging,parent,doc.name,paper,direction,size,{
                        check(stopped!==params && !prefs.getBoolean("cancel",false) && marker.createNewFile())
                        prefs.edit().putString("progress","…").apply()
                    }) { n ->
                        check(stopped!==params && !prefs.getBoolean("cancel",false))
                        prefs.edit().putString("progress","$n/${pages.size}").apply()
                    }
                    val entry=org.json.JSONObject().put("name",doc.name).put("bytes",staging.length())
                        .put("pages",pages.size).put("time",System.currentTimeMillis())
                    check(getSharedPreferences("pdf-index",MODE_PRIVATE).edit().putString(uri.toString(),entry.toString()).commit())
                }
            }
            staging.delete()
            if(stopped!==params || marker.exists()) {
                if(pending.delete()) {
                    pages.forEach { store.file(it.source).delete() }
                    marker.delete()
                }
                prefs.edit().remove("progress").putBoolean("lastSuccess",result.isSuccess)
                    .putBoolean("unread",!prefs.getBoolean("cancel",false) || result.isSuccess).apply()
            }
            Handler(Looper.getMainLooper()).post {
                if(running===params) {
                    running=null
                    Toast.makeText(applicationContext,if(result.isSuccess) R.string.pdf_saved else if(prefs.getBoolean("cancel",false)) R.string.scan_cancelled else R.string.work_error,Toast.LENGTH_LONG).show()
                    jobFinished(params,false)
                }
            }
        }
        return true
    }
}
