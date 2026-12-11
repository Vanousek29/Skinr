package cz.vanousek.skinr.ui.app

import android.app.WallpaperManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.palette.graphics.Palette
import cz.vanousek.skinr.data.ClockStyle
import cz.vanousek.skinr.data.DockStyle
import cz.vanousek.skinr.data.DrawerLayout
import cz.vanousek.skinr.data.HomeLayout
import cz.vanousek.skinr.data.GlyphSet
import cz.vanousek.skinr.data.FolderOpen
import cz.vanousek.skinr.data.SearchBar
import cz.vanousek.skinr.data.IconMode
import cz.vanousek.skinr.data.IconShape
import cz.vanousek.skinr.data.OpenAnim
import cz.vanousek.skinr.data.Presets
import cz.vanousek.skinr.data.SkinFont
import cz.vanousek.skinr.data.SkinStyle
import cz.vanousek.skinr.data.SkinrStore
import cz.vanousek.skinr.data.WallArt
import cz.vanousek.skinr.data.WallpaperKind
import cz.vanousek.skinr.data.toColor
import cz.vanousek.skinr.data.toHex
import cz.vanousek.skinr.ui.launcher.AppIcon
import cz.vanousek.skinr.ui.launcher.IconTile
import cz.vanousek.skinr.ui.launcher.PhonePreview
import cz.vanousek.skinr.ui.launcher.SkinWallpaper
import cz.vanousek.skinr.ui.launcher.drawArt
import cz.vanousek.skinr.ui.launcher.loadWallImage
import cz.vanousek.skinr.ui.launcher.previewHome
import cz.vanousek.skinr.ui.launcher.shape
import cz.vanousek.skinr.ui.theme.C
import cz.vanousek.skinr.ui.theme.SkinrIcons
import cz.vanousek.skinr.ui.theme.T
import cz.vanousek.skinr.ui.theme.family
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.random.Random

private data class Tab(val label: String, val icon: String)

private val tabs = listOf(
    Tab("Ikony", "ikony"), Tab("Barvy", "barvy"), Tab("Tapeta", "fotky"), Tab("Rozložení", "rozlozeni"),
    Tab("Dock", "dock"), Tab("Widgety", "widgety"), Tab("Font", "font"), Tab("Animace", "animace"),
)

@Composable
fun Editor(base: SkinStyle, initialTab: Int, onClose: () -> Unit, onSaved: (SkinStyle) -> Unit) {
    val context = LocalContext.current
    var draft by remember { mutableStateOf(base) }
    val undo = remember { mutableStateListOf<SkinStyle>() }
    val redo = remember { mutableStateListOf<SkinStyle>() }
    var lastPush by remember { mutableLongStateOf(0L) }
    var tab by remember { mutableStateOf<Int?>(if (initialTab > 0) initialTab else null) }
    var full by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }

    fun update(s: SkinStyle) {
        if (s == draft) return
        val now = System.currentTimeMillis()
        if (now - lastPush > 450) { undo.add(draft); if (undo.size > 60) undo.removeAt(0); redo.clear() }
        lastPush = now
        draft = s
    }
    fun doUndo() { if (undo.isNotEmpty()) { redo.add(draft); draft = undo.removeAt(undo.lastIndex); lastPush = 0 } }
    fun doRedo() { if (redo.isNotEmpty()) { undo.add(draft); draft = redo.removeAt(redo.lastIndex); lastPush = 0 } }

    BackHandler(enabled = tab != null || full) { if (full) full = false else tab = null }

    if (full) {
        Box(Modifier.fillMaxSize().background(Color.Black).clickable { full = false }, contentAlignment = Alignment.Center) {
            PhonePreview(draft, Modifier.fillMaxHeight().statusBarsPadding().navigationBarsPadding().padding(8.dp), corner = 30.dp)
        }
        return
    }

    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        val t = tab
        if (t == null) {
            Row(Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                CircleIconButton("zpet", onClick = onClose)
                Spacer(Modifier.width(12.dp))
                Text("Editor", style = T.section, modifier = Modifier.weight(1f))
                CircleIconButton("krok_zpet", bg = Color.Transparent, tint = if (undo.isEmpty()) C.disabled else C.text) { doUndo() }
                CircleIconButton("krok_vpred", bg = Color.Transparent, tint = if (redo.isEmpty()) C.disabled else C.text) { doRedo() }
                Spacer(Modifier.width(6.dp))
                Box(
                    Modifier.height(38.dp).clip(RoundedCornerShape(19.dp)).background(C.primary).clickable { saving = true }.padding(horizontal = 18.dp),
                    contentAlignment = Alignment.Center,
                ) { Text("Uložit", style = T.button.copy(color = C.onPrimary, fontSize = 14.sp)) }
            }
            Box(Modifier.weight(1f).fillMaxWidth().background(C.bg).padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                PhonePreview(draft, Modifier.fillMaxHeight(), corner = 22.dp, borderColor = Color.Black, borderWidth = 2.dp)
                CircleIconButton("zvetsit", Modifier.align(Alignment.BottomEnd).padding(end = 20.dp)) { full = true }
            }
            Row(
                Modifier.align(Alignment.CenterHorizontally).clip(RoundedCornerShape(20.dp)).background(C.surface)
                    .clickable { update(randomStyle(draft)) }.padding(horizontal = 16.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(SkinrIcons["nahodny_styl"], null, Modifier.size(18.dp), tint = C.text)
                Spacer(Modifier.width(8.dp))
                Text("Náhodný styl", style = T.setting.copy(fontSize = 14.sp))
            }
            Spacer(Modifier.height(12.dp))
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)).background(C.surface).padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(Modifier.width(36.dp).height(4.dp).clip(RoundedCornerShape(2.dp)).background(C.divider))
                Spacer(Modifier.height(12.dp))
                tabs.chunked(4).forEachIndexed { r, row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEachIndexed { c, tb ->
                            val idx = r * 4 + c
                            OptionTile(tb.label, false, Modifier.weight(1f), icon = {
                                Icon(SkinrIcons[tb.icon], null, Modifier.size(22.dp), tint = C.text)
                            }) { tab = idx }
                        }
                    }
                    if (r == 0) Spacer(Modifier.height(8.dp))
                }
            }
        } else {
            TopBar(tabs[t].label, onBack = { tab = null }) {
                TextLink("Hotovo") { tab = null }
            }
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(bottom = 24.dp)) {
                if (t in listOf(2, 3, 4, 5)) {
                    Box(Modifier.fillMaxWidth().height(300.dp).padding(vertical = 6.dp), contentAlignment = Alignment.Center) {
                        PhonePreview(draft, Modifier.fillMaxHeight(), corner = 18.dp)
                    }
                } else {
                    MiniPreview(draft)
                }
                Spacer(Modifier.height(16.dp))
                when (t) {
                    0 -> IconsPanel(draft, ::update)
                    1 -> ColorsPanel(draft, ::update)
                    2 -> WallpaperPanel(draft, ::update)
                    3 -> LayoutPanel(draft, ::update)
                    4 -> DockPanel(draft, ::update)
                    5 -> WidgetsPanel(draft, ::update)
                    6 -> FontPanel(draft, ::update)
                    else -> AnimPanel(draft, ::update)
                }
            }
        }
    }

    if (saving) SaveDialog(draft, onDismiss = { saving = false }) { name, apply ->
        val target = if (draft.builtIn || draft.id == base.id && base.builtIn) draft.copy(id = SkinrStore.newId()) else draft
        val saved = SkinrStore.saveCustom(target.copy(name = name.ifBlank { SkinrStore.nextCustomName() }, builtIn = false))
        if (apply) SkinrStore.apply(saved)
        toast(context, if (apply) "Uloženo a použito" else "Uloženo do Moje styly")
        saving = false
        onSaved(saved)
    }
}

@Composable
private fun SaveDialog(style: SkinStyle, onDismiss: () -> Unit, onSave: (String, Boolean) -> Unit) {
    var name by remember { mutableStateOf(if (style.builtIn) "${style.name} – můj" else style.name) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = C.surface,
        title = { Text("Uložit styl", style = T.section) },
        text = {
            OutlinedTextField(
                name, { name = it }, singleLine = true, label = { Text("Název") },
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = C.primary, focusedLabelColor = C.primary, cursorColor = C.primary),
            )
        },
        confirmButton = { TextButton({ onSave(name, true) }) { Text("Uložit a použít", color = C.primary) } },
        dismissButton = { TextButton({ onSave(name, false) }) { Text("Jen uložit", color = C.text) } },
    )
}

@Composable
private fun MiniPreview(style: SkinStyle) {
    Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp).height(104.dp).clip(RoundedCornerShape(20.dp))) {
        SkinWallpaper(style, preview = true)
        Row(Modifier.fillMaxSize().padding(horizontal = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
            previewHome.take(4).forEachIndexed { i, item -> AppIcon(item, style, i) }
        }
    }
}

private fun <T> List<T>.chunks(n: Int) = chunked(n)

@Composable
private fun <E> TileGrid(options: List<E>, selected: E, cols: Int, label: (E) -> String, icon: @Composable (E) -> Unit, onSelect: (E) -> Unit) {
    Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        options.chunks(cols).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { o -> OptionTile(label(o), o == selected, Modifier.weight(1f), icon = { icon(o) }) { onSelect(o) } }
                repeat(cols - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

// ---------- Ikony ----------
@Composable
private fun IconsPanel(s: SkinStyle, up: (SkinStyle) -> Unit) {
    SectionTitle("Tvar ikon"); Spacer(Modifier.height(10.dp))
    TileGrid(IconShape.entries.toList(), s.iconShape, 5, { it.label }, { sh ->
        Box(Modifier.size(24.dp).clip(sh.shape()).background(if (sh == s.iconShape) C.primary else C.text))
    }) { up(s.copy(iconShape = it)) }
    Spacer(Modifier.height(18.dp))
    SectionTitle("Styl ikon"); Spacer(Modifier.height(10.dp))
    TileGrid(IconMode.entries.toList(), s.iconMode, 3, { it.label }, { m ->
        IconTile(previewHome[0], s.copy(iconMode = m, iconSize = 28, iconShadow = false, iconGlow = false), 0, 28.dp)
    }) { up(s.copy(iconMode = it)) }
    Spacer(Modifier.height(18.dp))
    Box(Modifier.padding(horizontal = 20.dp)) {
        Card {
            SliderRow("Velikost", s.iconSize.toFloat(), 36f..64f, "${s.iconSize} dp") { up(s.copy(iconSize = it.toInt())) }
            Divider()
            SwitchRow("Stín", s.iconShadow) { up(s.copy(iconShadow = it)) }
            Divider()
            SwitchRow("Záře (neon)", s.iconGlow) { up(s.copy(iconGlow = it)) }
            Divider()
            SwitchRow("Popisky pod ikonami", s.labels) { up(s.copy(labels = it)) }
            Divider()
            SwitchRow("Popisky velkými písmeny", s.uppercaseLabels) { up(s.copy(uppercaseLabels = it)) }
        }
    }
    Spacer(Modifier.height(18.dp))
    SectionTitle("Symboly"); Spacer(Modifier.height(10.dp))
    ChipRow(GlyphSet.entries.toList(), s.glyphSet, { it.label }) { up(s.copy(glyphSet = it)) }
    Spacer(Modifier.height(18.dp))
    SectionTitle("Složky"); Spacer(Modifier.height(10.dp))
    ChipRow(listOf(2, 3), s.folderGrid, { if (it == 2) "Náhled 2×2" else "Náhled 3×3 (iOS)" }) { up(s.copy(folderGrid = it)) }
    Spacer(Modifier.height(10.dp))
    ChipRow(FolderOpen.entries.toList(), s.folderOpen, { it.label }) { up(s.copy(folderOpen = it)) }
    Text("Tónované: barví originální ikony všech aplikací. Dlaždice/Obrys/Sklo: z každé ikony se udělá jednobarevný symbol.", style = T.body, modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp))
}

// ---------- Barvy ----------
private enum class ColorTarget(val label: String) {
    ACCENT("Akcent"), TEXT("Text"), BG("Pozadí"), SURFACE("Povrch"), TILE("Dlaždice"), GLYPH("Symboly"),
    W1("Tapeta 1"), W2("Tapeta 2"), W3("Tapeta 3"), W4("Tapeta 4")
}

private fun SkinStyle.get(t: ColorTarget): String = when (t) {
    ColorTarget.ACCENT -> accent
    ColorTarget.TEXT -> text
    ColorTarget.BG -> background
    ColorTarget.SURFACE -> surface
    ColorTarget.TILE -> tileColors.firstOrNull() ?: accent
    ColorTarget.GLYPH -> glyphColors.firstOrNull() ?: text
    ColorTarget.W1 -> wallColors.getOrElse(0) { background }
    ColorTarget.W2 -> wallColors.getOrElse(1) { surface }
    ColorTarget.W3 -> wallColors.getOrElse(2) { accent }
    ColorTarget.W4 -> wallColors.getOrElse(3) { text }
}

private fun SkinStyle.set(t: ColorTarget, hex: String): SkinStyle {
    fun w(i: Int): SkinStyle {
        val l = MutableList(4) { wallColors.getOrElse(it) { wallColors.lastOrNull() ?: background } }
        l[i] = hex
        return copy(wallColors = l)
    }
    return when (t) {
        ColorTarget.ACCENT -> copy(accent = hex)
        ColorTarget.TEXT -> copy(text = hex)
        ColorTarget.BG -> copy(background = hex)
        ColorTarget.SURFACE -> copy(surface = hex)
        ColorTarget.TILE -> copy(tileColors = listOf(hex))
        ColorTarget.GLYPH -> copy(glyphColors = listOf(hex))
        ColorTarget.W1 -> w(0)
        ColorTarget.W2 -> w(1)
        ColorTarget.W3 -> w(2)
        ColorTarget.W4 -> w(3)
    }
}

@Composable
private fun ColorsPanel(s: SkinStyle, up: (SkinStyle) -> Unit) {
    val context = LocalContext.current
    var target by remember { mutableStateOf(ColorTarget.TILE) }
    val current = s.get(target).toColor()
    ChipRow(ColorTarget.entries.toList(), target, { it.label }) { target = it }
    Spacer(Modifier.height(16.dp))
    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("Barva: ${target.label.lowercase()}", style = T.setting.copy(fontWeight = T.button.fontWeight), modifier = Modifier.weight(1f))
        HexField(current.toHex()) { hex -> up(s.set(target, hex)) }
    }
    Spacer(Modifier.height(12.dp))
    Box(Modifier.padding(horizontal = 20.dp)) {
        ColorPicker(current) { c -> up(s.set(target, c.toHex())) }
    }
    Spacer(Modifier.height(18.dp))
    val wallPalette = remember(s.wallpaper, s.imagePath, s.wallColors) { paletteFromWallpaper(context, s) }
    Box(Modifier.padding(horizontal = 20.dp)) {
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(21.dp)).background(C.surface).padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(SkinrIcons["paleta_z_tapety"], null, Modifier.size(18.dp), tint = C.primary)
                Spacer(Modifier.width(8.dp))
                Text("Paleta z tapety", style = T.setting, modifier = Modifier.weight(1f))
                TextLink("Použít vše") {
                    val l = wallPalette.sortedBy { lum(it.toColor()) }
                    if (l.size >= 3) up(applyPalette(s, listOf(l[0], l[1], l[l.size - 2], l.last()), keepWall = true))
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                wallPalette.take(6).forEach { hex ->
                    ColorDot(hex.toColor(), 36.dp, selected = hex.equals(s.get(target), true)) { up(s.set(target, hex)) }
                }
            }
        }
    }
    Spacer(Modifier.height(18.dp))
    SectionTitle("Hotové palety"); Spacer(Modifier.height(10.dp))
    Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Presets.palettes.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { p ->
                    Row(Modifier.weight(1f).height(36.dp).clip(RoundedCornerShape(12.dp)).clickable { up(applyPalette(s, p, keepWall = false)) }) {
                        p.forEach { Box(Modifier.weight(1f).fillMaxHeight().background(it.toColor())) }
                    }
                }
            }
        }
    }
}

private fun lum(c: Color) = 0.299f * c.red + 0.587f * c.green + 0.114f * c.blue

/** p = [pozadí, povrch, akcent, světlá] */
private fun applyPalette(s: SkinStyle, p: List<String>, keepWall: Boolean): SkinStyle {
    val bg = p[0]; val surf = p[1]; val acc = p[2]; val light = p[3]
    val darkBg = lum(bg.toColor()) < 0.5f
    val txt = if (darkBg) light else bg
    val glyph = if (lum(acc.toColor()) > 0.55f) bg else light
    return s.copy(
        background = bg, surface = surf, accent = acc, text = txt,
        tileColors = listOf(acc), glyphColors = listOf(glyph),
        wallColors = if (keepWall) s.wallColors else p,
    )
}

@Composable
private fun HexField(hex: String, onHex: (String) -> Unit) {
    var text by remember(hex) { mutableStateOf(hex) }
    Row(
        Modifier.clip(RoundedCornerShape(10.dp)).background(C.control).padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicTextField(
            text, { v ->
                text = v.uppercase().take(7)
                val clean = text.removePrefix("#")
                if (clean.length == 6 && clean.all { it.isDigit() || it in 'A'..'F' }) onHex("#$clean")
            },
            singleLine = true, textStyle = TextStyle(color = C.text, fontSize = 14.sp, fontFamily = T.body.fontFamily),
            cursorBrush = SolidColor(C.primary), modifier = Modifier.width(76.dp),
        )
        Icon(SkinrIcons["kopirovat"], null, Modifier.size(14.dp), tint = C.secondary)
    }
}

fun paletteFromWallpaper(context: Context, s: SkinStyle): List<String> {
    val out = LinkedHashSet<String>()
    runCatching {
        when (s.wallpaper) {
            WallpaperKind.IMAGE -> {
                val img = s.imagePath?.let { loadWallImage(it, 4) }
                if (img != null) {
                    val p = Palette.from(img.asAndroidBitmap()).maximumColorCount(16).generate()
                    listOfNotNull(p.darkMutedSwatch, p.darkVibrantSwatch, p.mutedSwatch, p.vibrantSwatch, p.lightVibrantSwatch, p.lightMutedSwatch, p.dominantSwatch)
                        .forEach { out += Color(it.rgb).toHex() }
                }
            }
            WallpaperKind.SYSTEM -> {
                val wc = WallpaperManager.getInstance(context).getWallpaperColors(WallpaperManager.FLAG_SYSTEM)
                if (wc != null) {
                    listOfNotNull(wc.primaryColor, wc.secondaryColor, wc.tertiaryColor).forEach { c ->
                        val col = Color(c.toArgb())
                        out += col.toHex()
                        out += androidx.compose.ui.graphics.lerp(col, Color.Black, 0.6f).toHex()
                        out += androidx.compose.ui.graphics.lerp(col, Color.White, 0.6f).toHex()
                    }
                }
            }
            else -> Unit
        }
    }
    s.wallColors.forEach { out += it.uppercase() }
    if (out.size < 6) {
        val base = s.wallColors.firstOrNull()?.toColor() ?: Color.DarkGray
        out += androidx.compose.ui.graphics.lerp(base, Color.White, 0.5f).toHex()
        out += androidx.compose.ui.graphics.lerp(base, Color.Black, 0.5f).toHex()
    }
    return out.toList().take(6)
}

// ---------- Tapeta ----------
private fun artPalette(art: WallArt): List<String> = Presets.all.firstOrNull { it.art == art }?.wallColors ?: Presets.proud.wallColors

private fun importImage(context: Context, uri: Uri): String? = runCatching {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    var sample = 1
    while (bounds.outWidth / sample > 2400 || bounds.outHeight / sample > 2400) sample *= 2
    val bmp = context.contentResolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
    } ?: return@runCatching null
    val f = File(context.filesDir, "wall_${System.currentTimeMillis()}.jpg")
    f.outputStream().use { bmp.compress(Bitmap.CompressFormat.JPEG, 92, it) }
    f.absolutePath
}.getOrNull()

fun renderWallpaper(context: Context, s: SkinStyle): Bitmap? {
    if (s.wallpaper == WallpaperKind.SYSTEM) return null
    val dm = context.resources.displayMetrics
    val w = dm.widthPixels; val h = dm.heightPixels
    val img = ImageBitmap(w, h)
    val canvas = androidx.compose.ui.graphics.Canvas(img)
    val cols = s.wallColors.map { it.toColor() }.ifEmpty { listOf(s.background.toColor()) }
    CanvasDrawScope().draw(Density(dm.density), LayoutDirection.Ltr, canvas, Size(w.toFloat(), h.toFloat())) {
        when (s.wallpaper) {
            WallpaperKind.ART -> drawArt(s.art, List(4) { cols.getOrElse(it) { cols.last() } })
            WallpaperKind.GRADIENT -> drawRect(Brush.verticalGradient(cols))
            WallpaperKind.SOLID -> drawRect(s.background.toColor())
            WallpaperKind.IMAGE -> {
                val src = s.imagePath?.let { loadWallImage(it) }
                if (src != null) {
                    val scale = maxOf(w.toFloat() / src.width, h.toFloat() / src.height)
                    val sw = (w / scale).toInt(); val sh = (h / scale).toInt()
                    drawImage(src, IntOffset((src.width - sw) / 2, (src.height - sh) / 2), IntSize(sw, sh), IntOffset.Zero, IntSize(w, h))
                }
            }
            WallpaperKind.SYSTEM -> Unit
        }
        if (s.wallDim > 0f) drawRect(Color.Black.copy(alpha = s.wallDim))
    }
    return img.asAndroidBitmap()
}

@Composable
private fun WallpaperPanel(s: SkinStyle, up: (SkinStyle) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch {
            val path = withContext(Dispatchers.IO) { importImage(context, uri) }
            if (path != null) up(s.copy(wallpaper = WallpaperKind.IMAGE, imagePath = path)) else toast(context, "Obrázek se nepodařilo načíst")
        }
    }
    ChipRow(WallpaperKind.entries.toList(), s.wallpaper, { it.label }) { k ->
        if (k == WallpaperKind.IMAGE && s.imagePath == null) picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        else up(s.copy(wallpaper = k))
    }
    Spacer(Modifier.height(16.dp))
    when (s.wallpaper) {
        WallpaperKind.ART -> {
            SectionTitle("Motivy"); Spacer(Modifier.height(10.dp))
            Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                WallArt.entries.chunked(5).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { art ->
                            val sel = art == s.art
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                val pal = if (sel) s.wallColors else artPalette(art)
                                Canvas(
                                    Modifier.fillMaxWidth().aspectRatio(0.5f).clip(RoundedCornerShape(10.dp))
                                        .border(if (sel) 2.dp else 0.dp, if (sel) C.primary else Color.Transparent, RoundedCornerShape(10.dp))
                                        .clickable { up(s.copy(art = art, wallColors = artPalette(art))) }
                                ) { drawArt(art, List(4) { pal.getOrElse(it) { pal.last() }.toColor() }) }
                                Text(art.label, style = T.tab.copy(color = if (sel) C.primary else C.secondary, fontSize = 10.sp), maxLines = 1)
                            }
                        }
                    }
                }
            }
            Text("Barvy motivu změníš v Barvy → Tapeta 1–4.", style = T.body, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
        }
        WallpaperKind.IMAGE -> Box(Modifier.padding(horizontal = 20.dp)) {
            SecondaryButton("Vybrat jiný obrázek", Modifier.fillMaxWidth(), icon = "fotky") {
                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }
        }
        WallpaperKind.SYSTEM -> Column(Modifier.padding(horizontal = 20.dp)) {
            Text("Plocha ukáže tapetu nastavenou v systému. V náhledu je jen zástupná.", style = T.body)
            Spacer(Modifier.height(10.dp))
            SecondaryButton("Změnit systémovou tapetu", Modifier.fillMaxWidth(), icon = "fotky") {
                runCatching { context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SET_WALLPAPER), "Tapeta")) }
            }
        }
        else -> Text("Barvy nastavíš v Barvy → Pozadí / Tapeta 1–4.", style = T.body, modifier = Modifier.padding(horizontal = 20.dp))
    }
    Spacer(Modifier.height(16.dp))
    Box(Modifier.padding(horizontal = 20.dp)) {
        Card {
            if (Build.VERSION.SDK_INT >= 31) {
                SliderRow("Rozmazání", s.wallBlur, 0f..30f, "${s.wallBlur.toInt()}") { up(s.copy(wallBlur = it)) }
                Divider()
            }
            SliderRow("Ztmavení", s.wallDim, 0f..0.8f, "${(s.wallDim * 100).toInt()} %") { up(s.copy(wallDim = it)) }
        }
    }
    if (s.wallpaper != WallpaperKind.SYSTEM) {
        Spacer(Modifier.height(16.dp))
        Box(Modifier.padding(horizontal = 20.dp)) {
            SecondaryButton("Dát i na zamčenou obrazovku", Modifier.fillMaxWidth(), icon = "nastavit") {
                scope.launch {
                    val ok = withContext(Dispatchers.Default) {
                        runCatching {
                            val bmp = renderWallpaper(context, s) ?: return@runCatching false
                            WallpaperManager.getInstance(context).setBitmap(bmp, null, true, WallpaperManager.FLAG_LOCK)
                            true
                        }.getOrDefault(false)
                    }
                    toast(context, if (ok) "Tapeta nastavena na zamčenou obrazovku" else "Nepodařilo se nastavit tapetu")
                }
            }
        }
    }
}

// ---------- Rozložení ----------
@Composable
private fun LayoutPanel(s: SkinStyle, up: (SkinStyle) -> Unit) {
    SectionTitle("Rozložení plochy"); Spacer(Modifier.height(10.dp))
    ChipRow(HomeLayout.entries.toList(), s.homeLayout, { it.label }) { up(s.copy(homeLayout = it)) }
    Text(
        if (s.homeLayout == HomeLayout.PAGES) "Všechny aplikace jsou na stránkách plochy jako na iPhonu. Tah dolů otevře hledání."
        else "Na ploše jsou jen vybrané aplikace, ostatní najdeš v šuplíku (tah nahoru).",
        style = T.body, modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
    )
    Box(Modifier.padding(horizontal = 20.dp)) {
        Card {
            SwitchRow("Textový seznam místo ikon", s.listLayout) { up(s.copy(listLayout = it)) }
            Divider()
            if (!s.listLayout) {
                SliderRow("Sloupce", s.columns.toFloat(), 3f..6f, "${s.columns}", steps = 2) { up(s.copy(columns = it.toInt())) }
                Divider()
                SliderRow("Řádky na první stránce", s.rows.toFloat(), 1f..6f, "${s.rows}", steps = 4) { up(s.copy(rows = it.toInt())) }
                Divider()
                SliderRow("Řádky na dalších stránkách", s.pageRows.toFloat(), 3f..7f, "${s.pageRows}", steps = 3) { up(s.copy(pageRows = it.toInt())) }
            } else {
                SliderRow("Počet aplikací", (s.rows * s.columns.coerceAtLeast(1)).toFloat(), 3f..12f, "${s.rows * s.columns.coerceAtLeast(1)}", steps = 8) {
                    up(s.copy(rows = it.toInt(), columns = 1))
                }
            }
        }
    }
    Spacer(Modifier.height(16.dp))
    SectionTitle("Šuplík aplikací"); Spacer(Modifier.height(10.dp))
    ChipRow(DrawerLayout.entries.toList(), s.drawerLayout, { it.label }) { up(s.copy(drawerLayout = it)) }
    Text("Podrž ikonu a můžeš ji přesunout na jinou stránku nebo do docku. Novou stránku přidáš podržením prázdného místa na ploše.", style = T.body, modifier = Modifier.padding(20.dp))
}

// ---------- Dock ----------
@Composable
private fun DockPanel(s: SkinStyle, up: (SkinStyle) -> Unit) {
    SectionTitle("Vzhled docku"); Spacer(Modifier.height(10.dp))
    TileGrid(DockStyle.entries.toList(), s.dockStyle, 3, { it.label }, { d ->
        val shape = RoundedCornerShape(6.dp)
        val m = Modifier.width(26.dp).height(12.dp)
        when (d) {
            DockStyle.NONE -> Box(m)
            DockStyle.SOLID -> Box(m.clip(shape).background(C.text))
            DockStyle.GLASS -> Box(m.clip(shape).background(C.text.copy(alpha = 0.3f)).border(1.dp, C.text.copy(alpha = 0.6f), shape))
            DockStyle.LINE -> Box(Modifier.width(26.dp).height(2.dp).background(C.text))
            DockStyle.OUTLINE -> Box(m.border(1.5.dp, C.primary, shape))
            DockStyle.TEXT -> Text("Aa", style = T.tab.copy(color = C.text))
        }
    }) { up(s.copy(dockStyle = it)) }
    Spacer(Modifier.height(16.dp))
    Box(Modifier.padding(horizontal = 20.dp)) {
        Card {
            SliderRow("Počet ikon", s.dockCount.toFloat(), 0f..6f, "${s.dockCount}", steps = 5) { up(s.copy(dockCount = it.toInt())) }
            Divider()
            SliderRow("Zaoblení", s.dockRadius.toFloat(), 0f..40f, "${s.dockRadius} dp") { up(s.copy(dockRadius = it.toInt())) }
            Divider()
            SliderRow("Neprůhlednost", s.dockAlpha, 0f..1f, "${(s.dockAlpha * 100).toInt()} %") { up(s.copy(dockAlpha = it)) }
            Divider()
            SwitchRow("Rozmazané sklo (dock, složky)", s.backdropBlur) { up(s.copy(backdropBlur = it)) }
            Divider()
            SwitchRow("Kapsle Hledat nad dockem", s.searchPill) { up(s.copy(searchPill = it)) }
        }
    }
    Spacer(Modifier.height(16.dp))
    SectionTitle("Vyhledávací pole"); Spacer(Modifier.height(10.dp))
    ChipRow(SearchBar.entries.toList(), s.searchBar, { it.label }) { up(s.copy(searchBar = it)) }
}

// ---------- Widgety ----------
@Composable
private fun WidgetsPanel(s: SkinStyle, up: (SkinStyle) -> Unit) {
    SectionTitle("Hodiny"); Spacer(Modifier.height(10.dp))
    TileGrid(ClockStyle.entries.toList(), s.clockStyle, 4, { it.label }, { c ->
        Text(
            when (c) { ClockStyle.ANALOG -> "◷"; ClockStyle.HIDDEN -> "–"; else -> "9:41" },
            style = TextStyle(fontFamily = s.font.family(), fontSize = 13.sp, color = if (c == s.clockStyle) C.primary else C.text),
        )
    }) { up(s.copy(clockStyle = it)) }
    Spacer(Modifier.height(16.dp))
    Box(Modifier.padding(horizontal = 20.dp)) {
        Card {
            SliderRow("Velikost hodin", s.clockSize.toFloat(), 36f..120f, "${s.clockSize}") { up(s.copy(clockSize = it.toInt())) }
            Divider()
            SwitchRow("Datum", s.showDate) { up(s.copy(showDate = it)) }
            Divider()
            SwitchRow("Baterie", s.showBattery) { up(s.copy(showBattery = it)) }
            Divider()
            SwitchRow("Dny v týdnu", s.showWeekStrip) { up(s.copy(showWeekStrip = it)) }
        }
    }
}

// ---------- Font ----------
@Composable
private fun FontPanel(s: SkinStyle, up: (SkinStyle) -> Unit) {
    Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SkinFont.entries.forEach { f ->
            val sel = f == s.font
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(if (sel) C.selected else C.surface)
                    .border(1.5.dp, if (sel) C.primary else Color.Transparent, RoundedCornerShape(16.dp))
                    .clickable { up(s.copy(font = f)) }.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(f.label, style = T.tab.copy(color = if (sel) C.primary else C.secondary))
                    Text("Žluťoučký kůň 09:41", style = TextStyle(fontFamily = f.family(), fontSize = 19.sp, color = C.text), maxLines = 1)
                }
                if (sel) Icon(SkinrIcons["potvrdit"], null, Modifier.size(20.dp), tint = C.primary)
            }
        }
    }
}

// ---------- Animace ----------
@Composable
private fun AnimPanel(s: SkinStyle, up: (SkinStyle) -> Unit) {
    Box(Modifier.padding(horizontal = 20.dp)) {
        Card {
            SwitchRow("Animace zapnuté", s.animations) { up(s.copy(animations = it)) }
            Divider()
            SliderRow("Rychlost", s.animSpeed, 0.5f..2f, "%.1f×".format(s.animSpeed)) { up(s.copy(animSpeed = it)) }
        }
    }
    Spacer(Modifier.height(16.dp))
    SectionTitle("Otevírání aplikací"); Spacer(Modifier.height(10.dp))
    ChipRow(OpenAnim.entries.toList(), s.openAnim, { it.label }) { up(s.copy(openAnim = it)) }
}

// ---------- Náhodný styl ----------
fun randomStyle(s: SkinStyle): SkinStyle {
    val r = Random(System.nanoTime())
    val p = Presets.palettes.random(r)
    val art = WallArt.entries.filter { it != WallArt.AMOLED }.random(r)
    val bg = p[0]; val acc = p[2]
    return s.copy(
        background = bg, surface = p[1], accent = acc, text = if (lum(bg.toColor()) < 0.5f) p[3] else p[0],
        tileColors = if (r.nextBoolean()) listOf(acc) else listOf(p[1], acc),
        glyphColors = listOf(if (lum(acc.toColor()) > 0.55f) bg else p[3]),
        wallColors = p,
        wallpaper = WallpaperKind.ART, art = art,
        iconShape = IconShape.entries.filter { it != IconShape.NONE }.random(r),
        iconMode = listOf(IconMode.TILE, IconMode.OUTLINE, IconMode.GLASS, IconMode.ORIGINAL, IconMode.TILE).random(r),
        iconSize = 46 + r.nextInt(10),
        labels = r.nextBoolean(),
        iconGlow = r.nextInt(4) == 0,
        dockStyle = listOf(DockStyle.GLASS, DockStyle.SOLID, DockStyle.OUTLINE, DockStyle.LINE).random(r),
        clockStyle = listOf(ClockStyle.BIG, ClockStyle.CENTER, ClockStyle.IOS, ClockStyle.GLASS, ClockStyle.NEON).random(r),
        clockSize = 70 + r.nextInt(30),
        font = listOf(SkinFont.INTER, SkinFont.GROTESK, SkinFont.ROUNDED, SkinFont.SERIF, SkinFont.FUTURE, SkinFont.MONO).random(r),
        listLayout = false, columns = 4,
    )
}
