package com.foodsaver.app.data.demo

import com.foodsaver.app.domain.model.*
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

interface DemoController {
  val state: StateFlow<DemoState>
  fun switchPersona(persona: DemoPersona?)
  fun reset()
  fun acceptAssignment(donationId: String)
  fun confirmReceipt(donationId: String)
  fun markNotificationRead(id: String)
  fun markAllNotificationsRead()
  fun updateProfile(name: String, phone: String)
}

@Singleton
class DemoStore @Inject constructor() : DemoController {
  private val mutableState = MutableStateFlow(DemoData.initial())
  override val state: StateFlow<DemoState> = mutableState.asStateFlow()

  override fun switchPersona(persona: DemoPersona?) {
    mutableState.update { it.copy(persona = persona, revision = it.revision + 1) }
  }

  override fun reset() {
    mutableState.value = DemoData.initial()
  }

  fun createDonation(input: DonationInput): Donation {
    val now = timestamp()
    val donation = Donation(
      id = UUID.randomUUID().toString(),
      hotelId = input.hotelId,
      ngoId = input.ngoId,
      workerId = null,
      foodDescription = input.foodDescription,
      quantity = input.quantity,
      status = DonationStatus.Pending,
      createdAt = now,
      acceptedAt = null,
      assignedAt = null,
      pickedUpAt = null,
      deliveredAt = null,
      cancelledAt = null,
      updatedAt = now,
    )
    mutableState.update {
      it.copy(
        donations = listOf(donation) + it.donations,
        notifications = listOf(
          DemoNotification(UUID.randomUUID().toString(), "Donation offer received", "Marina Grand Hotel offered ${input.quantity}.", "Just now", false, donation.id),
        ) + it.notifications,
        revision = it.revision + 1,
      )
    }
    return donation
  }

  fun transitionDonation(id: String, status: DonationStatus, workerId: String? = null): Donation {
    val now = timestamp()
    lateinit var updated: Donation
    mutableState.update { state ->
      val donations = state.donations.map { donation ->
        if (donation.id != id) donation else donation.copy(
          workerId = workerId ?: donation.workerId,
          status = status,
          assignmentStatus = if (status == DonationStatus.Assigned) WorkerAssignmentStatus.Pending else donation.assignmentStatus,
          assignmentAcceptedAt = if (status == DonationStatus.Assigned) null else donation.assignmentAcceptedAt,
          acceptedAt = if (status == DonationStatus.Accepted) now else donation.acceptedAt,
          assignedAt = if (status == DonationStatus.Assigned) now else donation.assignedAt,
          pickedUpAt = if (status == DonationStatus.InTransit) now else donation.pickedUpAt,
          deliveredAt = if (status == DonationStatus.Delivered) now else donation.deliveredAt,
          cancelledAt = if (status == DonationStatus.Cancelled) now else donation.cancelledAt,
          updatedAt = now,
        ).also { updated = it }
      }
      val title = when (status) {
        DonationStatus.Accepted -> "Offer accepted"
        DonationStatus.Assigned -> "Delivery assigned"
        DonationStatus.InTransit -> "Food picked up"
        DonationStatus.Delivered -> "Food delivered"
        DonationStatus.Cancelled -> "Donation cancelled"
        DonationStatus.Pending -> "Donation pending"
      }
      state.copy(
        donations = donations,
        notifications = listOf(DemoNotification(UUID.randomUUID().toString(), title, "${updated.quantity}: ${updated.foodDescription}", "Just now", false, id)) + state.notifications,
        revision = state.revision + 1,
      )
    }
    return updated
  }

  override fun acceptAssignment(donationId: String) {
    respondToAssignment(donationId, true)
  }

  fun respondToAssignment(donationId: String, accept: Boolean): Donation {
    lateinit var updated: Donation
    mutableState.update { state ->
      val donations = state.donations.map { donation ->
        if (donation.id != donationId) donation else if (accept) donation.copy(
          assignmentStatus = WorkerAssignmentStatus.Accepted,
          assignmentAcceptedAt = timestamp(),
          updatedAt = timestamp(),
        ).also { updated = it } else donation.copy(
          status = DonationStatus.Accepted,
          workerId = null,
          assignedAt = null,
          assignmentStatus = null,
          assignmentAcceptedAt = null,
          updatedAt = timestamp(),
        ).also { updated = it }
      }
      state.copy(
        donations = donations,
        acceptedAssignments = if (accept) state.acceptedAssignments + donationId else state.acceptedAssignments - donationId,
        revision = state.revision + 1,
      )
    }
    return updated
  }

  override fun confirmReceipt(donationId: String) {
    confirmDonationReceipt(donationId)
  }

  fun confirmDonationReceipt(donationId: String): Donation {
    lateinit var updated: Donation
    mutableState.update { state ->
      state.copy(
        donations = state.donations.map { donation ->
          if (donation.id == donationId) donation.copy(
            receiptConfirmedAt = timestamp(),
            receiptConfirmedBy = DemoState.NGO_USER_ID,
          ).also { updated = it } else donation
        },
        receiptConfirmed = state.receiptConfirmed + donationId,
        notifications = listOf(DemoNotification(UUID.randomUUID().toString(), "Receipt confirmed", "Helping Hands Chennai confirmed the food was received.", "Just now", false, donationId)) + state.notifications,
        revision = state.revision + 1,
      )
    }
    return updated
  }

  fun reviewWorker(linkId: String, status: WorkerHotelStatus): WorkerHotelLink {
    val now = timestamp()
    lateinit var updated: WorkerHotelLink
    mutableState.update { state ->
      val links = state.workerLinks.map { link ->
        if (link.id != linkId) link else link.copy(status = status, reviewedAt = now, reviewedBy = DemoState.HOTEL_OWNER_ID, updatedAt = now).also { updated = it }
      }
      state.copy(workerLinks = links, revision = state.revision + 1)
    }
    return updated
  }

  fun createRequest(input: NgoRequestInput): NgoRequest {
    val now = timestamp()
    val request = NgoRequest(UUID.randomUUID().toString(), input.ngoId, input.foodType, input.quantity, input.description, input.latitude, input.longitude, NgoRequestStatus.Open, now, now)
    mutableState.update { it.copy(requests = listOf(request) + it.requests, revision = it.revision + 1) }
    return request
  }

  override fun markNotificationRead(id: String) {
    mutableState.update { state -> state.copy(notifications = state.notifications.map { if (it.id == id) it.copy(isRead = true) else it }, revision = state.revision + 1) }
  }

  override fun markAllNotificationsRead() {
    mutableState.update { state -> state.copy(notifications = state.notifications.map { it.copy(isRead = true) }, revision = state.revision + 1) }
  }

  override fun updateProfile(name: String, phone: String) {
    val id = state.value.currentUserId ?: return
    mutableState.update { state -> state.copy(users = state.users.map { if (it.id == id) it.copy(name = name, phone = phone) else it }, revision = state.revision + 1) }
  }

  private fun timestamp(): String = "2026-08-06T${(16 + state.value.revision % 6).toString().padStart(2, '0')}:30:00Z"
}


