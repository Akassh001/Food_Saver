package com.foodsaver.app.data.demo

import com.foodsaver.app.domain.model.*

enum class DemoPersona(val label: String) {
  HotelOwner("Hotel Owner"),
  ApprovedWorker("Approved Worker"),
  PendingWorker("Pending Worker"),
  RejectedWorker("Rejected Worker"),
  Ngo("NGO"),
}

data class DemoNotification(
  val id: String,
  val title: String,
  val message: String,
  val timeLabel: String,
  val isRead: Boolean,
  val donationId: String? = null,
)

data class DemoState(
  val persona: DemoPersona? = null,
  val users: List<User>,
  val hotels: List<Hotel>,
  val ngos: List<Ngo>,
  val workerLinks: List<WorkerHotelLink>,
  val requests: List<NgoRequest>,
  val donations: List<Donation>,
  val locations: List<WorkerLocation>,
  val notifications: List<DemoNotification>,
  val acceptedAssignments: Set<String> = emptySet(),
  val receiptConfirmed: Set<String> = emptySet(),
  val revision: Int = 0,
  val backendCurrentUserId: String? = null,
) {
  val currentUserId: String?
    get() = backendCurrentUserId ?: when (persona) {
      DemoPersona.HotelOwner -> HOTEL_OWNER_ID
      DemoPersona.ApprovedWorker -> WORKER_ID
      DemoPersona.PendingWorker -> PENDING_WORKER_ID
      DemoPersona.RejectedWorker -> REJECTED_WORKER_ID
      DemoPersona.Ngo -> NGO_USER_ID
      null -> null
    }

  val currentHotelId: String? get() = hotels.firstOrNull { it.ownerId == currentUserId }?.id
  val currentNgoId: String? get() = ngos.firstOrNull { it.userId == currentUserId }?.id
  val currentWorkerId: String? get() = users.firstOrNull { it.id == currentUserId && it.role == UserRole.DeliveryWorker }?.id

  companion object {
    const val HOTEL_OWNER_ID = "10000000-0000-0000-0000-000000000001"
    const val WORKER_ID = "20000000-0000-0000-0000-000000000001"
    const val PENDING_WORKER_ID = "20000000-0000-0000-0000-000000000002"
    const val REJECTED_WORKER_ID = "20000000-0000-0000-0000-000000000003"
    const val NGO_USER_ID = "30000000-0000-0000-0000-000000000001"
    const val HOTEL_ID = "40000000-0000-0000-0000-000000000001"
    const val NGO_ID = "50000000-0000-0000-0000-000000000001"
    const val SECOND_NGO_ID = "50000000-0000-0000-0000-000000000002"
    const val ACTIVE_DONATION_ID = "80000000-0000-0000-0000-000000000002"
  }
}

object DemoData {
  private const val NOW = "2026-08-06T16:30:00Z"

  fun initial(): DemoState = DemoState(
    users = listOf(
      User(DemoState.HOTEL_OWNER_ID, "Ananya Rao", "owner@foodsaver.demo", "+91 90000 00001", UserRole.HotelOwner, null, AccountStatus.Active, NOW, NOW),
      User(DemoState.WORKER_ID, "Karthik Raj", "karthik@foodsaver.demo", "+91 90000 00002", UserRole.DeliveryWorker, null, AccountStatus.Active, NOW, NOW),
      User(DemoState.PENDING_WORKER_ID, "Naveen Kumar", "naveen@foodsaver.demo", "+91 90000 00003", UserRole.DeliveryWorker, null, AccountStatus.Pending, NOW, NOW),
      User(DemoState.REJECTED_WORKER_ID, "Aravind M", "aravind@foodsaver.demo", "+91 90000 00004", UserRole.DeliveryWorker, null, AccountStatus.Rejected, NOW, NOW),
      User(DemoState.NGO_USER_ID, "Meera Iyer", "ngo@foodsaver.demo", "+91 90000 00005", UserRole.Ngo, null, AccountStatus.Active, NOW, NOW),
    ),
    hotels = listOf(
      Hotel(DemoState.HOTEL_ID, DemoState.HOTEL_OWNER_ID, "Marina Grand Hotel", "A trusted Chennai hospitality partner reducing food waste.", "T. Nagar, Chennai", 13.0418, 80.2341, null, FoodType.Both, "150 portions", "+91 44 4000 1100", NOW, NOW),
      Hotel("40000000-0000-0000-0000-000000000002", DemoState.HOTEL_OWNER_ID, "Green Leaf Residency", "Vegetarian hospitality partner.", "Adyar, Chennai", 13.0067, 80.2570, null, FoodType.Veg, "80 portions", "+91 44 4000 2200", NOW, NOW),
    ),
    ngos = listOf(
      Ngo(DemoState.NGO_ID, DemoState.NGO_USER_ID, "Helping Hands Chennai", "Community kitchens and meal support for families across central Chennai.", "Royapettah, Chennai", 13.0527, 80.2609, null, FoodType.Both, 120, "8:00 AM ? 8:00 PM", "+91 44 4555 0101", NOW, NOW),
      Ngo(DemoState.SECOND_NGO_ID, "30000000-0000-0000-0000-000000000002", "Annai Community Foundation", "Daily nutrition support for children and senior citizens.", "Adyar, Chennai", 13.0067, 80.2570, null, FoodType.Veg, 75, "9:00 AM ? 6:00 PM", "+91 44 4555 0202", NOW, NOW),
      Ngo("50000000-0000-0000-0000-000000000003", "30000000-0000-0000-0000-000000000003", "CareBridge Welfare Trust", "Food and health outreach in South Chennai.", "Velachery, Chennai", 12.9815, 80.2180, null, FoodType.Both, 95, "8:30 AM ? 7:00 PM", "+91 44 4555 0303", NOW, NOW),
      Ngo("50000000-0000-0000-0000-000000000004", "30000000-0000-0000-0000-000000000004", "HopeServe Chennai", "Community food distribution and family support.", "Guindy, Chennai", 13.0102, 80.2157, null, FoodType.NonVeg, 60, "10:00 AM ? 8:00 PM", "+91 44 4555 0404", NOW, NOW),
    ),
    workerLinks = listOf(
      WorkerHotelLink("60000000-0000-0000-0000-000000000001", DemoState.WORKER_ID, DemoState.HOTEL_ID, WorkerHotelStatus.Approved, NOW, NOW, DemoState.HOTEL_OWNER_ID, NOW, NOW),
      WorkerHotelLink("60000000-0000-0000-0000-000000000002", DemoState.PENDING_WORKER_ID, DemoState.HOTEL_ID, WorkerHotelStatus.Pending, NOW, null, null, NOW, NOW),
      WorkerHotelLink("60000000-0000-0000-0000-000000000003", DemoState.REJECTED_WORKER_ID, DemoState.HOTEL_ID, WorkerHotelStatus.Rejected, NOW, NOW, DemoState.HOTEL_OWNER_ID, NOW, NOW),
    ),
    requests = listOf(
      NgoRequest("70000000-0000-0000-0000-000000000001", DemoState.NGO_ID, FoodType.Both, "60 meals", "Evening meals for community families", 13.0527, 80.2609, NgoRequestStatus.Open, NOW, NOW),
    ),
    donations = listOf(
      Donation("80000000-0000-0000-0000-000000000001", DemoState.HOTEL_ID, DemoState.NGO_ID, DemoState.WORKER_ID, "Vegetable biryani and curry", "40 food packets", DonationStatus.Delivered, "2026-08-04T10:00:00Z", "2026-08-04T10:05:00Z", "2026-08-04T10:10:00Z", "2026-08-04T10:30:00Z", "2026-08-04T11:10:00Z", null, "2026-08-04T11:10:00Z", assignmentStatus = WorkerAssignmentStatus.Accepted, assignmentAcceptedAt = "2026-08-04T10:15:00Z"),
      Donation(DemoState.ACTIVE_DONATION_ID, DemoState.HOTEL_ID, DemoState.SECOND_NGO_ID, DemoState.WORKER_ID, "Fresh lunch buffet", "30 food packets", DonationStatus.InTransit, "2026-08-06T14:00:00Z", "2026-08-06T14:05:00Z", "2026-08-06T14:15:00Z", "2026-08-06T14:40:00Z", null, null, NOW, assignmentStatus = WorkerAssignmentStatus.Accepted, assignmentAcceptedAt = "2026-08-06T14:20:00Z"),
    ),
    locations = listOf(
      WorkerLocation("90000000-0000-0000-0000-000000000001", DemoState.WORKER_ID, DemoState.ACTIVE_DONATION_ID, 13.0250, 80.2450, 7.0, NOW),
    ),
    notifications = listOf(
      DemoNotification("n1", "Food picked up", "Karthik picked up 30 food packets for Annai Community Foundation.", "12 min ago", false, DemoState.ACTIVE_DONATION_ID),
      DemoNotification("n2", "Donation delivered", "Helping Hands Chennai received your donation.", "Yesterday", true, "80000000-0000-0000-0000-000000000001"),
      DemoNotification("n3", "Worker join request", "Naveen Kumar requested to join Marina Grand Hotel.", "Yesterday", false),
    ),
  )
}




