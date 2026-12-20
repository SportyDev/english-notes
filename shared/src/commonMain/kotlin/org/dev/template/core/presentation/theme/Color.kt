package org.dev.template.core.presentation.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import org.dev.template.core.preferences.AppColorPalette

@Immutable
data class AppGlassColors(
    val canvasBackground: Color,
    val glassSurface: Color,
    val glassSurfaceStrong: Color,
    val glassBorderTop: Color,
    val glassBorderBottom: Color,
    val orbPrimary: Color,
    val orbSecondary: Color,
    val orbTertiary: Color
)

val LocalAppGlassColors = staticCompositionLocalOf {
    buildGlassColors(AppColorPalette.ATMOSPHERIC, isDark = true)
}

private data class PaletteAccent(
    val primaryDark: Color,
    val primaryLight: Color,
    val secondaryOrb: Color,
    val onPrimaryLight: Color = Color.White
)

private fun accentFor(palette: AppColorPalette): PaletteAccent = when (palette) {
    AppColorPalette.ATMOSPHERIC -> PaletteAccent(
        primaryDark = Color(0xFFB0CBD7),     // dark-primary
        primaryLight = Color(0xFF142E38),    // abyss-teal
        secondaryOrb = Color(0xFFDFB2B4)     // horizon-blush
    )

    AppColorPalette.CARBON -> PaletteAccent(
        primaryDark = Color(0xFFFFFFFF),
        primaryLight = Color(0xFF18181B),
        secondaryOrb = Color(0xFFCBD5E1)
    )

    AppColorPalette.EMERALD -> PaletteAccent(
        primaryDark = Color(0xFF00FF87),
        primaryLight = Color(0xFF00B862),
        secondaryOrb = Color(0xFF00E5FF)
    )

    AppColorPalette.AMBER -> PaletteAccent(
        primaryDark = Color(0xFFFFEA00),
        primaryLight = Color(0xFFEAB308),
        secondaryOrb = Color(0xFFFDE047),
        onPrimaryLight = Color(0xFF0F172A)
    )

    AppColorPalette.OCEAN -> PaletteAccent(
        primaryDark = Color(0xFF00D4FF),
        primaryLight = Color(0xFF0284C7),
        secondaryOrb = Color(0xFF2563EB)
    )

    AppColorPalette.VIOLET -> PaletteAccent(
        primaryDark = Color(0xFFA855F7),
        primaryLight = Color(0xFF7C3AED),
        secondaryOrb = Color(0xFFEC4899)
    )

    AppColorPalette.CRIMSON -> PaletteAccent(
        primaryDark = Color(0xFFFF2E4D),
        primaryLight = Color(0xFFE11D48),
        secondaryOrb = Color(0xFFFF6B35)
    )
}

fun palettePreviewColor(palette: AppColorPalette): Color = when (palette) {
    AppColorPalette.ATMOSPHERIC -> Color(0xFF6E9AA6)
    AppColorPalette.CARBON -> Color(0xFFE2E8F0)
    else -> accentFor(palette).primaryDark
}

fun buildColorScheme(palette: AppColorPalette, isDark: Boolean): ColorScheme {
    val accent = accentFor(palette)
    val isAtmospheric = palette == AppColorPalette.ATMOSPHERIC

    return if (isDark) {
        darkColorScheme(
            primary = accent.primaryDark,
            onPrimary = if (isAtmospheric) Color(0xFF142E38) else Color(0xFF070A12),
            secondary = if (isAtmospheric) Color(0xFFA1CEDA) else accent.secondaryOrb,
            secondaryContainer = if (isAtmospheric) Color(0xFF1E4D57) else Color(0xFF182030),
            onSecondaryContainer = if (isAtmospheric) Color(0xFFD8F6FF) else Color(0xFFFFFFFF),
            tertiary = if (isAtmospheric) Color(0xFFDFB2B4) else accent.secondaryOrb,
            background = if (isAtmospheric) Color(0xFF142E38) else Color(0xFF070A12),
            surface = if (isAtmospheric) Color(0xFF0E222A) else Color(0xFF101521),
            surfaceVariant = if (isAtmospheric) Color(0xFF213E4A) else Color(0xFF182030),
            // Texto blanco puro y secundario luminoso en TODAS las paletas
            onBackground = Color(0xFFFFFFFF),
            onSurface = Color(0xFFFFFFFF),
            onSurfaceVariant = Color(0xFFD6E3E8),
            outline = Color.White.copy(alpha = 0.20f)
        )
    } else {
        lightColorScheme(
            primary = accent.primaryLight,
            onPrimary = accent.onPrimaryLight,
            secondary = accent.secondaryOrb,
            background = Color(0xFFEFF3F8),
            surface = Color(0xFFFFFFFF),
            surfaceVariant = Color(0xFFE2E8F0),
            onBackground = Color(0xFF0F172A),
            onSurface = Color(0xFF0F172A),
            onSurfaceVariant = Color(0xFF475569),
            outline = Color(0xFFCBD5E1)
        )
    }
}

fun buildGlassColors(palette: AppColorPalette, isDark: Boolean): AppGlassColors {
    val accent = accentFor(palette)
    val isAtmospheric = palette == AppColorPalette.ATMOSPHERIC
    val isCarbon = palette == AppColorPalette.CARBON

    if (isAtmospheric && isDark) {
        return AppGlassColors(
            canvasBackground = Color(0xFF0E2A35),
            glassSurface = Color(0xFF091922).copy(alpha = 0.42f),
            glassSurfaceStrong = Color(0xFF07151D).copy(alpha = 0.58f),
            glassBorderTop = Color.White.copy(alpha = 0.28f),
            glassBorderBottom = Color.White.copy(alpha = 0.14f),
            orbPrimary = Color(0xFF8EC1CB).copy(alpha = 0.60f),
            orbSecondary = Color(0xFFEAB6BE).copy(alpha = 0.55f),
            orbTertiary = Color(0xFF24344D).copy(alpha = 0.85f)
        )
    }

    return if (isDark) {
        AppGlassColors(
            canvasBackground = if (isCarbon) Color(0xFF090B10) else Color(0xFF060911),
            // Mismo cristal ahumado oscuro en todas las paletas (adiós efecto blancuzco)
            glassSurface = Color(0xFF09121B).copy(alpha = 0.46f),
            glassSurfaceStrong = Color(0xFF070E16).copy(alpha = 0.64f),
            glassBorderTop = if (isCarbon) Color.White.copy(alpha = 0.26f) else accent.primaryDark.copy(alpha = 0.34f),
            glassBorderBottom = Color.White.copy(alpha = 0.12f),
            orbPrimary = if (isCarbon) Color(0xFFE2E8F0).copy(alpha = 0.24f) else accent.primaryDark.copy(alpha = 0.44f),
            orbSecondary = if (isCarbon) Color(0xFF94A3B8).copy(alpha = 0.30f) else accent.secondaryOrb.copy(alpha = 0.38f),
            orbTertiary = if (isCarbon) Color(0xFFFFFFFF).copy(alpha = 0.14f) else accent.primaryDark.copy(alpha = 0.20f)
        )
    } else {
        AppGlassColors(
            canvasBackground = Color(0xFFE9EFF6),
            glassSurface = Color.White.copy(alpha = 0.52f),
            glassSurfaceStrong = Color.White.copy(alpha = 0.74f),
            glassBorderTop = Color.White.copy(alpha = 0.95f),
            glassBorderBottom = Color(0xFF64748B).copy(alpha = 0.22f),
            orbPrimary = accent.primaryLight.copy(alpha = 0.36f),
            orbSecondary = accent.secondaryOrb.copy(alpha = 0.30f),
            orbTertiary = accent.primaryLight.copy(alpha = 0.20f)
        )
    }
}
