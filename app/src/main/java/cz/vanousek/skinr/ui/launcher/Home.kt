package cz.vanousek.skinr.ui.launcher

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import cz.vanousek.skinr.data.ClockStyle
import cz.vanousek.skinr.data.SearchBar
import cz.vanousek.skinr.data.searchMode
import cz.vanousek.skinr.data.showPill
import cz.vanousek.skinr.data.toColor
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
    val onSearch: () -> Unit = {},
    /** Podržení + tažení ikony. Když je null, přetahování je vypnuté (náhledy). */
    val onDragStart: ((IconItem, Int, Offset) -> Unit)? = null,
    val onDrag: (Offset) -> Unit = {},
    val onDragEnd: () -> Unit = {},
)

/** Podržení otevře menu, tažení přesune ikonu. */
fun Modifier.dragSource(item: IconItem, page: Int, rects: HashMap<String, Rect>, rectKey: String, cb: HomeCallbacks): Modifier {
    val start = cb.onDragStart ?: return this
    return this.pointerInput(item.key, page) {
        detectDragGesturesAfterLongPress(
            onDragStart = { off ->
                val r = rects[rectKey]
                start(item, page, Offset((r?.left ?: 0f) + off.x, (r?.top ?: 0f) + off.y))
            },
            onDrag = { change, delta -> change.consume(); cb.onDrag(delta) },
            onDragEnd = { cb.onDragEnd() },
            onDragCancel = { cb.onDragEnd() },
        )
    }
}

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
    rects: HashMap<String, Rect> = remember { HashMap() },
    dragKey: String? = null,
    hoverKey: String? = null,
) {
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
            val geo = style.edgeDp > 0
            val topPad = if (geo) (style.topDp - 34).coerceAtLeast(4).dp else 28.dp
            val sidePad = if (geo) style.edgeDp.dp else 24.dp
            if (p == 0 && style.clockStyle != ClockStyle.HIDDEN) {
                val topFlow = style.clockStyle == ClockStyle.IOS_WIDGETS
                Column(Modifier.fillMaxSize()) {
                    Box(
                        Modifier.padding(horizontal = sidePad).padding(top = topPad).combinedClickable(
                            interactionSource = remember { MutableInteractionSource() }, indication = null,
                            onClick = callbacks.onClock,
                        )
                    ) { ClockWidget(style, now, battery) }
                    if (topFlow) {
                        Spacer(Modifier.height(18.dp))
                        PageGrid(style, items, p, style.rows, rects, callbacks, dragKey, hoverKey)
                        Spacer(Modifier.weight(1f))
                    } else {
                        Spacer(Modifier.weight(1f))
                        if (style.searchMode == SearchBar.MIDDLE) {
                            SearchField(style, 44.dp, Modifier.padding(horizontal = if (geo) (style.edgeDp - 6).coerceAtLeast(8).dp else 18.dp), callbacks.onSearch)
                            Spacer(Modifier.height(if (geo) 28.dp else 20.dp))
                        }
                        PageGrid(style, items, p, style.rows, rects, callbacks, dragKey, hoverKey)
                    }
                }
            } else {
                Column(Modifier.fillMaxSize().padding(top = if (geo) topPad else 24.dp)) {
                    PageGrid(style, items, p, if (p == 0) style.rows else style.pageRows, rects, callbacks, dragKey, hoverKey)
                    Spacer(Modifier.weight(1f))
                }
            }
        }

        if (style.showPill) {
            SearchPill(style, callbacks.onSearch)
        } else if (safePages.size > 1) {
            PageDots(style, ps, safePages.size)
        } else if (style.homeLayout == HomeLayout.DRAWER && !style.listLayout && style.searchMode != SearchBar.BOTTOM) {
            Box(
                Modifier.fillMaxWidth().height(30.dp).clickable(
                    interactionSource = remember { MutableInteractionSource() }, indication = null,
                ) { callbacks.onOpenDrawer() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(SkinrIcons["dale"], null, Modifier.size(15.dp).rotate(-90f), tint = style.txt.copy(alpha = 0.65f))
            }
        } else Spacer(Modifier.height(16.dp))

        Dock(style, dock, rects, callbacks, dragKey, hoverKey)
        if (style.searchMode == SearchBar.BOTTOM) {
            Spacer(Modifier.height(6.dp))
            SearchField(style, 46.dp, Modifier.padding(horizontal = 16.dp), callbacks.onSearch)
            Spacer(Modifier.height(8.dp))
        } else Spacer(Modifier.height(10.dp))
    }
}

/** Vyhledávací pole Androidu (Pixel, One UI, HyperOS…). */
@Composable
fun SearchField(style: SkinStyle, height: androidx.compose.ui.unit.Dp, modifier: Modifier, onClick: () -> Unit) {
    val ink = style.searchText.toColor()
    Row(
        modifier.fillMaxWidth().height(height)
            .clip(RoundedCornerShape(50))
            .background(style.searchBg.toColor().copy(alpha = style.searchAlpha))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(SkinrIcons["hledat"], null, Modifier.size(18.dp), tint = ink)
        Spacer(Modifier.weight(1f))
        androidx.compose.foundation.Canvas(Modifier.size(18.dp)) {
            val w = size.width; val h = size.height
            val sw = w * 0.1f
            drawRoundRect(ink, topLeft = Offset(w * 0.36f, h * 0.08f), size = androidx.compose.ui.geometry.Size(w * 0.28f, h * 0.52f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.14f))
            drawArc(ink, 0f, 180f, false, topLeft = Offset(w * 0.22f, h * 0.22f), size = androidx.compose.ui.geometry.Size(w * 0.56f, h * 0.52f), style = androidx.compose.ui.graphics.drawscope.Stroke(sw))
            drawLine(ink, Offset(w * 0.5f, h * 0.74f), Offset(w * 0.5f, h * 0.92f), sw)
        }
        Spacer(Modifier.width(16.dp))
        androidx.compose.foundation.Canvas(Modifier.size(18.dp)) {
            val w = size.width; val h = size.height
            val sw = w * 0.1f
            val st = androidx.compose.ui.graphics.drawscope.Stroke(sw, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            drawArc(ink, 180f, 90f, false, topLeft = Offset(sw, sw), size = androidx.compose.ui.geometry.Size(w * 0.6f, h * 0.6f), style = st)
            drawArc(ink, 270f, 90f, false, topLeft = Offset(w * 0.4f - sw, sw), size = androidx.compose.ui.geometry.Size(w * 0.6f, h * 0.6f), style = st)
            drawArc(ink, 90f, 90f, false, topLeft = Offset(sw, h * 0.4f - sw), size = androidx.compose.ui.geometry.Size(w * 0.6f, h * 0.6f), style = st)
            drawCircle(ink, w * 0.13f, Offset(w * 0.5f, h * 0.5f))
            drawCircle(ink, w * 0.08f, Offset(w * 0.82f, h * 0.82f))
        }
    }
}

@Composable
private fun SearchPill(style: SkinStyle, onClick: () -> Unit) {
    Box(Modifier.fillMaxWidth().height(40.dp), contentAlignment = Alignment.Center) {
        Box(
            Modifier.height(30.dp).clip(RoundedCornerShape(50))
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick),
        ) {
            Backdrop(style, RoundedCornerShape(50), Color.White.copy(alpha = 0.22f), Modifier.matchParentSize())
            Row(Modifier.padding(horizontal = 14.dp).height(30.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(SkinrIcons["hledat"], null, Modifier.size(13.dp), tint = style.txt)
                Spacer(Modifier.width(5.dp))
                Text("Hledat", style = TextStyle(fontFamily = style.font.family(), fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = style.txt))
            }
        }
    }
}

/** Řada ikon s přesnými rozestupy podle předlohy (okraj + rozteč). */
@Composable
private fun GeoRow(style: SkinStyle, cols: Int, content: @Composable () -> Unit) {
    val density = androidx.compose.ui.platform.LocalDensity.current
    androidx.compose.ui.layout.Layout(content = content, modifier = Modifier.fillMaxWidth().height(style.pitchYDp.coerceAtLeast(60).dp)) { ms, c ->
        val w = c.maxWidth
        val edge = with(density) { style.edgeDp.dp.toPx() }
        val icon = with(density) { style.iconSize.dp.toPx() }
        val pitch = if (cols > 1) (w - 2 * edge - icon) / (cols - 1) else 0f
        val cellW = pitch.coerceAtLeast(icon).toInt()
        val placeables = ms.map { it.measure(androidx.compose.ui.unit.Constraints(maxWidth = cellW, maxHeight = c.maxHeight)) }
        layout(w, c.maxHeight) {
            placeables.forEachIndexed { i, pl ->
                val cx = edge + icon / 2 + i * pitch
                pl.place((cx - pl.width / 2f).toInt(), 0)
            }
        }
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
    dragKey: String?,
    hoverKey: String?,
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
    if (style.edgeDp > 0) {
        Column(Modifier.fillMaxWidth()) {
            shown.chunked(cols).forEachIndexed { r, row ->
                GeoRow(style, cols) {
                    row.forEachIndexed { c, item ->
                        val hover by animateFloatAsState(if (hoverKey == item.key) 1.12f else 1f, spring(dampingRatio = 0.6f, stiffness = 500f), label = "hover")
                        AppIcon(
                            item, style, r * cols + c,
                            Modifier.onGloballyPositioned { rects[item.key] = it.boundsInWindow() }
                                .graphicsLayer { alpha = if (dragKey == item.key) 0.25f else 1f; scaleX = hover; scaleY = hover }
                                .dragSource(item, page, rects, item.key, callbacks),
                            onClick = { callbacks.onApp(item, rects[item.key]) },
                            onLongClick = if (callbacks.onDragStart == null) ({ callbacks.onAppLong(item, rects[item.key], page) }) else null,
                        )
                    }
                }
            }
        }
        return
    }
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(if (style.labels) 16.dp else 22.dp),
    ) {
        shown.chunked(cols).forEachIndexed { r, row ->
            Row(Modifier.fillMaxWidth()) {
                row.forEachIndexed { c, item ->
                    val hover by animateFloatAsState(if (hoverKey == item.key) 1.12f else 1f, spring(dampingRatio = 0.6f, stiffness = 500f), label = "hover")
                    Box(Modifier.weight(1f), contentAlignment = Alignment.TopCenter) {
                        AppIcon(
                            item, style, r * cols + c,
                            Modifier.onGloballyPositioned { rects[item.key] = it.boundsInWindow() }
                                .graphicsLayer { alpha = if (dragKey == item.key) 0.25f else 1f; scaleX = hover; scaleY = hover }
                                .dragSource(item, page, rects, item.key, callbacks),
                            onClick = { callbacks.onApp(item, rects[item.key]) },
                            onLongClick = if (callbacks.onDragStart == null) ({ callbacks.onAppLong(item, rects[item.key], page) }) else null,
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
private fun Dock(style: SkinStyle, dock: List<IconItem>, rects: HashMap<String, Rect>, callbacks: HomeCallbacks, dragKey: String?, hoverKey: String?) {
    val items = dock.take(style.dockCount.coerceIn(0, 6))
    if (items.isEmpty() && callbacks.onDragStart == null) return
    val shape = if (style.dockRadius == 0) RectangleShape else RoundedCornerShape(style.dockRadius.dp)
    val font = style.font.family()
    val haptic = LocalHapticFeedback.current
    val base = Modifier.fillMaxWidth().padding(horizontal = if (style.edgeDp > 0) 10.dp else 12.dp)
    val deco = when (style.dockStyle) {
        DockStyle.NONE, DockStyle.TEXT, DockStyle.LINE -> base
        DockStyle.SOLID -> base.background(style.surf.copy(alpha = style.dockAlpha), shape)
        DockStyle.GLASS -> {
            val bw = if (style.dockStroke > 0f) style.dockStroke.dp else if (style.edgeDp == 0) 1.dp else 0.dp
            if (bw > 0.dp) base.border(bw, Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.75f), Color.White.copy(alpha = 0.15f), Color.White.copy(alpha = 0.6f))), shape) else base
        }
        DockStyle.OUTLINE -> base.background(style.bg.copy(alpha = style.dockAlpha * 0.6f), shape).border(2.dp, style.acc.copy(alpha = 0.8f), shape)
    }
    Column {
        if (style.dockStyle == DockStyle.LINE || style.dockStyle == DockStyle.TEXT) {
            Box(Modifier.fillMaxWidth().padding(horizontal = 26.dp).height(1.dp).background(style.txt.copy(alpha = 0.2f)))
            Spacer(Modifier.height(4.dp))
        }
        Box(deco.onGloballyPositioned { rects["dock_area"] = it.boundsInWindow() }) {
        if (style.dockStyle == DockStyle.GLASS) {
            Backdrop(
                style, shape,
                style.dockTint.toColor().copy(alpha = style.dockAlpha),
                Modifier.matchParentSize(),
            )
        }
        Row(Modifier.fillMaxWidth().heightIn(min = style.iconSize.dp + 24.dp).padding(vertical = 12.dp, horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            items.forEachIndexed { i, item ->
                val hover by animateFloatAsState(if (hoverKey == item.key) 1.12f else 1f, label = "dhover")
                Box(
                    Modifier.weight(1f).onGloballyPositioned { rects["d_" + item.key] = it.boundsInWindow() }
                        .graphicsLayer { alpha = if (dragKey == item.key) 0.25f else 1f; scaleX = hover; scaleY = hover }
                        .dragSource(item, -1, rects, "d_" + item.key, callbacks),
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
                            onLongClick = if (callbacks.onDragStart == null) ({ callbacks.onAppLong(item, rects["d_" + item.key], -1) }) else null,
                        )
                    }
                }
            }
        }
        }
    }
}
