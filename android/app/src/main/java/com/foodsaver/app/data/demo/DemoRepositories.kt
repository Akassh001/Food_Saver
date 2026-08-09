package com.foodsaver.app.data.demo

import com.foodsaver.app.core.common.*
import com.foodsaver.app.domain.model.*
import com.foodsaver.app.domain.repository.*
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class DemoAuthRepository @Inject constructor(private val store: DemoStore) : AuthRepository {
  override fun observeAuthenticationState(): Flow<AuthenticationState> = store.state.map {
    it.currentUserId?.let(AuthenticationState::SignedIn) ?: AuthenticationState.SignedOut
  }
  override suspend fun restoreSession(): DataResult<String?> = DataResult.Success(store.state.value.currentUserId)
  override fun currentUserId(): String? = store.state.value.currentUserId
  override suspend fun signOut(): DataResult<Unit> {
    store.switchPersona(null)
    return DataResult.Success(Unit)
  }
  override suspend fun signIn(email: String, password: String): DataResult<String> {
    val persona = when {
      "ngo" in email.lowercase() -> DemoPersona.Ngo
      "worker" in email.lowercase() -> DemoPersona.ApprovedWorker
      else -> DemoPersona.HotelOwner
    }
    store.switchPersona(persona)
    return DataResult.Success(store.state.value.currentUserId.orEmpty())
  }
  override suspend fun signUp(input: RegistrationInput): DataResult<String> {
    store.switchPersona(when (input) {
      is RegistrationInput.HotelOwner -> DemoPersona.HotelOwner
      is RegistrationInput.Ngo -> DemoPersona.Ngo
      is RegistrationInput.Worker -> DemoPersona.PendingWorker
    })
    return DataResult.Success(store.state.value.currentUserId.orEmpty())
  }
  override suspend fun requestPasswordReset(email: String): DataResult<Unit> = DataResult.Success(Unit)
}

@Singleton
class DemoUserRepository @Inject constructor(private val store: DemoStore) : UserRepository {
  override suspend fun getCurrentUserProfile(): DataResult<User?> =
    DataResult.Success(store.state.value.users.firstOrNull { it.id == store.state.value.currentUserId })
  override suspend fun getUser(id: String): DataResult<User?> = DataResult.Success(store.state.value.users.firstOrNull { it.id == id })

  override fun observeCurrentUserProfile(): Flow<DataResult<User?>> = store.state.map { state ->
    DataResult.Success(state.users.firstOrNull { it.id == state.currentUserId })
  }

  override suspend fun updateSafeProfileFields(update: UserProfileUpdate): DataResult<User> {
    store.updateProfile(update.name, update.phone)
    return getCurrentUserProfile().let { result ->
      when (result) {
        is DataResult.Success -> result.data?.let { DataResult.Success(it) } ?: DataResult.Failure(AppError.NotFound)
        is DataResult.Failure -> result
      }
    }
  }

  override suspend fun updateFcmToken(token: String): DataResult<Unit> = DataResult.Success(Unit)
}

@Singleton
class DemoHotelRepository @Inject constructor(private val store: DemoStore) : HotelRepository {
  override suspend fun getHotelByOwner(ownerId: String) = DataResult.Success(store.state.value.hotels.firstOrNull { it.ownerId == ownerId })
  override suspend fun getHotel(id: String) = DataResult.Success(store.state.value.hotels.firstOrNull { it.id == id })
  override suspend fun listRegistrationHotels() = DataResult.Success(store.state.value.hotels.map { RegistrationHotel(it.id, it.name, it.address) })
  override suspend fun createHotel(input: HotelInput): DataResult<Hotel> = DataResult.Success(store.state.value.hotels.first())
  override suspend fun updateHotel(id: String, input: HotelInput): DataResult<Hotel> = getHotel(id).required()
}

@Singleton
class DemoNgoRepository @Inject constructor(private val store: DemoStore) : NgoRepository {
  override suspend fun getNgoByUser(userId: String) = DataResult.Success(store.state.value.ngos.firstOrNull { it.userId == userId })
  override suspend fun getNgo(id: String) = DataResult.Success(store.state.value.ngos.firstOrNull { it.id == id })
  override suspend fun findNearby(latitude: Double, longitude: Double, radiusKilometres: Double): DataResult<List<NearbyNgo>> =
    DataResult.Success(store.state.value.ngos.mapIndexed { index, ngo ->
      NearbyNgo(ngo.id, ngo.name, ngo.description, ngo.address, ngo.latitude, ngo.longitude, ngo.photoUrl, ngo.foodTypeNeeded, ngo.peopleServed, ngo.operatingHours, ngo.phone, 2.4 + index * 1.8)
    }.filter { it.distanceKilometres <= radiusKilometres })
  override suspend fun createNgo(input: NgoInput): DataResult<Ngo> = DataResult.Success(store.state.value.ngos.first())
  override suspend fun updateNgo(id: String, input: NgoInput): DataResult<Ngo> = getNgo(id).required()
}

@Singleton
class DemoWorkerHotelRepository @Inject constructor(private val store: DemoStore) : WorkerHotelRepository {
  override suspend fun createJoinRequest(workerId: String, hotelId: String): DataResult<WorkerHotelLink> =
    DataResult.Success(store.state.value.workerLinks.first { it.workerId == DemoState.PENDING_WORKER_ID })
  override fun observeRequestStatus(workerId: String): Flow<DataResult<WorkerHotelLink?>> =
    store.state.map { DataResult.Success(it.workerLinks.firstOrNull { link -> link.workerId == workerId }) }
  override suspend fun getRequestsForHotel(hotelId: String, offset: Int, limit: Int): DataResult<PageResult<WorkerHotelLink>> =
    page(store.state.value.workerLinks.filter { it.hotelId == hotelId && it.status == WorkerHotelStatus.Pending }, offset, limit)
  override suspend fun reviewRequest(linkId: String, status: WorkerHotelStatus): DataResult<WorkerHotelLink> {
    if (!WorkerApprovalRules.canReview(store.state.value.workerLinks.firstOrNull { it.id == linkId }?.status ?: WorkerHotelStatus.Rejected, status)) {
      return DataResult.Failure(AppError.Validation("status"))
    }
    delay(120)
    return DataResult.Success(store.reviewWorker(linkId, status))
  }
  override suspend fun getApprovedWorkers(hotelId: String, offset: Int, limit: Int): DataResult<PageResult<WorkerHotelLink>> =
    page(store.state.value.workerLinks.filter { it.hotelId == hotelId && it.status == WorkerHotelStatus.Approved }, offset, limit)
}

@Singleton
class DemoDonationRepository @Inject constructor(private val store: DemoStore) : DonationRepository {
  override suspend fun createDonation(input: DonationInput): DataResult<Donation> {
    if (input.foodDescription.isBlank() || input.quantity.isBlank()) return DataResult.Failure(AppError.Validation("donation"))
    delay(120)
    return DataResult.Success(store.createDonation(input))
  }
  override suspend fun getDonation(id: String) = DataResult.Success(store.state.value.donations.firstOrNull { it.id == id })
  override fun observeDonation(id: String): Flow<DataResult<Donation?>> =
    store.state.map { DataResult.Success(it.donations.firstOrNull { donation -> donation.id == id }) }
  override suspend fun listDonations(offset: Int, limit: Int): DataResult<PageResult<Donation>> =
    page(store.state.value.donations, offset, limit)
  override suspend fun transitionStatus(id: String, status: DonationStatus, assignedWorkerId: String?): DataResult<Donation> {
    val current = store.state.value.donations.firstOrNull { it.id == id } ?: return DataResult.Failure(AppError.NotFound)
    if (!DonationLifecycle.canTransition(current.status, status)) return DataResult.Failure(AppError.Validation("status"))
    if (status == DonationStatus.Assigned && assignedWorkerId == null) return DataResult.Failure(AppError.Validation("worker"))
    if (status == DonationStatus.InTransit && current.assignmentStatus != WorkerAssignmentStatus.Accepted) return DataResult.Failure(AppError.Validation("assignment"))
    delay(100)
    return DataResult.Success(store.transitionDonation(id, status, assignedWorkerId))
  }
  override suspend fun respondToAssignment(id: String, accept: Boolean): DataResult<Donation> {
    val donation = store.state.value.donations.firstOrNull { it.id == id } ?: return DataResult.Failure(AppError.NotFound)
    if (donation.status != DonationStatus.Assigned || donation.assignmentStatus != WorkerAssignmentStatus.Pending || donation.workerId != store.state.value.currentWorkerId) return DataResult.Failure(AppError.PermissionDenied)
    return DataResult.Success(store.respondToAssignment(id, accept))
  }
  override suspend fun confirmReceipt(id: String): DataResult<Donation> {
    val donation = store.state.value.donations.firstOrNull { it.id == id } ?: return DataResult.Failure(AppError.NotFound)
    if (donation.status != DonationStatus.Delivered || donation.receiptConfirmedAt != null || donation.ngoId != store.state.value.currentNgoId) return DataResult.Failure(AppError.PermissionDenied)
    return DataResult.Success(store.confirmDonationReceipt(id))
  }
  override fun observeHotelDonations(hotelId: String): Flow<DataResult<List<Donation>>> = store.state.map { DataResult.Success(it.donations.filter { donation -> donation.hotelId == hotelId }) }
  override fun observeNgoDonations(ngoId: String): Flow<DataResult<List<Donation>>> = store.state.map { DataResult.Success(it.donations.filter { donation -> donation.ngoId == ngoId }) }
  override fun observeWorkerDonations(workerId: String): Flow<DataResult<List<Donation>>> = store.state.map { DataResult.Success(it.donations.filter { donation -> donation.workerId == workerId }) }
}

@Singleton
class DemoNgoRequestRepository @Inject constructor(private val store: DemoStore) : NgoRequestRepository {
  override suspend fun createRequest(input: NgoRequestInput): DataResult<NgoRequest> {
    if (input.quantity.isBlank() || input.description.isBlank()) return DataResult.Failure(AppError.Validation("request"))
    return DataResult.Success(store.createRequest(input))
  }
  override suspend fun getActiveRequests(offset: Int, limit: Int): DataResult<PageResult<NgoRequest>> =
    page(store.state.value.requests.filter { it.status == NgoRequestStatus.Open }, offset, limit)
  override suspend fun updateRequest(id: String, input: NgoRequestInput): DataResult<NgoRequest> {
    val request = store.state.value.requests.firstOrNull { it.id == id }
      ?: return DataResult.Failure(AppError.NotFound)
    return DataResult.Success(request)
  }
  override suspend fun fulfilRequest(id: String): DataResult<NgoRequest> {
    val request = store.state.value.requests.firstOrNull { it.id == id }
      ?: return DataResult.Failure(AppError.NotFound)
    return DataResult.Success(request)
  }
}

@Singleton
class DemoWorkerLocationRepository @Inject constructor(private val store: DemoStore) : WorkerLocationRepository {
  override suspend fun upsertCurrentLocation(input: WorkerLocationInput): DataResult<WorkerLocation> =
    DataResult.Success(WorkerLocation("demo-location", input.workerId, input.donationId, input.latitude, input.longitude, input.accuracyMeters, "Just now"))
  override fun observeActiveWorkerLocation(donationId: String): Flow<DataResult<WorkerLocation?>> =
    store.state.map { DataResult.Success(it.locations.firstOrNull { location -> location.donationId == donationId }) }
  override suspend fun deleteCurrentLocation(donationId: String): DataResult<Unit> = DataResult.Success(Unit)
}

@Singleton
class DemoImageStorageRepository @Inject constructor() : ImageStorageRepository {
  override suspend fun uploadImage(upload: ImageUpload) = DataResult.Success("demo://${upload.storagePath()}")
  override suspend fun replaceImage(upload: ImageUpload) = uploadImage(upload)
  override suspend fun deleteImage(bucket: ImageBucket, ownerId: String) = DataResult.Success(Unit)
  override suspend fun createSignedUrl(bucket: ImageBucket, ownerId: String) = DataResult.Success("demo://${ownerId}/${bucket.fileName}")
}

private fun <T> page(items: List<T>, offset: Int, limit: Int): DataResult<PageResult<T>> =
  if (offset < 0 || limit !in 1..100) DataResult.Failure(AppError.Validation("pagination"))
  else DataResult.Success(pageOf(items.drop(offset).take(limit + 1), offset, limit))

private fun <T> DataResult<T?>.required(): DataResult<T> = when (this) {
  is DataResult.Success -> data?.let { DataResult.Success(it) } ?: DataResult.Failure(AppError.NotFound)
  is DataResult.Failure -> this
}






@Singleton
class DemoNotificationRepository @Inject constructor(private val store: DemoStore) : NotificationRepository {
  override fun observeNotifications(userId: String): Flow<DataResult<List<AppNotification>>> = store.state.map { state ->
    DataResult.Success(state.notifications.map { note ->
      AppNotification(note.id, userId, "demo", note.title, note.message, "donation", note.donationId, note.isRead, note.timeLabel)
    })
  }

  override suspend fun markRead(id: String): DataResult<Unit> {
    store.markNotificationRead(id)
    return DataResult.Success(Unit)
  }

  override suspend fun markAllRead(userId: String): DataResult<Unit> {
    store.markAllNotificationsRead()
    return DataResult.Success(Unit)
  }
}
