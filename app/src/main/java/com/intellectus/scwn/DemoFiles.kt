package com.intellectus.scwn

import java.io.Serializable
import java.time.LocalDate

internal data class DemoEntry(
    val id: Int, val parent: Int, val name: String, val kind: FileKind? = null,
    val kb: Long = 0, val pages: Int = 0, val created: LocalDate = LocalDate.now(),
    val modified: LocalDate = created, val favourite: Boolean = false
) : Serializable {
    val folder get() = kind == null
}

/** Synthetic, bounded tree. No path in this model is a storage location. */
internal class DemoFiles(withExamples:Boolean=true) : Serializable {
    private val nodes = linkedMapOf<Int, DemoEntry>()
    private var next = 1
    var folder = 0
    var mode = 0
    var sort = -1
    var type = 0
    var recent = false
    var lowSpace = false
    var searching = false
    var searchOrigin = 0
    var query = ""
    var favouritesOnly = false
    val selected = linkedSetOf<Int>()

    private val hiddenRecents = mutableSetOf<Int>()
    fun isRecent(id: Int) = id !in hiddenRecents
    fun hideRecent(id: Int) { hiddenRecents.add(id) }
    fun showRecent(id: Int) { hiddenRecents.remove(id) }
    fun restoreRecents() = hiddenRecents.clear()

    fun homeItems(includeHidden: Boolean = false, today: LocalDate = LocalDate.now()) =
        nodes.values.mapNotNull { entry ->
            val kind = entry.kind ?: return@mapNotNull null
            if (!includeHidden && entry.id in hiddenRecents) return@mapNotNull null
            Sample(entry.name, entry.pages, entry.kb, today.toEpochDay() - entry.modified.toEpochDay(),
                kind, entry.id, entry.favourite)
        }.sortedBy { it.daysAgo }

    private val docs = add(0, "Documentos")

    init {
        val personal = add(0, "Pessoais")
        val work = add(0, "Trabalho")
        val study = add(0, "Estudo")
        if(withExamples) {
        val contracts = add(docs, "Contratos")
        val forms = add(docs, "Formulários")
        val receipts = add(docs, "Recibos")
        val archive = add(receipts, "Arquivo")
        val parents = listOf(forms, receipts, docs, contracts, archive, personal, study)
        samples.forEachIndexed { i, sample ->
            add(parents[i], sample.name, sample.kind, sample.kb, sample.pages, sample.daysAgo)
        }
        add(docs, "Relatório.pdf", FileKind.PDF, 6700, 15, 10)
        add(work, "Projecto.pdf", FileKind.PDF, 940, 4, 21)
        }
    }

    val published=mutableMapOf<Int,String>()
    fun sync(pdf:List<PublishedPdf>):Boolean {
        var changed=false
        for(item in pdf) {
            if(item.uri in published.values) continue
            val age=LocalDate.now().toEpochDay()-java.time.Instant.ofEpochMilli(item.time)
                .atZone(java.time.ZoneId.systemDefault()).toLocalDate().toEpochDay()
            val id=add(docs,item.name,FileKind.PDF,(item.bytes+1023)/1024,item.pages,age)
            published[id]=item.uri
            changed=true
        }
        return changed
    }

    private fun add(parent: Int, name: String, kind: FileKind? = null, kb: Long = 0,
                    pages: Int = 0, age: Long = 0): Int {
        val id = next++
        nodes[id] = DemoEntry(id, parent, name, kind, kb, pages, LocalDate.now().minusDays(age))
        return id
    }

    fun inDocuments(id: Int) = path(id).firstOrNull()?.id == docs

    fun pdfExamples() = nodes.values.filter { it.kind == FileKind.PDF }.sortedByDescending { it.modified }

    operator fun get(id: Int) = nodes.getValue(id)
    fun children(id: Int) = nodes.values.filter { it.parent == id }
    fun path(id: Int): List<DemoEntry> =
        generateSequence(nodes[id]) { nodes[it.parent] }.toList().asReversed()
    fun size(id: Int): Long = if (id != 0 && !get(id).folder) get(id).kb
        else children(id).sumOf { size(it.id) }

    fun navigate(id: Int, showRecent: Boolean = false) {
        folder = id
        searching = false
        recent = showRecent
        query = ""
        type = 0
        favouritesOnly = false
        selected.clear()
    }

    fun back(): Boolean {
        when {
            selected.isNotEmpty() -> selected.clear()
            searching || query.isNotEmpty() -> { searching = false; query = "" }
            type != 0 -> type = 0
            recent || favouritesOnly -> navigate(folder)
            folder != 0 -> navigate(get(folder).parent)
            else -> return false
        }
        return true
    }

    fun visible(term: String = query, includeNested: Boolean = false): List<DemoEntry> {
        val key = term.searchKey()
        val recursive = includeNested || recent || favouritesOnly || type != 0 || key.isNotEmpty()
        val items = nodes.values.filter { e ->
            (e.parent == folder || (recursive && (folder == 0 || path(e.parent).any { it.id == folder }))) &&
                (!recent || (!e.folder && e.id !in hiddenRecents)) && (!favouritesOnly || e.favourite) &&
                (type == 0 || e.kind?.ordinal == type - 1) && e.name.searchKey().contains(key)
        }
        val byName = compareBy<DemoEntry> { it.name.lowercase() }
        val order = when (if (recent && sort == -1) 2 else sort) {
            1 -> byName.reversed()
            2 -> compareByDescending { it.modified }
            3 -> compareBy { it.modified }
            4 -> compareByDescending { size(it.id) }
            5 -> compareBy { size(it.id) }
            else -> byName
        }
        return items.sortedWith(compareByDescending<DemoEntry> { it.folder }.then(order))
    }

    fun favourite(id: Int) {
        nodes[id] = get(id).copy(favourite = !get(id).favourite)
    }

    private fun validName(parent: Int, name: String, except: Int = -1) =
        name.isNotBlank() && name.length <= 100 && name !in listOf(".", "..") &&
            name.none { it == '/' || it == '\\' || it.isISOControl() } &&
            children(parent).none { it.id != except && it.name.equals(name, true) }

    fun edit(parent: Int, id: Int?, input: String): Boolean {
        val name = input.trim()
        if (!validName(parent, name, id ?: -1)) return false
        if (id == null) {
            if (nodes.size >= 128) return false
            add(parent, name)
        } else nodes[id] = get(id).copy(name = name, modified = LocalDate.now())
        return true
    }

    fun remove(ids: Set<Int>) {
        val all = nodes.keys.filter { key -> path(key).any { it.id in ids } }
        all.forEach { nodes.remove(it); hiddenRecents.remove(it) }
        selected.clear()
    }

    fun allowed(ids: Set<Int>, target: Int) = (target == 0 || nodes[target]?.folder == true) &&
        path(target).none { it.id in ids }

    fun transferIntoNew(ids: Set<Int>, target: Int, name: String, copy: Boolean): Boolean {
        if (!allowed(ids, target) || !edit(target, null, name)) return false
        val created = next - 1
        if (transfer(ids, created, copy)) return true
        nodes.remove(created)
        next--
        return false
    }

    fun transfer(ids: Set<Int>, target: Int, copy: Boolean): Boolean {
        if (ids.isEmpty() || !allowed(ids, target)) return false
        // Selecting a parent and its child must not duplicate the child.
        val roots = ids.map { get(it) }.filter { path(it.parent).none { p -> p.id in ids } }
        if (roots.distinctBy { it.name.lowercase() }.size != roots.size ||
            roots.any { !validName(target, it.name) }) return false
        if (copy) {
            val tree = nodes.values.filter { e -> path(e.id).any { it.id in ids } }
                .sortedBy { path(it.id).size }
            if (tree.size + nodes.size > 128) return false
            val mapped = mutableMapOf<Int, Int>()
            for (entry in tree) {
                val id = next++
                mapped[entry.id] = id
                nodes[id] = entry.copy(id = id, parent = mapped[entry.parent] ?: target)
            }
        } else roots.forEach { nodes[it.id] = it.copy(parent = target) }
        selected.clear()
        return true
    }
}
