package com.foodsaver.app.data.remote.supabase.dto

import com.foodsaver.app.domain.model.AccountStatus
import com.foodsaver.app.domain.model.DonationStatus
import com.foodsaver.app.domain.model.FoodType
import com.foodsaver.app.domain.model.NgoRequestStatus
import com.foodsaver.app.domain.model.UserRole
import com.foodsaver.app.domain.model.WorkerHotelStatus
import com.foodsaver.app.domain.model.WorkerAssignmentStatus
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserDto(
  val id: String,
  val name: String,
  val email: String,
  val phone: String,
  val role: UserRole,
  @SerialName("photo_url") val photoUrl: String? = null,
  @SerialName("fcm_token") val fcmToken: String? = null,
  val status: AccountStatus,
  @SerialName("created_at") val createdAt: String,
  @SerialName("updated_at") val updatedAt: String,
)

@Serializable
data class RegistrationHotelDto(val id: String, val name: String, val address: String)

@Serializable
data class HotelDto(
  val id: String,
  @SerialName("owner_id") val ownerId: String,
  val name: String,
  val description: String? = null,
  val address: String,
  val latitude: Double,
  val longitude: Double,
  @SerialName("photo_url") val photoUrl: String? = null,
  @SerialName("food_type") val foodType: FoodType,
  val capacity: String? = null,
  val phone: String,
  @SerialName("created_at") val createdAt: String,
  @SerialName("updated_at") val updatedAt: String,
)

@Serializable
data class NgoDto(
  val id: String,
  @SerialName("user_id") val userId: String,
  val name: String,
  val description: String? = null,
  val address: String,
  val latitude: Double,
  val longitude: Double,
  @SerialName("photo_url") val photoUrl: String? = null,
  @SerialName("food_type_needed") val foodTypeNeeded: FoodType,
  @SerialName("people_served") val peopleServed: Int,
  @SerialName("operating_hours") val operatingHours: String,
  val phone: String,
  @SerialName("created_at") val createdAt: String,
  @SerialName("updated_at") val updatedAt: String,
)

@Serializable
data class NearbyNgoDto(
  val id: String,
  val name: String,
  val description: String? = null,
  val address: String,
  val latitude: Double,
  val longitude: Double,
  @SerialName("photo_url") val photoUrl: String? = null,
  @SerialName("food_type_needed") val foodTypeNeeded: FoodType,
  @SerialName("people_served") val peopleServed: Int,
  @SerialName("operating_hours") val operatingHours: String,
  val phone: String,
  @SerialName("distance_km") val distanceKilometres: Double,
)

@Serializable
data class WorkerHotelLinkDto(
  val id: String,
  @SerialName("worker_id") val workerId: String,
  @SerialName("hotel_id") val hotelId: String,
  val status: WorkerHotelStatus,
  @SerialName("requested_at") val requestedAt: String,
  @SerialName("reviewed_at") val reviewedAt: String? = null,
  @SerialName("reviewed_by") val reviewedBy: String? = null,
  @SerialName("created_at") val createdAt: String,
  @SerialName("updated_at") val updatedAt: String,
)

@Serializable
data class NgoRequestDto(
  val id: String,
  @SerialName("ngo_id") val ngoId: String,
  @SerialName("food_type") val foodType: FoodType,
  val quantity: String,
  val description: String,
  val latitude: Double? = null,
  val longitude: Double? = null,
  val status: NgoRequestStatus,
  @SerialName("created_at") val createdAt: String,
  @SerialName("updated_at") val updatedAt: String,
)

@Serializable
data class DonationDto(
  val id: String,
  @SerialName("hotel_id") val hotelId: String,
  @SerialName("ngo_id") val ngoId: String,
  @SerialName("worker_id") val workerId: String? = null,
  @SerialName("food_description") val foodDescription: String,
  val quantity: String,
  val status: DonationStatus,
  @SerialName("created_at") val createdAt: String,
  @SerialName("accepted_at") val acceptedAt: String? = null,
  @SerialName("assigned_at") val assignedAt: String? = null,
  @SerialName("picked_up_at") val pickedUpAt: String? = null,
  @SerialName("delivered_at") val deliveredAt: String? = null,
  @SerialName("cancelled_at") val cancelledAt: String? = null,
  @SerialName("updated_at") val updatedAt: String,
  @SerialName("assignment_status") val assignmentStatus: WorkerAssignmentStatus? = null,
  @SerialName("assignment_accepted_at") val assignmentAcceptedAt: String? = null,
  @SerialName("receipt_confirmed_at") val receiptConfirmedAt: String? = null,
  @SerialName("receipt_confirmed_by") val receiptConfirmedBy: String? = null,
)

@Serializable
data class WorkerLocationDto(
  val id: String,
  @SerialName("worker_id") val workerId: String,
  @SerialName("donation_id") val donationId: String,
  val latitude: Double,
  val longitude: Double,
  @SerialName("accuracy_meters") val accuracyMeters: Double? = null,
  @SerialName("updated_at") val updatedAt: String,
)

@Serializable
data class AppNotificationDto(
  val id: String,
  @SerialName("user_id") val userId: String,
  val type: String,
  val title: String,
  val message: String,
  @SerialName("related_entity_type") val relatedEntityType: String? = null,
  @SerialName("related_entity_id") val relatedEntityId: String? = null,
  @SerialName("is_read") val isRead: Boolean = false,
  @SerialName("created_at") val createdAt: String,
)

@Serializable
data class FcmTokenUpdateDto(@SerialName("fcm_token") val fcmToken: String?)
@Serializable
data class DeviceTokenUpsertDto(@SerialName("user_id") val userId: String, val token: String, val platform: String = "android")

@Serializable
data class NotificationReadUpdateDto(@SerialName("is_read") val isRead: Boolean)
@Serializable
data class UserProfileUpdateDto(val name: String, val email: String, val phone: String, @SerialName("photo_url") val photoUrl: String?)
@Serializable
data class HotelInsertDto(@SerialName("owner_id") val ownerId: String, val name: String, val description: String?, val address: String, val latitude: Double, val longitude: Double, @SerialName("photo_url") val photoUrl: String?, @SerialName("food_type") val foodType: FoodType, val capacity: String?, val phone: String)
@Serializable
data class NgoInsertDto(@SerialName("user_id") val userId: String, val name: String, val description: String?, val address: String, val latitude: Double, val longitude: Double, @SerialName("photo_url") val photoUrl: String?, @SerialName("food_type_needed") val foodTypeNeeded: FoodType, @SerialName("people_served") val peopleServed: Int, @SerialName("operating_hours") val operatingHours: String, val phone: String)
@Serializable
data class WorkerHotelLinkInsertDto(@SerialName("worker_id") val workerId: String, @SerialName("hotel_id") val hotelId: String)
@Serializable
data class NgoRequestInsertDto(@SerialName("ngo_id") val ngoId: String, @SerialName("food_type") val foodType: FoodType, val quantity: String, val description: String, val latitude: Double?, val longitude: Double?)
@Serializable
data class NgoRequestUpdateDto(@SerialName("food_type") val foodType: FoodType, val quantity: String, val description: String, val latitude: Double?, val longitude: Double?)
@Serializable
data class NgoRequestStatusDto(val status: NgoRequestStatus)
@Serializable
data class DonationInsertDto(@SerialName("hotel_id") val hotelId: String, @SerialName("ngo_id") val ngoId: String, @SerialName("food_description") val foodDescription: String, val quantity: String)
@Serializable
data class WorkerLocationUpsertDto(@SerialName("worker_id") val workerId: String, @SerialName("donation_id") val donationId: String, val latitude: Double, val longitude: Double, @SerialName("accuracy_meters") val accuracyMeters: Double?)
@Serializable
data class NearbyNgoParams(@SerialName("user_latitude") val userLatitude: Double, @SerialName("user_longitude") val userLongitude: Double, @SerialName("radius_km") val radiusKilometres: Double)
@Serializable
data class TransitionDonationParams(@SerialName("donation_id") val donationId: String, @SerialName("next_status") val nextStatus: DonationStatus, @SerialName("assigned_worker_id") val assignedWorkerId: String? = null)
@Serializable
data class ReviewWorkerLinkParams(@SerialName("link_id") val linkId: String, @SerialName("next_status") val nextStatus: WorkerHotelStatus)


