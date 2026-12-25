package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

// Pure Metro UI: 0.dp razor-sharp rectangular geometry everywhere
val MetroShapes = Shapes(
  extraSmall = RoundedCornerShape(0.dp),
  small = RoundedCornerShape(0.dp),
  medium = RoundedCornerShape(0.dp),
  large = RoundedCornerShape(0.dp),
  extraLarge = RoundedCornerShape(0.dp),
)

@Immutable
data class MetroPaletteTokens(
  val isDark: Boolean,
  val accent: Color,
  val onAccent: Color,
  val background: Color,
  val surface: Color,
  val tileSurface: Color,
  val tileSurfaceAlt: Color,
  val tileBorder: Color,
  val appBarBackground: Color,
  val primaryText: Color,
  val subtleText: Color,
  val mutedText: Color,
  val divider: Color,
  val wallpaper: MetroWallpaper,
)

val LocalMetroTokens = staticCompositionLocalOf {
  MetroPaletteTokens(
    isDark = true,
    accent = MetroCyan,
    onAccent = Color.White,
    background = Color.Black,
    surface = Color(0xFF141414),
    tileSurface = Color(0xFF1A1A1A),
    tileSurfaceAlt = Color(0xFF262626),
    tileBorder = Color(0xFF2C2C2C),
    appBarBackground = Color(0xFF1F1F1F),
    primaryText = Color.White,
    subtleText = Color(0xFF999999),
    mutedText = Color(0xFF5A5A5A),
    divider = Color(0xFF262626),
    wallpaper = MetroWallpaper.SOLID,
  )
}

object MetroTheme {
  val tokens: MetroPaletteTokens
    @Composable get() = LocalMetroTokens.current
}

/**
 * Returns Black or White depending on which yields higher WCAG 2.0 contrast against [background].
 * Crossover relative luminance is ~0.179 (so yellow, amber, lime, cyan, pink, and orange use Black).
 */
fun contrastContentColor(background: Color): Color {
  val lum = background.luminance()
  val contrastWithWhite = (1.0f + 0.05f) / (lum + 0.05f)
  val contrastWithBlack = (lum + 0.05f) / 0.05f
  return if (contrastWithBlack >= contrastWithWhite) Color.Black else Color.White
}

@Composable
fun AnilistMetroTheme(
  darkTheme: Boolean = true,
  accent: MetroAccent = MetroAccent.CYAN,
  wallpaper: MetroWallpaper = MetroWallpaper.SOLID,
  useMonet: Boolean = false,
  monetAmoledBlack: Boolean = false,
  content: @Composable () -> Unit,
) {
  val context = LocalContext.current
  val monetActive = useMonet && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
  val amoledMonet = monetActive && darkTheme && monetAmoledBlack

  val colorScheme = if (monetActive) {
    val dynamic = if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    if (amoledMonet) {
      dynamic.copy(
        background = Color.Black,
        surface = Color.Black,
        surfaceContainerLowest = Color.Black,
        surfaceContainerLow = lerp(Color.Black, dynamic.surfaceContainerLow, 0.52f),
        surfaceContainer = lerp(Color.Black, dynamic.surfaceContainer, 0.55f),
        surfaceContainerHigh = lerp(Color.Black, dynamic.surfaceContainerHigh, 0.58f),
        surfaceContainerHighest = lerp(Color.Black, dynamic.surfaceContainerHighest, 0.62f),
        error = MetroCrimson,
        onError = Color.White,
      )
    } else {
      dynamic.copy(
        error = MetroCrimson,
        onError = Color.White,
      )
    }
  } else {
    val accentColor = accent.color
    val onAccentColor = contrastContentColor(accentColor)
    if (darkTheme) {
      darkColorScheme(
        primary = accentColor,
        onPrimary = onAccentColor,
        secondary = accentColor,
        onSecondary = onAccentColor,
        tertiary = accentColor,
        onTertiary = onAccentColor,
        background = Color.Black,
        onBackground = Color.White,
        surface = Color(0xFF141414),
        onSurface = Color.White,
        surfaceVariant = Color(0xFF1F1F1F),
        onSurfaceVariant = Color(0xFF999999),
        outline = Color(0xFF333333),
        error = MetroCrimson,
        onError = Color.White,
      )
    } else {
      lightColorScheme(
        primary = accentColor,
        onPrimary = onAccentColor,
        secondary = accentColor,
        onSecondary = onAccentColor,
        tertiary = accentColor,
        onTertiary = onAccentColor,
        background = Color.White,
        onBackground = Color.Black,
        surface = Color(0xFFF3F3F3),
        onSurface = Color.Black,
        surfaceVariant = Color(0xFFE6E6E6),
        onSurfaceVariant = Color(0xFF5A5A5A),
        outline = Color(0xFFCCCCCC),
        error = MetroCrimson,
        onError = Color.White,
      )
    }
  }

  val tokens = if (monetActive) {
    MetroPaletteTokens(
      isDark = darkTheme,
      accent = colorScheme.primary,
      onAccent = colorScheme.onPrimary,
      background = if (amoledMonet) Color.Black else colorScheme.background,
      surface = if (amoledMonet) Color.Black else colorScheme.surfaceContainerLow,
      tileSurface = colorScheme.surfaceContainer,
      tileSurfaceAlt = colorScheme.surfaceContainerHigh,
      tileBorder = if (amoledMonet) colorScheme.outlineVariant.copy(alpha = 0.5f) else colorScheme.outlineVariant,
      appBarBackground = if (amoledMonet) Color.Black else colorScheme.surfaceContainer,
      primaryText = colorScheme.onBackground,
      subtleText = colorScheme.onSurfaceVariant,
      mutedText = colorScheme.onSurfaceVariant.copy(alpha = 0.62f),
      divider = colorScheme.outlineVariant.copy(alpha = if (amoledMonet) 0.45f else 0.7f),
      wallpaper = wallpaper,
    )
  } else {
    val accentColor = accent.color
    val onAccentColor = contrastContentColor(accentColor)
    if (darkTheme) {
      MetroPaletteTokens(
        isDark = true,
        accent = accentColor,
        onAccent = onAccentColor,
        background = Color.Black,
        surface = Color(0xFF141414),
        tileSurface = Color(0xFF1A1A1A),
        tileSurfaceAlt = Color(0xFF262626),
        tileBorder = Color(0xFF2C2C2C),
        appBarBackground = Color(0xFF1F1F1F),
        primaryText = Color.White,
        subtleText = Color(0xFF999999),
        mutedText = Color(0xFF5A5A5A),
        divider = Color(0xFF262626),
        wallpaper = wallpaper,
      )
    } else {
      MetroPaletteTokens(
        isDark = false,
        accent = accentColor,
        onAccent = onAccentColor,
        background = Color.White,
        surface = Color(0xFFF3F3F3),
        tileSurface = Color(0xFFEAEAEA),
        tileSurfaceAlt = Color(0xFFDDDDDD),
        tileBorder = Color(0xFFD0D0D0),
        appBarBackground = Color(0xFFECECEC),
        primaryText = Color.Black,
        subtleText = Color(0xFF666666),
        mutedText = Color(0xFF9E9E9E),
        divider = Color(0xFFDCDCDC),
        wallpaper = wallpaper,
      )
    }
  }

  CompositionLocalProvider(LocalMetroTokens provides tokens) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = MetroTypography,
      shapes = MetroShapes,
      content = content,
    )
  }
}
