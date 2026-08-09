@file:OptIn(io.github.jan.supabase.annotations.SupabaseExperimental::class)

package com.foodsaver.app.data.repository

import com.foodsaver.app.core.common.*
import com.foodsaver.app.core.di.IoDispatcher
import com.foodsaver.app.core.network.SupabaseClientProvider
import com.foodsaver.app.data.mapper.*
import com.foodsaver.app.data.remote.supabase.SupabaseErrorMapper
import com.foodsaver.app.data.remote.supabase.dto.*
import com.foodsaver.app.domain.model.*
import com.foodsaver.app.domain.repository.*
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.realtime.selectSingleValueAsFlow
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

@Singleton
class SupabaseUserRepository @Inject constructor(
  private val provider: SupabaseClientProvider,
  private val auth: AuthRepository,
  private val errors: SupabaseErrorMapper,
  @IoDispatcher private val dispatcher: CoroutineDispatcher,
) : UserRepository {
  override suspend fun getCurrentUserProfile(): DataResult<User?> {
    val userId = auth.currentUserId() ?: return DataResult.Failure(AppError.AuthenticationRequired)
    return dataCall(dispatcher, errors) {
      provider.client.from("users").select { filter { eq("id", userId) } }
        .decodeSingleOrNull<UserDto>()?.toDomain()
    }
  }

  override suspend fun getUser(id: String): DataResult<User?> = dataCall(dispatcher, errors) {
    provider.client.from("users").select { filter { eq("id", id) } }.decodeSingleOrNull<UserDto>()?.toDomain()
  }

  override fun observeCurrentUserProfile(): Flow<DataResult<User?>> {
    val userId = auth.currentUserId() ?: return flowOf(DataResult.Failure(AppError.AuthenticationRequired))
    return provider.client.from("users").selectSingleValueAsFlow(UserDto::id) { eq("id", userId) }
      .mapDataResult(errors) { it.toDomain() }
  }

  override suspend fun updateSafeProfileFields(update: UserProfileUpdate): DataResult<User> {
    val userId = auth.currentUserId() ?: return DataResult.Failure(AppError.AuthenticationRequired)
    return dataCall(dispatcher, errors) {
      provider.client.from("users").update(update.toDto()) {
        select()
        filter { eq("id", userId) }
      }.decodeSingle<UserDto>().toDomain()
    }
  }

  override suspend fun updateFcmToken(token: String): DataResult<Unit> {
    val userId = auth.currentUserId() ?: return DataResult.Failure(AppError.AuthenticationRequired)
    if (token.isBlank()) return DataResult.Failure(AppError.Validation("fcm_token"))
    return dataCall(dispatcher, errors) {
      provider.client.from("device_tokens").upsert(DeviceTokenUpsertDto(userId, token)) { onConflict = "user_id,token" }
      Unit
    }
  }
}

@Singleton
class SupabaseHotelRepository @Inject constructor(
  private val provider: SupabaseClientProvider,
  private val errors: SupabaseErrorMapper,
  @IoDispatcher private val dispatcher: CoroutineDispatcher,
) : HotelRepository {
  override suspend fun getHotelByOwner(ownerId: String) = dataCall(dispatcher, errors) {
    provider.client.from("hotels").select { filter { eq("owner_id", ownerId) } }.decodeSingleOrNull<HotelDto>()?.toDomain()
  }
  override suspend fun getHotel(id: String) = dataCall(dispatcher, errors) {
    provider.client.from("hotels").select { filter { eq("id", id) } }.decodeSingleOrNull<HotelDto>()?.toDomain()
  }
  override suspend fun listRegistrationHotels() = dataCall(dispatcher, errors) {
    provider.client.postgrest.rpc("registration_hotels")
      .decodeList<RegistrationHotelDto>().map { RegistrationHotel(it.id, it.name, it.address) }
  }
  override suspend fun createHotel(input: HotelInput) = dataCall(dispatcher, errors) {
    provider.client.from("hotels").insert(input.toDto()) { select() }.decodeSingle<HotelDto>().toDomain()
  }
  override suspend fun updateHotel(id: String, input: HotelInput) = dataCall(dispatcher, errors) {
    provider.client.from("hotels").update(input.toDto()) { select(); filter { eq("id", id) } }.decodeSingle<HotelDto>().toDomain()
  }
}

@Singleton
class SupabaseNgoRepository @Inject constructor(
  private val provider: SupabaseClientProvider,
  private val errors: SupabaseErrorMapper,
  @IoDispatcher private val dispatcher: CoroutineDispatcher,
) : NgoRepository {
  override suspend fun getNgoByUser(userId: String) = dataCall(dispatcher, errors) {
    provider.client.from("ngos").select { filter { eq("user_id", userId) } }.decodeSingleOrNull<NgoDto>()?.toDomain()
  }
  override suspend fun getNgo(id: String) = dataCall(dispatcher, errors) {
    provider.client.from("ngos").select { filter { eq("id", id) } }.decodeSingleOrNull<NgoDto>()?.toDomain()
  }
  override suspend fun findNearby(latitude: Double, longitude: Double, radiusKilometres: Double): DataResult<List<NearbyNgo>> {
    if (latitude !in -90.0..90.0 || longitude !in -180.0..180.0 || radiusKilometres !in 0.1..100.0) {
      return DataResult.Failure(AppError.Validation("location"))
    }
    return dataCall(dispatcher, errors) {
      provider.client.postgrest.rpc(
        "nearby_ngos",
        buildJsonObject {
          put("user_latitude", latitude)
          put("user_longitude", longitude)
          put("radius_km", radiusKilometres)
        },
      )
        .decodeList<NearbyNgoDto>().map { it.toDomain() }
    }
  }
  override suspend fun createNgo(input: NgoInput) = dataCall(dispatcher, errors) {
    provider.client.from("ngos").insert(input.toDto()) { select() }.decodeSingle<NgoDto>().toDomain()
  }
  override suspend fun updateNgo(id: String, input: NgoInput) = dataCall(dispatcher, errors) {
    provider.client.from("ngos").update(input.toDto()) { select(); filter { eq("id", id) } }.decodeSingle<NgoDto>().toDomain()
  }
}

