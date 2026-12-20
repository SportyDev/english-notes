package org.dev.template.core

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import cafe.adriel.voyager.navigator.Navigator
import cafe.adriel.voyager.transitions.SlideTransition
import org.dev.template.core.database.DatabaseDriverFactory
import org.dev.template.core.preferences.AppSettings
import org.dev.template.core.preferences.AppThemeMode
import org.dev.template.core.presentation.theme.AppTheme
import org.dev.template.di.databaseModule
import org.dev.template.di.repositoryModule
import org.dev.template.feature_session.presentation.StudySessionController
import org.dev.template.navigation.MainScreen
import org.koin.compose.KoinApplication
import org.koin.compose.koinInject
import org.koin.core.module.Module

@Composable
fun App(
    factory: DatabaseDriverFactory,
    extraModules: List<Module> = emptyList()
) {
    KoinApplication(application = {
        modules(
            listOf(
                databaseModule(factory),
                repositoryModule
            ) + extraModules
        )
    }) {
        val appSettings = koinInject<AppSettings>()
        val colorPalette by appSettings.colorPalette.collectAsState()



        AppTheme(
            themeMode = AppThemeMode.DARK,
            colorPalette = colorPalette
        ) {
            Navigator(MainScreen()) { navigator ->
                SlideTransition(navigator)
            }
        }
    }
}
