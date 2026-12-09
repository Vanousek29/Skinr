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
data class SkinrState(
    val current: SkinStyle = Presets.proud,
    val custom: List<SkinStyle> = emptyList(),
    val favorites: Set<String> = emptySet(),
    val onboarded: Boolean = false,
    val home: List<String>? = null,
    val pages: List<List<String>>? = null,
    val dock: List<String>? = null,
    val hidden: Set<String> = emptySet(),
)

object SkinrStore {
    val json = Json { ignoreUnknownKeys = true; encodeDefaults = true; prettyPrint = false; coerceInputValues = true }
    private val pretty = Json { ignoreUnknownKeys = true; encodeDefaults = true; prettyPrint = true }

    private lateinit var prefs: SharedPreferences
    private val _state = MutableStateFlow(SkinrState())
    val state: StateFlow<SkinrState> = _state.asStateFlow()
    private var loaded = false

    fun init(context: Context) {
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

    fun export(style: SkinStyle): String = pretty.encodeToString(style.copy(builtIn = false, imagePath = null,
        wallpaper = if (style.wallpaper == WallpaperKind.IMAGE) WallpaperKind.ART else style.wallpaper))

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

    fun addEmptyPage() = edit { it.copy(pages = pagesOf(it) + listOf(emptyList()), home = null) }
    fun setDock(list: List<String>) = edit { it.copy(dock = list) }
}

@Suppress("unused")
private val listSer = ListSerializer(SkinStyle.serializer())
