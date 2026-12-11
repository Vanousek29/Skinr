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
        labels = false, clockStyle = ClockStyle.BIG, clockSize = 94, dockStyle = DockStyle.GLASS, dockAlpha = 0.14f,
        font = SkinFont.INTER,
    )

    // ================= Systémy (podle předlohy Skinr_profily.json) =================

    val ios = SkinStyle(
        id = "ios", name = "iOS 18", category = "Systémy", builtIn = true,
        description = "iPhone 16 · widgety · složky 3×3 · knihovna aplikací",
        background = "#391750", surface = "#2A1838", accent = "#1976FF", text = "#FFFFFF",
        tileColors = listOf("#FFFFFF"), glyphColors = listOf("#1976FF"),
        wallColors = listOf("#391750", "#FF6A5C", "#B0337A", "#FFFFFF"),
        wallpaper = WallpaperKind.IMAGE, imagePath = "asset:walls/ios18.webp", art = WallArt.IOS,
        iconShape = IconShape.SQUIRCLE, iconRadiusPct = 22.5f, iconMode = IconMode.ORIGINAL, iconSize = 54, glyphSet = GlyphSet.SOLID,
        labels = true, labelColor = "#FFFFFF", labelSize = 11.5f, labelWeight = 500, labelShadow = 0.58f,
        homeLayout = HomeLayout.PAGES, columns = 4, rows = 4, pageRows = 6, edgeDp = 24, pitchYDp = 96, topDp = 69,
        clockStyle = ClockStyle.IOS_WIDGETS, showBattery = true, showDate = true,
        dockStyle = DockStyle.GLASS, dockTint = "#FFFFFF", dockAlpha = 0.25f, dockRadius = 30, dockCount = 4,
        searchBar = SearchBar.PILL, backdropBlur = true,
        folderGrid = 3, folderTint = "#FFFFFF", folderAlpha = 0.28f, folderOpen = FolderOpen.PANEL,
        folderFill = "#FFFFFF", folderFillAlpha = 0.26f, folderRadiusDp = 32, folderTitleColor = "#FFFFFF",
        drawerLayout = DrawerLayout.LIBRARY, drawerBg = "#1E092A", drawerBgAlpha = 0.38f, drawerText = "#FFFFFF",
        font = SkinFont.INTER, openAnim = OpenAnim.ZOOM,
    )

    val ios26 = ios.copy(
        id = "ios26", name = "iOS 26", description = "Liquid Glass · průhledné ikony",
        background = "#3254AA", surface = "#24407F", accent = "#78BCFF",
        wallColors = listOf("#3254AA", "#78BCFF", "#B9A4FF", "#E7F2FF"), imagePath = "asset:walls/ios26.webp",
        iconMode = IconMode.GLASS, tileColors = listOf("#E7F2FF"), glyphColors = listOf("#FFFFFF"),
        dockTint = "#E7F2FF", dockAlpha = 0.15f, dockRadius = 35, dockStroke = 0.8f,
        folderTint = "#E7F2FF", folderAlpha = 0.15f, folderFill = "#E7F2FF", folderFillAlpha = 0.22f, folderRadiusDp = 36,
        drawerBg = "#122650", drawerBgAlpha = 0.36f,
    )

    val pixel = SkinStyle(
        id = "pixel16", name = "Google Pixel", category = "Systémy", builtIn = true,
        description = "Android 16 · tematické ikony · světlý šuplík",
        background = "#F4B6D1", surface = "#FBEAF0", accent = "#75475A", text = "#202124",
        tileColors = listOf("#FBEAF0"), glyphColors = listOf("#75475A"),
        wallColors = listOf("#F4B6D1", "#FBEAF0", "#E86A9A", "#75475A"),
        wallpaper = WallpaperKind.IMAGE, imagePath = "asset:walls/pixel16.webp", art = WallArt.PASTEL,
        iconShape = IconShape.CIRCLE, iconMode = IconMode.TILE, iconSize = 52, glyphSet = GlyphSet.SOLID,
        labels = true, labelColor = "#202124", labelSize = 12f, labelWeight = 400, labelShadow = 0.18f,
        homeLayout = HomeLayout.DRAWER, columns = 4, rows = 2, pageRows = 5, edgeDp = 22, pitchYDp = 112, topDp = 85,
        clockStyle = ClockStyle.GLANCE,
        dockStyle = DockStyle.NONE, dockCount = 4,
        searchBar = SearchBar.BOTTOM, searchBg = "#FFFFFF", searchAlpha = 0.92f, searchText = "#5F5560",
        folderGrid = 2, folderTint = "#F9DDE6", folderAlpha = 1f, folderOpen = FolderOpen.POPUP,
        folderFill = "#FBEAF0", folderFillAlpha = 1f, folderRadiusDp = 28, folderTitleColor = "#342D37",
        drawerLayout = DrawerLayout.GRID, drawerBg = "#FAF3F6", drawerBgAlpha = 1f, drawerText = "#342D37", drawerSuggest = true,
        font = SkinFont.SYSTEM, backdropBlur = false,
    )

    val oneui = SkinStyle(
        id = "oneui7", name = "Samsung One UI 7", category = "Systémy", builtIn = true,
        description = "Galaxy · zaoblené ikony · hledání u palce",
        background = "#233A65", surface = "#13213A", accent = "#75AEFF", text = "#FFFFFF",
        tileColors = listOf("#DCE7FA"), glyphColors = listOf("#233A65"),
        wallColors = listOf("#233A65", "#4D7FD0", "#75AEFF", "#DCE7FA"),
        wallpaper = WallpaperKind.IMAGE, imagePath = "asset:walls/oneui7.webp", art = WallArt.GLASS,
        iconShape = IconShape.SQUIRCLE, iconRadiusPct = 32f, iconMode = IconMode.ORIGINAL, iconSize = 49, glyphSet = GlyphSet.SOLID,
        labels = true, labelColor = "#FFFFFF", labelSize = 12f, labelWeight = 400, labelShadow = 0.57f,
        homeLayout = HomeLayout.DRAWER, columns = 4, rows = 2, pageRows = 6, edgeDp = 25, pitchYDp = 101, topDp = 69,
        clockStyle = ClockStyle.ONEUI,
        dockStyle = DockStyle.NONE, dockCount = 4,
        searchBar = SearchBar.MIDDLE, searchBg = "#FFFFFF", searchAlpha = 0.95f, searchText = "#3C4250",
        folderGrid = 3, folderTint = "#ECF4FF", folderAlpha = 0.59f, folderOpen = FolderOpen.PANEL,
        folderFill = "#DCE7FA", folderFillAlpha = 0.28f, folderRadiusDp = 32, folderTitleColor = "#FFFFFF",
        drawerLayout = DrawerLayout.GRID, drawerBg = "#13213A", drawerBgAlpha = 0.49f, drawerText = "#FFFFFF", drawerSearchBottom = true,
        font = SkinFont.SYSTEM, backdropBlur = true,
    )

    val hyper = SkinStyle(
        id = "hyper2", name = "Xiaomi HyperOS 2", category = "Systémy", builtIn = true,
        description = "Velké hodiny · 4×7 · složka přes celou obrazovku",
        background = "#B9D7FD", surface = "#E2EEFF", accent = "#257AF4", text = "#172D4F",
        tileColors = listOf("#E2EEFF"), glyphColors = listOf("#257AF4"),
        wallColors = listOf("#B9D7FD", "#E2EEFF", "#257AF4", "#172D4F"),
        wallpaper = WallpaperKind.IMAGE, imagePath = "asset:walls/hyper2.webp", art = WallArt.IOS,
        iconShape = IconShape.SQUARE, iconRadiusPct = 24f, iconMode = IconMode.ORIGINAL, iconSize = 48, glyphSet = GlyphSet.SOLID,
        labels = true, labelColor = "#172D4F", labelSize = 12f, labelWeight = 400, labelShadow = 0.12f,
        homeLayout = HomeLayout.DRAWER, columns = 4, rows = 2, pageRows = 7, edgeDp = 24, pitchYDp = 84, topDp = 58,
        clockStyle = ClockStyle.HYPER, clockSize = 49,
        dockStyle = DockStyle.NONE, dockCount = 4,
        searchBar = SearchBar.MIDDLE, searchBg = "#FFFFFF", searchAlpha = 0.9f, searchText = "#5D6B80",
        folderGrid = 3, folderTint = "#F1F6FF", folderAlpha = 0.62f, folderOpen = FolderOpen.FULLSCREEN,
        folderFill = "#E2EEFF", folderFillAlpha = 0.24f, folderRadiusDp = 0, folderTitleColor = "#213859",
        drawerLayout = DrawerLayout.GRID, drawerBg = "#F9FAFE", drawerBgAlpha = 1f, drawerText = "#213859", drawerSuggest = true, drawerSearchBottom = true,
        font = SkinFont.SYSTEM, backdropBlur = true,
    )

    val nothing = SkinStyle(
        id = "nothing3", name = "Nothing OS 3", category = "Systémy", builtIn = true,
        description = "Monochrom · tečkové hodiny · chytrý šuplík",
        background = "#171717", surface = "#262626", accent = "#D71924", text = "#FFFFFF",
        tileColors = listOf("#F2F2F2", "#F2F2F2", "#F2F2F2", "#262626"), glyphColors = listOf("#111111", "#111111", "#111111", "#FFFFFF"),
        wallColors = listOf("#171717", "#262626", "#D71924", "#FFFFFF"),
        wallpaper = WallpaperKind.IMAGE, imagePath = "asset:walls/nothing3.webp", art = WallArt.DARK,
        iconShape = IconShape.CIRCLE, iconMode = IconMode.TILE, iconSize = 50, glyphSet = GlyphSet.SOLID,
        labels = true, labelColor = "#FFFFFF", labelSize = 12f, labelWeight = 400, labelShadow = 0.52f,
        homeLayout = HomeLayout.DRAWER, columns = 4, rows = 2, pageRows = 5, edgeDp = 23, pitchYDp = 112, topDp = 81,
        clockStyle = ClockStyle.NOTHING,
        dockStyle = DockStyle.NONE, dockCount = 4,
        searchBar = SearchBar.BOTTOM, searchBg = "#262626", searchAlpha = 0.95f, searchText = "#BDBDBD",
        folderGrid = 2, folderTint = "#28292A", folderAlpha = 1f, folderOpen = FolderOpen.POPUP,
        folderFill = "#262626", folderFillAlpha = 1f, folderRadiusDp = 26, folderTitleColor = "#FFFFFF",
        drawerLayout = DrawerLayout.LIBRARY, drawerBg = "#151515", drawerBgAlpha = 1f, drawerText = "#FFFFFF",
        font = SkinFont.SYSTEM, backdropBlur = false,
    )

    val oxygen = SkinStyle(
        id = "oxygen15", name = "OxygenOS 15", category = "Systémy", builtIn = true,
        description = "OnePlus · hodiny s červenou jedničkou",
        background = "#103469", surface = "#102440", accent = "#EF3542", text = "#FFFFFF",
        tileColors = listOf("#DCEAFF"), glyphColors = listOf("#103469"),
        wallColors = listOf("#103469", "#2C6FD1", "#8EC5FF", "#DCEAFF"),
        wallpaper = WallpaperKind.IMAGE, imagePath = "asset:walls/oxygen15.webp", art = WallArt.IOS,
        iconShape = IconShape.SQUARE, iconRadiusPct = 26f, iconMode = IconMode.ORIGINAL, iconSize = 50, glyphSet = GlyphSet.SOLID,
        labels = true, labelColor = "#FFFFFF", labelSize = 12f, labelWeight = 400, labelShadow = 0.62f,
        homeLayout = HomeLayout.DRAWER, columns = 4, rows = 2, pageRows = 6, edgeDp = 23, pitchYDp = 98, topDp = 65,
        clockStyle = ClockStyle.OXYGEN, clockSize = 53,
        dockStyle = DockStyle.NONE, dockCount = 4,
        searchBar = SearchBar.MIDDLE, searchPill = true, searchBg = "#FFFFFF", searchAlpha = 0.92f, searchText = "#4A5568",
        folderGrid = 3, folderTint = "#DCEAFF", folderAlpha = 0.56f, folderOpen = FolderOpen.FULLSCREEN,
        folderFill = "#102440", folderFillAlpha = 0.3f, folderRadiusDp = 0, folderTitleColor = "#FFFFFF",
        drawerLayout = DrawerLayout.GRID, drawerBg = "#FAFBFC", drawerBgAlpha = 1f, drawerText = "#1F2A37", drawerSuggest = true,
        font = SkinFont.SYSTEM, backdropBlur = true,
    )

    val systems = listOf(ios, ios26, pixel, oneui, hyper, nothing, oxygen)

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
        dockStyle = DockStyle.GLASS, dockAlpha = 0.25f, font = SkinFont.ROUNDED,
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
        dockStyle = DockStyle.GLASS, dockAlpha = 0.12f, font = SkinFont.INTER,
    )

    val all: List<SkinStyle> = systems + listOf(proud, dark, amoled, material, minimal, neon, pastel, retro, glass)

    val filters = listOf("Vše", "Systémy", "Světlé", "Tmavé", "Minimal", "Hravé")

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
