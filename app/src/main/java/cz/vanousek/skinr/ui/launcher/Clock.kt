package cz.vanousek.skinr.ui.launcher

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cz.vanousek.skinr.data.ClockStyle
import cz.vanousek.skinr.data.SkinFont
import cz.vanousek.skinr.data.SkinStyle
import cz.vanousek.skinr.data.acc
import cz.vanousek.skinr.data.bg
import cz.vanousek.skinr.data.toColor
import cz.vanousek.skinr.data.txt
import cz.vanousek.skinr.ui.theme.SkinrIcons
import cz.vanousek.skinr.ui.theme.family
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val cs = Locale("cs", "CZ")

fun timeText(now: Long): String = SimpleDateFormat("HH:mm", cs).format(Date(now))
fun dateText(now: Long): String = SimpleDateFormat("EEEE d. MMMM", cs).format(Date(now)).replaceFirstChar { it.titlecase(cs) }

@Composable
private fun InfoPill(style: SkinStyle, battery: Int, bg: Color, fg: Color, vertical: Boolean = false) {
    Box(
        Modifier.background(bg, RoundedCornerShape(50)).padding(horizontal = if (vertical) 7.dp else 10.dp, vertical = if (vertical) 9.dp else 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (vertical) Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(SkinrIcons["slunce"], null, Modifier.size(14.dp), tint = fg)
            Text("$battery", style = TextStyle(fontFamily = style.font.family(), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = fg))
        } else Row(verticalAlignment = Alignment.CenterVertically) {
            BatteryGlyph(fg, battery)
            Spacer(Modifier.width(5.dp))
            Text("$battery %", style = TextStyle(fontFamily = style.font.family(), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = fg))
        }
    }
}

@Composable
fun BatteryGlyph(color: Color, level: Int) {
    Canvas(Modifier.size(width = 18.dp, height = 10.dp)) {
        val w = size.width; val h = size.height
        drawRoundRect(color, size = androidx.compose.ui.geometry.Size(w - 3f, h), cornerRadius = androidx.compose.ui.geometry.CornerRadius(3f), style = Stroke(1.6f))
        drawRect(color, topLeft = Offset(w - 2.5f, h * 0.3f), size = androidx.compose.ui.geometry.Size(2.5f, h * 0.4f))
        drawRect(color, topLeft = Offset(3f, 3f), size = androidx.compose.ui.geometry.Size((w - 9f) * level / 100f, h - 6f))
    }
}

@Composable
fun ClockWidget(style: SkinStyle, now: Long, battery: Int, modifier: Modifier = Modifier) {
    val font = style.font.family()
    val txt = style.txt
    val acc = style.acc
    val size = style.clockSize.sp
    val date = dateText(now)
    val time = timeText(now)
    val weightBig = when (style.font) {
        SkinFont.ROUNDED -> FontWeight.ExtraBold
        SkinFont.PIXEL, SkinFont.FUTURE -> FontWeight.Normal
        else -> FontWeight.Bold
    }
    val small = TextStyle(fontFamily = font, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = txt)

    when (style.clockStyle) {
        ClockStyle.HIDDEN -> Spacer(modifier.height(8.dp))
        ClockStyle.IOS_WIDGETS -> Box(modifier.fillMaxWidth()) { IosWidgets(style, now, battery) }
        ClockStyle.GLANCE -> Box(modifier.fillMaxWidth()) { GlanceWidget(style, now, battery) }
        ClockStyle.ONEUI -> Box(modifier.fillMaxWidth()) { OneUiWidget(style, now, battery) }
        ClockStyle.HYPER -> Box(modifier.fillMaxWidth()) { HyperWidget(style, now, battery) }
        ClockStyle.NOTHING -> Box(modifier.fillMaxWidth()) { NothingWidget(style, now, battery) }
        ClockStyle.OXYGEN -> Box(modifier.fillMaxWidth()) { OxygenWidget(style, now, battery) }
        ClockStyle.BIG -> Column(modifier.fillMaxWidth()) {
            if (style.showWeekStrip) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (style.showDate) Text(date, style = small.copy(color = txt.copy(alpha = 0.75f)))
                    if (style.showBattery) { Spacer(Modifier.width(8.dp)); BatteryGlyph(txt.copy(alpha = 0.75f), battery) }
                }
                Text(time, style = TextStyle(fontFamily = font, fontSize = size, fontWeight = FontWeight.Light, color = txt, lineHeight = size * 1.02f))
                WeekStrip(style, now)
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(time, style = TextStyle(fontFamily = font, fontSize = size, fontWeight = weightBig, color = txt, lineHeight = size * 1.02f, letterSpacing = (-0.03).sp * style.clockSize / 10))
                    if (style.showBattery) {
                        Spacer(Modifier.width(10.dp))
                        InfoPill(style, battery, acc, style.bg, vertical = true)
                    }
                }
                if (style.showDate) Text(date, style = small)
            }
        }
        ClockStyle.CENTER -> Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            val w = if (style.font == SkinFont.ROUNDED) FontWeight.ExtraBold else FontWeight.Light
            Text(time, style = TextStyle(fontFamily = font, fontSize = size, fontWeight = w, color = txt, textAlign = TextAlign.Center, lineHeight = size * 1.05f))
            Row(verticalAlignment = Alignment.CenterVertically, modifier = if (style.font == SkinFont.ROUNDED) Modifier.background(Color.White.copy(alpha = 0.6f), RoundedCornerShape(50)).padding(horizontal = 12.dp, vertical = 4.dp) else Modifier) {
                if (style.showDate) Text(date, style = small)
                if (style.showBattery) { Spacer(Modifier.width(8.dp)); BatteryGlyph(txt, battery); Spacer(Modifier.width(3.dp)); Text("$battery %", style = small) }
            }
        }
        ClockStyle.IOS -> Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            if (style.showDate) Text(date, style = small.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold))
            Text(time, style = TextStyle(fontFamily = font, fontSize = size, fontWeight = FontWeight.Bold, color = txt, lineHeight = size * 1.02f, letterSpacing = (-1).sp))
            if (style.showBattery) Row(verticalAlignment = Alignment.CenterVertically) { BatteryGlyph(txt, battery); Spacer(Modifier.width(5.dp)); Text("$battery %", style = small) }
        }
        ClockStyle.ANALOG -> Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            AnalogClock(style, now, Modifier.size((style.clockSize * 2.2f).dp))
            Spacer(Modifier.width(16.dp))
            Column {
                Text(time, style = TextStyle(fontFamily = font, fontSize = size, fontWeight = FontWeight.Bold, color = txt))
                if (style.showDate) Text(date, style = small)
                if (style.showBattery) { Spacer(Modifier.height(6.dp)); InfoPill(style, battery, acc, txt) }
            }
        }
        ClockStyle.NEON -> Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(contentAlignment = Alignment.Center) {
                Text(time, style = TextStyle(fontFamily = font, fontSize = size, fontWeight = FontWeight.Bold, color = acc.copy(alpha = 0.35f), shadow = Shadow(acc, blurRadius = 40f)))
                Text(time, style = TextStyle(fontFamily = font, fontSize = size, fontWeight = FontWeight.Bold, color = acc, drawStyle = Stroke(width = 4f)))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (style.showDate) Text(date, style = small)
                if (style.showBattery) { Spacer(Modifier.width(8.dp)); BatteryGlyph(txt, battery) }
            }
        }
        ClockStyle.PIXEL -> Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            val shadowC = style.wallColors.getOrNull(1)?.toColor() ?: Color.Black
            Text(time, style = TextStyle(fontFamily = font, fontSize = size, color = acc, shadow = Shadow(shadowC, Offset(8f, 8f), 0f)))
            if (style.showDate) Text(date.uppercase(), style = small.copy(fontSize = 11.sp, letterSpacing = 1.sp))
        }
        ClockStyle.GLASS -> Column(
            modifier.fillMaxWidth()
                .background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(28.dp))
                .border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(28.dp))
                .padding(vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(time, style = TextStyle(fontFamily = font, fontSize = size, fontWeight = FontWeight.SemiBold, color = txt, lineHeight = size * 1.05f))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (style.showDate) Text(date, style = small)
                if (style.showBattery) { Spacer(Modifier.width(8.dp)); BatteryGlyph(txt, battery) }
            }
        }
    }
}

@Composable
private fun WeekStrip(style: SkinStyle, now: Long) {
    val cal = Calendar.getInstance().apply { timeInMillis = now }
    val dow = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7 // Po = 0
    val letters = listOf("P", "Ú", "S", "Č", "P", "S", "N")
    Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        letters.forEachIndexed { i, l ->
            Box(
                Modifier.size(22.dp).background(if (i == dow) style.acc else Color.Transparent, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(l, style = TextStyle(fontFamily = style.font.family(), fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = if (i == dow) style.bg else style.txt.copy(alpha = 0.7f)))
            }
        }
    }
}

@Composable
fun AnalogClock(style: SkinStyle, now: Long, modifier: Modifier) {
    val cal = Calendar.getInstance().apply { timeInMillis = now }
    val h = cal.get(Calendar.HOUR) + cal.get(Calendar.MINUTE) / 60f
    val m = cal.get(Calendar.MINUTE)
    val face = style.wallColors.firstOrNull()?.toColor() ?: style.bg
    val acc = style.acc
    val tick = style.wallColors.getOrNull(3)?.toColor() ?: Color.White
    Canvas(modifier) {
        val r = size.minDimension / 2
        val c = center
        val p = Path()
        val bumps = 12
        for (i in 0..360) {
            val a = i * PI / 180
            val rr = r * (0.94f + 0.06f * cos(bumps * a).toFloat())
            val x = c.x + rr * cos(a).toFloat(); val y = c.y + rr * sin(a).toFloat()
            if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
        }
        p.close()
        drawPath(p, face)
        for (i in 0 until 12) {
            val a = i * PI / 6
            drawCircle(tick.copy(alpha = 0.7f), r * 0.035f, Offset(c.x + r * 0.78f * cos(a).toFloat(), c.y + r * 0.78f * sin(a).toFloat()))
        }
        fun hand(angleDeg: Float, len: Float, w: Float, col: Color) {
            val a = (angleDeg - 90) * PI / 180
            drawLine(col, c, Offset(c.x + len * cos(a).toFloat(), c.y + len * sin(a).toFloat()), w, StrokeCap.Round)
        }
        hand(h * 30f, r * 0.45f, r * 0.12f, acc)
        hand(m * 6f, r * 0.65f, r * 0.08f, tick)
        drawCircle(tick, r * 0.06f, c)
    }
}

@Suppress("unused")
private val unusedFamily: FontFamily = FontFamily.Default
