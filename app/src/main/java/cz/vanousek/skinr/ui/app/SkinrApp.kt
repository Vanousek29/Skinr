package cz.vanousek.skinr.ui.app

import android.app.role.RoleManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cz.vanousek.skinr.LauncherActivity
import cz.vanousek.skinr.data.Presets
import cz.vanousek.skinr.data.SkinStyle
import cz.vanousek.skinr.data.SkinrStore
import cz.vanousek.skinr.data.toColor
import cz.vanousek.skinr.ui.launcher.PhonePreview
import cz.vanousek.skinr.ui.theme.C
import cz.vanousek.skinr.ui.theme.SkinrIcons
import cz.vanousek.skinr.ui.theme.T
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

sealed interface Screen {
    data object Onboarding : Screen
    data object Gallery : Screen
    data class Detail(val id: String) : Screen
    data class Editor(val base: SkinStyle, val tab: Int = 0) : Screen
    data object Settings : Screen
}

fun goHome(context: Context) {
    val i = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(i)
}

fun isDefaultLauncher(context: Context): Boolean {
    val i = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
    val res = context.packageManager.resolveActivity(i, 0)
    return res?.activityInfo?.packageName == context.packageName
}

fun toast(context: Context, text: String) = Toast.makeText(context, text, Toast.LENGTH_SHORT).show()

@Composable
fun SkinrApp(openTarget: Pair<String, Long>?) {
    val state by SkinrStore.state.collectAsStateWithLifecycle()
    val stack = remember { mutableStateListOf<Screen>(if (SkinrStore.state.value.onboarded) Screen.Gallery else Screen.Onboarding) }
    val context = LocalContext.current

    fun push(s: Screen) { stack.add(s) }
    fun pop() { if (stack.size > 1) stack.removeAt(stack.lastIndex) else (context as? android.app.Activity)?.finish() }
    fun reset(s: Screen) { stack.clear(); stack.add(s) }

    LaunchedEffect(openTarget) {
        val t = openTarget?.first ?: return@LaunchedEffect
        if (!SkinrStore.state.value.onboarded) return@LaunchedEffect
        when (t) {
            "editor" -> reset(Screen.Gallery).also { push(Screen.Editor(SkinrStore.state.value.current)) }
            "wallpaper" -> reset(Screen.Gallery).also { push(Screen.Editor(SkinrStore.state.value.current, 2)) }
            "settings" -> reset(Screen.Gallery).also { push(Screen.Settings) }
            else -> reset(Screen.Gallery)
        }
    }

    BackHandler(enabled = stack.size > 1) { pop() }

    Box(Modifier.fillMaxSize().background(C.bg)) {
        AnimatedContent(
            targetState = stack.last(),
            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
            label = "screen",
        ) { screen ->
            when (screen) {
                Screen.Onboarding -> Onboarding(onDone = { home ->
                    SkinrStore.edit { it.copy(onboarded = true) }
                    reset(Screen.Gallery)
                    if (home) goHome(context)
                })
                Screen.Gallery -> Gallery(
                    state.current, SkinrStore.allStyles(state), state.custom, state.favorites,
                    onOpen = { push(Screen.Detail(it.id)) },
                    onNew = { push(Screen.Editor(state.current.copy(id = SkinrStore.newId(), name = SkinrStore.nextCustomName(), builtIn = false))) },
                    onSettings = { push(Screen.Settings) },
                )
                is Screen.Detail -> {
                    val st = SkinrStore.allStyles(state).firstOrNull { it.id == screen.id }
                    if (st == null) LaunchedEffect(Unit) { pop() } else Detail(
                        st, active = state.current.id == st.id, favorite = st.id in state.favorites,
                        onBack = { pop() },
                        onEdit = { push(Screen.Editor(st)) },
                        onApply = {
                            SkinrStore.apply(st)
                            toast(context, "Styl ${st.name} použit")
                            if (isDefaultLauncher(context)) goHome(context)
                        },
                        onFavorite = { SkinrStore.toggleFavorite(st.id) },
                        onShare = { shareStyle(context, st) },
                        onDelete = { SkinrStore.deleteCustom(st.id); pop() },
                    )
                }
                is Screen.Editor -> Editor(screen.base, screen.tab, onClose = { pop() }, onSaved = { saved ->
                    pop()
                    if (stack.last() is Screen.Detail) { pop(); push(Screen.Detail(saved.id)) }
                })
                Screen.Settings -> SettingsScreen(onBack = { pop() }, onImported = { push(Screen.Detail(it.id)) }, onOnboarding = { reset(Screen.Onboarding) })
            }
        }
    }
}

fun shareStyle(context: Context, style: SkinStyle) {
    val text = SkinrStore.export(style)
    val i = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text).putExtra(Intent.EXTRA_SUBJECT, "Skinr styl ${style.name}")
    context.startActivity(Intent.createChooser(i, "Sdílet styl").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}

@Composable
private fun Logo(modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(SkinrIcons.logo, null, Modifier.size(28.dp), tint = Color.Unspecified)
        Spacer(Modifier.width(6.dp))
        Text("Skinr", style = T.section.copy(fontSize = T.section.fontSize * 1.1f))
    }
}

@Composable
private fun Dots(count: Int, active: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        repeat(count) { i ->
            Box(Modifier.width(if (i <= active) 22.dp else 22.dp).height(4.dp).clip(RoundedCornerShape(2.dp)).background(if (i <= active) C.primary else C.control))
        }
    }
}

// ---------------- Onboarding ----------------

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Onboarding(onDone: (goHome: Boolean) -> Unit) {
    var step by remember { mutableIntStateOf(0) }
    val context = LocalContext.current
    val roleLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { step = 1 }
    var chosen by remember { mutableStateOf(Presets.proud) }

    BackHandler(enabled = step > 0) { step-- }

    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        Row(Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            if (step == 0) Logo() else CircleIconButton("zpet") { step-- }
            Spacer(Modifier.weight(1f))
            Dots(3, step)
        }
        when (step) {
            0 -> {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    PhonePreview(Presets.pastel, Modifier.width(120.dp).offset(x = (-95).dp, y = 14.dp).rotate(-9f))
                    PhonePreview(Presets.glass, Modifier.width(120.dp).offset(x = 95.dp, y = 14.dp).rotate(9f))
                    PhonePreview(Presets.proud, Modifier.width(160.dp), borderColor = Color.Black, borderWidth = 3.dp)
                }
                Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Tvoje plocha.", style = T.display, textAlign = TextAlign.Center)
                    Text("Tvoje pravidla.", style = T.display.copy(color = C.primary), textAlign = TextAlign.Center)
                    Spacer(Modifier.height(14.dp))
                    Text("Nastav Skinr jako výchozí launcher, ať se po návratu domů zobrazí tvoje plocha.", style = T.body, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(22.dp))
                    PrimaryButton("Nastavit jako výchozí", Modifier.fillMaxWidth(), trailing = "dale") {
                        if (isDefaultLauncher(context)) { step = 1; return@PrimaryButton }
                        val intent = if (Build.VERSION.SDK_INT >= 29) {
                            val rm = context.getSystemService(RoleManager::class.java)
                            if (rm.isRoleAvailable(RoleManager.ROLE_HOME) && !rm.isRoleHeld(RoleManager.ROLE_HOME)) rm.createRequestRoleIntent(RoleManager.ROLE_HOME) else null
                        } else null
                        try {
                            roleLauncher.launch(intent ?: Intent(Settings.ACTION_HOME_SETTINGS))
                        } catch (e: Exception) {
                            step = 1
                        }
                    }
                    TextLink("Teď ne", color = C.secondary) { step = 1 }
                    Spacer(Modifier.height(10.dp))
                }
            }
            1 -> {
                Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Vyber si styl", style = T.pageTitle, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(6.dp))
                    Text("Později můžeš změnit každý detail.", style = T.body, textAlign = TextAlign.Center)
                }
                val pager = rememberPagerState { Presets.all.size }
                LaunchedEffect(pager.currentPage) { chosen = Presets.all[pager.currentPage] }
                HorizontalPager(
                    pager, Modifier.weight(1f).fillMaxWidth().padding(vertical = 18.dp),
                    contentPadding = PaddingValues(horizontal = 90.dp), pageSpacing = 12.dp,
                ) { page ->
                    val off = ((pager.currentPage - page) + pager.currentPageOffsetFraction).absoluteValue.coerceIn(0f, 1f)
                    Box(Modifier.fillMaxSize().scale(lerp(1f, 0.86f, off)), contentAlignment = Alignment.Center) {
                        PhonePreview(
                            Presets.all[page], Modifier.fillMaxWidth(),
                            borderColor = if (page == pager.currentPage) C.primary else Color.Transparent,
                            borderWidth = 3.dp,
                        )
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Icon(SkinrIcons["potvrdit"], null, Modifier.size(18.dp).clip(CircleShape).background(C.primary).padding(3.dp), tint = C.onPrimary)
                    Spacer(Modifier.width(8.dp))
                    Text(chosen.name, style = T.button.copy(color = C.text))
                }
                Spacer(Modifier.height(18.dp))
                PrimaryButton("Pokračovat", Modifier.fillMaxWidth().padding(horizontal = 24.dp), trailing = "dale") {
                    SkinrStore.apply(chosen)
                    step = 2
                }
                Spacer(Modifier.height(16.dp))
            }
            else -> {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Box(Modifier.size(300.dp).border(1.dp, C.divider, CircleShape))
                    Box(Modifier.size(230.dp).border(1.dp, C.divider.copy(alpha = 0.6f), CircleShape))
                    PhonePreview(chosen, Modifier.width(150.dp), borderColor = Color.Black, borderWidth = 3.dp)
                    Box(Modifier.align(Alignment.Center).padding(top = 300.dp).size(54.dp).clip(CircleShape).background(C.primary), contentAlignment = Alignment.Center) {
                        Icon(SkinrIcons["potvrdit"], null, Modifier.size(28.dp), tint = C.onPrimary)
                    }
                }
                Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Máš hotovo!", style = T.pageTitle, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(10.dp))
                    Text("Styl ${chosen.name} je připravený. Kdykoli si ho můžeš upravit v editoru.", style = T.body, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(22.dp))
                    PrimaryButton("Zobrazit plochu", Modifier.fillMaxWidth(), icon = "plocha") { onDone(true) }
                    TextLink("Prozkoumat styly") { onDone(false) }
                    Spacer(Modifier.height(10.dp))
                }
            }
        }
    }
}

// ---------------- Galerie ----------------

@Composable
fun Gallery(
    current: SkinStyle,
    all: List<SkinStyle>,
    custom: List<SkinStyle>,
    favorites: Set<String>,
    onOpen: (SkinStyle) -> Unit,
    onNew: () -> Unit,
    onSettings: () -> Unit,
) {
    var filter by remember { mutableStateOf("Vše") }
    val shown = Presets.all.filter { filter == "Vše" || it.category == filter }
        .sortedByDescending { it.id in favorites }
    val context = LocalContext.current

    LazyVerticalGrid(
        GridCells.Fixed(2),
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 40.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(span = { GridItemSpan(2) }) {
            Column(Modifier.statusBarsPadding()) {
                Row(Modifier.fillMaxWidth().height(64.dp), verticalAlignment = Alignment.CenterVertically) {
                    Logo()
                    Spacer(Modifier.weight(1f))
                    CircleIconButton("plocha") { if (isDefaultLauncher(context)) goHome(context) else toast(context, "Nejdřív nastav Skinr jako výchozí launcher") }
                    Spacer(Modifier.width(8.dp))
                    CircleIconButton("nastaveni", onClick = onSettings)
                }
                Text("Galerie stylů", style = T.pageTitle)
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Presets.filters.forEach { f -> FilterChip(f, f == filter) { filter = f } }
                }
                Spacer(Modifier.height(4.dp))
            }
        }
        items(shown, key = { it.id }) { st ->
            StyleCard(st, st.id == current.id, st.id in favorites, onClick = { onOpen(st) }, onFav = { SkinrStore.toggleFavorite(st.id) })
        }
        item(span = { GridItemSpan(2) }) {
            Column {
                Spacer(Modifier.height(12.dp))
                Text("Moje styly", style = T.section)
            }
        }
        val mine = buildList {
            if (custom.none { it.id == current.id } && Presets.all.none { it.id == current.id }) add(current)
            addAll(custom)
        }
        items(mine, key = { "m_" + it.id }) { st ->
            MiniStyleCard(st, active = st.id == current.id) { onOpen(st) }
        }
        item(key = "new") {
            Row(
                Modifier.fillMaxWidth().height(86.dp).clip(RoundedCornerShape(21.dp)).background(C.surface).clickable(onClick = onNew).padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(44.dp, 62.dp).clip(RoundedCornerShape(10.dp)).background(C.control), contentAlignment = Alignment.Center) {
                    Icon(SkinrIcons["pridat"], null, Modifier.size(22.dp), tint = C.primary)
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Nový styl", style = T.setting.copy(fontWeight = T.button.fontWeight))
                    Text("Vytvořit", style = T.body)
                }
            }
        }
    }
}

@Composable
private fun StyleCard(style: SkinStyle, active: Boolean, fav: Boolean, onClick: () -> Unit, onFav: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(21.dp)).background(C.surface)
            .border(if (active) 2.dp else 0.dp, if (active) C.primary else Color.Transparent, RoundedCornerShape(21.dp))
            .clickable(onClick = onClick).padding(8.dp)
    ) {
        PhonePreview(style, Modifier.fillMaxWidth(), corner = 16.dp)
        Row(Modifier.fillMaxWidth().padding(start = 6.dp, top = 10.dp, bottom = 2.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(style.name, style = T.setting.copy(fontWeight = T.button.fontWeight), maxLines = 1)
                if (active) Text("Aktivní", style = T.tab.copy(color = C.primary))
            }
            Icon(
                if (fav) SkinrIcons.heartFilled else SkinrIcons["oblibene"], "Oblíbené",
                Modifier.size(32.dp).clip(CircleShape).clickable(onClick = onFav).padding(6.dp),
                tint = if (fav) C.primary else C.text,
            )
        }
    }
}

@Composable
private fun MiniStyleCard(style: SkinStyle, active: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(86.dp).clip(RoundedCornerShape(21.dp)).background(C.surface)
            .border(if (active) 1.5.dp else 0.dp, if (active) C.primary else Color.Transparent, RoundedCornerShape(21.dp))
            .clickable(onClick = onClick).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PhonePreview(style, Modifier.width(32.dp), corner = 6.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(style.name, style = T.setting.copy(fontWeight = T.button.fontWeight), maxLines = 1)
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (active) { Box(Modifier.size(6.dp).clip(CircleShape).background(C.primary)); Spacer(Modifier.width(5.dp)) }
                Text(if (active) "Aktivní" else style.category, style = T.body)
            }
        }
    }
}

// ---------------- Detail ----------------

@Composable
fun Detail(
    style: SkinStyle,
    active: Boolean,
    favorite: Boolean,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onApply: () -> Unit,
    onFavorite: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit,
) {
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        TopBar("Detail stylu", onBack) {
            if (!style.builtIn) { CircleIconButton("odebrat", onClick = onDelete); Spacer(Modifier.width(8.dp)) }
            CircleIconButton("kopirovat", onClick = onShare)
            Spacer(Modifier.width(8.dp))
            CircleIconButton(if (favorite) "oblibene" else "oblibene", bg = if (favorite) C.primary else C.control, tint = if (favorite) C.onPrimary else C.text, onClick = onFavorite)
        }
        Box(Modifier.weight(1f).fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
            PhonePreview(style, Modifier.fillMaxHeight(), corner = 28.dp, borderColor = Color.Black, borderWidth = 3.dp)
        }
        Column(Modifier.padding(horizontal = 20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(style.name, style = T.pageTitle, modifier = Modifier.weight(1f), maxLines = 1)
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    style.wallColors.take(4).forEach { ColorDot(it.toColor(), 22.dp) }
                }
            }
            Spacer(Modifier.height(4.dp))
            val info = listOf(
                if (style.category == "Světlé") "Světlý styl" else if (style.category == "Tmavé") "Tmavý styl" else style.category,
                if (style.listLayout) "seznam" else "${style.columns} sloupce",
                "Ikony ${style.iconMode.label}",
            ).joinToString("  •  ")
            Text(info, style = T.body)
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SecondaryButton("Upravit", Modifier.weight(1f), icon = "upravit", onClick = onEdit)
                PrimaryButton(if (active) "Použito" else "Použít", Modifier.weight(1f), icon = "potvrdit", onClick = onApply)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}


// ---------------- Nastavení ----------------

@Composable
fun SettingsScreen(onBack: () -> Unit, onImported: (SkinStyle) -> Unit, onOnboarding: () -> Unit) {
    val context = LocalContext.current
    val state by SkinrStore.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        TopBar("Nastavení", onBack)
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Card {
                val def = isDefaultLauncher(context)
                SettingsItem("Výchozí launcher", if (def) "Skinr je nastavený jako plocha" else "Klepni a vyber Skinr") {
                    runCatching { context.startActivity(Intent(Settings.ACTION_HOME_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                }
                Divider()
                SettingsItem("Zobrazit plochu", "Otevře launcher Skinr") {
                    context.startActivity(Intent(context, LauncherActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }
            }
            Card {
                SettingsItem("Importovat styl ze schránky", "Vlož styl, který ti někdo poslal") {
                    val cm = context.getSystemService(ClipboardManager::class.java)
                    val text = cm.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
                    val st = SkinrStore.import(text)
                    if (st == null) toast(context, "Ve schránce není platný styl") else {
                        val saved = SkinrStore.saveCustom(st)
                        toast(context, "Styl ${saved.name} importován")
                        onImported(saved)
                    }
                }
                Divider()
                SettingsItem("Kopírovat aktivní styl", "Zkopíruje styl ${state.current.name} jako text") {
                    val cm = context.getSystemService(ClipboardManager::class.java)
                    cm.setPrimaryClip(ClipData.newPlainText("Skinr styl", SkinrStore.export(state.current)))
                    toast(context, "Zkopírováno")
                }
            }
            Card {
                SettingsItem("Obnovit skryté aplikace", "Skryto: ${state.hidden.size}") {
                    SkinrStore.edit { it.copy(hidden = emptySet()) }
                }
                Divider()
                SettingsItem("Resetovat plochu", "Vrátí výchozí rozmístění ikon") {
                    SkinrStore.edit { it.copy(home = null, pages = null, dock = null) }
                    scope.launch { cz.vanousek.skinr.apps.AppRepository.reload() }
                    toast(context, "Plocha resetována")
                }
                Divider()
                SettingsItem("Znovu projít úvod", null, onOnboarding)
            }
            Text("Skinr · verze ${runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: ""}", style = T.body, modifier = Modifier.padding(8.dp))
        }
    }
}

@Composable
private fun SettingsItem(title: String, subtitle: String?, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = T.setting)
            if (subtitle != null) Text(subtitle, style = T.body)
        }
        Icon(SkinrIcons["sipka_vpravo"], null, Modifier.size(18.dp), tint = C.secondary)
    }
}
