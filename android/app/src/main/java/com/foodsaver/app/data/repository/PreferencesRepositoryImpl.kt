package com.foodsaver.app.data.repository

import com.foodsaver.app.core.datastore.PreferencesDataSource
import com.foodsaver.app.domain.repository.PreferencesRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow

@Singleton
class PreferencesRepositoryImpl @Inject constructor(
  private val dataSource: PreferencesDataSource,
) : PreferencesRepository {
  override fun observeOnboardingCompleted(): Flow<Boolean> = dataSource.hasCompletedOnboarding
  override suspend fun setOnboardingCompleted(completed: Boolean) = dataSource.setOnboardingCompleted(completed)
  override fun observeNotificationsEnabled(): Flow<Boolean> = dataSource.notificationsEnabled
  override suspend fun setNotificationsEnabled(enabled: Boolean) = dataSource.setNotificationsEnabled(enabled)
}
