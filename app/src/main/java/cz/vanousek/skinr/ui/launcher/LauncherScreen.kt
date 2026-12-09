package cz.vanousek.skinr.ui.launcher

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.provider.AlarmClock
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cz.vanousek.skinr.SkinrActivity
import cz.vanousek.skinr.apps.AppInfo
import cz.vanousek.skinr.apps.AppRepository
import cz.vanousek.skinr.data.DrawerLayout
import cz.vanousek.skinr.data.SkinStyle
import cz.vanousek.skinr.data.SkinrState
import cz.vanousek.skinr.data.SkinrStore
import cz.vanousek.skinr.data.bg
import cz.vanousek.skinr.data.surf
import cz.vanousek.skinr.data.txt
import cz.vanousek.skinr.ui.theme.SkinrIcons
import cz.vanousek.skinr.ui.theme.family
import kotlinx.coroutines.delay

fun AppInfo.toItem() = IconItem(this, glyph, label, key)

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

private data class Menu(val title: String, val options: List<Pair<String, () -> Unit>>)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LauncherScreen(state: SkinrState, apps: List<AppInfo>, battery: Int, homeEvents: Int) {
    val style = state.current
    val context = LocalContext.current
    val view = LocalView.current
    var drawerOpen by remember { mutableStateOf(false) }
    var menu by remember { mutableStateOf<Menu?>(null) }
    var now by remember { mutableStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(60_000L - now % 60_000L + 50)
        }
    }
    LaunchedEffect(homeEvents) { drawerOpen = false; menu = null }

    val byKey = remember(apps) { apps.associateBy { it.key } }
    val home = (state.home ?: emptyList()).mapNotNull { byKey[it]?.toItem() }
    val dock = (state.dock ?: emptyList()).mapNotNull { byKey[it]?.toItem() }

    fun launch(app: AppInfo, rect: Rect?) {
        val r = rect?.let { android.graphics.Rect(it.left.toInt(), it.top.toInt(), it.right.toInt(), it.bottom.toInt()) }
        AppRepository.launch(context, app, view, r, style.openAnim, style.animations)
    }

    fun appMenu(app: AppInfo) {
        val onHome = app.key in (state.home ?: emptyList())
        val inDock = app.key in (state.dock ?: emptyList())
        val opts = mutableListOf<Pair<String, () -> Unit>>()
        opts += (if (onHome) "Odebrat z plochy" else "Přidat na plochu") to {
            val h = state.home ?: emptyList()
            SkinrStore.setHome(if (onHome) h - app.key else h + app.key)
        }
        opts += (if (inDock) "Odebrat z docku" else "Přidat do docku") to {
            val d = state.dock ?: emptyList()
            SkinrStore.setDock(if (inDock) d - app.key else (d + app.key).takeLast(6))
        }
        if (onHome) opts += "Posunout na začátek" to {
            val h = state.home ?: emptyList()
            SkinrStore.setHome(listOf(app.key) + (h - app.key))
        }
        opts += "Skrýt v šuplíku" to { SkinrStore.edit { it.copy(hidden = it.hidden + app.key) } }
        opts += "Informace o aplikaci" to { AppRepository.openInfo(context, app) }
        opts += "Odinstalovat" to { AppRepository.uninstall(context, app) }
        menu = Menu(app.label, opts)
    }

    val homeMenu = Menu(
        "Skinr", listOf(
            "Upravit styl" to { openSkinr(context, "editor") },
            "Galerie stylů" to { openSkinr(context, "gallery") },
            "Tapeta" to { openSkinr(context, "wallpaper") },
            "Nastavení" to { openSkinr(context, "settings") },
        )
    )

    val insets = WindowInsets.safeDrawing.asPaddingValues()

    Box(Modifier.fillMaxSize()) {
        SkinWallpaper(style)
        Box(
            Modifier.fillMaxSize()
                .pointerInput(Unit) {
                    var total = 0f
                    detectVerticalDragGestures(
                        onDragStart = { total = 0f },
                        onDragEnd = {
                            if (total < -60f) drawerOpen = true
                            else if (total > 60f) expandNotifications(context)
                        },
                        onVerticalDrag = { _, d -> total += d },
                    )
                }
                .pointerInput(Unit) {
                    detectTapGestures(onLongPress = { menu = homeMenu })
                }
        ) {
            HomeContent(
                style, home, dock, now, battery, insets,
                HomeCallbacks(
                    onApp = { item, rect -> item.app?.let { launch(it, rect) } },
                    onAppLong = { item -> item.app?.let { appMenu(it) } },
                    onOpenDrawer = { drawerOpen = true },
                    onClock = {
                        runCatching {
                            context.startActivity(Intent(AlarmClock.ACTION_SHOW_ALARMS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                        }
                    },
                )
            )
        }

        val dur = if (style.animations) (300 / style.animSpeed.coerceIn(0.25f, 3f)).toInt() else 0
        AnimatedVisibility(
            visible = drawerOpen,
            enter = slideInVertically(tween(dur)) { it / 3 } + fadeIn(tween(dur)),
            exit = slideOutVertically(tween(dur)) { it / 3 } + fadeOut(tween(dur)),
        ) {
            AppDrawer(
                style = style,
                apps = apps.filter { it.key !in state.hidden },
                onLaunch = { app, rect -> launch(app, rect) },
                onLong = { appMenu(it) },
                onClose = { drawerOpen = false },
                hiddenCount = state.hidden.size,
            )
        }

        menu?.let { m ->
            ActionSheet(style, m.title, m.options, onDismiss = { menu = null })
        }
    }

    BackHandler(enabled = drawerOpen || menu != null) {
        if (menu != null) menu = null else drawerOpen = false
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppDrawer(
    style: SkinStyle,
    apps: List<AppInfo>,
    onLaunch: (AppInfo, Rect?) -> Unit,
    onLong: (AppInfo) -> Unit,
    onClose: () -> Unit,
    hiddenCount: Int,
) {
    var query by remember { mutableStateOf("") }
    val focus = remember { FocusRequester() }
    val fm = LocalFocusManager.current
    val font = style.font.family()
    val filtered = if (query.isBlank()) apps else apps.filter { it.label.contains(query.trim(), ignoreCase = true) }
    val rects = remember { HashMap<String, Rect>() }

    Box(
        Modifier.fillMaxSize().background(style.bg.copy(alpha = 0.95f))
            .pointerInput(Unit) { detectTapGestures { fm.clearFocus() } }
    ) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            Box(
                Modifier.fillMaxWidth().height(28.dp).pointerInput(Unit) {
                    var total = 0f
                    detectVerticalDragGestures(onDragStart = { total = 0f }, onDragEnd = { if (total > 40f) onClose() }) { _, d -> total += d }
                },
                contentAlignment = Alignment.Center,
            ) {
                Box(Modifier.width(40.dp).height(4.dp).background(style.txt.copy(alpha = 0.3f), RoundedCornerShape(50)))
            }
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 18.dp)
                    .background(style.surf.copy(alpha = 0.85f), RoundedCornerShape(50))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(SkinrIcons["hledat"], null, Modifier.size(20.dp), tint = style.txt.copy(alpha = 0.7f))
                Spacer(Modifier.width(10.dp))
                Box(Modifier.weight(1f)) {
                    if (query.isEmpty()) Text("Hledat aplikace", style = TextStyle(fontFamily = font, fontSize = 15.sp, color = style.txt.copy(alpha = 0.5f)))
                    BasicTextField(
                        query, { query = it }, singleLine = true,
                        textStyle = TextStyle(fontFamily = font, fontSize = 15.sp, color = style.txt),
                        cursorBrush = SolidColor(style.txt),
                        modifier = Modifier.fillMaxWidth().focusRequester(focus),
                    )
                }
                Icon(
                    SkinrIcons["zavrit"], "Zavřít",
                    Modifier.size(20.dp).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                        if (query.isNotEmpty()) query = "" else onClose()
                    },
                    tint = style.txt.copy(alpha = 0.7f),
                )
            }
            Spacer(Modifier.height(10.dp))
            val bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 16.dp
            if (style.drawerLayout == DrawerLayout.LIST || style.listLayout) {
                LazyColumn(contentPadding = PaddingValues(start = 26.dp, end = 26.dp, bottom = bottom)) {
                    items(filtered, key = { it.key }) { app ->
                        Text(
                            app.label,
                            style = TextStyle(fontFamily = font, fontSize = 22.sp, color = style.txt),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp)
                                .onGloballyPositioned { rects[app.key] = it.boundsInWindow() }
                                .combinedClickable(
                                    interactionSource = remember { MutableInteractionSource() }, indication = null,
                                    onClick = { onLaunch(app, rects[app.key]) }, onLongClick = { onLong(app) },
                                ),
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    GridCells.Fixed(style.columns.coerceIn(3, 6)),
                    contentPadding = PaddingValues(start = 10.dp, end = 10.dp, bottom = bottom),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    itemsIndexed(filtered, key = { _, a -> a.key }) { i, app ->
                        Box(contentAlignment = Alignment.TopCenter) {
                            AppIcon(
                                app.toItem(), style, i,
                                Modifier.onGloballyPositioned { rects[app.key] = it.boundsInWindow() },
                                showLabel = true,
                                sizeOverride = (style.iconSize.coerceAtMost(54)).dp,
                                onClick = { onLaunch(app, rects[app.key]) },
                                onLongClick = { onLong(app) },
                            )
                        }
                    }
                }
            }
        }
        if (hiddenCount > 0 && query.isBlank()) {
            Text(
                "Skryté: $hiddenCount · obnovit",
                style = TextStyle(fontFamily = font, fontSize = 12.sp, color = style.txt.copy(alpha = 0.5f)),
                modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 4.dp)
                    .clickable { SkinrStore.edit { it.copy(hidden = emptySet()) } },
            )
        }
    }
}

@Composable
fun ActionSheet(style: SkinStyle, title: String, options: List<Pair<String, () -> Unit>>, onDismiss: () -> Unit) {
    Box(
        Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onDismiss() },
        contentAlignment = Alignment.BottomCenter,
    ) {
        Column(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(12.dp)
                .background(style.surf, RoundedCornerShape(28.dp))
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { }
                .padding(vertical = 14.dp),
        ) {
            Text(
                title, style = TextStyle(fontFamily = style.font.family(), fontSize = 13.sp, color = style.txt.copy(alpha = 0.6f), fontWeight = FontWeight.SemiBold),
                modifier = Modifier.padding(horizontal = 22.dp, vertical = 6.dp),
            )
            options.forEach { (label, action) ->
                Text(
                    label,
                    style = TextStyle(fontFamily = style.font.family(), fontSize = 17.sp, color = style.txt, fontWeight = FontWeight.Medium),
                    modifier = Modifier.fillMaxWidth().clickable { onDismiss(); action() }.padding(horizontal = 22.dp, vertical = 13.dp),
                )
            }
        }
    }
}
