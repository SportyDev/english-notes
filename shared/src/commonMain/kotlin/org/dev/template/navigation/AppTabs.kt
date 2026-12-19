package org.dev.template.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabOptions
import compose.icons.FeatherIcons
import compose.icons.feathericons.Home
import compose.icons.feathericons.Settings
import org.dev.template.feature_home.presentation.HomeScreen
import org.dev.template.feature_settings.presentation.SettingsView

fun Tab.subtitle(): String = when (this) {
    HomeTab -> "Panel principal"
    SettingsTab -> "Apariencia, sincronización y seguridad"
    else -> ""
}

object HomeTab : Tab {
    override val options: TabOptions
        @Composable
        get() {
            val icon = rememberVectorPainter(FeatherIcons.Home)
            return remember { TabOptions(index = 0u, title = "Inicio", icon = icon) }
        }

    @Composable
    override fun Content() {
        HomeScreen()
    }
}

object SettingsTab : Tab {
    override val options: TabOptions
        @Composable
        get() {
            val icon = rememberVectorPainter(FeatherIcons.Settings)
            return remember { TabOptions(index = 1u, title = "Configuración", icon = icon) }
        }

    @Composable
    override fun Content() {
        SettingsView()
    }
}