package com.intellectus.scwn

import java.io.*
import java.util.UUID

internal fun workId() = UUID.randomUUID().toString()
internal enum class Origin { PHOTO, IMAGE, PDF, BLANK }
internal data class Leaf(
    val source: String, val kind: Origin, val ordinal: Int = 0, val exif: Int = 1,
    val width: Int = 0, val height: Int = 0, val edit: PageEdit? = null,
    val id: String = workId()
) {
    fun duplicate() = copy(id = workId())
}
internal data class Spread(val pages: List<Leaf>, val active: String?) {
    val index get() = pages.indexOfFirst { it.id == active }.coerceAtLeast(0)
    init {
        require(pages.map { it.id }.distinct().size == pages.size)
        require(if (pages.isEmpty()) active == null else pages.any { it.id == active })
    }
    fun insert(at: Int, added: List<Leaf>, replace: Boolean = false): Spread {
        if (added.isEmpty()) return this
        require(at in 0..pages.size && (!replace || at < pages.size))
        return Spread(pages.take(at)+added+pages.drop(at+if (replace) 1 else 0),added.first().id)
    }
    fun remove(ids: Set<String>): Spread {
        val remaining = pages.filterNot { it.id in ids }
        return Spread(remaining,remaining.find { it.id == active }?.id ?: remaining.getOrNull(minOf(index,remaining.lastIndex))?.id)
    }
    fun move(id: String, position: Int): Spread {
        require(position in pages.indices)
        val item = pages.first { it.id == id }
        return copy(pages = pages.toMutableList().apply { remove(item); add(position,item) })
    }
}

// One command per confirmed batch. Sources remain immutable across all snapshots.
internal data class WorkDocument(
    val name: String, val now: Spread = Spread(emptyList(),null),
    val id: String = workId(), val past: List<Spread> = emptyList(),
    val future: List<Spread> = emptyList(), val continuous: Boolean = false
) {
    fun apply(next: Spread) = if (next.pages == now.pages) copy(now=next)
        else copy(now=next,past=(past+now).takeLast(40),future=emptyList())
    fun undo() = if (past.isEmpty()) this else copy(now=past.last(),past=past.dropLast(1),future=future+now)
    fun redo() = if (future.isEmpty()) this else copy(now=future.last(),future=future.dropLast(1),past=past+now)
    fun extract(title: String, ids: Set<String>): WorkDocument {
        val subset = now.pages.filter { it.id in ids }.map { it.duplicate() }
        require(subset.isNotEmpty())
        return WorkDocument(title,Spread(subset,subset.first().id))
    }
    fun write(out: DataOutputStream) = with(out) {
        writeInt(0x53434e35)
        writeUTF(id); writeUTF(name); writeBoolean(continuous)
        val states = past+now+future
        val unique = states.flatMap { it.pages }.distinct()
        val keys = unique.withIndex().associate { it.value to it.index }
        writeInt(unique.size)
        for (page in unique) {
            writeUTF(page.id); writeUTF(page.source); writeUTF(page.kind.name)
            writeInt(page.ordinal); writeInt(page.exif); writeInt(page.width); writeInt(page.height)
            writeBoolean(page.edit != null)
            page.edit?.let { e ->
                e.quad.forEach { writeFloat(it) }
                writeInt(e.angle); writeBoolean(e.flip)
                e.tone.args().forEach { writeInt(it) }
                writeInt(e.curve)
            }
        }
        writeInt(past.size); writeInt(future.size)
        for (state in states) {
            writeUTF(state.active.orEmpty()); writeInt(state.pages.size)
            for (p in state.pages) writeInt(keys.getValue(p))
        }
    }
    companion object {
        fun read(input: DataInputStream): WorkDocument = with(input) {
            require(readInt()==0x53434e35)
            val id=readUTF()
            val name=readUTF()
            val continuous=readBoolean()
            fun count() = readInt().also { require(it>=0 && it<=available()/4) }
            val pages=List(count()) {
                val key=readUTF()
                val source=readUTF()
                val kind=Origin.valueOf(readUTF())
                val ordinal=readInt()
                val exif=readInt()
                val w=readInt()
                val h=readInt()
                val edit=if (!readBoolean()) null else {
                    val q=List(8) { readFloat() }
                    require(validQuad(q))
                    PageEdit(q,readInt(),readBoolean(),Tone.read(List(6) { readInt().toString() }),readInt())
                }
                Leaf(source,kind,ordinal,exif,w,h,edit,key)
            }
            val n=readInt().also { require(it in 0..40) }
            val m=readInt().also { require(it in 0..40) }
            val states=List(n+m+1) {
                val key=readUTF()
                Spread(List(count()) { pages[readInt()] },key.takeIf { it.isNotEmpty() })
            }
            WorkDocument(name,states[n],id,states.take(n),states.takeLast(m),continuous)
        }
    }
}
