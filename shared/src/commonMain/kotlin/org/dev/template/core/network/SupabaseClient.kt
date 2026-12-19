package org.dev.template.core.network

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.storage.Storage
import org.dev.template.shared.config.BuildKonfig
import com.russhwolf.settings.Settings
import io.github.jan.supabase.auth.SettingsSessionManager
fun provideSupabaseClient(settings: Settings): SupabaseClient {
    return createSupabaseClient(
        supabaseUrl = BuildKonfig.SUPABASE_URL,
        supabaseKey = BuildKonfig.SUPABASE_KEY
    ) {
        install(Auth) {
            sessionManager = SettingsSessionManager(settings)
        }
        install(Postgrest)
        install(Realtime)
        install(Storage)
    }
}