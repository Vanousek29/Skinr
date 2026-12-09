package cz.vanousek.skinr.ui.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp

private fun Color.toHsv(): FloatArray {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(toArgb(), hsv)
    return hsv
}

private fun hsvColor(h: Float, s: Float, v: Float) = Color(android.graphics.Color.HSVToColor(floatArrayOf(h, s, v)))

/** Výběr barvy: čtverec sytost/jas + duhový posuvník odstínu. */
@Composable
fun ColorPicker(color: Color, onChange: (Color) -> Unit) {
    var h by remember { mutableFloatStateOf(color.toHsv()[0]) }
    var s by remember { mutableFloatStateOf(color.toHsv()[1]) }
    var v by remember { mutableFloatStateOf(color.toHsv()[2]) }
    LaunchedEffect(color) {
        val hsv = color.toHsv()
        if (hsvColor(h, s, v).toArgb() != color.toArgb()) { h = hsv[0]; s = hsv[1]; v = hsv[2] }
    }
    fun emit() = onChange(hsvColor(h, s, v))

    Column(Modifier.fillMaxWidth()) {
        Canvas(
            Modifier.fillMaxWidth().height(130.dp).clip(RoundedCornerShape(16.dp))
                .pointerInput(Unit) {
                    fun set(o: Offset) {
                        s = (o.x / size.width).coerceIn(0f, 1f); v = 1f - (o.y / size.height).coerceIn(0f, 1f); emit()
                    }
                    detectTapGestures { set(it) }
                }
                .pointerInput(Unit) {
                    detectDragGestures { change, _ ->
                        s = (change.position.x / size.width).coerceIn(0f, 1f)
                        v = 1f - (change.position.y / size.height).coerceIn(0f, 1f)
                        emit()
                    }
                }
        ) {
            drawRect(Brush.horizontalGradient(listOf(Color.White, hsvColor(h, 1f, 1f))))
            drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color.Black)))
            val p = Offset(s * size.width, (1 - v) * size.height)
            drawCircle(Color.White, 11.dp.toPx(), p, style = Stroke(3.dp.toPx()))
            drawCircle(hsvColor(h, s, v), 8.dp.toPx(), p)
        }
        Spacer(Modifier.height(16.dp))
        val rainbow = remember { (0..6).map { hsvColor(it * 60f, 1f, 1f) } }
        Canvas(
            Modifier.fillMaxWidth().height(26.dp)
                .pointerInput(Unit) {
                    detectTapGestures { h = (it.x / size.width * 360f).coerceIn(0f, 359.9f); emit() }
                }
                .pointerInput(Unit) {
                    detectDragGestures { change, _ -> h = (change.position.x / size.width * 360f).coerceIn(0f, 359.9f); emit() }
                }
        ) {
            val top = size.height / 2 - 5.dp.toPx()
            drawRoundRect(Brush.horizontalGradient(rainbow), Offset(0f, top), androidx.compose.ui.geometry.Size(size.width, 10.dp.toPx()), CornerRadius(5.dp.toPx()))
            val x = h / 360f * size.width
            drawCircle(Color.White, 11.dp.toPx(), Offset(x, size.height / 2))
            drawCircle(hsvColor(h, 1f, 1f), 8.dp.toPx(), Offset(x, size.height / 2))
        }
    }
}
