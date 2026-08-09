package com.foodsaver.app.data.repository

import com.foodsaver.app.core.common.DataResult
import com.foodsaver.app.core.di.IoDispatcher
import com.foodsaver.app.core.network.SupabaseClientProvider
import com.foodsaver.app.data.remote.supabase.SupabaseConfig
import com.foodsaver.app.data.remote.supabase.SupabaseErrorMapper
import com.foodsaver.app.domain.repository.AuthRepository
import com.foodsaver.app.domain.repository.AuthenticationState
import com.foodsaver.app.domain.model.RegistrationInput
import com.foodsaver.app.domain.model.FoodType
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

@Singleton
class SupabaseAuthRepository @Inject constructor(
  private val provider: SupabaseClientProvider,
  private val config: SupabaseConfig,
  private val errorMapper: SupabaseErrorMapper,
  @IoDispatcher private val dispatcher: CoroutineDispatcher,
) : AuthRepository {
  override fun observeAuthenticationState(): Flow<AuthenticationState> {
    if (!config.isConfigured) return flow { emit(AuthenticationState.Unavailable) }
    return provider.client.auth.sessionStatus.map { status ->
      when (status) {
        is SessionStatus.Authenticated -> status.session.user?.id?.let(AuthenticationState::SignedIn)
          ?: AuthenticationState.SessionExpired
        SessionStatus.Initializing -> AuthenticationState.Restoring
        is SessionStatus.NotAuthenticated -> AuthenticationState.SignedOut
        is SessionStatus.RefreshFailure -> AuthenticationState.SessionExpired
      }
    }
  }

  override suspend fun restoreSession(): DataResult<String?> {
    if (!config.isConfigured) return DataResult.Failure(com.foodsaver.app.core.common.AppError.ConfigurationMissing)
    return dataCall(dispatcher, errorMapper) { provider.client.auth.currentSessionOrNull()?.user?.id }
  }

  override fun currentUserId(): String? =
    if (config.isConfigured) provider.client.auth.currentSessionOrNull()?.user?.id else null

  override suspend fun signOut(): DataResult<Unit> {
    if (!config.isConfigured) return DataResult.Success(Unit)
    return dataCall(dispatcher, errorMapper) { provider.client.auth.signOut() }
  }
  override suspend fun signIn(email: String, password: String): DataResult<String> {
    if (!config.isConfigured) return DataResult.Failure(com.foodsaver.app.core.common.AppError.ConfigurationMissing)
    if (!email.contains("@") || password.length < 6) return DataResult.Failure(com.foodsaver.app.core.common.AppError.Validation("credentials"))
    return dataCall(dispatcher, errorMapper) {
      provider.client.auth.signInWith(Email) {
        this.email = email.trim().lowercase()
        this.password = password
      }
      provider.client.auth.currentSessionOrNull()?.user?.id
        ?: error("authenticated_session_missing")
    }
  }

  override suspend fun signUp(input: RegistrationInput): DataResult<String> {
    if (!config.isConfigured) return DataResult.Failure(com.foodsaver.app.core.common.AppError.ConfigurationMissing)
    if (!input.email.contains("@") || input.password.length < 8 || input.name.isBlank() || input.phone.isBlank()) {
      return DataResult.Failure(com.foodsaver.app.core.common.AppError.Validation("registration"))
    }
    return dataCall(dispatcher, errorMapper) {
      val createdUser = provider.client.auth.signUpWith(Email) {
        email = input.email.trim().lowercase()
        password = input.password
        data = input.registrationMetadata()
      }
      createdUser?.id ?: provider.client.auth.currentSessionOrNull()?.user?.id
        ?: error("email_confirmation_required")
    }
  }

  override suspend fun requestPasswordReset(email: String): DataResult<Unit> {
    if (!config.isConfigured) return DataResult.Failure(com.foodsaver.app.core.common.AppError.ConfigurationMissing)
    if (!email.contains("@")) return DataResult.Failure(com.foodsaver.app.core.common.AppError.Validation("email"))
    return dataCall(dispatcher, errorMapper) {
      provider.client.auth.resetPasswordForEmail(email.trim().lowercase())
    }
  }
}

private fun RegistrationInput.registrationMetadata() = buildJsonObject {
  put("name", name.trim())
  put("phone", phone.trim())
  when (this@registrationMetadata) {
    is RegistrationInput.HotelOwner -> {
      put("role", "hotel_owner")
      put("organisation_name", hotelName.trim())
      description?.let { put("description", it.trim()) }
      put("address", address.trim())
      put("latitude", latitude)
      put("longitude", longitude)
      put("food_type", foodType.databaseValue())
      capacity?.let { put("capacity", it.trim()) }
      put("organisation_phone", hotelPhone.trim())
    }
    is RegistrationInput.Ngo -> {
      put("role", "ngo")
      put("organisation_name", ngoName.trim())
      description?.let { put("description", it.trim()) }
      put("address", address.trim())
      put("latitude", latitude)
      put("longitude", longitude)
      put("food_type", foodTypeNeeded.databaseValue())
      put("people_served", peopleServed)
      put("operating_hours", operatingHours.trim())
      put("organisation_phone", ngoPhone.trim())
    }
    is RegistrationInput.Worker -> {
      put("role", "worker")
      put("selected_hotel_id", selectedHotelId)
    }
  }
}

private fun FoodType.databaseValue() = when (this) {
  FoodType.Veg -> "veg"
  FoodType.NonVeg -> "non_veg"
  FoodType.Both -> "both"
}
