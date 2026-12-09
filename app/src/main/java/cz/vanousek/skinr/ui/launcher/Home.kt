package cz.vanousek.skinr.ui.launcher

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cz.vanousek.skinr.data.DockStyle
import cz.vanousek.skinr.data.SkinStyle
import cz.vanousek.skinr.data.acc
import cz.vanousek.skinr.data.bg
import cz.vanousek.skinr.data.surf
import cz.vanousek.skinr.data.txt
import cz.vanousek.skinr.ui.theme.SkinrIcons
import cz.vanousek.skinr.ui.theme.family

class HomeCallbacks(
    val onApp: (IconItem, Rect?) -> Unit = { _, _ -> },
    val onAppLong: (IconItem) -> Unit = {},
    val onOpenDrawer: () -> Unit = {},
    val onClock: () -> Unit = {},
)

/**
 * Obsah plochy (hodiny, ikony, dock). Používá se v launcheru i v náhledech.
 * [insets] = odsazení od systémových lišt.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeContent(
    style: SkinStyle,
    home: List<IconItem>,
    dock: List<IconItem>,
    now: Long,
    battery: Int,
    insets: PaddingValues,
    callbacks: HomeCallbacks = remember { HomeCallbacks() },
) {
    val rects = remember { HashMap<String, Rect>() }
    fun Modifier.track(key: String) = this.onGloballyPositioned { rects[key] = it.boundsInWindow() }
    val font = style.font.family()

    Column(Modifier.fillMaxSize().padding(insets)) {
        val clockMod = Modifier.padding(horizontal = 24.dp).padding(top = 28.dp)
        Box(
            clockMod.combinedClickable(
                interactionSource = remember { MutableInteractionSource() }, indication = null,
                onClick = callbacks.onClock,
            )
        ) { ClockWidget(style, now, battery) }

        Spacer(Modifier.weight(1f))

        if (style.listLayout) {
            // Minimal – textový seznam
            Row(Modifier.fillMaxWidth().padding(horizontal = 26.dp)) {
                Column(Modifier.weight(1f)) {
                    home.take(style.rows.coerceAtLeast(1) * style.columns.coerceAtLeast(1)).forEach { item ->
                        Text(
                            item.label,
                            style = TextStyle(fontFamily = font, fontSize = 25.sp, color = style.txt, fontWeight = FontWeight.Normal),
                            maxLines = 1,
                            modifier = Modifier.padding(vertical = 3.dp).track(item.key).combinedClickable(
                                interactionSource = remember { MutableInteractionSource() }, indication = null,
                                onClick = { callbacks.onApp(item, rects[item.key]) },
                                onLongClick = { callbacks.onAppLong(item) },
                            ),
                        )
                    }
                    Spacer(Modifier.height(18.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { callbacks.onOpenDrawer() },
                    ) {
                        Box(Modifier.size(6.dp).background(style.acc, CircleShape))
                        Spacer(Modifier.width(8.dp))
                        Text("Všechny aplikace", style = TextStyle(fontFamily = font, fontSize = 13.sp, color = style.txt, fontWeight = FontWeight.Medium))
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    home.map { it.label.take(1).uppercase() }.distinct().take(9).forEachIndexed { i, l ->
                        Box(
                            Modifier.size(16.dp).background(if (i == 0) style.txt else Color.Transparent, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(l, style = TextStyle(fontFamily = font, fontSize = 8.sp, color = if (i == 0) style.bg else style.txt.copy(alpha = 0.55f)))
                        }
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
        } else {
            val cols = style.columns.coerceIn(2, 7)
            val shown = home.take(style.rows.coerceAtLeast(1) * cols)
            Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp), verticalArrangement = Arrangement.spacedBy(if (style.labels) 14.dp else 20.dp)) {
                shown.chunked(cols).forEachIndexed { r, row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        row.forEachIndexed { c, item ->
                            Box(Modifier.weight(1f), contentAlignment = Alignment.TopCenter) {
                                AppIcon(
                                    item, style, r * cols + c, Modifier.track(item.key),
                                    onClick = { callbacks.onApp(item, rects[item.key]) },
                                    onLongClick = { callbacks.onAppLong(item) },
                                )
                            }
                        }
                        repeat(cols - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
            Box(
                Modifier.fillMaxWidth().padding(vertical = 10.dp).clickable(
                    interactionSource = remember { MutableInteractionSource() }, indication = null,
                ) { callbacks.onOpenDrawer() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(SkinrIcons["dale"], null, Modifier.size(16.dp).rotate(-90f), tint = style.txt.copy(alpha = 0.7f))
            }
        }

        Dock(style, dock, rects, callbacks, Modifier.track("dock"))
        Spacer(Modifier.height(12.dp))
    }
}


@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun Dock(style: SkinStyle, dock: List<IconItem>, rects: HashMap<String, Rect>, callbacks: HomeCallbacks, modifier: Modifier) {
    val items = dock.take(style.dockCount.coerceIn(0, 6))
    if (items.isEmpty()) return
    val shape = if (style.dockRadius == 0) RectangleShape else RoundedCornerShape(style.dockRadius.dp)
    val font = style.font.family()
    val base = modifier.fillMaxWidth().padding(horizontal = 14.dp)
    val deco = when (style.dockStyle) {
        DockStyle.NONE, DockStyle.TEXT -> base
        DockStyle.SOLID -> base.background(style.surf.copy(alpha = style.dockAlpha), shape)
        DockStyle.GLASS -> base.background(Color.White.copy(alpha = style.dockAlpha * 0.45f), shape).border(1.dp, Color.White.copy(alpha = 0.22f), shape)
        DockStyle.LINE -> base
        DockStyle.OUTLINE -> base.background(style.bg.copy(alpha = style.dockAlpha * 0.6f), shape).border(2.dp, style.acc.copy(alpha = 0.8f), shape)
    }
    Column {
        if (style.dockStyle == DockStyle.LINE || style.dockStyle == DockStyle.TEXT) {
            Box(Modifier.fillMaxWidth().padding(horizontal = 26.dp).height(1.dp).background(style.txt.copy(alpha = 0.22f)))
            Spacer(Modifier.height(4.dp))
        }
        Row(deco.padding(vertical = 12.dp, horizontal = 6.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
            items.forEachIndexed { i, item ->
                if (style.dockStyle == DockStyle.TEXT) {
                    Text(
                        item.label, maxLines = 1,
                        style = TextStyle(fontFamily = font, fontSize = 12.sp, color = style.txt, fontWeight = FontWeight.Medium),
                        modifier = Modifier.combinedClickable(
                            interactionSource = remember { MutableInteractionSource() }, indication = null,
                            onClick = { callbacks.onApp(item, rects["dock"]) },
                            onLongClick = { callbacks.onAppLong(item) },
                        ),
                    )
                } else {
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        AppIcon(
                            item, style, i + 3, showLabel = false,
                            modifier = Modifier.onGloballyPositioned { rects[item.key] = it.boundsInWindow() },
                            onClick = { callbacks.onApp(item, rects[item.key]) },
                            onLongClick = { callbacks.onAppLong(item) },
                        )
                    }
                }
            }
        }
    }
}
