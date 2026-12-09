package cz.vanousek.skinr.ui.launcher

import android.graphics.Bitmap
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cz.vanousek.skinr.apps.AppInfo
import cz.vanousek.skinr.data.IconMode
import cz.vanousek.skinr.data.IconShape
import cz.vanousek.skinr.data.SkinStyle
import cz.vanousek.skinr.data.toColor
import cz.vanousek.skinr.data.txt
import cz.vanousek.skinr.ui.theme.SkinrIcons
import cz.vanousek.skinr.ui.theme.family
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sign

/** Položka na ploše – buď skutečná aplikace, nebo ukázková (v náhledech). */
data class IconItem(val app: AppInfo?, val glyph: String?, val label: String, val key: String)

val SquircleShape: Shape = GenericShape { size, _ ->
    val n = 4.2
    val a = size.width / 2f; val b = size.height / 2f
    val steps = 64
    for (i in 0..steps) {
        val t = 2 * Math.PI * i / steps
        val c = kotlin.math.cos(t); val s = kotlin.math.sin(t)
        val x = (abs(c).pow(2.0 / n) * sign(c) * a + a).toFloat()
        val y = (abs(s).pow(2.0 / n) * sign(s) * b + b).toFloat()
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

fun IconShape.shape(): Shape = when (this) {
    IconShape.CIRCLE -> CircleShape
    IconShape.SQUIRCLE -> SquircleShape
    IconShape.SQUARE -> RoundedCornerShape(12)
    IconShape.TEARDROP -> RoundedCornerShape(topStartPercent = 50, topEndPercent = 50, bottomEndPercent = 14, bottomStartPercent = 50)
    IconShape.NONE -> RoundedCornerShape(22)
}

/** Barvy ukázkových „originálních“ ikon v náhledech. */
private val fakeColors = mapOf(
    "fotky" to Color(0xFFF7B733), "mapy" to Color(0xFF34C759), "hudba" to Color(0xFFFF3B5C), "kalendar" to Color(0xFFFFFFFF),
    "posta" to Color(0xFF2F8BFF), "hodiny" to Color(0xFF1C1C1E), "poznamky" to Color(0xFFFFD23F), "nastaveni" to Color(0xFF8E8E93),
    "telefon" to Color(0xFF34C759), "zpravy" to Color(0xFF30D158), "web" to Color(0xFF0A84FF), "fotoaparat" to Color(0xFF636366),
)

private val pixelCache = HashMap<String, androidx.compose.ui.graphics.ImageBitmap>()

@Composable
fun GlyphContent(item: IconItem, color: Color, box: Dp, font: androidx.compose.ui.text.font.FontFamily) {
    val app = item.app
    when {
        item.glyph != null -> Icon(SkinrIcons[item.glyph], null, Modifier.size(box * 0.5f), tint = color)
        app?.mono != null -> Image(
            app.mono, null, Modifier.size(box),
            colorFilter = ColorFilter.tint(color, BlendMode.SrcIn),
        )
        else -> Text(
            item.label.take(1).uppercase(),
            style = TextStyle(fontFamily = font, fontWeight = FontWeight.Bold, fontSize = (box.value * 0.42f).sp, color = color),
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppIcon(
    item: IconItem,
    style: SkinStyle,
    index: Int,
    modifier: Modifier = Modifier,
    showLabel: Boolean = style.labels,
    sizeOverride: Dp? = null,
    labelColor: Color = style.txt,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
) {
    val size = sizeOverride ?: style.iconSize.dp
    val font = style.font.family()
    val haptic = LocalHapticFeedback.current
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val scale by animateFloatAsState(
        if (pressed) 0.86f else 1f,
        spring(dampingRatio = 0.55f, stiffness = 700f), label = "press",
    )
    val clickMod = if (onClick != null || onLongClick != null) Modifier.combinedClickable(
        interactionSource = src,
        indication = null,
        onClick = { onClick?.invoke() },
        onLongClick = onLongClick?.let { l -> { haptic.performHapticFeedback(HapticFeedbackType.LongPress); l() } },
    ) else Modifier
    val lightLabel = labelColor.red + labelColor.green + labelColor.blue > 1.8f
    Column(modifier.then(clickMod), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.graphicsLayer { scaleX = scale; scaleY = scale }) {
            IconTile(item, style, index, size)
        }
        if (showLabel) {
            Spacer(Modifier.height(6.dp))
            Text(
                if (style.uppercaseLabels) item.label.uppercase() else item.label,
                style = TextStyle(
                    fontFamily = font, fontSize = if (style.uppercaseLabels) 8.sp else 11.5.sp, color = labelColor,
                    fontWeight = FontWeight.Medium, textAlign = TextAlign.Center, letterSpacing = 0.1.sp,
                    shadow = if (lightLabel && style.wallpaper != cz.vanousek.skinr.data.WallpaperKind.SOLID) Shadow(Color.Black.copy(alpha = 0.35f), Offset(0f, 1.5f), 6f) else null,
                ),
                maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.width(size + 24.dp),
            )
        }
    }
}

@Composable
fun IconTile(item: IconItem, style: SkinStyle, index: Int, size: Dp) {
    val shape = if (style.iconMode == IconMode.PIXEL) RectangleShape else style.iconShape.shape()
    val tiles = style.tileColors.ifEmpty { listOf("#FFFFFF") }
    val glyphs = style.glyphColors.ifEmpty { listOf("#000000") }
    val tile = tiles[index % tiles.size].toColor()
    val glyph = glyphs[index % glyphs.size].toColor()
    val font = style.font.family()
    var m = Modifier.size(size)
    if (style.iconShadow && style.iconMode != IconMode.GLYPH) m = m.shadow(8.dp, shape, ambientColor = Color.Black.copy(alpha = 0.25f), spotColor = Color.Black.copy(alpha = 0.35f))
    if (style.iconGlow) m = m.shadow(14.dp, shape, ambientColor = glyph, spotColor = glyph)

    when (style.iconMode) {
        IconMode.ORIGINAL -> {
            val app = item.app
            if (app == null) {
                val c = fakeColors[item.glyph] ?: style.tileColors.first().toColor()
                val fg = if (c.luminance() > 0.7f) Color(0xFFFF3B30) else Color.White
                Box(m.clip(shape).background(Brush4(c)), contentAlignment = Alignment.Center) {
                    GlyphContent(item, fg, size, font)
                }
            } else if (app.adaptive) {
                Image(app.icon, null, m.clip(shape))
            } else {
                Box(m.clip(shape).background(Color.White), contentAlignment = Alignment.Center) {
                    Image(app.icon, null, Modifier.size(size * 0.82f))
                }
            }
        }
        IconMode.PIXEL -> {
            val app = item.app
            val acc = style.accent.toColor()
            Box(m.background(tile).border(2.dp, acc.copy(alpha = 0.9f), RectangleShape).scale(1f), contentAlignment = Alignment.Center) {
                if (app != null) {
                    val small = remember(app.key) {
                        pixelCache.getOrPut(app.key) {
                            Bitmap.createScaledBitmap(app.icon.asAndroidBitmap(), 18, 18, false).asImageBitmap()
                        }
                    }
                    Image(
                        BitmapPainter(small, IntOffset.Zero, IntSize(18, 18), filterQuality = FilterQuality.None),
                        null, Modifier.size(size * 0.86f),
                    )
                } else {
                    val c = fakeColors[item.glyph] ?: acc
                    Box(Modifier.size(size * 0.7f).background(c), contentAlignment = Alignment.Center) {
                        GlyphContent(item, if (c.luminance() > 0.6f) Color(0xFF201845) else Color.White, size * 1.2f, font)
                    }
                }
            }
        }
        IconMode.TILE -> Box(
            m.clip(shape).background(tile)
                .background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.10f), Color.Transparent))),
            contentAlignment = Alignment.Center,
        ) {
            GlyphContent(item, glyph, size, font)
        }
        IconMode.OUTLINE -> Box(
            m.clip(shape).background(tile.copy(alpha = 0.55f)).border(1.6.dp, glyph, shape),
            contentAlignment = Alignment.Center,
        ) { GlyphContent(item, glyph, size, font) }
        IconMode.GLYPH -> Box(Modifier.size(size), contentAlignment = Alignment.Center) {
            GlyphContent(item, glyph, size * 1.15f, font)
        }
        IconMode.GLASS -> Box(
            m.clip(shape)
                .background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(tile.copy(alpha = 0.24f), tile.copy(alpha = 0.10f))))
                .border(1.dp, androidx.compose.ui.graphics.Brush.verticalGradient(listOf(tile.copy(alpha = 0.6f), tile.copy(alpha = 0.15f))), shape),
            contentAlignment = Alignment.Center,
        ) { GlyphContent(item, glyph, size, font) }
    }
}

private fun Color.luminance(): Float = 0.299f * red + 0.587f * green + 0.114f * blue

private fun Brush4(c: Color) = androidx.compose.ui.graphics.Brush.verticalGradient(
    listOf(androidx.compose.ui.graphics.lerp(c, Color.White, 0.18f), c)
)

@Suppress("unused")
private val unusedArr = Arrangement.Center
@Suppress("unused")
private fun fill() = Modifier.fillMaxSize()
