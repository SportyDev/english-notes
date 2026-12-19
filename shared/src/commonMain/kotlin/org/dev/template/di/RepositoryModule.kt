package org.dev.template.di

import com.russhwolf.settings.Settings
import org.dev.template.core.auth.SessionManager
import org.dev.template.core.preferences.AppSettings
import org.dev.template.core.preferences.createAppSettings
import org.koin.dsl.module

val repositoryModule = module {
    single<Settings> { createAppSettings() }
    single { AppSettings(get()) }
    single { SessionManager(get(), get(), get()) }
}