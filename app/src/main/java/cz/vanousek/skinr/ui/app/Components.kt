package cz.vanousek.skinr.ui.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import cz.vanousek.skinr.ui.theme.C
import cz.vanousek.skinr.ui.theme.SkinrIcons
import cz.vanousek.skinr.ui.theme.T

@Composable
fun PrimaryButton(text: String, modifier: Modifier = Modifier, icon: String? = null, trailing: String? = null, onClick: () -> Unit) {
    Row(
        modifier.height(54.dp).clip(RoundedCornerShape(27.dp)).background(C.primary).clickable(onClick = onClick).padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) { Icon(SkinrIcons[icon], null, Modifier.size(20.dp), tint = C.onPrimary); Spacer(Modifier.width(10.dp)) }
        Text(text, style = T.button.copy(color = C.onPrimary))
        if (trailing != null) { Spacer(Modifier.width(10.dp)); Icon(SkinrIcons[trailing], null, Modifier.size(20.dp), tint = C.onPrimary) }
    }
}

@Composable
fun SecondaryButton(text: String, modifier: Modifier = Modifier, icon: String? = null, onClick: () -> Unit) {
    Row(
        modifier.height(54.dp).clip(RoundedCornerShape(27.dp)).background(C.control).clickable(onClick = onClick).padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) { Icon(SkinrIcons[icon], null, Modifier.size(20.dp), tint = C.text); Spacer(Modifier.width(10.dp)) }
        Text(text, style = T.button.copy(color = C.text))
    }
}

@Composable
fun TextLink(text: String, modifier: Modifier = Modifier, color: Color = C.primary, onClick: () -> Unit) {
    Text(text, style = T.button.copy(color = color, fontSize = T.setting.fontSize), modifier = modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onClick).padding(8.dp))
}

@Composable
fun CircleIconButton(icon: String, modifier: Modifier = Modifier, bg: Color = C.control, tint: Color = C.text, size: Dp = 40.dp, onClick: () -> Unit) {
    Box(modifier.size(size).clip(CircleShape).background(bg).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        Icon(SkinrIcons[icon], null, Modifier.size(size * 0.5f), tint = tint)
    }
}

@Composable
fun TopBar(title: String?, onBack: (() -> Unit)?, actions: @Composable RowScope.() -> Unit = {}) {
    Row(Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        if (onBack != null) CircleIconButton("zpet", onClick = onBack) else Spacer(Modifier.size(40.dp))
        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
            if (title != null) Text(title, style = T.setting.copy(fontWeight = T.button.fontWeight, fontSize = T.button.fontSize), textAlign = TextAlign.Center)
        }
        Row(verticalAlignment = Alignment.CenterVertically, content = actions)
    }
}

@Composable
fun FilterChip(text: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.height(34.dp).clip(RoundedCornerShape(17.dp))
            .background(if (selected) C.primary else C.control)
            .clickable(onClick = onClick).padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = T.tab.copy(color = if (selected) C.onPrimary else C.text, fontSize = T.body.fontSize, fontWeight = T.setting.fontWeight))
    }
}

@Composable
fun <T> ChipRow(options: List<T>, selected: T, label: (T) -> String, onSelect: (T) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(horizontal = 20.dp)) {
        items(options) { o -> FilterChip(label(o), o == selected) { onSelect(o) } }
    }
}

@Composable
fun Card(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(modifier.fillMaxWidth().clip(RoundedCornerShape(21.dp)).background(C.surface).padding(vertical = 4.dp)) { content() }
}

@Composable
fun SwitchRow(text: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable { onChange(!checked) }.padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text, style = T.setting, modifier = Modifier.weight(1f))
        SkinSwitch(checked)
    }
}

@Composable
fun SkinSwitch(checked: Boolean) {
    Box(
        Modifier.width(43.dp).height(24.dp).clip(RoundedCornerShape(12.dp))
            .background(if (checked) C.primary else C.control)
            .border(1.dp, if (checked) C.primary else C.divider, RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            Modifier.offset(x = if (checked) 22.dp else 3.dp).size(17.dp).clip(CircleShape)
                .background(if (checked) C.onPrimary else C.secondary)
        )
    }
}

@Composable
fun SliderRow(text: String, value: Float, range: ClosedFloatingPointRange<Float>, valueText: String, steps: Int = 0, onChange: (Float) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text, style = T.setting, modifier = Modifier.weight(1f))
            Text(valueText, style = T.setting.copy(color = C.primary))
        }
        Slider(
            value = value, onValueChange = onChange, valueRange = range, steps = steps,
            colors = SliderDefaults.colors(thumbColor = C.primary, activeTrackColor = C.primary, inactiveTrackColor = C.control, activeTickColor = Color.Transparent, inactiveTickColor = Color.Transparent),
        )
    }
}

@Composable
fun Divider() {
    Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(1.dp).background(C.divider))
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier, action: String? = null, onAction: (() -> Unit)? = null) {
    Row(modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(text, style = T.setting.copy(fontWeight = T.button.fontWeight), modifier = Modifier.weight(1f))
        if (action != null && onAction != null) {
            Row(Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onAction).padding(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(action, style = T.tab.copy(color = C.primary, fontSize = T.body.fontSize))
                Icon(SkinrIcons["sipka_vpravo"], null, Modifier.size(14.dp), tint = C.primary)
            }
        }
    }
}

/** Dlaždice s ikonou a popiskem (záložky editoru, tvary ikon…). */
@Composable
fun OptionTile(label: String, selected: Boolean, modifier: Modifier = Modifier, icon: @Composable () -> Unit, onClick: () -> Unit) {
    Column(
        modifier.clip(RoundedCornerShape(16.dp))
            .background(if (selected) C.selected else C.surface)
            .border(1.5.dp, if (selected) C.primary else Color.Transparent, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick).padding(vertical = 12.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.size(28.dp), contentAlignment = Alignment.Center) { icon() }
        Spacer(Modifier.height(6.dp))
        Text(label, style = T.tab.copy(color = if (selected) C.primary else C.text), maxLines = 1, textAlign = TextAlign.Center)
    }
}

@Composable
fun ColorDot(color: Color, size: Dp = 32.dp, selected: Boolean = false, onClick: (() -> Unit)? = null) {
    val m = Modifier.size(size).clip(CircleShape).background(color)
        .border(if (selected) 2.5.dp else 1.dp, if (selected) C.primary else Color.White.copy(alpha = 0.15f), CircleShape)
    Box(if (onClick != null) m.clickable(onClick = onClick) else m, contentAlignment = Alignment.Center) {
        if (selected) Icon(SkinrIcons["potvrdit"], null, Modifier.size(size * 0.45f), tint = if (color.red + color.green + color.blue > 1.6f) Color.Black else Color.White)
    }
}
