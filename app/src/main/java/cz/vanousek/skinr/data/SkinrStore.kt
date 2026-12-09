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

    fun setHome(list: List<String>) = edit { it.copy(home = list) }
    fun setDock(list: List<String>) = edit { it.copy(dock = list) }
}

@Suppress("unused")
private val listSer = ListSerializer(SkinStyle.serializer())
