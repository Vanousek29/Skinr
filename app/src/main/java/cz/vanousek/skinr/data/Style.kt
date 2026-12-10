package cz.vanousek.skinr.data

import androidx.compose.ui.graphics.Color
import kotlinx.serialization.Serializable

@Serializable
enum class IconShape(val label: String) {
    CIRCLE("Kruh"), SQUIRCLE("Squircle"), SQUARE("Čtverec"), TEARDROP("Kapka"), NONE("Žádný")
}

@Serializable
enum class IconMode(val label: String) {
    ORIGINAL("Originál"), TINTED("Tónované"), TILE("Dlaždice"), OUTLINE("Obrys"), GLYPH("Jen symbol"), GLASS("Sklo"), PIXEL("Pixel")
}

@Serializable
enum class WallpaperKind(val label: String) {
    ART("Motiv"), GRADIENT("Přechod"), SOLID("Barva"), SYSTEM("Systémová"), IMAGE("Obrázek")
}

@Serializable
enum class WallArt(val label: String) {
    PROUD("Proud"), IOS("Vlny"), DARK("Mlha"), AMOLED("Černá"), MATERIAL("Hory"),
    MINIMAL("Papír"), NEON("Synthwave"), PASTEL("Květy"), RETRO("Pixel západ"), GLASS("Sklo")
}

@Serializable
enum class DockStyle(val label: String) {
    NONE("Žádný"), SOLID("Plný"), GLASS("Sklo"), LINE("Čára"), OUTLINE("Obrys"), TEXT("Text")
}

@Serializable
enum class ClockStyle(val label: String) {
    BIG("Velké"), CENTER("Na střed"), IOS("iOS"), ANALOG("Ručičky"), NEON("Neon"), PIXEL("Pixel"), GLASS("Skleněné"), HIDDEN("Skryté")
}

@Serializable
enum class SkinFont(val label: String) {
    INTER("Inter"), GROTESK("Grotesk"), ROUNDED("Kulaté"), SERIF("Patkové"), MONO("Mono"), PIXEL("Pixel"), FUTURE("Futur"), SYSTEM("Systémové")
}

@Serializable
enum class OpenAnim(val label: String) {
    ZOOM("Zoom"), FADE("Prolnutí"), SLIDE("Posun"), NONE("Žádná")
}

@Serializable
enum class HomeLayout(val label: String) {
    DRAWER("Šuplík aplikací"), PAGES("Vše na plochách (iOS)")
}

@Serializable
enum class DrawerLayout(val label: String) {
    GRID("Mřížka"), LIST("Seznam")
}

@Serializable
data class SkinStyle(
    val id: String,
    val name: String,
    val category: String = "Tmavé",
    val builtIn: Boolean = false,
    val description: String = "",

    // barvy
    val background: String = "#080A07",
    val surface: String = "#1B1E19",
    val accent: String = "#CCFA62",
    val text: String = "#F8F9F4",
    val tileColors: List<String> = listOf("#CCFA62"),
    val glyphColors: List<String> = listOf("#11150D"),
    val wallColors: List<String> = listOf("#080A07", "#1B1E19", "#CCFA62", "#F8F9F4"),

    // tapeta
    val wallpaper: WallpaperKind = WallpaperKind.ART,
    val art: WallArt = WallArt.PROUD,
    val imagePath: String? = null,
    val wallBlur: Float = 0f,
    val wallDim: Float = 0f,

    // ikony
    val iconShape: IconShape = IconShape.SQUIRCLE,
    val iconMode: IconMode = IconMode.TILE,
    val iconSize: Int = 50,
    val iconShadow: Boolean = false,
    val iconGlow: Boolean = false,
    val labels: Boolean = false,
    val uppercaseLabels: Boolean = false,

    // rozložení
    val columns: Int = 4,
    val rows: Int = 2,
    val listLayout: Boolean = false,
    val homeLayout: HomeLayout = HomeLayout.DRAWER,
    val pageRows: Int = 6,
    val searchPill: Boolean = false,
    val folderGrid: Int = 2,
    val backdropBlur: Boolean = true,
    val drawerLayout: DrawerLayout = DrawerLayout.GRID,

    // dock
    val dockStyle: DockStyle = DockStyle.GLASS,
    val dockCount: Int = 4,
    val dockRadius: Int = 28,
    val dockAlpha: Float = 0.55f,

    // widgety
    val clockStyle: ClockStyle = ClockStyle.BIG,
    val clockSize: Int = 94,
    val showDate: Boolean = true,
    val showBattery: Boolean = true,
    val showWeekStrip: Boolean = false,

    // font
    val font: SkinFont = SkinFont.INTER,

    // animace
    val animations: Boolean = true,
    val animSpeed: Float = 1f,
    val openAnim: OpenAnim = OpenAnim.ZOOM,
)

fun String.toColor(): Color = try {
    val s = removePrefix("#")
    val v = s.toLong(16)
    if (s.length <= 6) Color(0xFF000000 or v) else Color(v)
} catch (e: Exception) {
    Color.Magenta
}

fun Color.toHex(): String {
    val r = (red * 255).toInt().coerceIn(0, 255)
    val g = (green * 255).toInt().coerceIn(0, 255)
    val b = (blue * 255).toInt().coerceIn(0, 255)
    return "#%02X%02X%02X".format(r, g, b)
}

val SkinStyle.bg get() = background.toColor()
val SkinStyle.surf get() = surface.toColor()
val SkinStyle.acc get() = accent.toColor()
val SkinStyle.txt get() = text.toColor()

/** Je pozadí plochy světlé? (kvůli barvě ikon ve status baru) */
fun SkinStyle.isLight(): Boolean {
    val c = if (wallpaper == WallpaperKind.ART || wallpaper == WallpaperKind.GRADIENT) wallColors.firstOrNull()?.toColor() ?: bg else bg
    return (0.299f * c.red + 0.587f * c.green + 0.114f * c.blue) > 0.62f
}
