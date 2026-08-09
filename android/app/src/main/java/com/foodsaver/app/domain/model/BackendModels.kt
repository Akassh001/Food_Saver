package com.foodsaver.app.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class FoodType {
  @SerialName("veg") Veg,
  @SerialName("non_veg") NonVeg,
  @SerialName("both") Both,
}

@Serializable
enum class WorkerHotelStatus {
  @SerialName("pending") Pending,
  @SerialName("approved") Approved,
  @SerialName("rejected") Rejected,
}

@Serializable
enum class WorkerAssignmentStatus {
  @SerialName("pending") Pending,
  @SerialName("accepted") Accepted,
}

@Serializable
enum class DonationStatus {
  @SerialName("pending") Pending,
  @SerialName("accepted") Accepted,
  @SerialName("assigned") Assigned,
  @SerialName("in_transit") InTransit,
  @SerialName("delivered") Delivered,
  @SerialName("cancelled") Cancelled,
}

@Serializable
enum class NgoRequestStatus {
  @SerialName("open") Open,
  @SerialName("fulfilled") Fulfilled,
}

data class User(
  val id: String,
  val name: String,
  val email: String,
  val phone: String,
  val role: UserRole,
  val photoUrl: String?,
  val accountStatus: AccountStatus,
  val createdAt: String,
  val updatedAt: String,
)

data class Hotel(
  val id: String,
  val ownerId: String,
  val name: String,
  val description: String?,
  val address: String,
  val latitude: Double,
  val longitude: Double,
  val photoUrl: String?,
  val foodType: FoodType,
  val capacity: String?,
  val phone: String,
  val createdAt: String,
  val updatedAt: String,
)

data class Ngo(
  val id: String,
  val userId: String,
  val name: String,
  val description: String?,
  val address: String,
  val latitude: Double,
  val longitude: Double,
  val photoUrl: String?,
  val foodTypeNeeded: FoodType,
  val peopleServed: Int,
  val operatingHours: String,
  val phone: String,
  val createdAt: String,
  val updatedAt: String,
)

data class NearbyNgo(
  val id: String,
  val name: String,
  val description: String?,
  val address: String,
  val latitude: Double,
  val longitude: Double,
  val photoUrl: String?,
  val foodTypeNeeded: FoodType,
  val peopleServed: Int,
  val operatingHours: String,
  val phone: String,
  val distanceKilometres: Double,
)

data class WorkerHotelLink(
  val id: String,
  val workerId: String,
  val hotelId: String,
  val status: WorkerHotelStatus,
  val requestedAt: String,
  val reviewedAt: String?,
  val reviewedBy: String?,
  val createdAt: String,
  val updatedAt: String,
)

data class NgoRequest(
  val id: String,
  val ngoId: String,
  val foodType: FoodType,
  val quantity: String,
  val description: String,
  val latitude: Double?,
  val longitude: Double?,
  val status: NgoRequestStatus,
  val createdAt: String,
  val updatedAt: String,
)

data class Donation(
  val id: String,
  val hotelId: String,
  val ngoId: String,
  val workerId: String?,
  val foodDescription: String,
  val quantity: String,
  val status: DonationStatus,
  val createdAt: String,
  val acceptedAt: String?,
  val assignedAt: String?,
  val pickedUpAt: String?,
  val deliveredAt: String?,
  val cancelledAt: String?,
  val updatedAt: String,
  val assignmentStatus: WorkerAssignmentStatus? = null,
  val assignmentAcceptedAt: String? = null,
  val receiptConfirmedAt: String? = null,
  val receiptConfirmedBy: String? = null,
)

data class WorkerLocation(
  val id: String,
  val workerId: String,
  val donationId: String,
  val latitude: Double,
  val longitude: Double,
  val accuracyMeters: Double?,
  val updatedAt: String,
)

data class AppNotification(
  val id: String,
  val userId: String,
  val type: String,
  val title: String,
  val message: String,
  val relatedEntityType: String?,
  val relatedEntityId: String?,
  val isRead: Boolean,
  val createdAt: String,
)
object DonationLifecycle {
  fun canTransition(from: DonationStatus, to: DonationStatus): Boolean = when (from) {
    DonationStatus.Pending -> to == DonationStatus.Accepted || to == DonationStatus.Cancelled
    DonationStatus.Accepted -> to == DonationStatus.Assigned || to == DonationStatus.Cancelled
    DonationStatus.Assigned -> to == DonationStatus.InTransit || to == DonationStatus.Cancelled
    DonationStatus.InTransit -> to == DonationStatus.Delivered
    DonationStatus.Delivered, DonationStatus.Cancelled -> false
  }
}

data class RegistrationHotel(val id: String, val name: String, val address: String)
