package cz.vanousek.skinr.ui.launcher

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cz.vanousek.skinr.data.IconMode
import cz.vanousek.skinr.data.SkinStyle
import cz.vanousek.skinr.data.acc
import cz.vanousek.skinr.data.txt
import cz.vanousek.skinr.ui.theme.SkinrSymbols
import cz.vanousek.skinr.ui.theme.family
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val csLoc = Locale("cs", "CZ")
private fun fmt(p: String, now: Long) = SimpleDateFormat(p, csLoc).format(Date(now))
private fun shortDate(now: Long) = fmt("EEE d. MMMM", now).replaceFirstChar { it.titlecase(csLoc) }

/** iOS: dvojice čtvercových widgetů (Baterie + Kalendář) s popisky pod nimi. */
@Composable
fun IosWidgets(style: SkinStyle, now: Long, battery: Int) {
    val glass = style.iconMode == IconMode.GLASS
    val font = style.font.family()
    val shape = RoundedCornerShape(23.dp)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.fillMaxWidth().aspectRatio(140f / 145f)) {
                if (glass) Backdrop(style, shape, Color(0xFFE7F2FF).copy(alpha = 0.18f), Modifier.matchParentSize())
                else Box(Modifier.matchParentSize().clip(shape).background(Brush.verticalGradient(listOf(Color(0xFF3F8CFF), Color(0xFF1F5BD6)))))
                Column(Modifier.fillMaxSize().padding(14.dp)) {
                    Text("iPhone", style = TextStyle(fontFamily = font, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.White))
                    Text("$battery %", style = TextStyle(fontFamily = font, fontSize = 37.sp, fontWeight = FontWeight(450), color = Color.White, letterSpacing = (-1).sp))
                    Spacer(Modifier.weight(1f))
                    Box(Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)).background(Color.White.copy(alpha = 0.3f))) {
                        Box(Modifier.fillMaxWidth(battery / 100f).height(8.dp).clip(RoundedCornerShape(4.dp)).background(if (battery <= 20) Color(0xFFFF453A) else Color(0xFF34C759)))
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(if (battery >= 80) "Skoro nabito" else "Zbývá baterie", style = TextStyle(fontFamily = font, fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f)))
                }
            }
            Spacer(Modifier.height(5.dp))
            Text("Baterie", style = TextStyle(fontFamily = font, fontSize = 11.5.sp, fontWeight = FontWeight.Medium, color = Color.White))
        }
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.fillMaxWidth().aspectRatio(140f / 145f)) {
                if (glass) Backdrop(style, shape, Color(0xFFE7F2FF).copy(alpha = 0.18f), Modifier.matchParentSize())
                else Box(Modifier.matchParentSize().clip(shape).background(Color.White))
                val ink = if (glass) Color.White else Color(0xFF1C1C1E)
                Column(Modifier.fillMaxSize().padding(14.dp)) {
                    Text(fmt("EEEE", now).uppercase(csLoc), style = TextStyle(fontFamily = font, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (glass) Color.White else Color(0xFFFF3B30)))
                    Text(fmt("d", now), style = TextStyle(fontFamily = font, fontSize = 32.sp, fontWeight = FontWeight(450), color = ink))
                    Spacer(Modifier.weight(1f))
                    Box(Modifier.width(3.dp).height(26.dp).clip(RoundedCornerShape(2.dp)).background(Color(0xFFFF9F0A)))
                    Spacer(Modifier.height(4.dp))
                    Text("Žádné další události", style = TextStyle(fontFamily = font, fontSize = 11.sp, color = ink.copy(alpha = 0.6f)))
                }
            }
            Spacer(Modifier.height(5.dp))
            Text("Kalendář", style = TextStyle(fontFamily = font, fontSize = 11.5.sp, fontWeight = FontWeight.Medium, color = Color.White))
        }
    }
}

/** Pixel: „Stručný přehled“ – datum a baterie vlevo nahoře. */
@Composable
fun GlanceWidget(style: SkinStyle, now: Long, battery: Int) {
    val font = style.font.family()
    Column {
        Text(shortDate(now), style = TextStyle(fontFamily = font, fontSize = 19.sp, fontWeight = FontWeight.SemiBold, color = style.txt))
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            BatteryGlyph(style.txt, battery)
            Spacer(Modifier.width(6.dp))
            Text("$battery %", style = TextStyle(fontFamily = font, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = style.txt))
        }
    }
}

/** One UI: dlaždice s baterií + kapsle „Denní přehled“. */
@Composable
fun OneUiWidget(style: SkinStyle, now: Long, battery: Int) {
    val font = style.font.family()
    Column {
        Spacer(Modifier.height(90.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
            Box(Modifier.weight(1f).height(110.dp)) {
                Backdrop(style, RoundedCornerShape(24.dp), Color(0xFF13213A).copy(alpha = 0.45f), Modifier.matchParentSize())
                Column(Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BatteryGlyph(Color.White, battery)
                        Spacer(Modifier.width(6.dp))
                        Text("$battery %", style = TextStyle(fontFamily = font, fontSize = 34.sp, fontWeight = FontWeight.Medium, color = Color.White))
                    }
                    Spacer(Modifier.weight(1f))
                    Text("Baterie", style = TextStyle(fontFamily = font, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.White))
                    Text(shortDate(now), style = TextStyle(fontFamily = font, fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f)))
                }
            }
            Spacer(Modifier.width(13.dp))
            Box(
                Modifier.weight(1f).height(56.dp).clip(RoundedCornerShape(28.dp)).background(Color(0xFFE6E9FF).copy(alpha = 0.92f)),
                contentAlignment = Alignment.Center,
            ) {
                Text("✦  Denní přehled", style = TextStyle(fontFamily = font, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF2B3A67)))
            }
        }
    }
}

/** HyperOS: velké hodiny vlevo, datum, baterie vpravo. */
@Composable
fun HyperWidget(style: SkinStyle, now: Long, battery: Int) {
    val font = style.font.family()
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Column(Modifier.weight(1f)) {
            Text(timeText(now), style = TextStyle(fontFamily = font, fontSize = style.clockSize.sp, fontWeight = FontWeight.Normal, color = style.txt, letterSpacing = (-2).sp))
            Text(fmt("EEEE d. MMMM", now).replaceFirstChar { it.titlecase(csLoc) }, style = TextStyle(fontFamily = font, fontSize = 12.sp, color = style.txt.copy(alpha = 0.8f)))
        }
        Column(horizontalAlignment = Alignment.End, modifier = Modifier.padding(top = 10.dp)) {
            BatteryGlyph(style.txt, battery)
            Text("$battery %", style = TextStyle(fontFamily = font, fontSize = 11.sp, color = style.txt.copy(alpha = 0.8f)))
        }
    }
}

/** OxygenOS: hodiny s červenou první jedničkou. */
@Composable
fun OxygenWidget(style: SkinStyle, now: Long, battery: Int) {
    val font = style.font.family()
    val t = timeText(now)
    val red = style.acc
    val idx = t.substringBefore(':').indexOf('1')
    Column {
        Text(
            buildAnnotatedString {
                t.forEachIndexed { i, ch ->
                    if (i == idx) withStyle(SpanStyle(color = red)) { append(ch) } else append(ch)
                }
            },
            style = TextStyle(fontFamily = font, fontSize = style.clockSize.sp, fontWeight = FontWeight.Normal, color = style.txt, letterSpacing = (-1.8).sp),
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(shortDate(now), style = TextStyle(fontFamily = font, fontSize = 12.sp, color = style.txt))
            Spacer(Modifier.width(8.dp))
            BatteryGlyph(style.txt, battery)
            Spacer(Modifier.width(4.dp))
            Text("$battery %", style = TextStyle(fontFamily = font, fontSize = 12.sp, color = style.txt))
        }
    }
}

// ---------- Nothing: tečkové hodiny ----------

private val dotFont: Map<Char, List<String>> = mapOf(
    '0' to listOf("01110", "10001", "10011", "10101", "11001", "10001", "01110"),
    '1' to listOf("00100", "01100", "00100", "00100", "00100", "00100", "01110"),
    '2' to listOf("01110", "10001", "00001", "00010", "00100", "01000", "11111"),
    '3' to listOf("11110", "00001", "00001", "01110", "00001", "00001", "11110"),
    '4' to listOf("00010", "00110", "01010", "10010", "11111", "00010", "00010"),
    '5' to listOf("11111", "10000", "11110", "00001", "00001", "10001", "01110"),
    '6' to listOf("00110", "01000", "10000", "11110", "10001", "10001", "01110"),
    '7' to listOf("11111", "00001", "00010", "00100", "01000", "01000", "01000"),
    '8' to listOf("01110", "10001", "10001", "01110", "10001", "10001", "01110"),
    '9' to listOf("01110", "10001", "10001", "01111", "00001", "00010", "01100"),
    ':' to listOf("0", "0", "1", "0", "1", "0", "0"),
)

@Composable
fun DotMatrixText(text: String, color: Color, modifier: Modifier) {
    Canvas(modifier) {
        val cols = text.sumOf { (dotFont[it]?.first()?.length ?: 3) + 1 } - 1
        val cell = minOf(size.width / cols, size.height / 7f)
        val r = cell * 0.36f
        var x0 = (size.width - cols * cell) / 2f
        val y0 = (size.height - 7 * cell) / 2f
        for (ch in text) {
            val g = dotFont[ch] ?: continue
            for (row in 0 until 7) for (col in g[row].indices) {
                if (g[row][col] == '1') drawCircle(color, r, Offset(x0 + (col + 0.5f) * cell, y0 + (row + 0.5f) * cell))
            }
            x0 += (g.first().length + 1) * cell
        }
    }
}

@Composable
fun NothingWidget(style: SkinStyle, now: Long, battery: Int) {
    val font = style.font.family()
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
        Box(Modifier.weight(1f).aspectRatio(148f / 145f).clip(RoundedCornerShape(30.dp)).background(Color(0xFF1B1B1B))) {
            Column(Modifier.fillMaxSize().padding(14.dp)) {
                Text(fmt("EEE d MMM", now).uppercase(csLoc), style = TextStyle(fontFamily = font, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.8f), letterSpacing = 1.sp))
                Spacer(Modifier.weight(1f))
                DotMatrixText(timeText(now), Color.White, Modifier.fillMaxWidth().height(40.dp))
                Spacer(Modifier.weight(1f))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(6.dp).clip(CircleShape).background(style.acc))
                    Spacer(Modifier.width(5.dp))
                    Text(fmt("d. MMMM", now), style = TextStyle(fontFamily = font, fontSize = 10.sp, color = Color.White.copy(alpha = 0.8f)))
                }
            }
        }
        Box(Modifier.weight(1f).aspectRatio(148f / 145f).clip(RoundedCornerShape(30.dp)).background(Color(0xFFE4E4E2))) {
            Column(Modifier.fillMaxSize().padding(14.dp)) {
                Text("Baterie", style = TextStyle(fontFamily = font, fontSize = 11.sp, color = Color(0xFF555555)))
                Spacer(Modifier.weight(1f))
                DotMatrixText("$battery".padStart(2, '0'), Color(0xFF111111), Modifier.fillMaxWidth().height(34.dp))
                Spacer(Modifier.weight(1f))
                Text("procent", style = TextStyle(fontFamily = font, fontSize = 10.sp, color = Color(0xFF555555), textAlign = TextAlign.End), modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Suppress("unused")
private fun keep() = SkinrSymbols.has(null)
