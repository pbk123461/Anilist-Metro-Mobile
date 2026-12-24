package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Official Metro UI v4 / Windows Phone 20-color palette (v4.metroui.org.ua)
val MetroLime = Color(0xFFA4C400)
val MetroGreen = Color(0xFF60A917)
val MetroEmerald = Color(0xFF008A00)
val MetroTeal = Color(0xFF00ABA9)
val MetroCyan = Color(0xFF1BA1E2)
val MetroCobalt = Color(0xFF0050EF)
val MetroIndigo = Color(0xFF6A00FF)
val MetroViolet = Color(0xFFAA00FF)
val MetroPink = Color(0xFFF472D0)
val MetroMagenta = Color(0xFFD80073)
val MetroCrimson = Color(0xFFA20025)
val MetroRed = Color(0xFFE51400)
val MetroOrange = Color(0xFFFA6800)
val MetroAmber = Color(0xFFF0A30A)
val MetroYellow = Color(0xFFE3C800)
val MetroBrown = Color(0xFF825A2C)
val MetroOlive = Color(0xFF6D8764)
val MetroSteel = Color(0xFF647687)
val MetroMauve = Color(0xFF76608A)
val MetroTaupe = Color(0xFF87794E)

// Metro Dark & Light architectural surfaces
val MetroBlack = Color(0xFF000000)
val MetroDarkSurface = Color(0xFF141414)
val MetroDarkTile = Color(0xFF1D1D1D)
val MetroDarkTileAlt = Color(0xFF252525)
val MetroDarkAppBar = Color(0xFF0C0C0C)
val MetroDarkBorder = Color(0xFF333333)
val MetroDarkSubtle = Color(0xFFA8A8A8)

val MetroWhite = Color(0xFFFFFFFF)
val MetroLightSurface = Color(0xFFF2F2F2)
val MetroLightTile = Color(0xFFE6E6E6)
val MetroLightTileAlt = Color(0xFFDCDCDC)
val MetroLightAppBar = Color(0xFFECECEC)
val MetroLightBorder = Color(0xFFC8C8C8)
val MetroLightSubtle = Color(0xFF555555)

val MetroBrandingScrim = Color(0xCC000000)

enum class MetroAccent(val label: String, val color: Color, val hex: String) {
  CYAN("Cyan", MetroCyan, "#1BA1E2"),
  COBALT("Cobalt", MetroCobalt, "#0050EF"),
  TEAL("Teal", MetroTeal, "#00ABA9"),
  EMERALD("Emerald", MetroEmerald, "#008A00"),
  LIME("Lime", MetroLime, "#A4C400"),
  GREEN("Green", MetroGreen, "#60A917"),
  INDIGO("Indigo", MetroIndigo, "#6A00FF"),
  VIOLET("Violet", MetroViolet, "#AA00FF"),
  MAGENTA("Magenta", MetroMagenta, "#D80073"),
  PINK("Pink", MetroPink, "#F472D0"),
  CRIMSON("Crimson", MetroCrimson, "#A20025"),
  RED("Red", MetroRed, "#E51400"),
  ORANGE("Orange", MetroOrange, "#FA6800"),
  AMBER("Amber", MetroAmber, "#F0A30A"),
  YELLOW("Yellow", MetroYellow, "#E3C800"),
  STEEL("Steel", MetroSteel, "#647687"),
  MAUVE("Mauve", MetroMauve, "#76608A"),
  OLIVE("Olive", MetroOlive, "#6D8764"),
  BROWN("Brown", MetroBrown, "#825A2C"),
  TAUPE("Taupe", MetroTaupe, "#87794E");

  companion object {
    fun fromName(name: String?): MetroAccent =
      entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: CYAN
  }
}

enum class MetroWallpaper(val label: String, val description: String) {
  ZUNE_DARK("Zune Dark", "Diagonal cyan & violet planes"),
  PRISM_TEAL("Metro Prism", "Layered teal & lime facets"),
  SUNSET_WARM("Zune Sunset", "Warm magenta & amber ribbons"),
  RIBBED("Ribbed Metro", "Subtle diagonal v4 hatch pattern"),
  SOLID("Pure Black / White", "Classic flat Start screen");

  companion object {
    fun fromName(name: String?): MetroWallpaper =
      entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: ZUNE_DARK
  }
}

enum class MetroTitleLanguage(val label: String) {
  ENGLISH("English"),
  ROMAJI("Romaji"),
  NATIVE("Native");

  companion object {
    fun fromName(name: String?): MetroTitleLanguage =
      entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: ENGLISH
  }
}
