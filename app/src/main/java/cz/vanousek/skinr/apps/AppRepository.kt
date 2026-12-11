package cz.vanousek.skinr.apps

import android.app.ActivityOptions
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Rect
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.UserHandle
import android.os.UserManager
import android.provider.AlarmClock
import android.provider.MediaStore
import android.provider.Settings
import android.provider.Telephony
import android.view.View
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import cz.vanousek.skinr.data.OpenAnim
import cz.vanousek.skinr.data.SkinrStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.text.Collator
import java.util.Locale

data class AppInfo(
    val key: String,
    val label: String,
    val packageName: String,
    val component: ComponentName,
    val user: UserHandle,
    val icon: ImageBitmap,
    val adaptive: Boolean,
    val mono: ImageBitmap?,
    val glyph: String?,
    val symbol: String? = null,
    val category: Int = -1,
)

object AppRepository {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val _apps = MutableStateFlow<List<AppInfo>>(emptyList())
    val apps: StateFlow<List<AppInfo>> = _apps
    private var started = false
    private lateinit var appContext: Context

    /** Klíčová slova pro přiřazení vlastních symbolů ze Skinr designu. */
    private val glyphKeywords = linkedMapOf(
        "telefon" to listOf("dialer", "phone", "telecom", "incallui"),
        "zpravy" to listOf("messag", "mms", "sms", "whatsapp", "telegram", "signal", "messenger"),
        "web" to listOf("chrome", "browser", "firefox", "opera", "brave", "edge", "duckduckgo", "vivaldi"),
        "fotoaparat" to listOf("camera", "kamera", "gcam"),
        "fotky" to listOf("photos", "gallery", "galerie", "album"),
        "mapy" to listOf("maps", "waze", "mapy", "navigation"),
        "hudba" to listOf("music", "spotify", "deezer", "tidal", "soundcloud", "player"),
        "kalendar" to listOf("calendar", "kalendar"),
        "posta" to listOf("gmail", "mail", "outlook", "email"),
        "hodiny" to listOf("deskclock", "clock", "alarm"),
        "poznamky" to listOf("keep", "notes", "notebook", "memo", "obsidian", "notion"),
        "nastaveni" to listOf("com.android.settings", "settings"),
        "hledat" to listOf("googlequicksearchbox", "search"),
        "kopirovat" to listOf("files", "documents", "filemanager"),
        "slunce" to listOf("weather", "pocasi"),
    )

    /** Klíčová slova pro plné symboly (pořadí = priorita). */
    private val symbolKeywords = linkedMapOf(
        "phone" to listOf("dialer", "phone", "telecom"),
        "contacts" to listOf("contacts", "kontakty"),
        "chat" to listOf("messag", "mms", "sms", "whatsapp", "telegram", "signal", "messenger", "discord", "chat"),
        "browser" to listOf("chrome", "browser", "firefox", "opera", "brave", "edge", "duckduckgo", "vivaldi", "safari"),
        "camera" to listOf("camera", "kamera", "gcam"),
        "photos" to listOf("photos", "album", "lightroom"),
        "gallery" to listOf("gallery", "galerie"),
        "maps" to listOf("maps", "waze", "mapy", "navigation"),
        "music" to listOf("music", "spotify", "deezer", "tidal", "soundcloud", "shazam"),
        "podcast" to listOf("podcast"),
        "radio" to listOf("radio"),
        "video" to listOf("youtube", "video", "netflix", "tiktok", "twitch", "disney", "hbo", "prime", "voyo", "oneplay"),
        "calendar" to listOf("calendar", "kalendar"),
        "mail" to listOf("gmail", "mail", "outlook", "email"),
        "alarm" to listOf("alarm"),
        "clock" to listOf("deskclock", "clock"),
        "timer" to listOf("timer", "stopwatch"),
        "note" to listOf("keep", "notes", "notebook", "memo", "obsidian", "notion"),
        "tasks" to listOf("tasks", "todo", "todoist", "ukoly"),
        "docs" to listOf("docs", "office", "word", "sheets", "excel", "drive", "pdf", "acrobat"),
        "files" to listOf("files", "documentsui", "filemanager", "fileexplorer"),
        "settings" to listOf("com.android.settings", "settings"),
        "store" to listOf("vending", "store", "galaxy.store", "appmarket"),
        "wallet" to listOf("wallet", "pay", "bank", "revolut", "george", "csob", "airbank", "kb.mobile", "moneta"),
        "fitness" to listOf("fit", "health", "strava", "garmin", "samsung.android.app.shealth"),
        "weather" to listOf("weather", "pocasi"),
        "calculator" to listOf("calculator", "kalkulack"),
        "translate" to listOf("translate", "deepl"),
        "news" to listOf("news", "zpravy", "novinky", "idnes", "seznam"),
        "books" to listOf("books", "kindle", "audible"),
        "reader" to listOf("reader", "readera", "moon+"),
        "security" to listOf("security", "vpn", "authenticator", "password", "bitwarden", "antivirus"),
        "scan" to listOf("scan", "lens", "qr"),
        "compass" to listOf("compass"),
        "flash" to listOf("flashlight", "torch"),
        "rec" to listOf("recorder", "soundrecorder", "voice"),
        "measure" to listOf("measure"),
        "food" to listOf("food", "wolt", "bolt.deliveryclient", "foodora", "damejidlo", "recipe"),
        "travel" to listOf("travel", "booking", "airbnb", "flight", "idos", "cd.cz", "regiojet", "uber", "bolt"),
        "buy" to listOf("shop", "alza", "amazon", "temu", "aliexpress", "shein", "vinted", "mall", "rohlik"),
        "paint" to listOf("paint", "draw", "sketch", "canva", "procreate", "ibis"),
        "games" to listOf("game", "roblox", "minecraft", "supercell", "brawl", "clash", "pubg", "fortnite"),
    )

    private fun symbolFor(pkg: String, label: String, glyph: String?, category: Int): String? {
        val hay = (pkg + " " + label).lowercase(Locale.ROOT)
        glyph?.let { g -> cz.vanousek.skinr.ui.theme.SkinrSymbols.fromLine[g]?.let { return it } }
        for ((sym, kws) in symbolKeywords) if (kws.any { hay.contains(it) }) return sym
        return when (category) {
            android.content.pm.ApplicationInfo.CATEGORY_GAME -> "games"
            android.content.pm.ApplicationInfo.CATEGORY_AUDIO -> "music"
            android.content.pm.ApplicationInfo.CATEGORY_VIDEO -> "video"
            android.content.pm.ApplicationInfo.CATEGORY_IMAGE -> "photos"
            android.content.pm.ApplicationInfo.CATEGORY_SOCIAL -> "chat"
            android.content.pm.ApplicationInfo.CATEGORY_NEWS -> "news"
            android.content.pm.ApplicationInfo.CATEGORY_MAPS -> "maps"
            android.content.pm.ApplicationInfo.CATEGORY_PRODUCTIVITY -> "docs"
            else -> null
        }
    }

    val homeGlyphs = listOf("fotky", "mapy", "hudba", "kalendar", "posta", "hodiny", "poznamky", "nastaveni")
    val dockGlyphs = listOf("telefon", "zpravy", "web", "fotoaparat")

    private var defaults: Map<String, String> = emptyMap()

    fun init(context: Context) {
        if (started) return
        started = true
        appContext = context.applicationContext
        val la = appContext.getSystemService(LauncherApps::class.java)
        la.registerCallback(object : LauncherApps.Callback() {
            override fun onPackageRemoved(packageName: String?, user: UserHandle?) = reload()
            override fun onPackageAdded(packageName: String?, user: UserHandle?) = reload()
            override fun onPackageChanged(packageName: String?, user: UserHandle?) = reload()
            override fun onPackagesAvailable(packageNames: Array<out String>?, user: UserHandle?, replacing: Boolean) = reload()
            override fun onPackagesUnavailable(packageNames: Array<out String>?, user: UserHandle?, replacing: Boolean) = reload()
        }, Handler(Looper.getMainLooper()))
        reload()
    }

    fun reload() {
        scope.launch {
            runCatching { load() }.onSuccess { list ->
                _apps.value = list
                ensureLayout(list)
            }
        }
    }

    private fun resolvePkg(pm: PackageManager, intent: Intent): String? = runCatching {
        pm.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)?.activityInfo?.packageName
    }.getOrNull()?.takeIf { it != "android" && !it.contains("resolver") }

    private fun computeDefaults(ctx: Context): Map<String, String> {
        val pm = ctx.packageManager
        fun sel(cat: String) = Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, cat)
        val m = mutableMapOf<String, String?>()
        m["telefon"] = resolvePkg(pm, Intent(Intent.ACTION_DIAL))
        m["zpravy"] = runCatching { Telephony.Sms.getDefaultSmsPackage(ctx) }.getOrNull() ?: resolvePkg(pm, sel(Intent.CATEGORY_APP_MESSAGING))
        m["web"] = resolvePkg(pm, Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com"))) ?: resolvePkg(pm, sel(Intent.CATEGORY_APP_BROWSER))
        m["fotoaparat"] = resolvePkg(pm, Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA))
        m["fotky"] = resolvePkg(pm, sel(Intent.CATEGORY_APP_GALLERY))
        m["mapy"] = resolvePkg(pm, sel(Intent.CATEGORY_APP_MAPS))
        m["hudba"] = resolvePkg(pm, sel(Intent.CATEGORY_APP_MUSIC))
        m["kalendar"] = resolvePkg(pm, sel(Intent.CATEGORY_APP_CALENDAR))
        m["posta"] = resolvePkg(pm, sel(Intent.CATEGORY_APP_EMAIL))
        m["hodiny"] = resolvePkg(pm, Intent(AlarmClock.ACTION_SHOW_ALARMS))
        m["nastaveni"] = resolvePkg(pm, Intent(Settings.ACTION_SETTINGS))
        @Suppress("UNCHECKED_CAST")
        return m.filterValues { it != null } as Map<String, String>
    }

    private fun glyphFor(pkg: String, label: String): String? {
        defaults.entries.firstOrNull { it.value == pkg }?.let { return it.key }
        val hay = (pkg + " " + label).lowercase(Locale.ROOT)
        for ((g, kws) in glyphKeywords) if (kws.any { hay.contains(it) }) return g
        return null
    }

    private fun load(): List<AppInfo> {
        val ctx = appContext
        val la = ctx.getSystemService(LauncherApps::class.java)
        val um = ctx.getSystemService(UserManager::class.java)
        defaults = runCatching { computeDefaults(ctx) }.getOrDefault(emptyMap())
        val size = 144
        val out = ArrayList<AppInfo>()
        val dpi = ctx.resources.displayMetrics.densityDpi
        for (user in um.userProfiles) {
            val list = runCatching { la.getActivityList(null, user) }.getOrNull() ?: continue
            for (info in list) {
                if (info.componentName.packageName == ctx.packageName && info.componentName.className.endsWith("SkinrActivity").not()) continue
                val label = info.label?.toString() ?: info.componentName.packageName
                val d = runCatching { info.getIcon(dpi) }.getOrNull() ?: continue
                val adaptive = d is AdaptiveIconDrawable
                val icon = drawIcon(d, size)
                val sysMono = if (Build.VERSION.SDK_INT >= 33 && d is AdaptiveIconDrawable && d.monochrome != null) {
                    runCatching { drawLayer(d.monochrome!!, size) }.getOrNull()
                } else null
                val mono = sysMono ?: runCatching { autoMono(icon) }.getOrNull()
                val key = info.componentName.flattenToShortString() + "#" + user.hashCode()
                val glyph = glyphFor(info.componentName.packageName, label)
                val cat = runCatching { info.applicationInfo.category }.getOrDefault(-1)
                out += AppInfo(
                    key = key, label = label, packageName = info.componentName.packageName,
                    component = info.componentName, user = user,
                    icon = icon.asImageBitmap(), adaptive = adaptive,
                    mono = mono?.asImageBitmap(), glyph = glyph,
                    symbol = symbolFor(info.componentName.packageName, label, glyph, cat), category = cat,
                )
            }
        }
        val coll = Collator.getInstance(Locale("cs"))
        return out.sortedWith { a, b -> coll.compare(a.label, b.label) }
    }

    /**
     * Vyrobí jednobarevnou masku z libovolné ikony: zjistí barvu pozadí (okraj ikony)
     * a všechno, co se od ní liší, se stane symbolem. Funguje i pro ikony bez „themed“ verze.
     */
    private fun autoMono(src: Bitmap): Bitmap {
        val w = src.width; val h = src.height
        val px = IntArray(w * h)
        src.getPixels(px, 0, w, 0, 0, w, h)
        // barva pozadí = medián neprůhledných pixelů v okrajovém prstenci
        val ring = ArrayList<Int>()
        val inset = (w * 0.10f).toInt()
        val band = (w * 0.06f).toInt().coerceAtLeast(2)
        for (y in inset until h - inset) for (x in inset until w - inset) {
            val edge = x < inset + band || x >= w - inset - band || y < inset + band || y >= h - inset - band
            if (!edge) continue
            val c = px[y * w + x]
            if ((c ushr 24) > 200) ring += c
        }
        val out = IntArray(w * h)
        if (ring.size < 20) {
            // průhledné pozadí – symbol je samotný tvar ikony
            for (i in px.indices) out[i] = (px[i] ushr 24) shl 24 or 0xFFFFFF
        } else {
            fun med(sh: Int) = ring.map { (it shr sh) and 0xFF }.sorted()[ring.size / 2]
            val br = med(16); val bgc = med(8); val bb = med(0)
            for (i in px.indices) {
                val c = px[i]
                val a = c ushr 24
                if (a == 0) continue
                val dr = ((c shr 16) and 0xFF) - br
                val dg = ((c shr 8) and 0xFF) - bgc
                val db = (c and 0xFF) - bb
                val dist = kotlin.math.sqrt((dr * dr + dg * dg + db * db).toFloat())
                val k = ((dist - 38f) / 55f).coerceIn(0f, 1f)
                val alpha = (a * k).toInt()
                out[i] = (alpha shl 24) or 0xFFFFFF
            }
        }
        // zmenšit symbol na střed, ať sedí s ostatními
        val full = Bitmap.createBitmap(out, w, h, Bitmap.Config.ARGB_8888)
        val res = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(res)
        val m = (w * 0.16f)
        c.drawBitmap(full, null, android.graphics.RectF(m, m, w - m, h - m), android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG))
        return res
    }

    private fun drawIcon(d: Drawable, size: Int): Bitmap {
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        if (d is AdaptiveIconDrawable) {
            val b = Rect(-size / 4, -size / 4, size + size / 4, size + size / 4)
            d.background?.let { it.bounds = b; it.draw(c) }
            d.foreground?.let { it.bounds = b; it.draw(c) }
        } else {
            d.setBounds(0, 0, size, size)
            d.draw(c)
        }
        return bmp
    }

    private fun drawLayer(d: Drawable, size: Int): Bitmap {
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        d.bounds = Rect(-size / 4, -size / 4, size + size / 4, size + size / 4)
        d.draw(c)
        return bmp
    }

    /** Při prvním spuštění vyplní plochu a dock výchozími aplikacemi. */
    private fun ensureLayout(list: List<AppInfo>) {
        val st = SkinrStore.state.value
        if ((st.home != null || st.pages != null) && st.dock != null) return
        fun pick(g: String, used: Set<String>): AppInfo? {
            val pkg = defaults[g]
            return list.firstOrNull { it.packageName == pkg && it.key !in used }
                ?: list.firstOrNull { it.glyph == g && it.key !in used }
        }
        val used = mutableSetOf<String>()
        val dock = dockGlyphs.mapNotNull { g -> pick(g, used)?.also { used += it.key }?.key }
        val home = homeGlyphs.mapNotNull { g -> pick(g, used)?.also { used += it.key }?.key }.toMutableList()
        for (a in list) {
            if (home.size >= 8) break
            if (a.key !in used && a.packageName != appContext.packageName) { home += a.key; used += a.key }
        }
        SkinrStore.edit { it.copy(pages = it.pages ?: listOf(it.home ?: home), home = null, dock = it.dock ?: dock) }
    }

    fun launch(context: Context, app: AppInfo, view: View?, rect: Rect?, anim: OpenAnim, animations: Boolean) {
        val la = context.getSystemService(LauncherApps::class.java)
        val opts: android.os.Bundle? = if (!animations || anim == OpenAnim.NONE) {
            ActivityOptions.makeCustomAnimation(context, 0, 0).toBundle()
        } else when (anim) {
            OpenAnim.ZOOM -> if (view != null && rect != null) {
                val loc = IntArray(2)
                view.getLocationInWindow(loc)
                ActivityOptions.makeClipRevealAnimation(view, rect.left - loc[0], rect.top - loc[1], rect.width(), rect.height()).toBundle()
            } else null
            OpenAnim.FADE -> ActivityOptions.makeCustomAnimation(context, android.R.anim.fade_in, android.R.anim.fade_out).toBundle()
            OpenAnim.SLIDE -> ActivityOptions.makeCustomAnimation(context, android.R.anim.slide_in_left, android.R.anim.fade_out).toBundle()
            OpenAnim.NONE -> null
        }
        try {
            la.startMainActivity(app.component, app.user, rect, opts)
        } catch (e: Exception) {
            try {
                context.packageManager.getLaunchIntentForPackage(app.packageName)?.let {
                    it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(it)
                }
            } catch (_: ActivityNotFoundException) {
            }
        }
    }

    fun openInfo(context: Context, app: AppInfo) {
        runCatching {
            context.getSystemService(LauncherApps::class.java).startAppDetailsActivity(app.component, app.user, null, null)
        }
    }

    fun uninstall(context: Context, app: AppInfo) {
        runCatching {
            val i = Intent(Intent.ACTION_DELETE, Uri.parse("package:" + app.packageName))
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(i)
        }
    }
}
