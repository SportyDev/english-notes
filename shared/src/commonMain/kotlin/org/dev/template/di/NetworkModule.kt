package org.dev.template.di

import org.dev.template.core.network.provideSupabaseClient
import org.dev.template.core.sync.SyncManager
import org.dev.template.core.update.UpdateManager
import org.koin.dsl.module

val networkModule = module {
    single { provideSupabaseClient(settings = get()) }
    single { SyncManager(db = get(), supabase = get(), sessionManager = get()) }
    single { UpdateManager() }
}