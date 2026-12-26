package com.intellectus.scwn

import android.content.Context
import android.graphics.*
import android.graphics.pdf.PdfRenderer
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.os.ParcelFileDescriptor
import android.util.LruCache
import java.io.*
import java.util.concurrent.CancellationException
import kotlin.math.*

internal class WorkStore(context: Context) {
    private val root=File(context.noBackupFilesDir,"works5").apply { mkdirs() }
    private val resolver=context.contentResolver
    private val passwords=mutableMapOf<String,String>()
    private val cache=object : LruCache<Pair<Leaf,Int>,Bitmap>(
        min(18*1024*1024,(Runtime.getRuntime().maxMemory()/10).toInt())) {
        override fun sizeOf(key:Pair<Leaf,Int>,value:Bitmap)=value.allocationByteCount
    }
    fun clear() = cache.evictAll()
    fun file(id:String):File {
        require(id.matches(Regex("[a-f0-9-]{36}")))
        return File(root,id)
    }
    fun list()=root.listFiles().orEmpty().filter { it.extension=="work" }.sortedByDescending { it.lastModified() }
        .mapNotNull { f -> runCatching { DataInputStream(f.inputStream().buffered()).use { it.readInt(); it.readUTF() to it.readUTF() } }.getOrNull() }
    private fun manifest(id:String)=File(root,file(id).name+".work")
    fun read(id:String)=DataInputStream(manifest(id).inputStream().buffered()).use { WorkDocument.read(it) }
    fun save(doc:WorkDocument) {
        manifest(doc.id).replaceMetadata { temp ->
            DataOutputStream(temp.outputStream().buffered()).use { doc.write(it) }
        }
    }
    fun savePair(a:WorkDocument,b:WorkDocument) {
        require(a.id!=b.id && !manifest(a.id).exists() && !manifest(b.id).exists())
        save(a)
        try { save(b) } catch(error:Exception) {
            manifest(a.id).delete()
            throw error
        }
    }
    fun copy(uri:Uri,stop:()->Boolean):String {
        require(uri.scheme=="content")
        val key=workId()
        val dest=file(key)
        try {
            val stream=resolver.openInputStream(uri) ?: throw IOException()
            stream.use { input ->
                dest.outputStream().use { out ->
                    val buffer=ByteArray(65536)
                    while(true) {
                        if(stop()) throw CancellationException()
                        val n=input.read(buffer)
                        if(n<0) break
                        if(root.usableSpace < n+8388608L) throw IOException()
                        out.write(buffer,0,n)
                    }
                    out.fd.sync()
                }
            }
            require(dest.length()>0)
            return key
        } catch(e:Exception) { dest.delete(); throw e }
    }
    private fun pdf(key:String):PdfRenderer {
        val fd=ParcelFileDescriptor.open(file(key),ParcelFileDescriptor.MODE_READ_ONLY)
        try {
            val password=passwords[key]
            return if(Build.VERSION.SDK_INT>=35 && password!=null)
                PdfRenderer(fd,android.graphics.pdf.LoadParams.Builder().setPassword(password).build())
            else PdfRenderer(fd)
        } catch(e:Exception) { runCatching { fd.close() }; passwords.remove(key); throw e }
    }
    fun unlock(key:String,password:String) { passwords[key]=password; pdf(key).close() }
    fun inspect(key:String):List<Leaf> {
        val f=file(key)
        val head=f.inputStream().use { input -> ByteArray(1024).also { input.read(it) } }
        if(head.toString(Charsets.ISO_8859_1).contains("%PDF-")) {
            return pdf(key).use { doc ->
                require(doc.pageCount>0)
                List(doc.pageCount) { Leaf(key,Origin.PDF,it) }
            }
        }
        val options=BitmapFactory.Options().apply { inJustDecodeBounds=true }
        BitmapFactory.decodeFile(f.path,options)
        require(options.outMimeType in listOf("image/jpeg","image/png","image/webp","image/heic","image/heif"))
        require(options.outWidth>0 && options.outHeight>0)
        val orientation=runCatching { ExifInterface(f.path).getAttributeInt(ExifInterface.TAG_ORIENTATION,1) }.getOrDefault(1)
        val input=requireNotNull(PageImage.read(Shot(f,0,orientation),1024))
        val crop=PageImage.detect(opaque(input)) ?: wholePage
        return listOf(Leaf(key,Origin.IMAGE,exif=orientation,width=options.outWidth,height=options.outHeight,edit=PageEdit(crop)))
    }
    private fun opaque(b:Bitmap):Bitmap {
        if(!b.hasAlpha()) return b
        return Bitmap.createBitmap(b.width,b.height,Bitmap.Config.ARGB_8888).also {
            Canvas(it).apply { drawColor(Color.WHITE); drawBitmap(b,0f,0f,null) }
        }
    }
    fun raw(p:Leaf,limit:Int):Bitmap {
        fun paper(w:Int,h:Int):Bitmap {
            val s=limit.toDouble()/max(w,h)
            return Bitmap.createBitmap(max(1,(w*s).roundToInt()),max(1,(h*s).roundToInt()),Bitmap.Config.ARGB_8888)
                .apply { eraseColor(Color.WHITE) }
        }
        return when(p.kind) {
            Origin.BLANK -> paper(p.width,p.height)
            Origin.PDF -> pdf(p.source).use { renderer ->
                renderer.openPage(p.ordinal).use { page ->
                    paper(page.width,page.height).also { page.render(it,null,null,PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY) }
                }
            }
            else -> opaque(requireNotNull(PageImage.read(Shot(file(p.source),0,p.exif),limit)))
        }
    }
    fun cached(p:Leaf,limit:Int):Bitmap? = cache.get(p to limit)
    fun preview(p:Leaf,limit:Int):Bitmap = cached(p,limit) ?: run {
        val input=raw(p,limit)
        val output=p.edit?.let { PageImage.rectify(input,it) } ?: input
        cache.put(p to limit,output)
        output
    }
    fun fromScan(source:Shot,edit:PageEdit?):Leaf {
        val key=workId()
        val target=file(key)
        try {
            source.file.copyTo(target)
            val bounds=BitmapFactory.Options().apply { inJustDecodeBounds=true }
            BitmapFactory.decodeFile(target.path,bounds)
            require(bounds.outWidth>0)
            return Leaf(key,Origin.PHOTO,exif=source.orientation,width=bounds.outWidth,height=bounds.outHeight,edit=edit)
        } catch(e:Exception) { target.delete(); throw e }
    }
}
