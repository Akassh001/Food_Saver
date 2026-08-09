package com.foodsaver.app.data.remote.supabase

import com.foodsaver.app.BuildConfig
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
enum class DataSourceMode { Real, Demo }

class SupabaseConfig @Inject constructor() {
  val url: String get() = BuildConfig.SUPABASE_URL.trim()
  val anonymousKey: String get() = BuildConfig.SUPABASE_ANON_KEY.trim()
  val isConfigured: Boolean get() = url.isNotEmpty() && anonymousKey.isNotEmpty()
  val dataSourceMode: DataSourceMode get() = if (BuildConfig.DEMO_MODE) DataSourceMode.Demo else DataSourceMode.Real
  val demoMode: Boolean get() = dataSourceMode == DataSourceMode.Demo
}

