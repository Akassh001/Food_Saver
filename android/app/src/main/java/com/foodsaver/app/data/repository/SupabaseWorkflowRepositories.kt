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
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.realtime.selectAsFlow
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

@Singleton
class SupabaseWorkerHotelRepository @Inject constructor(
  private val provider: SupabaseClientProvider,
  private val errors: SupabaseErrorMapper,
  @IoDispatcher private val dispatcher: CoroutineDispatcher,
) : WorkerHotelRepository {
  override suspend fun createJoinRequest(workerId: String, hotelId: String) = dataCall(dispatcher, errors) {
    provider.client.from("worker_hotel_links").insert(WorkerHotelLinkInsertDto(workerId, hotelId)) { select() }
      .decodeSingle<WorkerHotelLinkDto>().toDomain()
  }

  override fun observeRequestStatus(workerId: String): Flow<DataResult<WorkerHotelLink?>> =
    provider.client.from("worker_hotel_links").selectAsFlow(
      WorkerHotelLinkDto::id,
      filter = io.github.jan.supabase.postgrest.query.filter.FilterOperation("worker_id", io.github.jan.supabase.postgrest.query.filter.FilterOperator.EQ, workerId),
    ).mapDataResult(errors) { rows -> rows.maxByOrNull { it.createdAt }?.toDomain() }

  override suspend fun getRequestsForHotel(hotelId: String, offset: Int, limit: Int) =
    pageLinks(offset, limit) { eq("hotel_id", hotelId) }

  override suspend fun reviewRequest(linkId: String, status: WorkerHotelStatus): DataResult<WorkerHotelLink> {
    if (status == WorkerHotelStatus.Pending) return DataResult.Failure(AppError.Validation("status"))
    return dataCall(dispatcher, errors) {
      provider.client.postgrest.rpc(
        "review_worker_hotel_link",
        buildJsonObject {
          put("link_id", linkId)
          put("next_status", status.name.lowercase())
        },
      )
        .decodeSingle<WorkerHotelLinkDto>().toDomain()
    }
  }

  override suspend fun getApprovedWorkers(hotelId: String, offset: Int, limit: Int) =
    pageLinks(offset, limit) {
      eq("hotel_id", hotelId)
      eq("status", "approved")
    }

  private suspend fun pageLinks(
    offset: Int,
    limit: Int,
    filter: io.github.jan.supabase.postgrest.query.filter.PostgrestFilterBuilder.() -> Unit,
  ): DataResult<PageResult<WorkerHotelLink>> {
    if (offset < 0 || limit !in 1..100) return DataResult.Failure(AppError.Validation("pagination"))
    return dataCall(dispatcher, errors) {
      val rows = provider.client.from("worker_hotel_links").select {
        filter(filter)
        order("requested_at", Order.DESCENDING)
        range(offset.toLong()..(offset + limit).toLong())
      }.decodeList<WorkerHotelLinkDto>().map { it.toDomain() }
      pageOf(rows, offset, limit)
    }
  }
}

@Singleton
class SupabaseDonationRepository @Inject constructor(
  private val provider: SupabaseClientProvider,
  private val errors: SupabaseErrorMapper,
  @IoDispatcher private val dispatcher: CoroutineDispatcher,
) : DonationRepository {
  override suspend fun createDonation(input: DonationInput) = dataCall(dispatcher, errors) {
    provider.client.from("donations").insert(input.toDto()) { select() }.decodeSingle<DonationDto>().toDomain()
  }
  override suspend fun getDonation(id: String) = dataCall(dispatcher, errors) {
    provider.client.from("donations").select { filter { eq("id", id) } }.decodeSingleOrNull<DonationDto>()?.toDomain()
  }
  override fun observeDonation(id: String): Flow<DataResult<Donation?>> =
    provider.client.from("donations").selectAsFlow(
      DonationDto::id,
      filter = io.github.jan.supabase.postgrest.query.filter.FilterOperation("id", io.github.jan.supabase.postgrest.query.filter.FilterOperator.EQ, id),
    ).mapDataResult(errors) { rows -> rows.singleOrNull()?.toDomain() }

  override suspend fun listDonations(offset: Int, limit: Int): DataResult<PageResult<Donation>> {
    if (offset < 0 || limit !in 1..100) return DataResult.Failure(AppError.Validation("pagination"))
    return dataCall(dispatcher, errors) {
      val rows = provider.client.from("donations").select {
        order("created_at", Order.DESCENDING)
        range(offset.toLong()..(offset + limit).toLong())
      }.decodeList<DonationDto>().map { it.toDomain() }
      pageOf(rows, offset, limit)
    }
  }
  override suspend fun transitionStatus(id: String, status: DonationStatus, assignedWorkerId: String?) =
    dataCall(dispatcher, errors) {
      provider.client.postgrest.rpc(
        "transition_donation_status",
        buildJsonObject {
          put("donation_id", id)
          put("next_status", status.toDatabaseValue())
          assignedWorkerId?.let { put("assigned_worker_id", it) }
        },
      )
        .decodeSingle<DonationDto>().toDomain()
    }
  override suspend fun respondToAssignment(id: String, accept: Boolean) = dataCall(dispatcher, errors) {
    provider.client.postgrest.rpc(
      "respond_to_worker_assignment",
      buildJsonObject {
        put("donation_id", id)
        put("accept_assignment", accept)
      },
    ).decodeSingle<DonationDto>().toDomain()
  }

  override suspend fun confirmReceipt(id: String) = dataCall(dispatcher, errors) {
    provider.client.postgrest.rpc(
      "confirm_donation_receipt",
      buildJsonObject { put("donation_id", id) },
    ).decodeSingle<DonationDto>().toDomain()
  }

  override fun observeHotelDonations(hotelId: String) = observeParticipantDonations("hotel_id", hotelId)
  override fun observeNgoDonations(ngoId: String) = observeParticipantDonations("ngo_id", ngoId)
  override fun observeWorkerDonations(workerId: String) = observeParticipantDonations("worker_id", workerId)

  private fun observeParticipantDonations(column: String, id: String): Flow<DataResult<List<Donation>>> =
    provider.client.from("donations").selectAsFlow(
      DonationDto::id,
      filter = io.github.jan.supabase.postgrest.query.filter.FilterOperation(
        column,
        io.github.jan.supabase.postgrest.query.filter.FilterOperator.EQ,
        id,
      ),
    ).mapDataResult(errors) { rows -> rows.sortedByDescending { it.createdAt }.map { it.toDomain() } }
}

@Singleton
class SupabaseNgoRequestRepository @Inject constructor(
  private val provider: SupabaseClientProvider,
  private val errors: SupabaseErrorMapper,
  @IoDispatcher private val dispatcher: CoroutineDispatcher,
) : NgoRequestRepository {
  override suspend fun createRequest(input: NgoRequestInput) = dataCall(dispatcher, errors) {
    provider.client.from("ngo_requests").insert(input.toInsertDto()) { select() }.decodeSingle<NgoRequestDto>().toDomain()
  }
  override suspend fun getActiveRequests(offset: Int, limit: Int): DataResult<PageResult<NgoRequest>> {
    if (offset < 0 || limit !in 1..100) return DataResult.Failure(AppError.Validation("pagination"))
    return dataCall(dispatcher, errors) {
      val rows = provider.client.from("ngo_requests").select {
        filter { eq("status", "open") }
        order("created_at", Order.DESCENDING)
        range(offset.toLong()..(offset + limit).toLong())
      }.decodeList<NgoRequestDto>().map { it.toDomain() }
      pageOf(rows, offset, limit)
    }
  }
  override suspend fun updateRequest(id: String, input: NgoRequestInput) = dataCall(dispatcher, errors) {
    provider.client.from("ngo_requests").update(input.toUpdateDto()) { select(); filter { eq("id", id) } }
      .decodeSingle<NgoRequestDto>().toDomain()
  }
  override suspend fun fulfilRequest(id: String) = dataCall(dispatcher, errors) {
    provider.client.from("ngo_requests").update(NgoRequestStatusDto(NgoRequestStatus.Fulfilled)) {
      select(); filter { eq("id", id) }
    }.decodeSingle<NgoRequestDto>().toDomain()
  }
}

@Singleton
class SupabaseWorkerLocationRepository @Inject constructor(
  private val provider: SupabaseClientProvider,
  private val errors: SupabaseErrorMapper,
  @IoDispatcher private val dispatcher: CoroutineDispatcher,
) : WorkerLocationRepository {
  override suspend fun upsertCurrentLocation(input: WorkerLocationInput) = dataCall(dispatcher, errors) {
    provider.client.from("worker_locations").upsert(input.toDto()) {
      onConflict = "worker_id,donation_id"
      select()
    }.decodeSingle<WorkerLocationDto>().toDomain()
  }
  override fun observeActiveWorkerLocation(donationId: String): Flow<DataResult<WorkerLocation?>> =
    provider.client.from("worker_locations").selectAsFlow(
      WorkerLocationDto::id,
      filter = io.github.jan.supabase.postgrest.query.filter.FilterOperation("donation_id", io.github.jan.supabase.postgrest.query.filter.FilterOperator.EQ, donationId),
    ).mapDataResult(errors) { rows -> rows.singleOrNull()?.toDomain() }

  override suspend fun deleteCurrentLocation(donationId: String) = dataCall(dispatcher, errors) {
    provider.client.from("worker_locations").delete { filter { eq("donation_id", donationId) } }
    Unit
  }
}

private fun DonationStatus.toDatabaseValue(): String = when (this) {
  DonationStatus.Pending -> "pending"
  DonationStatus.Accepted -> "accepted"
  DonationStatus.Assigned -> "assigned"
  DonationStatus.InTransit -> "in_transit"
  DonationStatus.Delivered -> "delivered"
  DonationStatus.Cancelled -> "cancelled"
}
