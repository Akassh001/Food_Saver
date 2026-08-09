package com.foodsaver.app.core.di

import com.foodsaver.app.data.demo.*
import com.foodsaver.app.data.remote.supabase.SupabaseConfig
import com.foodsaver.app.data.real.RealFrontendController
import com.foodsaver.app.data.repository.*
import com.foodsaver.app.domain.repository.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import javax.inject.Provider

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {
  @Provides @Singleton fun demoController(config: SupabaseConfig, demo: Provider<DemoStore>, real: Provider<RealFrontendController>): DemoController = if (config.demoMode) demo.get() else real.get()
  @Provides @Singleton fun auth(config: SupabaseConfig, demo: DemoAuthRepository, real: SupabaseAuthRepository): AuthRepository = if (config.demoMode) demo else real
  @Provides @Singleton fun user(config: SupabaseConfig, demo: DemoUserRepository, real: SupabaseUserRepository): UserRepository = if (config.demoMode) demo else real
  @Provides @Singleton fun hotel(config: SupabaseConfig, demo: DemoHotelRepository, real: SupabaseHotelRepository): HotelRepository = if (config.demoMode) demo else real
  @Provides @Singleton fun ngo(config: SupabaseConfig, demo: DemoNgoRepository, real: SupabaseNgoRepository): NgoRepository = if (config.demoMode) demo else real
  @Provides @Singleton fun workerHotel(config: SupabaseConfig, demo: DemoWorkerHotelRepository, real: SupabaseWorkerHotelRepository): WorkerHotelRepository = if (config.demoMode) demo else real
  @Provides @Singleton fun donation(config: SupabaseConfig, demo: DemoDonationRepository, real: SupabaseDonationRepository): DonationRepository = if (config.demoMode) demo else real
  @Provides @Singleton fun ngoRequest(config: SupabaseConfig, demo: DemoNgoRequestRepository, real: SupabaseNgoRequestRepository): NgoRequestRepository = if (config.demoMode) demo else real
  @Provides @Singleton fun workerLocation(config: SupabaseConfig, demo: DemoWorkerLocationRepository, real: SupabaseWorkerLocationRepository): WorkerLocationRepository = if (config.demoMode) demo else real
  @Provides @Singleton fun imageStorage(config: SupabaseConfig, demo: DemoImageStorageRepository, real: SupabaseImageStorageRepository): ImageStorageRepository = if (config.demoMode) demo else real
  @Provides @Singleton fun notification(config: SupabaseConfig, demo: DemoNotificationRepository, real: SupabaseNotificationRepository): NotificationRepository = if (config.demoMode) demo else real
  @Provides @Singleton fun preferences(value: PreferencesRepositoryImpl): PreferencesRepository = value
}
