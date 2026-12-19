package org.dev.template.core.preferences

import com.russhwolf.settings.PreferencesSettings
import com.russhwolf.settings.Settings
import java.util.prefs.Preferences

actual fun createAppSettings(): Settings {
    // Cambia este identificador único en cada proyecto nuevo que derive de la plantilla
    val node = Preferences.userRoot().node("org/dev/template")
    return PreferencesSettings(node)
}