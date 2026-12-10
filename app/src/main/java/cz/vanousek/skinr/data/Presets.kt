package cz.vanousek.skinr.data

object Presets {

    val proud = SkinStyle(
        id = "proud", name = "Proud", category = "Tmavé", builtIn = true,
        description = "Tmavý styl · Ikony Mono",
        background = "#080A07", surface = "#1B1E19", accent = "#CCFA62", text = "#F8F9F4",
        tileColors = listOf("#CCFA62", "#1B1E19", "#CCFA62", "#CCFA62", "#1B1E19", "#CCFA62", "#1B1E19", "#1B1E19"),
        glyphColors = listOf("#11150D", "#CCFA62", "#11150D", "#11150D", "#CCFA62", "#11150D", "#CCFA62", "#CCFA62"),
        wallColors = listOf("#080A07", "#1B1E19", "#CCFA62", "#F8F9F4"),
        art = WallArt.PROUD, iconShape = IconShape.SQUIRCLE, iconMode = IconMode.TILE, iconSize = 50,
        labels = false, clockStyle = ClockStyle.BIG, clockSize = 94, dockStyle = DockStyle.GLASS,
        font = SkinFont.INTER,
    )

    /** Co nejvěrnější iOS: žádné hodiny na ploše, 4×6 mřížka, popisky, skleněný dock, pole Hledat, složky 3×3. */
    val ios = SkinStyle(
        id = "ios", name = "iOS", category = "Světlé", builtIn = true,
        description = "Jako iPhone · vše na plochách · složky 3×3",
        background = "#0B2A6B", surface = "#1C1C1E", accent = "#0A84FF", text = "#FFFFFF",
        tileColors = listOf("#FFFFFF"), glyphColors = listOf("#0A84FF"),
        wallColors = listOf("#063EB4", "#58AFFF", "#FF5C45", "#FFFFFF"),
        art = WallArt.IOS, iconShape = IconShape.SQUIRCLE, iconMode = IconMode.ORIGINAL, iconSize = 60,
        iconShadow = false, labels = true, clockStyle = ClockStyle.HIDDEN, clockSize = 89,
        homeLayout = HomeLayout.PAGES, columns = 4, rows = 6, pageRows = 6,
        searchPill = true, folderGrid = 3, backdropBlur = true,
        dockStyle = DockStyle.GLASS, dockAlpha = 0.42f, dockRadius = 34, dockCount = 4,
        font = SkinFont.INTER, openAnim = OpenAnim.ZOOM,
    )

    val dark = SkinStyle(
        id = "dark", name = "Dark", category = "Tmavé", builtIn = true,
        description = "Tmavé pozadí · tónované ikony",
        background = "#101116", surface = "#252833", accent = "#B1BFF5", text = "#EEF0FF",
        tileColors = listOf("#252833"), glyphColors = listOf("#B1BFF5"),
        wallColors = listOf("#101116", "#252833", "#B1BFF5", "#EEF0FF"),
        art = WallArt.DARK, iconShape = IconShape.SQUIRCLE, iconMode = IconMode.TILE, iconSize = 51,
        labels = false, clockStyle = ClockStyle.BIG, clockSize = 89, showWeekStrip = true,
        dockStyle = DockStyle.SOLID, dockAlpha = 0.8f, font = SkinFont.INTER,
    )

    val amoled = SkinStyle(
        id = "amoled", name = "AMOLED", category = "Tmavé", builtIn = true,
        description = "Čistě černá · šetří baterku",
        background = "#000000", surface = "#000000", accent = "#FFFFFF", text = "#FFFFFF",
        tileColors = listOf("#000000"), glyphColors = listOf("#FFFFFF"),
        wallColors = listOf("#000000", "#000000", "#FFFFFF", "#FFFFFF"),
        wallpaper = WallpaperKind.SOLID, art = WallArt.AMOLED,
        iconShape = IconShape.NONE, iconMode = IconMode.GLYPH, iconSize = 50,
        labels = false, clockStyle = ClockStyle.CENTER, clockSize = 99,
        dockStyle = DockStyle.LINE, font = SkinFont.INTER,
    )

    val material = SkinStyle(
        id = "material", name = "Pixel / Material", category = "Světlé", builtIn = true,
        description = "Kruhové ikony · barvy z tapety",
        background = "#163F37", surface = "#BFDCC4", accent = "#FFDA87", text = "#163F37",
        tileColors = listOf("#DEF0CF", "#FFDA87", "#BFDCC4", "#DEF0CF"),
        glyphColors = listOf("#163F37"),
        wallColors = listOf("#163F37", "#BFDCC4", "#FFDA87", "#DEF0CF"),
        art = WallArt.MATERIAL, iconShape = IconShape.CIRCLE, iconMode = IconMode.TILE, iconSize = 52,
        labels = true, clockStyle = ClockStyle.ANALOG, clockSize = 48,
        dockStyle = DockStyle.SOLID, dockAlpha = 0.45f, dockRadius = 40, font = SkinFont.GROTESK,
    )

    val minimal = SkinStyle(
        id = "minimal", name = "Minimal", category = "Minimal", builtIn = true,
        description = "Bez ikon · textový seznam",
        background = "#F4F1E9", surface = "#E8E3D8", accent = "#FF582F", text = "#22221E",
        tileColors = listOf("#E8E3D8"), glyphColors = listOf("#22221E"),
        wallColors = listOf("#F4F1E9", "#22221E", "#FF582F", "#6A665F"),
        wallpaper = WallpaperKind.SOLID, art = WallArt.MINIMAL,
        iconShape = IconShape.NONE, iconMode = IconMode.GLYPH, iconSize = 44,
        labels = true, listLayout = true, rows = 8, columns = 1, clockStyle = ClockStyle.BIG, clockSize = 101,
        dockStyle = DockStyle.TEXT, font = SkinFont.INTER, drawerLayout = DrawerLayout.LIST,
    )

    val neon = SkinStyle(
        id = "neon", name = "Neon", category = "Hravé", builtIn = true,
        description = "Svítící obrysy · cyan a magenta",
        background = "#061233", surface = "#0B1A45", accent = "#00EEFF", text = "#F9D8F7",
        tileColors = listOf("#061233"), glyphColors = listOf("#00EEFF", "#FF43BF"),
        wallColors = listOf("#061233", "#00EEFF", "#FF43BF", "#F9D8F7"),
        art = WallArt.NEON, iconShape = IconShape.SQUIRCLE, iconMode = IconMode.OUTLINE, iconSize = 49,
        iconGlow = true, labels = false, clockStyle = ClockStyle.NEON, clockSize = 90,
        dockStyle = DockStyle.OUTLINE, font = SkinFont.FUTURE,
    )

    val pastel = SkinStyle(
        id = "pastel", name = "Pastel", category = "Světlé", builtIn = true,
        description = "Měkké barvy · zaoblené tvary",
        background = "#FFD9EC", surface = "#FFF3F8", accent = "#53374F", text = "#53374F",
        tileColors = listOf("#FFF3F8"), glyphColors = listOf("#C76BA8", "#5BAA86", "#9A7BE0", "#E0A13A"),
        wallColors = listOf("#FFD9EC", "#FFDF94", "#DAD3FF", "#53374F"),
        art = WallArt.PASTEL, iconShape = IconShape.SQUIRCLE, iconMode = IconMode.TILE, iconSize = 50,
        iconShadow = true, labels = true, clockStyle = ClockStyle.CENTER, clockSize = 83,
        dockStyle = DockStyle.GLASS, dockAlpha = 0.5f, font = SkinFont.ROUNDED,
    )

    val retro = SkinStyle(
        id = "retro", name = "Retro pixel art", category = "Hravé", builtIn = true,
        description = "Pixelové ikony · 8-bit font",
        background = "#201845", surface = "#2E2366", accent = "#FFD44E", text = "#FFF7DE",
        tileColors = listOf("#2E2366"), glyphColors = listOf("#FFD44E"),
        wallColors = listOf("#201845", "#EE4A74", "#FFD44E", "#FFF7DE"),
        art = WallArt.RETRO, iconShape = IconShape.SQUARE, iconMode = IconMode.PIXEL, iconSize = 48,
        labels = true, uppercaseLabels = true, clockStyle = ClockStyle.PIXEL, clockSize = 70,
        dockStyle = DockStyle.OUTLINE, dockRadius = 0, font = SkinFont.PIXEL,
    )

    val glass = SkinStyle(
        id = "glass", name = "Glass", category = "Hravé", builtIn = true,
        description = "Rozmazání · průhlednost · tenké obrysy",
        background = "#171457", surface = "#2A2580", accent = "#FBB4DE", text = "#FFFFFF",
        tileColors = listOf("#FFFFFF"), glyphColors = listOf("#FFFFFF"),
        wallColors = listOf("#171457", "#847CEC", "#FBB4DE", "#FFFFFF"),
        art = WallArt.GLASS, iconShape = IconShape.SQUIRCLE, iconMode = IconMode.GLASS, iconSize = 50,
        labels = false, clockStyle = ClockStyle.GLASS, clockSize = 77,
        dockStyle = DockStyle.GLASS, dockAlpha = 0.25f, font = SkinFont.INTER,
    )

    val all: List<SkinStyle> = listOf(proud, ios, dark, amoled, material, minimal, neon, pastel, retro, glass)

    val filters = listOf("Vše", "Světlé", "Tmavé", "Minimal", "Hravé")

    /** Hotové palety v editoru barev: pozadí, povrch, akcent, text */
    val palettes: List<List<String>> = listOf(
        listOf("#1E1A3A", "#8E7CF0", "#C9B8FF", "#FBD3EA"),
        listOf("#0B3B47", "#1CA3A8", "#8FE3CF", "#E9FFF5"),
        listOf("#3A1020", "#E8505B", "#F9A26C", "#FFE4A8"),
        listOf("#0F1640", "#2B4FD8", "#6FA8FF", "#D6E6FF"),
        listOf("#3D3340", "#D99BC4", "#F7C6DA", "#FFF5DB"),
        listOf("#18191C", "#5A5E66", "#A9ADB5", "#F2F3F5"),
        listOf("#080A07", "#1B1E19", "#CCFA62", "#F8F9F4"),
        listOf("#2A1B0E", "#C9772B", "#F2C14E", "#FFF2D6"),
    )
}
