package org.dev.template.di

import com.russhwolf.settings.Settings
import org.dev.template.core.preferences.AppSettings
import org.dev.template.core.preferences.createAppSettings
import org.dev.template.core.update.UpdateManager
import org.dev.template.feature_plan.data.PlanRepository
import org.dev.template.feature_session.data.SessionRepository
import org.dev.template.feature_session.presentation.StudySessionController
import org.koin.dsl.module

val repositoryModule = module {
    single<Settings> { createAppSettings() }
    single { AppSettings(get()) }
    single { UpdateManager() }
    single { PlanRepository(get()) }
    single<SessionRepository> { SessionRepository(database = get(), planRepository = get()) }
    single<StudySessionController> { StudySessionController(repository = get()) }
}

