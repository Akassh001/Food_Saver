package com.foodsaver.app.core.di

import com.foodsaver.app.core.session.AppSessionProvider
import com.foodsaver.app.core.session.SupabaseAppSessionProvider
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class SessionModule {
  @Binds
  @Singleton
  abstract fun bindAppSessionProvider(
    implementation: SupabaseAppSessionProvider,
  ): AppSessionProvider
}
