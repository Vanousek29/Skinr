package cz.vanousek.skinr.ui.theme

import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/** Ikony ze Skinr designu (24×24, tah 1.85). */
object SkinrIcons {
    private class G(val d: String, val w: Float)

    private val raw: Map<String, G> = mapOf(
    "animace" to G("m12 4 9 8-9 8V4ZM3 6h5M1.5 12H8M3 18h5", 1.85f),
    "barvy" to G("M12 21.5A9.5 9.5 0 1 1 21.5 12c0 2.6-1.9 4.2-4.5 4.2h-2.2q-2 0-1.2 2c.9 2-.2 3.3-1.6 3.3ZM7 10h.2M12 7h.2M17 10h.2M8 15h.2", 1.85f),
    "dale" to G("M4 12h16m-7-7 7 7-7 7", 1.85f),
    "dock" to G("M3 13q0-2 2-2h14q2 0 2 2v5q0 2-2 2H5q-2 0-2-2ZM7 15.5h.2m4.7 0h.2m4.7 0h.2M4 5h16", 1.85f),
    "font" to G("M2 19 8 4h1l6 15M4.3 14h8.5m8.7-1.5V19m0-3.4a3.35 3.35 0 1 1-6.7 0 3.35 3.35 0 1 1 6.7 0Z", 1.85f),
    "fotky" to G("M6 2.7h12q3.3 0 3.3 3.3v12q0 3.3-3.3 3.3H6q-3.3 0-3.3-3.3V6q0-3.3 3.3-3.3Zm-3.3 14 4.7-4.6q1-1 2 0l2.4 2.4 3.7-3.5q1-1 2 0l3.8 3.8M10 8a1.7 1.7 0 1 1-3.4 0A1.7 1.7 0 1 1 10 8Z", 1.85f),
    "fotoaparat" to G("M5 6.8h1.7L8.4 4h7.2l1.7 2.8H19q2.6 0 2.6 2.6v8Q21.6 20 19 20H5q-2.6 0-2.6-2.6v-8Q2.4 6.8 5 6.8ZM15.8 13a3.8 3.8 0 1 1-7.6 0 3.8 3.8 0 1 1 7.6 0Z", 1.85f),
    "hledat" to G("M18.5 10.5a8 8 0 1 1-16 0 8 8 0 1 1 16 0Zm-2 5.6 5 5", 1.85f),
    "hodiny" to G("M21.3 12A9.3 9.3 0 1 1 2.7 12a9.3 9.3 0 1 1 18.6 0ZM12 6.5V12l3.8 2.2", 1.85f),
    "hudba" to G("M9 17.5V5.3l11-2.4v12.3M9 9l11-2.5M9 17.4c0 4.5-6.4 5.1-6.4 1.2C2.6 16 6.3 15.1 9 15.5Zm11-2.2c0 4.5-6.4 5.1-6.4 1.2 0-2.6 3.7-3.5 6.4-3.1Z", 1.85f),
    "ikony" to G("M10 6.5a3.5 3.5 0 1 1-7 0 3.5 3.5 0 1 1 7 0ZM15 3h5q1 0 1 1v5q0 1-1 1h-5q-1 0-1-1V4q0-1 1-1ZM6.5 13.5l4.2 7.5H2.3ZM21 17.5a3.5 3.5 0 1 1-7 0 3.5 3.5 0 1 1 7 0Z", 1.85f),
    "kalendar" to G("M6 4.5h12q3 0 3 3v10.8q0 3-3 3H6q-3 0-3-3V7.5q0-3 3-3Zm1.7-2v4m8.6-4v4M3 9.5h18M7.8 14h.1m4.1 0h.1m4.1 0h.1m-8.5 3.4h.1m4.1 0h.1", 1.85f),
    "kapka" to G("M12 2C8 8 4.7 11 4.7 15a7.3 7.3 0 1 0 14.6 0C19.3 11 16 8 12 2Z", 1.85f),
    "kopirovat" to G("M5.5 15H5q-2 0-2-2V5q0-2 2-2h8q2 0 2 2v.6M11 9h8q2 0 2 2v8q0 2-2 2h-8q-2 0-2-2v-8q0-2 2-2Z", 1.85f),
    "krok_vpred" to G("m15 5 6 5.5-6 5.5m6-5.5H9.7Q3 10.5 3 17.5V19", 1.85f),
    "krok_zpet" to G("M9 5 3 10.5 9 16m-6-5.5h11.3q6.7 0 6.7 7V19", 1.85f),
    "mapy" to G("M12 22S4.2 14 4.2 9.9a7.8 7.8 0 1 1 15.6 0C19.8 14 12 22 12 22Zm3-12.5a3 3 0 1 1-6 0 3 3 0 1 1 6 0Z", 1.85f),
    "mrizka" to G("M4.5 3h4Q10 3 10 4.5v4Q10 10 8.5 10h-4Q3 10 3 8.5v-4Q3 3 4.5 3Zm11 0h4Q21 3 21 4.5v4Q21 10 19.5 10h-4Q14 10 14 8.5v-4Q14 3 15.5 3Zm-11 11h4q1.5 0 1.5 1.5v4Q10 21 8.5 21h-4Q3 21 3 19.5v-4Q3 14 4.5 14Zm11 0h4q1.5 0 1.5 1.5v4Q21 21 19.5 21h-4Q14 21 14 19.5v-4q0-1.5 1.5-1.5Z", 1.85f),
    "nahled" to G("M2 12c5-10 15-10 20 0-5 10-15 10-20 0Zm13.5 0a3.5 3.5 0 1 1-7 0 3.5 3.5 0 1 1 7 0Z", 1.85f),
    "nahodny_styl" to G("M3 6h2.5c5.3 0 7.4 12 12 12H21m-3.5-3.5L21 18l-3.5 3.5M3 18h2.5q2 0 4.1-3.2m4.8-6.1Q16 6 18 6h3m-3.5-3.5L21 6l-3.5 3.5", 1.85f),
    "nastaveni" to G("M10 2h4l.7 2.4 1.9.8 2.2-1.1 2.9 3-1.2 2.2.8 1.9 1.1.4v2.1l-2.1 1.1-.6 1.6 1.1 2-2.9 2.7-2.1-1.1-1.8.7-.5 1.8h-3l-.5-1.8-1.8-.7-2.1 1.1-2.9-2.7 1.1-2-.6-1.6-2.1-1.1v-2.1l1.1-.4.8-1.9-1.2-2.2 2.9-3 2.2 1.1 1.9-.8ZM15.5 12.2a3.5 3.5 0 1 1-7 0 3.5 3.5 0 1 1 7 0Z", 1.85f),
    "nastavit" to G("M3 6h7m5.5 0H21M3 18h3m5.5 0H21M15 6a2.5 2.5 0 1 1-5 0 2.5 2.5 0 1 1 5 0Zm-4 12a2.5 2.5 0 1 1-5 0 2.5 2.5 0 1 1 5 0Z", 1.85f),
    "oblibene" to G("M12 20.8 4.1 13C-1.3 7 5.1-.4 11 5.1l1 1 1-1C18.9-.4 25.3 7 19.9 13Z", 1.85f),
    "odebrat" to G("M5 12h14", 1.85f),
    "paleta_z_tapety" to G("M10 3c1.2 7 2.5 8.1 8 9.5-5.5 1.4-6.8 2.5-8 9.5-1.2-7-2.5-8.1-8-9.5C7.5 11.1 8.8 10 10 3Zm9-2v6m-3-3h6", 1.85f),
    "plocha" to G("M3 10 12 3l9 7v9q0 2-2 2h-4v-7H9v7H5q-2 0-2-2ZM2 11l10-8 10 8", 1.85f),
    "posta" to G("M5 4.5h14q2.6 0 2.6 2.6v9.8q0 2.6-2.6 2.6H5q-2.6 0-2.6-2.6V7.1q0-2.6 2.6-2.6Zm-2.2 2L11 12.8q1 .8 2 0l8.2-6.3", 1.85f),
    "potvrdit" to G("m4.5 12 5 5L20 6.7", 1.85f),
    "poznamky" to G("M6 3h12q2 0 2 2v10l-6 6H6q-2 0-2-2V5q0-2 2-2Zm8 18v-4q0-2 2-2h4M8 8h8m-8 4h5", 1.85f),
    "pridat" to G("M12 4v16M4 12h16", 1.85f),
    "rozlozeni" to G("M5 3h14q2 0 2 2v14q0 2-2 2H5q-2 0-2-2V5q0-2 2-2ZM3 10h18M11 10v11", 1.85f),
    "sipka_vpravo" to G("m9 6 6 6-6 6", 1.85f),
    "slunce" to G("M17 12a5 5 0 1 1-10 0 5 5 0 1 1 10 0ZM12 1v2m11 9h-2M12 21v2M1 12h2M4.2 4.2l1.5 1.5m12.6 12.6 1.5 1.5m0-15.6-1.5 1.5M5.7 18.3l-1.5 1.5", 1.85f),
    "suplik" to G("m6 15 6-6 6 6", 1.85f),
    "telefon" to G("M8.2 3.6 10 7.3q.7 1.1-.2 2L8 11c1.2 2.2 2.8 3.8 5 5l1.7-1.8q.9-.9 2-.2l3.7 1.8q1.2.5.9 2c-.6 3.6-3.1 4.6-6.9 3.2C9 19 5 15 3 9.6 1.6 5.8 2.6 3.3 6.2 2.7q1.5-.3 2 .9Z", 1.85f),
    "ulozit" to G("M5 5q0-2 2-2h10q2 0 2 2v16l-7-4.7L5 21Z", 1.85f),
    "upravit" to G("m4 15 12.5-12.5 5 5L9 20l-6 1zm10-10 5 5", 1.85f),
    "vrstvy" to G("m2 8 10-5 10 5-10 5Zm0 4 10 5 10-5M2 16l10 5 10-5", 1.85f),
    "web" to G("M21.5 12a9.5 9.5 0 1 1-19 0 9.5 9.5 0 1 1 19 0ZM2.5 12h19M12 2.5c5.9 5 5.9 14 0 19-5.9-5-5.9-14 0-19Z", 1.85f),
    "widgety" to G("M3 5q0-2 2-2h5v9H3ZM3 16h7v5H5q-2 0-2-2ZM14 3h5q2 0 2 2v3h-7ZM14 12h7v7q0 2-2 2h-5Z", 1.85f),
    "zavrit" to G("M5 5l14 14m0-14L5 19", 1.85f),
    "zpet" to G("M20 12H4m7-7-7 7 7 7", 1.85f),
    "zpravy" to G("M21.4 11.6c0 5.2-4 9-9.4 9a11 11 0 0 1-4.1-.85L2.5 21.3l1.6-5.1a8.8 8.8 0 0 1-1.6-4.9c0-5.1 4.25-8.8 9.5-8.8 5.4 0 9.4 4 9.4 9.1ZM7.9 10.1H16M8 14h5.3", 1.85f),
    "zvetsit" to G("M3 9V3h6m6 0h6v6m0 6v6h-6m-6 0H3v-6", 1.85f),    )

    private val cache = HashMap<String, ImageVector>()

    val names: Set<String> get() = raw.keys

    operator fun get(name: String): ImageVector = cache.getOrPut(name) {
        val g = raw[name] ?: raw.getValue("plocha")
        ImageVector.Builder(name = name, defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = addPathNodes(g.d),
                pathFillType = PathFillType.EvenOdd,
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = g.w,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ).build()
    }

    /** Plné srdce pro oblíbené. */
    val heartFilled: ImageVector by lazy {
        val g = raw.getValue("oblibene")
        ImageVector.Builder(name = "heartFilled", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = addPathNodes(g.d),
                fill = SolidColor(Color.Black),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = g.w,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ).build()
    }

    val logo: ImageVector by lazy {
        ImageVector.Builder(name = "logo", defaultWidth = 30.dp, defaultHeight = 30.dp, viewportWidth = 30f, viewportHeight = 30f)
            .addPath(
                pathData = addPathNodes("M5 5.7C6.35 3.4 8.3 2 11.6 2H30l-4.8 7.4H11.4l9.8 4H6.5C2.65 13.4 1.7 10.9 5 5.7ZM25.2 24.3C23.8 26.6 21.8 28 18.6 28H0.2L5 20.6h13.8l-9.8-4h14.7c3.85 0 4.8 2.5 1.5 7.7Z"),
                fill = SolidColor(Color(0xFFCCFA62)),
            ).build()
    }
}
