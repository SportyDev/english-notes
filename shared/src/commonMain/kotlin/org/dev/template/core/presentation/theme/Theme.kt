package org.dev.template.core.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import org.dev.template.core.preferences.AppColorPalette
import org.dev.template.core.preferences.AppThemeMode

@Composable
fun AppTheme(
    themeMode: AppThemeMode = AppThemeMode.DARK,
    colorPalette: AppColorPalette = AppColorPalette.CARBON,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    SystemBarsAppearance(isDark = isDark)

    val colorScheme = buildColorScheme(colorPalette, isDark)
    val glassColors = buildGlassColors(colorPalette, isDark)
    val monoFont = getMonoFontFamily()

    CompositionLocalProvider(
        LocalAppGlassColors provides glassColors,
        LocalMonoFontFamily provides monoFont
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = getAppTypography(),
            content = content
        )
    }
}