package org.dev.template.core.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import org.dev.template.core.preferences.AppColorPalette
import org.dev.template.core.preferences.AppThemeMode
import template.shared.generated.resources.Res
import template.shared.generated.resources.doto_bold

@Composable
fun AppTheme(
    themeMode: AppThemeMode = AppThemeMode.DARK,
    colorPalette: AppColorPalette = AppColorPalette.ATMOSPHERIC,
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
    val dotMatrixFont = FontFamily(
        org.jetbrains.compose.resources.Font(
            Res
                .font.doto_bold, FontWeight.Bold
        )
    )
    CompositionLocalProvider(
        LocalAppGlassColors provides glassColors,
        LocalMonoFontFamily provides dotMatrixFont
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = getAppTypography(),
            content = content
        )
    }
}