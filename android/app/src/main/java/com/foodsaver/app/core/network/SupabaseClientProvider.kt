package com.foodsaver.app.core.network

import com.foodsaver.app.data.remote.supabase.SupabaseConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.storage.Storage
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SupabaseClientProvider @Inject constructor(
  private val config: SupabaseConfig,
) {
  val client: SupabaseClient by lazy {
    check(config.url.isNotBlank()) {
      "SUPABASE_URL must be configured in android/local.properties."
    }
    check(config.anonymousKey.isNotBlank()) {
      "SUPABASE_ANON_KEY must be configured in android/local.properties."
    }

    createSupabaseClient(
      supabaseUrl = config.url,
      supabaseKey = config.anonymousKey,
    ) {
      install(Auth) {
        alwaysAutoRefresh = true
        autoLoadFromStorage = true
      }
      install(Postgrest)
      install(Realtime)
      install(Storage)
    }
  }
}
