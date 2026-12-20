package org.dev.template.core.preferences

import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AppThemeMode(val label: String) {
    DARK("Oscuro"),
    LIGHT("Claro"),
    SYSTEM("Sistema")
}

enum class AppColorPalette(val label: String) {
    ATMOSPHERIC("Atmosférico"),
    CARBON("Carbón"),
    EMERALD("Esmeralda"),
    AMBER("Ámbar"),
    OCEAN("Océano"),
    VIOLET("Violeta"),
    CRIMSON("Carmesí")
}

enum class AppBackgroundStyle(val label: String) {
    ATMOSPHERIC_MESH("Atmosférico"),
    AURORA("Aurora"),
    NEBULA("Nebulosa"),
    NEON("Neón"),
    MIST("Niebla"),
    MATTE("Color Mate"),
    SOLID_GLASS("Sólido + Cristal")
}

class AppSettings(private val settings: Settings) {

    companion object {
        private const val KEY_BG_STYLE = "app_bg_style"
        private const val KEY_THEME_MODE = "app_theme_mode"
        private const val KEY_COLOR_PALETTE = "app_color_palette"
    }

    private val _backgroundStyle = MutableStateFlow(loadBackgroundStyle())
    val backgroundStyle = _backgroundStyle.asStateFlow()

    private val _themeMode = MutableStateFlow(loadThemeMode())
    val themeMode = _themeMode.asStateFlow()

    private val _colorPalette = MutableStateFlow(loadColorPalette())
    val colorPalette = _colorPalette.asStateFlow()

    fun setThemeMode(mode: AppThemeMode) {
        settings.putString(KEY_THEME_MODE, mode.name)
        _themeMode.value = mode
    }

    fun setBackgroundStyle(style: AppBackgroundStyle) {
        settings.putString(KEY_BG_STYLE, style.name)
        _backgroundStyle.value = style
    }

    fun setColorPalette(palette: AppColorPalette) {
        settings.putString(KEY_COLOR_PALETTE, palette.name)
        _colorPalette.value = palette
    }

    private fun loadBackgroundStyle(): AppBackgroundStyle {
        val saved = settings.getStringOrNull(KEY_BG_STYLE)
        return AppBackgroundStyle.entries.firstOrNull { it.name == saved }
            ?: AppBackgroundStyle.ATMOSPHERIC_MESH
    }

    private fun loadThemeMode(): AppThemeMode {
        val saved = settings.getStringOrNull(KEY_THEME_MODE)
        return AppThemeMode.entries.firstOrNull { it.name == saved }
            ?: AppThemeMode.DARK
    }

    private fun loadColorPalette(): AppColorPalette {
        val saved = settings.getStringOrNull(KEY_COLOR_PALETTE)
        return AppColorPalette.entries.firstOrNull { it.name == saved }
            ?: AppColorPalette.ATMOSPHERIC
    }
}
