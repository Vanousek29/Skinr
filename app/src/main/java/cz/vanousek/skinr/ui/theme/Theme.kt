package cz.vanousek.skinr.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import cz.vanousek.skinr.R
import cz.vanousek.skinr.data.SkinFont

object C {
    val bg = Color(0xFF0D0E11)
    val surface = Color(0xFF1A1C21)
    val control = Color(0xFF272A31)
    val divider = Color(0xFF33363D)
    val primary = Color(0xFFCCFA62)
    val onPrimary = Color(0xFF11150D)
    val text = Color(0xFFF6F7F9)
    val secondary = Color(0xFFA8ACB7)
    val selected = Color(0xFF313D20)
    val disabled = Color(0xFF686C77)
}

val Inter = FontFamily(
    Font(R.font.inter_thin, FontWeight.Thin),
    Font(R.font.inter_light, FontWeight.Light),
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold),
    Font(R.font.inter_extrabold, FontWeight.ExtraBold),
)

private val Grotesk = FontFamily(Font(R.font.grotesk_400, FontWeight.Normal), Font(R.font.grotesk_700, FontWeight.Bold))
private val Rounded = FontFamily(Font(R.font.rounded_400, FontWeight.Normal), Font(R.font.rounded_800, FontWeight.ExtraBold))
private val Serif = FontFamily(Font(R.font.serif_400, FontWeight.Normal), Font(R.font.serif_700, FontWeight.Bold))
private val Mono = FontFamily(Font(R.font.mono_400, FontWeight.Normal), Font(R.font.mono_700, FontWeight.Bold))
private val Pixel = FontFamily(Font(R.font.pixel_400, FontWeight.Normal))
private val Future = FontFamily(Font(R.font.orbitron_400, FontWeight.Normal), Font(R.font.orbitron_700, FontWeight.Bold))

fun SkinFont.family(): FontFamily = when (this) {
    SkinFont.INTER -> Inter
    SkinFont.GROTESK -> Grotesk
    SkinFont.ROUNDED -> Rounded
    SkinFont.SERIF -> Serif
    SkinFont.MONO -> Mono
    SkinFont.PIXEL -> Pixel
    SkinFont.FUTURE -> Future
    SkinFont.SYSTEM -> FontFamily.Default
}

object T {
    val display = TextStyle(fontFamily = Inter, fontSize = 37.sp, lineHeight = 41.sp, fontWeight = FontWeight.ExtraBold, color = C.text)
    val pageTitle = TextStyle(fontFamily = Inter, fontSize = 31.sp, lineHeight = 36.sp, fontWeight = FontWeight.ExtraBold, color = C.text)
    val section = TextStyle(fontFamily = Inter, fontSize = 21.sp, lineHeight = 26.sp, fontWeight = FontWeight.Bold, color = C.text)
    val button = TextStyle(fontFamily = Inter, fontSize = 16.sp, lineHeight = 20.sp, fontWeight = FontWeight.Bold)
    val setting = TextStyle(fontFamily = Inter, fontSize = 15.sp, lineHeight = 21.sp, fontWeight = FontWeight.Medium, color = C.text)
    val body = TextStyle(fontFamily = Inter, fontSize = 14.sp, lineHeight = 21.sp, fontWeight = FontWeight.Normal, color = C.secondary)
    val tab = TextStyle(fontFamily = Inter, fontSize = 11.8.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium, color = C.secondary)
}

@Composable
fun SkinrTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = C.primary, onPrimary = C.onPrimary, background = C.bg, surface = C.surface,
            onBackground = C.text, onSurface = C.text, surfaceVariant = C.control, outline = C.divider,
        ),
        content = content,
    )
}
