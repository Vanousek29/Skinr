package cz.vanousek.skinr.ui.launcher

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cz.vanousek.skinr.data.DockStyle
import cz.vanousek.skinr.data.HomeLayout
import cz.vanousek.skinr.data.SkinStyle
import cz.vanousek.skinr.data.acc
import cz.vanousek.skinr.data.bg
import cz.vanousek.skinr.data.surf
import cz.vanousek.skinr.data.txt
import cz.vanousek.skinr.ui.theme.SkinrIcons
import cz.vanousek.skinr.ui.theme.family

class HomeCallbacks(
    val onApp: (IconItem, Rect?) -> Unit = { _, _ -> },
    val onAppLong: (IconItem, Rect?, Int) -> Unit = { _, _, _ -> },
    val onOpenDrawer: () -> Unit = {},
    val onClock: () -> Unit = {},
)

/**
 * Obsah plochy: stránky (hodiny jen na první), indikátor stránek a dock.
 * Používá se v launcheru i v náhledech.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeContent(
    style: SkinStyle,
    pages: List<List<IconItem>>,
    dock: List<IconItem>,
    now: Long,
    battery: Int,
    insets: PaddingValues,
    callbacks: HomeCallbacks = remember { HomeCallbacks() },
    pagerState: PagerState? = null,
) {
    val rects = remember { HashMap<String, Rect>() }
    val safePages = pages.ifEmpty { listOf(emptyList()) }
    val count by rememberUpdatedState(safePages.size)
    val ps = pagerState ?: rememberPagerState { count }

    Column(Modifier.fillMaxSize().padding(insets)) {
        HorizontalPager(
            ps, Modifier.weight(1f).fillMaxWidth(),
            userScrollEnabled = pagerState != null,
            beyondViewportPageCount = 1,
        ) { p ->
            val items = safePages.getOrElse(p) { emptyList() }
            if (p == 0) {
                Column(Modifier.fillMaxSize()) {
                    Box(
                        Modifier.padding(horizontal = 24.dp).padding(top = 28.dp).combinedClickable(
                            interactionSource = remember { MutableInteractionSource() }, indication = null,
                            onClick = callbacks.onClock,
                        )
                    ) { ClockWidget(style, now, battery) }
                    Spacer(Modifier.weight(1f))
                    PageGrid(style, items, p, style.rows, rects, callbacks)
                }
            } else {
                Column(Modifier.fillMaxSize().padding(top = 24.dp)) {
                    PageGrid(style, items, p, style.pageRows, rects, callbacks)
                    Spacer(Modifier.weight(1f))
                }
            }
        }

        if (safePages.size > 1) {
            PageDots(style, ps, safePages.size)
        } else if (style.homeLayout == HomeLayout.DRAWER && !style.listLayout) {
            Box(
                Modifier.fillMaxWidth().height(30.dp).clickable(
                    interactionSource = remember { MutableInteractionSource() }, indication = null,
                ) { callbacks.onOpenDrawer() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(SkinrIcons["dale"], null, Modifier.size(15.dp).rotate(-90f), tint = style.txt.copy(alpha = 0.65f))
            }
        } else Spacer(Modifier.height(16.dp))

        Dock(style, dock, rects, callbacks)
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun PageDots(style: SkinStyle, ps: PagerState, count: Int) {
    Row(
        Modifier.fillMaxWidth().height(30.dp),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(count) { i ->
            val active = ps.currentPage == i
            val w by animateDpAsState(if (active) 18.dp else 6.dp, spring(stiffness = 500f), label = "dot")
            Box(
                Modifier.padding(horizontal = 3.dp).width(w).height(6.dp)
                    .background(style.txt.copy(alpha = if (active) 0.95f else 0.4f), RoundedCornerShape(50))
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PageGrid(
    style: SkinStyle,
    items: List<IconItem>,
    page: Int,
    rows: Int,
    rects: HashMap<String, Rect>,
    callbacks: HomeCallbacks,
) {
    val font = style.font.family()
    val haptic = LocalHapticFeedback.current
    if (style.listLayout) {
        val max = if (page == 0) (style.rows * style.columns.coerceAtLeast(1)) else 10
        Row(Modifier.fillMaxWidth().padding(horizontal = 26.dp, vertical = 8.dp)) {
            Column(Modifier.weight(1f)) {
                items.take(max).forEach { item ->
                    Text(
                        item.label,
                        style = TextStyle(fontFamily = font, fontSize = 25.sp, color = style.txt, fontWeight = FontWeight.Normal),
                        maxLines = 1,
                        modifier = Modifier.padding(vertical = 3.dp)
                            .onGloballyPositioned { rects[item.key] = it.boundsInWindow() }
                            .combinedClickable(
                                interactionSource = remember { MutableInteractionSource() }, indication = null,
                                onClick = { callbacks.onApp(item, rects[item.key]) },
                                onLongClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    callbacks.onAppLong(item, rects[item.key], page)
                                },
                            ),
                    )
                }
                if (page == 0 && style.homeLayout == HomeLayout.DRAWER) {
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
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items.map { it.label.take(1).uppercase() }.distinct().take(9).forEachIndexed { i, l ->
                    Box(
                        Modifier.size(16.dp).background(if (i == 0) style.txt else Color.Transparent, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(l, style = TextStyle(fontFamily = font, fontSize = 8.sp, color = if (i == 0) style.bg else style.txt.copy(alpha = 0.55f)))
                    }
                }
            }
        }
        return
    }
    val cols = style.columns.coerceIn(2, 7)
    val shown = items.take(rows.coerceAtLeast(1) * cols)
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(if (style.labels) 16.dp else 22.dp),
    ) {
        shown.chunked(cols).forEachIndexed { r, row ->
            Row(Modifier.fillMaxWidth()) {
                row.forEachIndexed { c, item ->
                    Box(Modifier.weight(1f), contentAlignment = Alignment.TopCenter) {
                        AppIcon(
                            item, style, r * cols + c,
                            Modifier.onGloballyPositioned { rects[item.key] = it.boundsInWindow() },
                            onClick = { callbacks.onApp(item, rects[item.key]) },
                            onLongClick = { callbacks.onAppLong(item, rects[item.key], page) },
                        )
                    }
                }
                repeat(cols - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun Dock(style: SkinStyle, dock: List<IconItem>, rects: HashMap<String, Rect>, callbacks: HomeCallbacks) {
    val items = dock.take(style.dockCount.coerceIn(0, 6))
    if (items.isEmpty()) return
    val shape = if (style.dockRadius == 0) RectangleShape else RoundedCornerShape(style.dockRadius.dp)
    val font = style.font.family()
    val haptic = LocalHapticFeedback.current
    val base = Modifier.fillMaxWidth().padding(horizontal = 12.dp)
    val deco = when (style.dockStyle) {
        DockStyle.NONE, DockStyle.TEXT, DockStyle.LINE -> base
        DockStyle.SOLID -> base.background(style.surf.copy(alpha = style.dockAlpha), shape)
        DockStyle.GLASS -> base
            .background(Brush.verticalGradient(listOf(Color.White.copy(alpha = style.dockAlpha * 0.55f), Color.White.copy(alpha = style.dockAlpha * 0.30f))), shape)
            .border(1.dp, Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.45f), Color.White.copy(alpha = 0.08f))), shape)
        DockStyle.OUTLINE -> base.background(style.bg.copy(alpha = style.dockAlpha * 0.6f), shape).border(2.dp, style.acc.copy(alpha = 0.8f), shape)
    }
    Column {
        if (style.dockStyle == DockStyle.LINE || style.dockStyle == DockStyle.TEXT) {
            Box(Modifier.fillMaxWidth().padding(horizontal = 26.dp).height(1.dp).background(style.txt.copy(alpha = 0.2f)))
            Spacer(Modifier.height(4.dp))
        }
        Row(deco.padding(vertical = 12.dp, horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            items.forEachIndexed { i, item ->
                Box(
                    Modifier.weight(1f).onGloballyPositioned { rects["d_" + item.key] = it.boundsInWindow() },
                    contentAlignment = Alignment.Center,
                ) {
                    if (style.dockStyle == DockStyle.TEXT) {
                        Text(
                            item.label, maxLines = 1,
                            style = TextStyle(fontFamily = font, fontSize = 12.sp, color = style.txt, fontWeight = FontWeight.Medium),
                            modifier = Modifier.combinedClickable(
                                interactionSource = remember { MutableInteractionSource() }, indication = null,
                                onClick = { callbacks.onApp(item, rects["d_" + item.key]) },
                                onLongClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    callbacks.onAppLong(item, rects["d_" + item.key], -1)
                                },
                            ),
                        )
                    } else {
                        AppIcon(
                            item, style, i + 3, showLabel = false,
                            onClick = { callbacks.onApp(item, rects["d_" + item.key]) },
                            onLongClick = { callbacks.onAppLong(item, rects["d_" + item.key], -1) },
                        )
                    }
                }
            }
        }
    }
}
