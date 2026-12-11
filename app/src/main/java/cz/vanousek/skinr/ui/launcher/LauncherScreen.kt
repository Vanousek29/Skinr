package cz.vanousek.skinr.ui.launcher

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.AlarmClock
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cz.vanousek.skinr.SkinrActivity
import cz.vanousek.skinr.apps.AppInfo
import cz.vanousek.skinr.apps.AppRepository
import cz.vanousek.skinr.data.DrawerLayout
import cz.vanousek.skinr.data.HomeLayout
import cz.vanousek.skinr.data.SkinStyle
import cz.vanousek.skinr.data.SkinrState
import cz.vanousek.skinr.data.SkinrStore
import cz.vanousek.skinr.data.DropTarget
import cz.vanousek.skinr.data.isFolder
import cz.vanousek.skinr.data.FolderOpen
import cz.vanousek.skinr.data.labelCol
import cz.vanousek.skinr.data.toColor
import androidx.compose.ui.platform.LocalDensity
import cz.vanousek.skinr.data.WallpaperKind
import cz.vanousek.skinr.data.bg
import cz.vanousek.skinr.data.surf
import cz.vanousek.skinr.data.txt
import cz.vanousek.skinr.ui.theme.SkinrIcons
import cz.vanousek.skinr.ui.theme.family
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

fun AppInfo.toItem() = IconItem(this, glyph, label, key, symbol = symbol)

@SuppressLint("WrongConstant")
fun expandNotifications(context: Context) {
    runCatching {
        val sbs = context.getSystemService("statusbar")
        Class.forName("android.app.StatusBarManager").getMethod("expandNotificationsPanel").invoke(sbs)
    }
}

fun openSkinr(context: Context, target: String? = null) {
    val i = Intent(context, SkinrActivity::class.java)
    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    if (target != null) i.putExtra("open", target)
    context.startActivity(i)
}

class MenuItem(val icon: String, val label: String, val danger: Boolean = false, val action: () -> Unit)
private class Menu(val title: String, val anchor: Rect?, val items: List<MenuItem>)

/** Převede klíč (aplikace nebo složka) na položku plochy. */
fun resolveItem(key: String, state: SkinrState, byKey: Map<String, AppInfo>): IconItem? {
    if (key.isFolder()) {
        val f = state.folders[key] ?: return null
        val apps = f.apps.filter { it !in state.hidden }.mapNotNull { byKey[it]?.toItem() }
        if (apps.isEmpty()) return null
        return IconItem(null, null, f.name, key, folder = apps)
    }
    if (key in state.hidden) return null
    return byKey[key]?.toItem()
}

/** Rozloží aplikace na stránky podle stylu (v režimu iOS se zbylé appky dosypou na další stránky). */
fun buildPages(state: SkinrState, apps: List<AppInfo>): List<List<IconItem>> {
    val style = state.current
    val byKey = apps.associateBy { it.key }
    val stored = SkinrStore.pagesOf(state)
    val pages = stored.mapIndexed { i, keys -> keys.mapNotNull { resolveItem(it, state, byKey) }.take(SkinrStore.capacity(style, i)) }.toMutableList()
    if (style.homeLayout == HomeLayout.PAGES) {
        val inFolders = state.folders.values.flatMap { it.apps }.toSet()
        val used = stored.flatten().toSet() + (state.dock ?: emptyList()) + inFolders
        var rest = apps.filter { it.key !in used && it.key !in state.hidden && it.packageName != "cz.vanousek.skinr" }.map { it.toItem() }
        for (i in pages.indices) {
            if (rest.isEmpty()) break
            if (i == 0 && pages.size > 1) continue
            val free = SkinrStore.capacity(style, i) - pages[i].size
            if (free > 0) { pages[i] = pages[i] + rest.take(free); rest = rest.drop(free) }
        }
        while (rest.isNotEmpty()) {
            val cap = SkinrStore.capacity(style, pages.size.coerceAtLeast(1))
            pages += rest.take(cap); rest = rest.drop(cap)
        }
    }
    return pages.ifEmpty { mutableListOf(emptyList()) }
}

private class DragState(val item: IconItem, val page: Int) {
    var pos by mutableStateOf(Offset.Zero)
    var moved by mutableFloatStateOf(0f)
    var active by mutableStateOf(false)
    var target by mutableStateOf<DropTarget?>(null)
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LauncherScreen(state: SkinrState, apps: List<AppInfo>, battery: Int, homeEvents: Int) {
    val style = state.current
    val context = LocalContext.current
    val view = LocalView.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val keyboard = LocalSoftwareKeyboardController.current
    var menu by remember { mutableStateOf<Menu?>(null) }
    var now by remember { mutableStateOf(System.currentTimeMillis()) }
    var progress by remember { mutableFloatStateOf(0f) }
    var searchMode by remember { mutableStateOf(false) }
    var settleJob by remember { mutableStateOf<Job?>(null) }
    var openFolder by remember { mutableStateOf<String?>(null) }
    var tempFolder by remember { mutableStateOf<IconItem?>(null) }
    var renameFolder by remember { mutableStateOf<String?>(null) }
    var drag by remember { mutableStateOf<DragState?>(null) }
    val pagesMode = style.homeLayout == HomeLayout.PAGES
    val rects = remember { HashMap<String, Rect>() }

    fun settle(target: Float) {
        settleJob?.cancel()
        if (target == 0f) keyboard?.hide()
        if (!style.animations) { progress = target; if (target == 0f) searchMode = false; return }
        settleJob = scope.launch {
            animate(progress, target, animationSpec = spring(dampingRatio = 0.92f, stiffness = 420f * style.animSpeed.coerceIn(0.5f, 2f))) { v, _ -> progress = v }
            if (target == 0f) searchMode = false
        }
    }
    fun openDrawer(search: Boolean) { searchMode = search; settle(1f) }

    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(60_000L - now % 60_000L + 50)
        }
    }

    val pages = remember(state, apps) { buildPages(state, apps) }
    val byKey = remember(apps) { apps.associateBy { it.key } }
    val dock = remember(state, apps) { (state.dock ?: emptyList()).mapNotNull { resolveItem(it, state, byKey) } }
    val pageCount by rememberUpdatedState(pages.size)
    val pager = rememberPagerState { pageCount }
    val display = pages.map { p -> p.map { it.key } }

    // nejnovější hodnoty pro dlouho žijící gesta
    val stateRef by rememberUpdatedState(state)
    val displayRef by rememberUpdatedState(display)
    val pagesRef by rememberUpdatedState(pages)
    val dockRef by rememberUpdatedState(dock)

    LaunchedEffect(homeEvents) {
        menu = null; openFolder = null
        if (progress > 0f) settle(0f) else if (homeEvents > 0) pager.animateScrollToPage(0)
    }

    fun launch(app: AppInfo, rect: Rect?) {
        val r = rect?.let { android.graphics.Rect(it.left.toInt(), it.top.toInt(), it.right.toInt(), it.bottom.toInt()) }
        AppRepository.launch(context, app, view, r, stateRef.current.openAnim, stateRef.current.animations)
    }

    fun appMenu(item: IconItem, rect: Rect?, page: Int, inFolder: String? = null) {
        val st = stateRef
        val disp = displayRef
        val pm = st.current.homeLayout == HomeLayout.PAGES
        val key = item.key
        val onHome = disp.any { key in it }
        val inDock = key in (st.dock ?: emptyList())
        val items = mutableListOf<MenuItem>()
        val app = item.app
        if (item.folder != null) {
            items += MenuItem("upravit", "Přejmenovat složku") { renameFolder = key }
            items += MenuItem("vrstvy", "Rozpustit složku") { SkinrStore.dissolveFolder(disp, key) }
        }
        if (inFolder != null) {
            items += MenuItem("dale", "Vyjmout ze složky") { SkinrStore.removeFromFolder(disp, inFolder, key) }
        } else {
            if (!pm && item.folder == null) {
                items += if (onHome) MenuItem("odebrat", "Odebrat z plochy") { SkinrStore.setPages(disp.map { it - key }) }
                else MenuItem("pridat", "Přidat na plochu") { SkinrStore.addToHome(key, pager.currentPage) }
            }
            if (item.folder == null && page >= -1 && (onHome || inDock || pm)) {
                items += MenuItem("pridat", "Vytvořit složku") { SkinrStore.createFolder(disp, key) }
            }
            if (item.folder == null) {
                st.folders.values.take(3).forEach { f ->
                    items += MenuItem("vrstvy", "Do složky „${f.name}“") { SkinrStore.addToFolder(disp, f.id, key) }
                }
            }
            if (page >= 0) {
                if (page > 0) items += MenuItem("zpet", "Předchozí stránka") {
                    SkinrStore.drop(disp, key, DropTarget.At(page - 1, Int.MAX_VALUE))
                }
                items += MenuItem("dale", "Další stránka") { SkinrStore.drop(disp, key, DropTarget.At(page + 1, Int.MAX_VALUE)) }
            }
            items += if (inDock) MenuItem("dock", "Odebrat z docku") {
                SkinrStore.drop(disp, key, DropTarget.At(0, Int.MAX_VALUE))
            } else MenuItem("dock", "Přidat do docku") { SkinrStore.drop(disp, key, DropTarget.Dock(Int.MAX_VALUE)) }
        }
        if (app != null) {
            items += MenuItem("zavrit", "Skrýt aplikaci") {
                SkinrStore.edit { it.copy(hidden = it.hidden + key) }
                SkinrStore.setPages(disp.map { it - key })
            }
            items += MenuItem("nahled", "Informace o aplikaci") { AppRepository.openInfo(context, app) }
            items += MenuItem("odebrat", "Odinstalovat", danger = true) { AppRepository.uninstall(context, app) }
        }
        menu = Menu(item.label, rect, items)
    }

    fun homeMenu(at: Offset) {
        menu = Menu(
            "Skinr", Rect(at.x - 1, at.y - 1, at.x + 1, at.y + 1), listOf(
                MenuItem("upravit", "Upravit styl") { openSkinr(context, "editor") },
                MenuItem("vrstvy", "Galerie stylů") { openSkinr(context, "gallery") },
                MenuItem("fotky", "Tapeta") { openSkinr(context, "wallpaper") },
                MenuItem("pridat", "Přidat stránku") {
                    SkinrStore.setPages(displayRef)
                    SkinrStore.addEmptyPage()
                    scope.launch { delay(150); pager.animateScrollToPage(pageCount - 1) }
                },
                MenuItem("nastaveni", "Nastavení") { openSkinr(context, "settings") },
            )
        )
    }

    // ---------- přetahování ----------
    fun computeTarget(d: DragState): DropTarget {
        val p = d.pos
        val dockArea = rects["dock_area"]
        val dockKeys = dockRef.map { it.key }
        if (dockArea != null && p.y >= dockArea.top - 8f) {
            val centers = dockKeys.filter { it != d.item.key }.mapNotNull { k -> rects["d_$k"]?.let { k to it } }
            val hit = centers.firstOrNull { (_, r) -> r.contains(p) }
            if (hit != null && !d.item.key.isFolder()) {
                val r = hit.second
                val inner = Rect(r.left + r.width * 0.25f, r.top + r.height * 0.2f, r.right - r.width * 0.25f, r.bottom - r.height * 0.2f)
                if (inner.contains(p)) return DropTarget.OnItem(hit.first)
            }
            return DropTarget.Dock(centers.count { it.second.center.x < p.x })
        }
        val page = pager.currentPage
        val keys = pagesRef.getOrNull(page).orEmpty().map { it.key }
        val cells = keys.mapIndexedNotNull { i, k -> rects[k]?.let { Triple(i, k, it) } }
            .filter { it.third.center.x in 0f..view.width.toFloat() }
        val hit = cells.firstOrNull { it.third.contains(p) && it.second != d.item.key }
        if (hit != null) {
            val r = hit.third
            val inner = Rect(r.left + r.width * 0.22f, r.top + r.height * 0.12f, r.right - r.width * 0.22f, r.top + r.width * 0.78f)
            if (inner.contains(p) && !d.item.key.isFolder()) return DropTarget.OnItem(hit.second)
            val idx = hit.first + if (p.x > r.center.x) 1 else 0
            val removedBefore = keys.indexOf(d.item.key).let { if (it in 0 until idx) 1 else 0 }
            return DropTarget.At(page, idx - removedBefore)
        }
        // nejbližší ikona, jinak konec stránky
        val nearest = cells.filter { it.second != d.item.key }.minByOrNull { (it.third.center - p).getDistance() }
        if (nearest != null && (nearest.third.center - p).getDistance() < nearest.third.width * 1.2f) {
            val idx = nearest.first + if (p.x > nearest.third.center.x || p.y > nearest.third.bottom) 1 else 0
            val removedBefore = keys.indexOf(d.item.key).let { if (it in 0 until idx) 1 else 0 }
            return DropTarget.At(page, idx - removedBefore)
        }
        return DropTarget.At(page, Int.MAX_VALUE)
    }

    val callbacks = remember {
        HomeCallbacks(
            onApp = { item, rect ->
                if (item.folder != null) openFolder = item.key
                else item.app?.let { launch(it, rect) }
            },
            onAppLong = { item, rect, page -> appMenu(item, rect, page) },
            onOpenDrawer = { openDrawer(search = false) },
            onSearch = { openDrawer(search = true) },
            onClock = {
                runCatching {
                    context.startActivity(Intent(AlarmClock.ACTION_SHOW_ALARMS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }
            },
            onDragStart = { item, page, pos ->
                view.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS)
                val d = DragState(item, page)
                d.pos = pos
                drag = d
                appMenu(item, rects[if (page == -1) "d_" + item.key else item.key], page)
            },
            onDrag = { delta ->
                drag?.let { d ->
                    d.pos += delta
                    d.moved += delta.getDistance()
                    if (!d.active && d.moved > with(density) { 12.dp.toPx() }) { d.active = true; menu = null }
                    if (d.active) d.target = computeTarget(d)
                }
            },
            onDragEnd = {
                val d = drag
                drag = null
                if (d != null && d.active) {
                    val t = d.target ?: computeTarget(d)
                    SkinrStore.drop(displayRef, d.item.key, t)
                    view.performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK)
                }
            },
        )
    }

    // posouvání stránek při tažení k okraji
    val dragging = drag?.active == true
    LaunchedEffect(dragging) {
        if (!dragging) return@LaunchedEffect
        val edge = with(density) { 28.dp.toPx() }
        while (true) {
            delay(420)
            val d = drag ?: break
            if (!d.active) break
            val w = view.width
            if (d.pos.x < edge && pager.currentPage > 0) {
                pager.animateScrollToPage(pager.currentPage - 1); delay(350)
            } else if (d.pos.x > w - edge) {
                if (pager.currentPage >= pageCount - 1) { SkinrStore.setPages(displayRef); SkinrStore.addEmptyPage() }
                delay(60)
                pager.animateScrollToPage((pager.currentPage + 1).coerceAtMost(pageCount - 1)); delay(350)
            }
        }
    }

    val insets = WindowInsets.safeDrawing.asPaddingValues()
    val menuAnim = remember { Animatable(0f) }
    LaunchedEffect(menu) { if (menu != null) { menuAnim.snapTo(0f); menuAnim.animateTo(1f, spring(dampingRatio = 0.75f, stiffness = 600f)) } }
    val folderAnim = remember { Animatable(0f) }
    var shownFolder by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(openFolder) {
        if (openFolder != null) {
            shownFolder = openFolder
            folderAnim.animateTo(1f, spring(dampingRatio = 0.82f, stiffness = 520f))
        } else if (shownFolder != null) {
            folderAnim.animateTo(0f, spring(dampingRatio = 1f, stiffness = 700f))
            shownFolder = null
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val h = constraints.maxHeight.toFloat()
        val w = constraints.maxWidth.toFloat()
        val overlay = maxOf(if (menu != null) menuAnim.value else 0f, folderAnim.value)
        val blurAmount = progress * 26f + overlay * 18f
        val canBlur = Build.VERSION.SDK_INT >= 31

        Box(
            Modifier.fillMaxSize()
                .graphicsLayer {
                    if (pages.size > 1 && style.wallpaper != WallpaperKind.SYSTEM && !style.backdropBlur) {
                        val pos = pager.currentPage + pager.currentPageOffsetFraction
                        val center = (pages.size - 1) / 2f
                        scaleX = 1.08f; scaleY = 1.08f
                        translationX = -(pos - center) / pages.size.coerceAtLeast(1) * w * 0.06f
                    }
                }
                .then(if (canBlur && blurAmount > 0.5f && style.wallpaper != WallpaperKind.SYSTEM) Modifier.blur(blurAmount.dp) else Modifier)
        ) { SkinWallpaper(style) }

        val scrim = maxOf(progress * 0.55f, overlay * 0.3f)
        if (scrim > 0f) Box(Modifier.fillMaxSize().background(style.bg.copy(alpha = if (canBlur) scrim else scrim * 1.5f)))

        Box(
            Modifier.fillMaxSize()
                .graphicsLayer {
                    val p = progress
                    alpha = (1f - p) * (1f - folderAnim.value * 0.85f)
                    val s = 1f - 0.07f * p - 0.04f * folderAnim.value
                    scaleX = s; scaleY = s
                    translationY = -h * 0.03f * p
                }
                .then(if (canBlur && overlay > 0.01f) Modifier.blur((overlay * 12f).dp) else Modifier)
                .pointerInput(pagesMode, style.animations) {
                    val tracker = VelocityTracker()
                    var total = 0f
                    detectVerticalDragGestures(
                        onDragStart = { total = 0f; tracker.resetTracking() },
                        onVerticalDrag = { change, d ->
                            tracker.addPosition(change.uptimeMillis, change.position)
                            total += d
                            if (!pagesMode && (total < 0f || progress > 0f)) {
                                settleJob?.cancel()
                                searchMode = false
                                progress = (progress - d / (h * 0.55f)).coerceIn(0f, 1f)
                            }
                        },
                        onDragEnd = {
                            val v = tracker.calculateVelocity().y
                            if (!pagesMode && progress > 0f) {
                                settle(if (v < -600f || (v < 600f && progress > 0.3f)) 1f else 0f)
                            } else if (total > 70f) {
                                if (pagesMode) openDrawer(search = true) else expandNotifications(context)
                            }
                        },
                        onDragCancel = { if (progress > 0f && progress < 1f) settle(0f) },
                    )
                }
                .pointerInput(Unit) {
                    detectTapGestures(onLongPress = { homeMenu(it) })
                }
        ) {
            val t = drag?.target
            HomeContent(
                style, pages, dock, now, battery, insets, callbacks,
                pagerState = pager,
                rects = rects,
                dragKey = drag?.takeIf { it.active }?.item?.key,
                hoverKey = (t as? DropTarget.OnItem)?.key,
            )
        }

        if (progress > 0.001f) {
            val nested = remember(h) {
                object : NestedScrollConnection {
                    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                        if (progress < 1f && available.y < 0f && source == NestedScrollSource.UserInput) {
                            settleJob?.cancel()
                            progress = (progress - available.y / (h * 0.55f)).coerceAtMost(1f)
                            return Offset(0f, available.y)
                        }
                        return Offset.Zero
                    }

                    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                        if (available.y > 0f && source == NestedScrollSource.UserInput) {
                            settleJob?.cancel()
                            progress = (progress - available.y / (h * 0.55f)).coerceIn(0f, 1f)
                            return Offset(0f, available.y)
                        }
                        return Offset.Zero
                    }

                    override suspend fun onPreFling(available: Velocity): Velocity {
                        if (progress < 1f) {
                            settle(if (available.y > 500f || progress < 0.7f) 0f else 1f)
                            return available
                        }
                        return Velocity.Zero
                    }
                }
            }
            val fromTop = searchMode
            AppDrawer(
                style = style,
                apps = apps.filter { it.key !in state.hidden },
                autoFocus = searchMode,
                title = if (pagesMode) "Hledat" else "Aplikace",
                modifier = Modifier.fillMaxSize()
                    .graphicsLayer {
                        alpha = (progress * 1.6f).coerceAtMost(1f)
                        translationY = (1f - progress) * h * 0.22f * (if (fromTop) -1f else 1f)
                    }
                    .nestedScroll(nested),
                onLaunch = { app, rect -> launch(app, rect) },
                onLong = { app, rect -> appMenu(app.toItem(), rect, -2) },
                onClose = { settle(0f) },
                hiddenCount = state.hidden.size,
                suggest = pages.firstOrNull().orEmpty().mapNotNull { it.app }.ifEmpty { dock.mapNotNull { it.app } }.take(4),
                onOpenGroup = { g -> tempFolder = g; openFolder = g.key },
            )
        }

        // otevřená složka
        val fKey = shownFolder
        val fItem = fKey?.let { k -> tempFolder?.takeIf { it.key == k } ?: pages.flatten().firstOrNull { it.key == k } ?: dock.firstOrNull { it.key == k } }
        if (fItem != null) {
            FolderOverlay(
                style, fItem, folderAnim.value,
                anchor = rects[fItem.key] ?: rects["d_" + fItem.key],
                onDismiss = { openFolder = null },
                onRename = { renameFolder = fItem.key },
                onLaunch = { app, rect -> launch(app, rect) },
                onLong = { item, rect -> appMenu(item, rect, -3, inFolder = fItem.key.takeIf { it.isFolder() }) },
            )
        } else if (fKey != null && openFolder != null) {
            LaunchedEffect(fKey) { openFolder = null }
        }

        // přetahovaná ikona
        drag?.takeIf { it.active }?.let { d ->
            val sz = style.iconSize.dp
            val half = with(density) { (sz / 2).toPx() }
            Box(
                Modifier.graphicsLayer {
                    translationX = d.pos.x - half
                    translationY = d.pos.y - half
                    scaleX = 1.12f; scaleY = 1.12f
                    shadowElevation = 18f
                }
            ) { IconTile(d.item, style, 0, sz) }
        }

        menu?.let { m ->
            ContextMenu(style, m.title, m.anchor, m.items, menuAnim.value, onDismiss = { menu = null })
        }
    }

    renameFolder?.let { k ->
        val f = state.folders[k]
        if (f == null) renameFolder = null else RenameDialog(f.name, onDismiss = { renameFolder = null }) { name ->
            SkinrStore.renameFolder(k, name); renameFolder = null
        }
    }

    BackHandler(enabled = progress > 0f || menu != null || openFolder != null) {
        when {
            menu != null -> menu = null
            openFolder != null -> openFolder = null
            else -> settle(0f)
        }
    }
}

@Composable
private fun RenameDialog(initial: String, onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var name by remember { mutableStateOf(initial) }
    cz.vanousek.skinr.ui.theme.SkinrTheme {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Název složky") },
            text = {
                androidx.compose.material3.OutlinedTextField(name, { name = it }, singleLine = true)
            },
            confirmButton = { androidx.compose.material3.TextButton({ onSave(name) }) { Text("Uložit") } },
            dismissButton = { androidx.compose.material3.TextButton(onDismiss) { Text("Zrušit") } },
        )
    }
}

/** Otevřená složka – panel uprostřed (iOS, One UI), okénko u ikony (Pixel, Nothing) nebo celá obrazovka (HyperOS, OxygenOS). */
@Composable
fun FolderOverlay(
    style: SkinStyle,
    folder: IconItem,
    appear: Float,
    anchor: Rect?,
    onDismiss: () -> Unit,
    onRename: () -> Unit,
    onLaunch: (AppInfo, Rect?) -> Unit,
    onLong: (IconItem, Rect?) -> Unit,
) {
    val font = style.font.family()
    val apps = folder.folder.orEmpty()
    val mode = style.folderOpen
    val cols = if (style.folderGrid >= 3 || mode != FolderOpen.PANEL) 3 else 4
    val rects = remember { HashMap<String, Rect>() }
    val shape = RoundedCornerShape(style.folderRadiusDp.dp)
    val light = style.iconMode == cz.vanousek.skinr.data.IconMode.ORIGINAL || style.iconMode == cz.vanousek.skinr.data.IconMode.GLASS
    val fill = style.folderFill?.toColor()?.copy(alpha = style.folderFillAlpha)
        ?: if (light) Color.White.copy(alpha = 0.22f) else style.surf.copy(alpha = 0.9f)
    val titleColor = style.folderTitleColor?.toColor() ?: style.txt
    val density = LocalDensity.current
    val iconSz = style.iconSize.coerceAtMost(60).dp

    @Composable
    fun Grid(modifier: Modifier, labelColor: Color) {
        Column(modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
            apps.chunked(cols).forEach { row ->
                Row(Modifier.fillMaxWidth()) {
                    row.forEachIndexed { i, item ->
                        Box(Modifier.weight(1f), contentAlignment = Alignment.TopCenter) {
                            AppIcon(
                                item, style, i,
                                Modifier.onGloballyPositioned { rects[item.key] = it.boundsInWindow() },
                                showLabel = true, sizeOverride = iconSz, labelColor = labelColor,
                                onClick = { item.app?.let { onLaunch(it, rects[item.key]) } },
                                onLongClick = { onLong(item, rects[item.key]) },
                            )
                        }
                    }
                    repeat(cols - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }

    val title = @Composable { size: Float, weight: FontWeight, modifier: Modifier ->
        Text(
            folder.label,
            style = TextStyle(fontFamily = font, fontSize = size.sp, fontWeight = weight, color = titleColor),
            modifier = modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onRename() },
        )
    }

    Box(
        Modifier.fillMaxSize().graphicsLayer { alpha = appear.coerceIn(0f, 1f) }
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onDismiss() },
    ) {
        when (mode) {
            FolderOpen.FULLSCREEN -> {
                Box(Modifier.fillMaxSize().background(fill))
                Column(
                    Modifier.fillMaxSize().statusBarsPadding().padding(top = 150.dp).padding(horizontal = 20.dp)
                        .graphicsLayer { val sc = 0.9f + 0.1f * appear; scaleX = sc; scaleY = sc },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    title(26f, FontWeight.Medium, Modifier.padding(bottom = 36.dp))
                    Grid(Modifier.fillMaxWidth(), style.labelCol)
                }
            }
            FolderOpen.POPUP -> {
                val labelInk = titleColor
                Layout(
                    content = {
                        Column(
                            Modifier.width(262.dp)
                                .graphicsLayer {
                                    val sc = 0.75f + 0.25f * appear; scaleX = sc; scaleY = sc
                                    transformOrigin = TransformOrigin(0.5f, 1f)
                                }
                                .clip(shape).background(fill)
                                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { }
                                .padding(start = 8.dp, end = 8.dp, top = 18.dp, bottom = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Grid(Modifier.fillMaxWidth(), labelInk)
                            Spacer(Modifier.height(10.dp))
                            title(15f, FontWeight.Medium, Modifier)
                        }
                    },
                    modifier = Modifier.fillMaxSize(),
                ) { ms, c ->
                    val card = ms[0].measure(Constraints(maxWidth = c.maxWidth))
                    val margin = with(density) { 16.dp.roundToPx() }
                    val a = anchor ?: Rect(c.maxWidth / 2f, c.maxHeight * 0.7f, c.maxWidth / 2f, c.maxHeight * 0.7f)
                    val x = (a.center.x - card.width / 2f).toInt().coerceIn(margin, (c.maxWidth - card.width - margin).coerceAtLeast(margin))
                    val y = (a.bottom - card.height).toInt().coerceIn(margin * 4, (c.maxHeight - card.height - margin).coerceAtLeast(margin))
                    layout(c.maxWidth, c.maxHeight) { card.place(x, y) }
                }
            }
            FolderOpen.PANEL -> Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                title(if (style.folderGrid >= 3) 28f else 24f, FontWeight.SemiBold, Modifier.padding(bottom = 18.dp))
                Box(
                    Modifier.width(if (cols == 3) 300.dp else 330.dp)
                        .graphicsLayer { val sc = 0.7f + 0.3f * appear; scaleX = sc; scaleY = sc }
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { }
                ) {
                    Backdrop(style, shape, fill, Modifier.matchParentSize())
                    Grid(Modifier.padding(horizontal = 12.dp, vertical = 22.dp), style.labelCol)
                }
            }
        }
    }
}

private val categoryNames = linkedMapOf(
    android.content.pm.ApplicationInfo.CATEGORY_SOCIAL to "Sociální sítě",
    android.content.pm.ApplicationInfo.CATEGORY_PRODUCTIVITY to "Produktivita a finance",
    android.content.pm.ApplicationInfo.CATEGORY_GAME to "Hry",
    android.content.pm.ApplicationInfo.CATEGORY_VIDEO to "Zábava",
    android.content.pm.ApplicationInfo.CATEGORY_AUDIO to "Hudba a zvuk",
    android.content.pm.ApplicationInfo.CATEGORY_IMAGE to "Foto a video",
    android.content.pm.ApplicationInfo.CATEGORY_MAPS to "Cestování",
    android.content.pm.ApplicationInfo.CATEGORY_NEWS to "Informace a čtení",
)

private val symbolCategory = mapOf(
    "chat" to "Sociální sítě", "phone" to "Sociální sítě", "contacts" to "Sociální sítě", "mail" to "Produktivita a finance",
    "docs" to "Produktivita a finance", "note" to "Produktivita a finance", "tasks" to "Produktivita a finance", "calendar" to "Produktivita a finance",
    "wallet" to "Produktivita a finance", "files" to "Nástroje", "calculator" to "Nástroje", "settings" to "Nástroje", "clock" to "Nástroje",
    "alarm" to "Nástroje", "timer" to "Nástroje", "flash" to "Nástroje", "compass" to "Nástroje", "measure" to "Nástroje", "scan" to "Nástroje",
    "rec" to "Nástroje", "translate" to "Nástroje", "security" to "Nástroje", "weather" to "Informace a čtení", "news" to "Informace a čtení",
    "books" to "Informace a čtení", "reader" to "Informace a čtení", "music" to "Hudba a zvuk", "podcast" to "Hudba a zvuk", "radio" to "Hudba a zvuk",
    "video" to "Zábava", "games" to "Hry", "camera" to "Foto a video", "photos" to "Foto a video", "gallery" to "Foto a video", "paint" to "Kreativita",
    "maps" to "Cestování", "travel" to "Cestování", "browser" to "Nástroje", "store" to "Nástroje", "fitness" to "Zdraví a fitness",
    "food" to "Jídlo a nákupy", "buy" to "Jídlo a nákupy",
)

fun libraryGroups(apps: List<AppInfo>, suggest: List<AppInfo>): List<Pair<String, List<AppInfo>>> {
    val groups = LinkedHashMap<String, MutableList<AppInfo>>()
    for (a in apps) {
        val name = categoryNames[a.category] ?: a.symbol?.let { symbolCategory[it] } ?: "Ostatní"
        groups.getOrPut(name) { mutableListOf() } += a
    }
    val out = mutableListOf<Pair<String, List<AppInfo>>>()
    if (suggest.isNotEmpty()) out += "Návrhy" to suggest.take(4)
    out += groups.entries.sortedWith(compareBy({ it.key == "Ostatní" }, { -it.value.size })).map { it.key to it.value.toList() }
    return out
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppDrawer(
    style: SkinStyle,
    apps: List<AppInfo>,
    autoFocus: Boolean,
    title: String,
    modifier: Modifier,
    onLaunch: (AppInfo, Rect?) -> Unit,
    onLong: (AppInfo, Rect?) -> Unit,
    onClose: () -> Unit,
    hiddenCount: Int,
    suggest: List<AppInfo> = emptyList(),
    onOpenGroup: (IconItem) -> Unit = {},
) {
    var query by remember { mutableStateOf("") }
    val focus = remember { FocusRequester() }
    val fm = LocalFocusManager.current
    val font = style.font.family()
    val q = query.trim()
    val filtered = if (q.isEmpty()) apps else apps.filter { it.label.contains(q, ignoreCase = true) }
        .sortedBy { if (it.label.startsWith(q, ignoreCase = true)) 0 else 1 }
    val rects = remember { HashMap<String, Rect>() }
    val ink = style.drawerText?.toColor() ?: style.txt
    val bg = style.drawerBg?.toColor()?.copy(alpha = style.drawerBgAlpha)
    val drawerStyle = if (style.drawerText != null) style.copy(labelColor = style.drawerText, labelShadow = if (lum(ink) > 0.6f) 0.3f else 0f) else style

    LaunchedEffect(autoFocus) { if (autoFocus) { delay(180); runCatching { focus.requestFocus() } } }

    val searchBox = @Composable { mod: Modifier ->
        Row(
            mod.fillMaxWidth().padding(horizontal = 16.dp)
                .background(ink.copy(alpha = 0.09f), RoundedCornerShape(50))
                .border(1.dp, ink.copy(alpha = 0.06f), RoundedCornerShape(50))
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(SkinrIcons["hledat"], null, Modifier.size(19.dp), tint = ink.copy(alpha = 0.7f))
            Spacer(Modifier.width(10.dp))
            Box(Modifier.weight(1f)) {
                if (query.isEmpty()) Text(
                    if (style.drawerLayout == DrawerLayout.LIBRARY) "Knihovna aplikací" else "Hledat aplikace",
                    style = TextStyle(fontFamily = font, fontSize = 15.sp, color = ink.copy(alpha = 0.55f)),
                )
                BasicTextField(
                    query, { query = it }, singleLine = true,
                    textStyle = TextStyle(fontFamily = font, fontSize = 15.sp, color = ink),
                    cursorBrush = SolidColor(ink),
                    modifier = Modifier.fillMaxWidth().focusRequester(focus),
                )
            }
            if (query.isNotEmpty()) Icon(
                SkinrIcons["zavrit"], "Vymazat",
                Modifier.size(19.dp).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { query = "" },
                tint = ink.copy(alpha = 0.7f),
            )
        }
    }

    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    Box(modifier.pointerInput(Unit) { detectTapGestures { fm.clearFocus() } }) {
        if (bg != null) Box(Modifier.fillMaxSize().background(bg))
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            Box(
                Modifier.fillMaxWidth().height(26.dp).pointerInput(Unit) {
                    var total = 0f
                    detectVerticalDragGestures(onDragStart = { total = 0f }, onDragEnd = { if (total > 40f) onClose() }) { _, d -> total += d }
                },
                contentAlignment = Alignment.Center,
            ) {
                Box(Modifier.width(38.dp).height(4.dp).background(ink.copy(alpha = 0.3f), RoundedCornerShape(50)))
            }
            if (!style.drawerSearchBottom) { searchBox(Modifier); Spacer(Modifier.height(14.dp)) }
            val bottom = navBottom + (if (style.drawerSearchBottom) 80.dp else 24.dp)
            val cols = style.columns.coerceIn(3, 6)

            if (style.drawerLayout == DrawerLayout.LIBRARY && q.isEmpty()) {
                val groups = remember(apps, suggest) { libraryGroups(apps, suggest) }
                LazyVerticalGrid(
                    GridCells.Fixed(2), Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 19.dp, end = 19.dp, bottom = bottom),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(groups.size) { gi ->
                        val (name, list) = groups[gi]
                        LibraryCard(style, drawerStyle, name, list, ink, rects, onLaunch, onLong) {
                            onOpenGroup(IconItem(null, null, name, "lib:$name", folder = list.map { it.toItem() }))
                        }
                    }
                }
            } else if (style.drawerLayout == DrawerLayout.LIST || style.listLayout) {
                LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 26.dp, end = 26.dp, bottom = bottom)) {
                    items(filtered, key = { it.key }) { app ->
                        Text(
                            app.label,
                            style = TextStyle(fontFamily = font, fontSize = 22.sp, color = ink),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp)
                                .onGloballyPositioned { rects[app.key] = it.boundsInWindow() }
                                .combinedClickable(
                                    interactionSource = remember { MutableInteractionSource() }, indication = null,
                                    onClick = { onLaunch(app, rects[app.key]) }, onLongClick = { onLong(app, rects[app.key]) },
                                ),
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    GridCells.Fixed(cols),
                    Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 8.dp, end = 8.dp, bottom = bottom),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    if (style.drawerSuggest && q.isEmpty() && suggest.isNotEmpty()) {
                        items(suggest.take(cols).size, key = { "s$it" }) { i ->
                            val app = suggest[i]
                            Box(contentAlignment = Alignment.TopCenter) {
                                AppIcon(
                                    app.toItem(), drawerStyle, i,
                                    Modifier.onGloballyPositioned { rects["s_" + app.key] = it.boundsInWindow() },
                                    showLabel = true, sizeOverride = style.iconSize.coerceAtMost(54).dp,
                                    onClick = { onLaunch(app, rects["s_" + app.key]) },
                                    onLongClick = { onLong(app, rects["s_" + app.key]) },
                                )
                            }
                        }
                        item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }, key = "div") {
                            Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(1.dp).background(ink.copy(alpha = 0.12f)))
                        }
                    }
                    itemsIndexed(filtered, key = { _, a -> a.key }) { i, app ->
                        Box(Modifier.animateItem(), contentAlignment = Alignment.TopCenter) {
                            AppIcon(
                                app.toItem(), drawerStyle, i,
                                Modifier.onGloballyPositioned { rects[app.key] = it.boundsInWindow() },
                                showLabel = true,
                                sizeOverride = (style.iconSize.coerceAtMost(54)).dp,
                                onClick = { onLaunch(app, rects[app.key]) },
                                onLongClick = { onLong(app, rects[app.key]) },
                            )
                        }
                    }
                }
            }
        }
        if (style.drawerSearchBottom) {
            Box(Modifier.align(Alignment.BottomCenter).padding(bottom = navBottom + 14.dp)) { searchBox(Modifier) }
        }
        if (hiddenCount > 0 && q.isEmpty() && !style.drawerSearchBottom) {
            Text(
                "Skryté: $hiddenCount · obnovit",
                style = TextStyle(fontFamily = font, fontSize = 12.sp, color = ink.copy(alpha = 0.5f)),
                modifier = Modifier.align(Alignment.BottomCenter)
                    .padding(bottom = navBottom + 4.dp)
                    .clickable { SkinrStore.edit { it.copy(hidden = emptySet()) } },
            )
        }
    }
}

private fun lum(c: Color) = 0.299f * c.red + 0.587f * c.green + 0.114f * c.blue

/** Karta kategorie (knihovna iOS / chytrý šuplík Nothing): 3 velké ikony + shluk malých. */
@Composable
private fun LibraryCard(
    style: SkinStyle,
    drawerStyle: SkinStyle,
    name: String,
    list: List<AppInfo>,
    ink: Color,
    rects: HashMap<String, Rect>,
    onLaunch: (AppInfo, Rect?) -> Unit,
    onLong: (AppInfo, Rect?) -> Unit,
    onOpen: () -> Unit,
) {
    val cardShape = RoundedCornerShape(26.dp)
    val dark = lum(ink) > 0.6f && style.drawerBgAlpha >= 0.99f
    val cardFill = if (dark) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.16f)
    val big = list.size <= 4
    val shown = if (big) list else list.take(3)
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.fillMaxWidth().aspectRatio(1f).clip(cardShape).background(cardFill).padding(12.dp)) {
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                for (r in 0 until 2) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        for (c in 0 until 2) {
                            val i = r * 2 + c
                            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                if (i < shown.size) {
                                    val app = shown[i]
                                    AppIcon(
                                        app.toItem(), drawerStyle, i,
                                        Modifier.onGloballyPositioned { rects["l_" + app.key] = it.boundsInWindow() },
                                        showLabel = false, sizeOverride = 52.dp,
                                        onClick = { onLaunch(app, rects["l_" + app.key]) },
                                        onLongClick = { onLong(app, rects["l_" + app.key]) },
                                    )
                                } else if (!big && i == 3) {
                                    Box(
                                        Modifier.size(52.dp).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onOpen() }
                                    ) {
                                        Column(Modifier.fillMaxSize().padding(3.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            list.drop(3).take(4).chunked(2).forEach { row ->
                                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    row.forEachIndexed { j, a -> IconTile(a.toItem(), drawerStyle.copy(iconShadow = false), j, 21.dp) }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(5.dp))
        Text(name, maxLines = 1, style = TextStyle(fontFamily = style.font.family(), fontSize = 11.5.sp, fontWeight = FontWeight.Medium, color = ink))
    }
}

/** Kontextové menu, které vyroste z ikony. */
@Composable
fun ContextMenu(style: SkinStyle, title: String, anchor: Rect?, items: List<MenuItem>, appear: Float, onDismiss: () -> Unit) {
    val font = style.font.family()
    val cardBg = style.surf.copy(alpha = 0.97f)
    val density = androidx.compose.ui.platform.LocalDensity.current
    var below by remember { mutableStateOf(true) }
    Box(
        Modifier.fillMaxSize()
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onDismiss() }
    ) {
        Layout(
            content = {
                Column(
                    Modifier.widthIn(max = 260.dp)
                        .graphicsLayer {
                            alpha = appear.coerceIn(0f, 1f)
                            val s = 0.82f + 0.18f * appear
                            scaleX = s; scaleY = s
                            transformOrigin = TransformOrigin(0.5f, if (below) 0f else 1f)
                        }
                        .background(cardBg, RoundedCornerShape(22.dp))
                        .border(1.dp, style.txt.copy(alpha = 0.08f), RoundedCornerShape(22.dp))
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { }
                        .padding(vertical = 8.dp),
                ) {
                    Text(
                        title, maxLines = 1,
                        style = TextStyle(fontFamily = font, fontSize = 12.sp, color = style.txt.copy(alpha = 0.55f), fontWeight = FontWeight.SemiBold),
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp),
                    )
                    items.forEach { item ->
                        val c = if (item.danger) Color(0xFFFF5A5A) else style.txt
                        Row(
                            Modifier.fillMaxWidth().clickable { onDismiss(); item.action() }.padding(horizontal = 18.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(SkinrIcons[item.icon], null, Modifier.size(19.dp), tint = c.copy(alpha = 0.9f))
                            Spacer(Modifier.width(14.dp))
                            Text(item.label, style = TextStyle(fontFamily = font, fontSize = 15.sp, color = c, fontWeight = FontWeight.Medium))
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxSize(),
        ) { measurables, constraints ->
            val margin = with(density) { 16.dp.roundToPx() }
            val gap = with(density) { 10.dp.roundToPx() }
            val card = measurables[0].measure(Constraints(maxWidth = constraints.maxWidth - margin * 2, maxHeight = constraints.maxHeight - margin * 4))
            val sw = constraints.maxWidth; val sh = constraints.maxHeight
            val a = anchor ?: Rect(sw / 2f, sh / 2f, sw / 2f, sh / 2f)
            val x = (a.center.x - card.width / 2f).toInt().coerceIn(margin, (sw - card.width - margin).coerceAtLeast(margin))
            val fitsBelow = a.bottom + gap + card.height < sh - margin * 3
            below = fitsBelow
            val y = if (fitsBelow) (a.bottom + gap).toInt() else (a.top - gap - card.height).toInt().coerceAtLeast(margin * 3)
            layout(sw, sh) { card.place(x, y) }
        }
    }
}
