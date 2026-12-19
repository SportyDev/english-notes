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
    buildGlassColors(AppColorPalette.CARBON, isDark = true)
}

private data class PaletteAccent(
    val primaryDark: Color,
    val primaryLight: Color,
    val secondaryOrb: Color,
    val onPrimaryLight: Color = Color.White
)

private fun accentFor(palette: AppColorPalette): PaletteAccent = when (palette) {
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
    AppColorPalette.CARBON -> Color(0xFFE2E8F0)
    else -> accentFor(palette).primaryDark
}

fun buildColorScheme(palette: AppColorPalette, isDark: Boolean): ColorScheme {
    val accent = accentFor(palette)
    return if (isDark) {
        darkColorScheme(
            primary = accent.primaryDark,
            onPrimary = Color(0xFF070A12),
            secondary = accent.secondaryOrb,
            background = Color(0xFF070A12),
            surface = Color(0xFF101521),
            surfaceVariant = Color(0xFF182030),
            onBackground = Color(0xFFF1F5F9),
            onSurface = Color(0xFFF1F5F9),
            onSurfaceVariant = Color(0xFF94A3B8),
            outline = Color(0xFF283449)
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
    val isCarbon = palette == AppColorPalette.CARBON
    val isAmber = palette == AppColorPalette.AMBER

    return if (isDark) {
        AppGlassColors(
            canvasBackground = if (isCarbon) Color(0xFF090B10) else Color(0xFF060911),
            glassSurface = Color(0xFF101522).copy(alpha = 0.76f),
            glassSurfaceStrong = Color(0xFF0D111C).copy(alpha = 0.90f),
            glassBorderTop = if (isCarbon) Color.White.copy(alpha = 0.24f) else accent.primaryDark.copy(alpha = 0.28f),
            glassBorderBottom = Color.White.copy(alpha = 0.08f),
            orbPrimary = if (isCarbon) Color(0xFFE2E8F0).copy(alpha = 0.28f) else accent.primaryDark.copy(alpha = 0.46f),
            orbSecondary = if (isCarbon) Color(0xFF94A3B8).copy(alpha = 0.34f) else accent.secondaryOrb.copy(alpha = 0.40f),
            orbTertiary = if (isCarbon) Color(0xFFFFFFFF).copy(alpha = 0.16f) else accent.primaryDark.copy(alpha = 0.22f)
        )
    } else {
        AppGlassColors(
            canvasBackground = Color(0xFFE9EFF6),
            glassSurface = Color.White.copy(alpha = 0.52f),
            glassSurfaceStrong = Color.White.copy(alpha = 0.74f),
            glassBorderTop = Color.White.copy(alpha = 0.95f),
            glassBorderBottom = Color(0xFF64748B).copy(alpha = 0.22f),
            orbPrimary = when {
                isCarbon -> Color(0xFF64748B).copy(alpha = 0.32f)
                isAmber -> Color(0xFFFACC15).copy(alpha = 0.48f)
                else -> accent.primaryLight.copy(alpha = 0.36f)
            },
            orbSecondary = when {
                isCarbon -> Color(0xFF94A3B8).copy(alpha = 0.36f)
                isAmber -> Color(0xFFFEF08A).copy(alpha = 0.55f)
                else -> accent.secondaryOrb.copy(alpha = 0.30f)
            },
            orbTertiary = when {
                isCarbon -> Color(0xFF475569).copy(alpha = 0.18f)
                isAmber -> Color(0xFFEAB308).copy(alpha = 0.28f)
                else -> accent.primaryLight.copy(alpha = 0.20f)
            }
        )
    }
}