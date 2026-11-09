package com.example.dossierr.core.network

import com.example.dossierr.BuildConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.functions.Functions
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.storage.Storage

object SupabaseClientProvider {

    val client: SupabaseClient by lazy {

        require(
            BuildConfig.SUPABASE_URL.isNotBlank()
        ) {
            "SUPABASE_URL is missing from local.properties"
        }

        require(
            BuildConfig.SUPABASE_KEY.isNotBlank()
        ) {
            "SUPABASE_KEY is missing from local.properties"
        }

        createSupabaseClient(
            supabaseUrl = BuildConfig.SUPABASE_URL,
            supabaseKey = BuildConfig.SUPABASE_KEY
        ) {

            // Authentication
            install(Auth) {
                alwaysAutoRefresh = true
                autoLoadFromStorage = true
                host = "auth"
                scheme = "dossierr"
            }

            // Database
            install(Postgrest)

            // File Storage
            install(Storage)

            // Realtime
            install(Realtime)

            // Edge Functions
            install(Functions)
        }
    }
}