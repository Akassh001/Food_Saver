package com.foodsaver.app.core.datastore

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.foodSaverDataStore by preferencesDataStore(name = "foodsaver_preferences")

@Singleton
class PreferencesDataSource @Inject constructor(
  @ApplicationContext private val context: Context,
) {
  val hasCompletedOnboarding: Flow<Boolean> = context.foodSaverDataStore.data.map { preferences ->
    preferences[HAS_COMPLETED_ONBOARDING] ?: false
  }

  val notificationsEnabled: Flow<Boolean> = context.foodSaverDataStore.data.map { preferences ->
    preferences[NOTIFICATIONS_ENABLED] ?: true
  }

  suspend fun setOnboardingCompleted(completed: Boolean) {
    context.foodSaverDataStore.edit { preferences ->
      preferences[HAS_COMPLETED_ONBOARDING] = completed
    }
  }

  suspend fun setNotificationsEnabled(enabled: Boolean) {
    context.foodSaverDataStore.edit { preferences ->
      preferences[NOTIFICATIONS_ENABLED] = enabled
    }
  }

  private companion object {
    val HAS_COMPLETED_ONBOARDING = booleanPreferencesKey("has_completed_onboarding")
    val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
  }
}
