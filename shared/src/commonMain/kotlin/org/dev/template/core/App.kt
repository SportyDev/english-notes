package org.dev.template.core

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import cafe.adriel.voyager.navigator.Navigator
import cafe.adriel.voyager.transitions.SlideTransition
import org.dev.template.feature_auth.presentation.SplashScreen
import org.dev.template.core.database.DatabaseDriverFactory
import org.dev.template.core.preferences.AppSettings
import org.dev.template.core.presentation.theme.AppTheme
import org.dev.template.di.databaseModule
import org.dev.template.di.networkModule
import org.dev.template.di.repositoryModule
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
                repositoryModule,
                networkModule
            ) + extraModules
        )
    }) {
        val appSettings = koinInject<AppSettings>()
        val themeMode by appSettings.themeMode.collectAsState()
        val colorPalette by appSettings.colorPalette.collectAsState()

        AppTheme(
            themeMode = themeMode,
            colorPalette = colorPalette
        ) {
            Navigator(SplashScreen()) { navigator ->
                SlideTransition(navigator)
            }
        }
    }
}