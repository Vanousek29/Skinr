package cz.vanousek.skinr.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class Folder(val id: String, val name: String, val apps: List<String>)

const val FOLDER = "folder:"
fun String.isFolder() = startsWith(FOLDER)

@Serializable
data class SkinrState(
    val current: SkinStyle = Presets.proud,
    val custom: List<SkinStyle> = emptyList(),
    val favorites: Set<String> = emptySet(),
    val onboarded: Boolean = false,
    val home: List<String>? = null,
    val pages: List<List<String>>? = null,
    val dock: List<String>? = null,
    val hidden: Set<String> = emptySet(),
    val folders: Map<String, Folder> = emptyMap(),
)

/** Kam se má přetahovaná ikona pustit. */
sealed interface DropTarget {
    data class OnItem(val key: String) : DropTarget
    data class At(val page: Int, val index: Int) : DropTarget
    data class Dock(val index: Int) : DropTarget
}

object SkinrStore {
    val json = Json { ignoreUnknownKeys = true; encodeDefaults = true; prettyPrint = false; coerceInputValues = true }
    private val pretty = Json { ignoreUnknownKeys = true; encodeDefaults = true; prettyPrint = true }

    private lateinit var prefs: SharedPreferences
    private val _state = MutableStateFlow(SkinrState())
    val state: StateFlow<SkinrState> = _state.asStateFlow()
    private var loaded = false

    lateinit var appContext: Context
        private set

    fun init(context: Context) {
        if (!::appContext.isInitialized) appContext = context.applicationContext
        if (loaded) return
        prefs = context.applicationContext.getSharedPreferences("skinr", Context.MODE_PRIVATE)
        val raw = prefs.getString("state", null)
        if (raw != null) {
            runCatching { json.decodeFromString<SkinrState>(raw) }.onSuccess { _state.value = it }
        }
        loaded = true
    }

    private fun save() {
        if (!::prefs.isInitialized) return
        prefs.edit().putString("state", json.encodeToString(_state.value)).apply()
    }

    fun edit(block: (SkinrState) -> SkinrState) {
        _state.update(block)
        save()
    }

    fun apply(style: SkinStyle) = edit { it.copy(current = style) }

    fun allStyles(s: SkinrState = state.value): List<SkinStyle> = Presets.all + s.custom

    fun saveCustom(style: SkinStyle): SkinStyle {
        val st = style.copy(builtIn = false)
        edit { s ->
            val list = s.custom.filterNot { it.id == st.id } + st
            s.copy(custom = list, current = if (s.current.id == st.id) st else s.current)
        }
        return st
    }

    fun deleteCustom(id: String) = edit { s ->
        s.copy(custom = s.custom.filterNot { it.id == id }, favorites = s.favorites - id)
    }

    fun toggleFavorite(id: String) = edit { s ->
        s.copy(favorites = if (id in s.favorites) s.favorites - id else s.favorites + id)
    }

    fun newId() = "c" + System.currentTimeMillis().toString(36)

    fun nextCustomName(): String {
        val n = state.value.custom.size + 1
        return "Můj styl $n"
    }

    fun export(style: SkinStyle): String {
        val keep = style.imagePath?.startsWith("asset:") == true
        return pretty.encodeToString(style.copy(builtIn = false, imagePath = if (keep) style.imagePath else null,
            wallpaper = if (style.wallpaper == WallpaperKind.IMAGE && !keep) WallpaperKind.ART else style.wallpaper))
    }

    fun import(text: String): SkinStyle? = runCatching {
        val s = json.decodeFromString<SkinStyle>(text.trim())
        s.copy(id = newId(), builtIn = false)
    }.getOrNull()

    fun pagesOf(s: SkinrState = state.value): List<List<String>> =
        s.pages ?: listOf(s.home ?: emptyList())

    private fun clean(pages: List<List<String>>): List<List<String>> {
        val l = pages.toMutableList()
        while (l.size > 1 && l.last().isEmpty()) l.removeAt(l.lastIndex)
        return l.ifEmpty { listOf(emptyList()) }
    }

    fun setPages(pages: List<List<String>>) = edit { it.copy(pages = clean(pages), home = null) }

    fun setHome(list: List<String>) = setPages(listOf(list) + pagesOf().drop(1))

    fun capacity(style: SkinStyle, page: Int): Int {
        val cols = if (style.listLayout) 1 else style.columns.coerceIn(2, 7)
        val rows = if (page == 0) style.rows.coerceAtLeast(1) else style.pageRows.coerceAtLeast(1)
        return if (style.listLayout) (if (page == 0) style.rows * style.columns.coerceAtLeast(1) else 10) else cols * rows
    }

    fun isOnHome(key: String) = pagesOf().any { key in it }

    fun addToHome(key: String, preferPage: Int = -1) {
        val style = state.value.current
        val pages = pagesOf().map { it - key }.toMutableList()
        val order = (if (preferPage in pages.indices) listOf(preferPage) else emptyList()) + pages.indices
        val target = order.firstOrNull { pages[it].size < capacity(style, it) }
        if (target != null) pages[target] = pages[target] + key else pages.add(listOf(key))
        setPages(pages)
    }

    fun removeFromHome(key: String) = setPages(pagesOf().map { it - key })

    fun moveToPage(key: String, page: Int) {
        val pages = pagesOf().map { it - key }.toMutableList()
        if (page >= pages.size) pages.add(listOf(key)) else pages[page] = pages[page] + key
        setPages(pages)
    }

    fun moveFirst(key: String) {
        val pages = pagesOf().toMutableList()
        val i = pages.indexOfFirst { key in it }
        if (i >= 0) { pages[i] = listOf(key) + (pages[i] - key); setPages(pages) }
    }

    // ---------- složky a přetahování ----------

    /** Přetečení stránky přesune poslední ikony na další stránku. */
    private fun normalize(pages: List<List<String>>): List<List<String>> {
        val style = state.value.current
        val l = pages.map { it.toMutableList() }.toMutableList()
        var i = 0
        while (i < l.size) {
            val cap = capacity(style, i)
            while (l[i].size > cap) {
                val moved = l[i].removeAt(l[i].lastIndex)
                if (i + 1 >= l.size) l.add(mutableListOf())
                l[i + 1].add(0, moved)
            }
            i++
        }
        return l
    }

    private fun without(display: List<List<String>>, key: String) = display.map { it - key }

    fun createFolder(display: List<List<String>>, key: String, name: String = "Složka") {
        val id = FOLDER + newId()
        val pages = display.map { p -> p.map { if (it == key) id else it } }
        edit { it.copy(folders = it.folders + (id to Folder(id, name, listOf(key))), dock = it.dock?.map { d -> if (d == key) id else d }) }
        setPages(pages)
    }

    fun addToFolder(display: List<List<String>>, folderKey: String, key: String) {
        val f = state.value.folders[folderKey] ?: return
        edit { it.copy(folders = it.folders + (folderKey to f.copy(apps = (f.apps - key) + key)), dock = it.dock?.minus(key)) }
        setPages(normalize(without(display, key)))
    }

    fun removeFromFolder(display: List<List<String>>, folderKey: String, key: String) {
        val f = state.value.folders[folderKey] ?: return
        val rest = f.apps - key
        val pages = display.map { p ->
            p.flatMap { k ->
                if (k != folderKey) listOf(k)
                else if (rest.size <= 1) rest + key else listOf(k, key)
            }
        }
        edit { s ->
            val folders = if (rest.size <= 1) s.folders - folderKey else s.folders + (folderKey to f.copy(apps = rest))
            s.copy(folders = folders, dock = s.dock?.flatMap { d -> if (d == folderKey && rest.size <= 1) rest else listOf(d) })
        }
        setPages(normalize(pages))
    }

    fun renameFolder(folderKey: String, name: String) {
        val f = state.value.folders[folderKey] ?: return
        edit { it.copy(folders = it.folders + (folderKey to f.copy(name = name.ifBlank { "Složka" }))) }
    }

    fun dissolveFolder(display: List<List<String>>, folderKey: String) {
        val f = state.value.folders[folderKey] ?: return
        val pages = display.map { p -> p.flatMap { if (it == folderKey) f.apps else listOf(it) } }
        edit { s -> s.copy(folders = s.folders - folderKey, dock = s.dock?.flatMap { if (it == folderKey) f.apps else listOf(it) }) }
        setPages(normalize(pages))
    }

    /** Pustí přetahovanou ikonu [key] na [target]. [display] = aktuálně zobrazené stránky (klíče). */
    fun drop(display: List<List<String>>, key: String, target: DropTarget) {
        val st = state.value
        var dock = (st.dock ?: emptyList()) - key
        var pages = without(display, key)
        when (target) {
            is DropTarget.OnItem -> {
                val t = target.key
                if (t == key) return
                if (t.isFolder() && !key.isFolder()) {
                    val f = st.folders[t] ?: return
                    edit { it.copy(folders = it.folders + (t to f.copy(apps = (f.apps - key) + key)), dock = dock) }
                    setPages(normalize(pages)); return
                }
                if (key.isFolder()) {
                    // složku nejde dát do složky – vloží se před cíl
                    pages = pages.map { p -> p.flatMap { if (it == t) listOf(key, it) else listOf(it) } }
                    dock = dock.flatMap { if (it == t) listOf(key, it) else listOf(it) }
                } else {
                    val id = FOLDER + newId()
                    pages = pages.map { p -> p.map { if (it == t) id else it } }
                    dock = dock.map { if (it == t) id else it }
                    edit { it.copy(folders = it.folders + (id to Folder(id, "Složka", listOf(t, key)))) }
                }
            }
            is DropTarget.At -> {
                val l = pages.toMutableList()
                while (l.size <= target.page) l.add(emptyList())
                val p = l[target.page].toMutableList()
                p.add(target.index.coerceIn(0, p.size), key)
                l[target.page] = p
                pages = l
            }
            is DropTarget.Dock -> {
                val d = dock.toMutableList()
                d.add(target.index.coerceIn(0, d.size), key)
                if (d.size > 6) {
                    val out = d.removeAt(d.lastIndex)
                    pages = pages.mapIndexed { i, p -> if (i == 0) p + out else p }
                }
                dock = d
            }
        }
        edit { it.copy(dock = dock) }
        setPages(normalize(pages))
    }

    fun addEmptyPage() = edit { it.copy(pages = pagesOf(it) + listOf(emptyList()), home = null) }
    fun setDock(list: List<String>) = edit { it.copy(dock = list) }
}

@Suppress("unused")
private val listSer = ListSerializer(SkinStyle.serializer())
