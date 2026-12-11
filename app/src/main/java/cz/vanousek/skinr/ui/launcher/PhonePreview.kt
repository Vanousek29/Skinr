package cz.vanousek.skinr.ui.launcher

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cz.vanousek.skinr.data.SkinStyle
import cz.vanousek.skinr.data.txt
import cz.vanousek.skinr.ui.theme.Inter
import java.util.Calendar

val previewHome = listOf(
    "fotky" to "Fotky", "mapy" to "Mapy", "hudba" to "Hudba", "kalendar" to "Kalendář",
    "posta" to "Pošta", "hodiny" to "Hodiny", "poznamky" to "Poznámky", "nastaveni" to "Nastavení",
).map { IconItem(null, it.first, it.second, "p_" + it.first) }

/** Plná první stránka (pro styly bez hodin, např. iOS) včetně jedné složky. */
val previewFull: List<IconItem> by lazy {
    val extra = listOf(
        "web" to "Safari", "zpravy" to "Zprávy", "slunce" to "Počasí", "hledat" to "Hledat",
        "kopirovat" to "Soubory", "widgety" to "Widgety", "paleta_z_tapety" to "Motivy",
    ).map { IconItem(null, it.first, it.second, "x_" + it.first) }
    val folder = IconItem(null, null, "Nástroje", "p_folder", folder = (previewHome.take(6) + extra.take(3)).map { it.copy(key = "f_" + it.key) })
    previewHome + extra + folder + previewHome.take(3).map { it.copy(key = "y_" + it.key) }
}

val previewDock = listOf(
    "telefon" to "Telefon", "zpravy" to "Zprávy", "web" to "Web", "fotoaparat" to "Fotoaparát",
).map { IconItem(null, it.first, it.second, "p_" + it.first) }

fun previewNow(): Long = Calendar.getInstance().apply {
    set(Calendar.HOUR_OF_DAY, 9); set(Calendar.MINUTE, 41)
}.timeInMillis

/** Zmenšený telefon s plochou ve stylu [style]. */
@Composable
fun PhonePreview(
    style: SkinStyle,
    modifier: Modifier = Modifier,
    corner: Dp = 22.dp,
    borderColor: Color = Color.White.copy(alpha = 0.12f),
    borderWidth: Dp = 1.dp,
) {
    val now = remember { previewNow() }
    val shape = RoundedCornerShape(corner)
    BoxWithConstraints(
        modifier.aspectRatio(360f / 800f).clip(shape).border(borderWidth, borderColor, shape),
        contentAlignment = Alignment.Center,
    ) {
        val scale = maxWidth / 360.dp
        androidx.compose.runtime.CompositionLocalProvider(LocalIsPreview provides true) {
        Box(Modifier.requiredSize(360.dp, 800.dp).graphicsLayer { scaleX = scale; scaleY = scale }) {
            SkinWallpaper(style, preview = true)
            Row(Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("9:41", style = TextStyle(fontFamily = Inter, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = style.txt))
                Spacer(Modifier.weight(1f))
                BatteryGlyph(style.txt, 80)
            }
            val home = if (style.clockStyle == cz.vanousek.skinr.data.ClockStyle.HIDDEN || style.clockStyle == cz.vanousek.skinr.data.ClockStyle.IOS_WIDGETS) previewFull else previewHome
            HomeContent(style, listOf(home), previewDock, now, 80, PaddingValues(top = 22.dp, bottom = 10.dp))
            Box(
                Modifier.align(Alignment.BottomCenter).padding(bottom = 6.dp).width(110.dp).height(4.dp)
                    .background(style.txt.copy(alpha = 0.8f), RoundedCornerShape(50))
            )
        }
        }
    }
}

@Suppress("unused")
private fun unused() = Modifier.size(1.dp)
