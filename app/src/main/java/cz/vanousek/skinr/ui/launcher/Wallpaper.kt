package cz.vanousek.skinr.ui.launcher

import android.graphics.BitmapFactory
import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import cz.vanousek.skinr.data.SkinStyle
import cz.vanousek.skinr.data.WallArt
import cz.vanousek.skinr.data.WallpaperKind
import cz.vanousek.skinr.data.bg
import cz.vanousek.skinr.data.toColor
import java.io.File
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private val imageCache = HashMap<String, ImageBitmap?>()

/** Načte tapetu ze souboru nebo z assets („asset:walls/x.webp“). [sample] zmenší obrázek (náhledy). */
fun loadWallImage(path: String, sample: Int = 1): ImageBitmap? = synchronized(imageCache) {
    imageCache.getOrPut("$path@$sample") {
        runCatching {
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            if (path.startsWith("asset:")) {
                cz.vanousek.skinr.data.SkinrStore.appContext.assets.open(path.removePrefix("asset:")).use {
                    BitmapFactory.decodeStream(it, null, opts)
                }?.asImageBitmap()
            } else {
                val f = File(path)
                if (!f.exists()) null else BitmapFactory.decodeFile(f.absolutePath, opts)?.asImageBitmap()
            }
        }.getOrNull()
    }
}

fun forgetWallImage(path: String) { synchronized(imageCache) { imageCache.keys.filter { it.startsWith(path) }.forEach { imageCache.remove(it) } } }

/**
 * Tapeta plochy. [preview] = v náhledech (galerie, editor) – systémová tapeta se nahradí přechodem.
 */
@Composable
fun SkinWallpaper(style: SkinStyle, modifier: Modifier = Modifier, preview: Boolean = false) {
    val cols = style.wallColors.map { it.toColor() }.ifEmpty { listOf(style.bg) }
    val blur = if (Build.VERSION.SDK_INT >= 31 && style.wallBlur > 0f && style.wallpaper != WallpaperKind.SYSTEM) style.wallBlur else 0f
    Box(modifier.fillMaxSize()) {
        val inner = if (blur > 0f) Modifier.fillMaxSize().blur((blur * (if (preview) 0.3f else 1f)).dp) else Modifier.fillMaxSize()
        when (style.wallpaper) {
            WallpaperKind.SOLID -> Box(inner.background(style.bg))
            WallpaperKind.GRADIENT -> Box(inner.background(Brush.verticalGradient(cols)))
            WallpaperKind.SYSTEM -> if (preview) {
                Box(inner.background(Brush.linearGradient(listOf(Color(0xFF3A3F4B), Color(0xFF15171C)))))
            }
            WallpaperKind.IMAGE -> {
                val img = remember(style.imagePath, preview) { style.imagePath?.let { loadWallImage(it, if (preview) 4 else 1) } }
                if (img != null) Image(img, null, inner, contentScale = ContentScale.Crop)
                else Box(inner.background(Brush.verticalGradient(cols)))
            }
            WallpaperKind.ART -> {
                val c4 = List(4) { cols.getOrElse(it) { cols.last() } }
                Canvas(inner) { drawArt(style.art, c4) }
            }
        }
        if (style.wallDim > 0f) Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = style.wallDim.coerceIn(0f, 0.9f))))
    }
}

fun DrawScope.drawArt(art: WallArt, c: List<Color>) {
    when (art) {
        WallArt.PROUD -> artProud(c)
        WallArt.IOS -> artWaves(c)
        WallArt.DARK -> artDark(c)
        WallArt.AMOLED -> drawRect(c[0])
        WallArt.MATERIAL -> artMountains(c)
        WallArt.MINIMAL -> artPaper(c)
        WallArt.NEON -> artSynth(c)
        WallArt.PASTEL -> artFlowers(c)
        WallArt.RETRO -> artPixelSunset(c)
        WallArt.GLASS -> artGlass(c)
    }
}

private fun DrawScope.artProud(c: List<Color>) {
    drawRect(c[0])
    val w = size.width; val h = size.height
    // jemná záře
    drawCircle(Brush.radialGradient(listOf(c[2].copy(alpha = 0.18f), Color.Transparent), center = Offset(w * 0.8f, h * 0.45f), radius = w * 0.9f), radius = w * 0.9f, center = Offset(w * 0.8f, h * 0.45f))
    val lines = 46
    for (i in 0 until lines) {
        val t = i / (lines - 1f)
        val p = Path()
        val y0 = h * (0.28f + 0.1f * t)
        p.moveTo(w * 1.1f, y0)
        p.cubicTo(w * 0.2f, h * (0.22f + 0.2f * t), w * (-0.2f + 0.5f * t), h * (0.78f - 0.1f * t), w * 0.55f, h * (0.62f + 0.05f * t))
        p.cubicTo(w * 0.9f, h * (0.56f + 0.08f * t), w * 1.1f, h * (0.9f - 0.15f * t), w * (0.2f + 0.3f * t), h * 1.05f)
        val a = 0.15f + 0.6f * sin(t * PI).toFloat()
        drawPath(p, lerp(c[2], c[3], t * 0.25f).copy(alpha = a * 0.55f), style = Stroke(width = 1.1f.dp.toPx() * (0.6f + t)))
    }
}

private fun DrawScope.artWaves(c: List<Color>) {
    val w = size.width; val h = size.height
    drawRect(Brush.verticalGradient(listOf(c[1], c[0]), 0f, h * 0.55f))
    drawRect(Brush.verticalGradient(listOf(c[0], lerp(c[0], Color.Black, 0.35f)), h * 0.55f, h), topLeft = Offset(0f, h * 0.55f), size = Size(w, h * 0.45f))
    val waves = listOf(
        Triple(0.30f, lerp(c[1], c[3], 0.55f), 0.55f),
        Triple(0.42f, c[2], 0.95f),
        Triple(0.50f, lerp(c[2], Color(0xFFFFB04A), 0.5f), 0.8f),
        Triple(0.58f, c[0], 0.95f),
        Triple(0.66f, lerp(c[0], c[1], 0.35f), 0.9f),
    )
    waves.forEachIndexed { i, (yy, col, a) ->
        val p = Path()
        val y = h * yy
        p.moveTo(0f, y + h * 0.06f)
        p.cubicTo(w * 0.3f, y - h * (0.08f + i * 0.01f), w * 0.6f, y + h * 0.1f, w, y - h * 0.04f)
        p.lineTo(w, h); p.lineTo(0f, h); p.close()
        drawPath(p, Brush.verticalGradient(listOf(lerp(col, Color.White, 0.18f), col), y - h * 0.08f, y + h * 0.2f), alpha = a)
    }
}

private fun DrawScope.artDark(c: List<Color>) {
    val w = size.width; val h = size.height
    drawRect(Brush.verticalGradient(listOf(c[0], c[1], c[0])))
    for (i in 0 until 60) {
        val t = i / 59f
        val p = Path()
        val y = h * (0.42f + 0.18f * t)
        p.moveTo(-10f, y)
        p.cubicTo(w * 0.35f, y - h * 0.12f, w * 0.65f, y + h * 0.1f, w + 10f, y - h * 0.06f * t)
        drawPath(p, c[3].copy(alpha = 0.05f + 0.05f * sin(t * PI).toFloat()), style = Stroke(1f))
    }
}

private fun DrawScope.artMountains(c: List<Color>) {
    val w = size.width; val h = size.height
    val dark = c[0]; val sky = c[1]; val sun = c[2]; val light = c[3]
    drawRect(Brush.verticalGradient(listOf(lerp(sky, light, 0.3f), sky)))
    drawCircle(sun, radius = w * 0.28f, center = Offset(w * 0.5f, h * 0.55f))
    // ptáci
    val rnd = Random(7)
    repeat(6) {
        val x = w * (0.25f + rnd.nextFloat() * 0.55f); val y = h * (0.32f + rnd.nextFloat() * 0.14f); val s = w * 0.025f
        val p = Path(); p.moveTo(x - s, y); p.quadraticTo(x - s / 2, y - s * 0.6f, x, y); p.quadraticTo(x + s / 2, y - s * 0.6f, x + s, y)
        drawPath(p, dark, style = Stroke(2f))
    }
    fun ridge(base: Float, amp: Float, col: Color, seed: Int, peaks: Int) {
        val r = Random(seed)
        val p = Path(); p.moveTo(0f, h)
        p.lineTo(0f, h * base)
        for (i in 1..peaks) {
            val x = w * i / peaks
            val y = h * (base - amp * (0.4f + r.nextFloat() * 0.6f) * if (i % 2 == 1) 1f else 0.3f)
            p.lineTo(x, y)
        }
        p.lineTo(w, h); p.close()
        drawPath(p, col)
    }
    ridge(0.62f, 0.12f, lerp(sky, dark, 0.35f), 3, 6)
    ridge(0.70f, 0.08f, lerp(sky, dark, 0.6f), 5, 8)
    // stromy
    val r = Random(11)
    for (row in 0..2) {
        val baseY = h * (0.74f + row * 0.07f)
        val col = lerp(dark, Color.Black, row * 0.15f)
        var x = -w * 0.05f
        while (x < w * 1.05f) {
            val tw = w * (0.05f + r.nextFloat() * 0.04f); val th = tw * (2.2f + r.nextFloat())
            val p = Path(); p.moveTo(x, baseY); p.lineTo(x + tw / 2, baseY - th); p.lineTo(x + tw, baseY); p.close()
            drawPath(p, col)
            x += tw * 0.7f
        }
        drawRect(col, topLeft = Offset(0f, baseY), size = Size(w, h - baseY))
    }
}

private fun DrawScope.artPaper(c: List<Color>) {
    drawRect(c[0])
    val r = Random(3)
    repeat(400) {
        drawCircle(c[1].copy(alpha = 0.025f), radius = 1.2f, center = Offset(r.nextFloat() * size.width, r.nextFloat() * size.height))
    }
}

private fun DrawScope.artSynth(c: List<Color>) {
    val w = size.width; val h = size.height
    val navy = c[0]; val cyan = c[1]; val pink = c[2]
    drawRect(Brush.verticalGradient(listOf(navy, lerp(navy, pink, 0.25f), navy), 0f, h * 0.62f))
    val sunC = Offset(w * 0.5f, h * 0.46f); val sr = w * 0.24f
    drawCircle(Brush.radialGradient(listOf(pink.copy(alpha = 0.45f), Color.Transparent), sunC, sr * 2.2f), sr * 2.2f, sunC)
    drawCircle(Brush.verticalGradient(listOf(lerp(pink, Color(0xFFFFC36B), 0.35f), pink), sunC.y - sr, sunC.y + sr), sr, sunC)
    for (i in 0 until 5) {
        val y = sunC.y + sr * (0.15f + i * 0.18f)
        drawRect(navy, topLeft = Offset(sunC.x - sr, y), size = Size(sr * 2, sr * 0.04f * (i + 1)))
    }
    // město
    val r = Random(21)
    var x = 0f
    val horizon = h * 0.6f
    while (x < w) {
        val bw = w * (0.04f + r.nextFloat() * 0.06f); val bh = h * (0.05f + r.nextFloat() * 0.18f)
        drawRect(lerp(navy, Color.Black, 0.3f), topLeft = Offset(x, horizon - bh), size = Size(bw, bh))
        repeat(4) {
            drawRect((if (r.nextBoolean()) cyan else pink).copy(alpha = 0.7f), topLeft = Offset(x + r.nextFloat() * bw * 0.8f, horizon - r.nextFloat() * bh), size = Size(2.5f, 2.5f))
        }
        x += bw + 2f
    }
    drawRect(Brush.verticalGradient(listOf(lerp(navy, pink, 0.2f), navy), horizon, h), topLeft = Offset(0f, horizon), size = Size(w, h - horizon))
    // odraz
    for (i in 0 until 14) {
        val y = horizon + (h - horizon) * (i / 14f)
        drawRect(pink.copy(alpha = 0.25f * (1 - i / 14f)), topLeft = Offset(sunC.x - sr * (0.8f - i * 0.03f), y), size = Size(sr * 2 * (0.8f - i * 0.03f), 2f))
    }
    // mřížka
    for (i in -10..10) {
        drawLine(cyan.copy(alpha = 0.18f), Offset(w / 2 + i * w * 0.02f, horizon), Offset(w / 2 + i * w * 0.18f, h), 1f)
    }
}

private fun DrawScope.artFlowers(c: List<Color>) {
    val w = size.width; val h = size.height
    drawRect(Brush.verticalGradient(listOf(c[0], lerp(c[0], c[2], 0.6f))))
    fun flower(cx: Float, cy: Float, r: Float, petal: Color, center: Color, n: Int, rot: Float) {
        for (i in 0 until n) {
            val a = rot + i * 2 * PI.toFloat() / n
            val pc = Offset(cx + cos(a) * r * 0.6f, cy + sin(a) * r * 0.6f)
            drawCircle(Brush.radialGradient(listOf(lerp(petal, Color.White, 0.45f), petal), pc, r * 0.6f), r * 0.55f, pc)
        }
        drawCircle(Brush.radialGradient(listOf(lerp(center, Color.White, 0.4f), center), Offset(cx, cy), r * 0.35f), r * 0.32f, Offset(cx, cy))
    }
    drawCircle(lerp(c[2], Color.White, 0.2f), w * 0.45f, Offset(w * 1.0f, h * 0.85f))
    flower(w * 0.25f, h * 0.55f, w * 0.42f, c[1], lerp(c[1], Color(0xFFFF9A3C), 0.5f), 6, 0.3f)
    flower(w * 0.92f, h * 0.38f, w * 0.18f, Color.White, c[1], 5, 0.8f)
    flower(w * 0.8f, h * 0.9f, w * 0.3f, lerp(c[0], Color(0xFFFF7FB5), 0.4f), c[1], 6, 0.1f)
    drawCircle(lerp(Color(0xFF8BC36A), c[0], 0.3f), w * 0.13f, Offset(w * 0.72f, h * 0.52f))
}

private fun DrawScope.artPixelSunset(c: List<Color>) {
    val w = size.width; val h = size.height
    val px = w / 60f
    val bands = listOf(c[0], lerp(c[0], c[1], 0.35f), lerp(c[0], c[1], 0.7f), c[1], lerp(c[1], c[2], 0.5f), c[2])
    val skyH = h * 0.62f
    bands.forEachIndexed { i, col ->
        val y0 = (skyH * i / bands.size / px).toInt() * px
        drawRect(col, topLeft = Offset(0f, y0), size = Size(w, skyH / bands.size + px))
    }
    // slunce z pixelů
    val cx = w * 0.5f; val cy = skyH * 0.86f; val r = w * 0.2f
    var y = cy - r
    while (y < cy + r) {
        var x = cx - r
        while (x < cx + r) {
            if ((x - cx) * (x - cx) + (y - cy) * (y - cy) < r * r) drawRect(lerp(c[2], c[3], 0.2f), Offset(x, y), Size(px, px))
            x += px
        }
        y += px
    }
    // mraky
    val rnd = Random(5)
    repeat(9) {
        val cw = (6 + rnd.nextInt(14)) * px; val cyy = (rnd.nextFloat() * skyH * 0.7f / px).toInt() * px
        val cxx = (rnd.nextFloat() * w / px).toInt() * px
        drawRect(lerp(c[1], c[3], 0.25f), Offset(cxx, cyy), Size(cw, px * 2))
        drawRect(lerp(c[1], c[3], 0.4f), Offset(cxx + px * 2, cyy - px), Size(cw - px * 4, px))
    }
    // hory a zem
    var x = 0f
    while (x < w) {
        val t = x / w
        val mh = (((sin(t * 9f) * 0.5f + 0.5f) * 0.12f + 0.04f) * h / px).toInt() * px
        drawRect(lerp(c[0], Color.Black, 0.2f), Offset(x, skyH - mh), Size(px, mh + px))
        x += px
    }
    drawRect(lerp(c[0], Color.Black, 0.35f), Offset(0f, skyH), Size(w, h - skyH))
    for (i in 0 until 10) {
        val yy = skyH + px * (2 + i * 3)
        drawRect(c[1].copy(alpha = 0.35f - i * 0.03f), Offset(cx - r + i * px, yy), Size((r - i * px) * 2, px))
    }
}

private fun DrawScope.artGlass(c: List<Color>) {
    val w = size.width; val h = size.height
    drawRect(Brush.verticalGradient(listOf(c[0], lerp(c[0], c[1], 0.4f), c[0])))
    fun blob(x: Float, y: Float, r: Float, col: Color) =
        drawCircle(Brush.radialGradient(listOf(col.copy(alpha = 0.85f), col.copy(alpha = 0f)), Offset(x, y), r), r, Offset(x, y))
    blob(w * 0.2f, h * 0.35f, w * 0.7f, c[1])
    blob(w * 0.85f, h * 0.55f, w * 0.6f, c[2])
    blob(w * 0.4f, h * 0.8f, w * 0.65f, lerp(c[1], c[2], 0.5f))
    for (i in 0 until 30) {
        val t = i / 29f
        val p = Path()
        p.moveTo(-20f, h * (0.45f + t * 0.25f))
        p.cubicTo(w * 0.4f, h * (0.25f + t * 0.2f), w * 0.6f, h * (0.85f - t * 0.1f), w + 20f, h * (0.5f + t * 0.1f))
        drawPath(p, c[3].copy(alpha = 0.06f), style = Stroke(1.2f))
    }
}
