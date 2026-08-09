package com.foodsaver.app.domain.repository

import com.foodsaver.app.core.common.DataResult
import com.foodsaver.app.core.common.PageResult
import com.foodsaver.app.domain.model.*
import kotlinx.coroutines.flow.Flow

sealed interface AuthenticationState {
  data object Restoring : AuthenticationState
  data object SignedOut : AuthenticationState
  data class SignedIn(val userId: String) : AuthenticationState
  data object SessionExpired : AuthenticationState
  data object Unavailable : AuthenticationState
}

interface AuthRepository {
  fun observeAuthenticationState(): Flow<AuthenticationState>
  suspend fun restoreSession(): DataResult<String?>
  fun currentUserId(): String?
  suspend fun signOut(): DataResult<Unit>
  suspend fun signIn(email: String, password: String): DataResult<String>
  suspend fun signUp(input: RegistrationInput): DataResult<String>
  suspend fun requestPasswordReset(email: String): DataResult<Unit>
}

interface UserRepository {
  suspend fun getCurrentUserProfile(): DataResult<User?>
  suspend fun getUser(id: String): DataResult<User?>
  fun observeCurrentUserProfile(): Flow<DataResult<User?>>
  suspend fun updateSafeProfileFields(update: UserProfileUpdate): DataResult<User>
  suspend fun updateFcmToken(token: String): DataResult<Unit>
}

interface HotelRepository {
  suspend fun getHotelByOwner(ownerId: String): DataResult<Hotel?>
  suspend fun getHotel(id: String): DataResult<Hotel?>
  suspend fun listRegistrationHotels(): DataResult<List<RegistrationHotel>>
  suspend fun createHotel(input: HotelInput): DataResult<Hotel>
  suspend fun updateHotel(id: String, input: HotelInput): DataResult<Hotel>
}

interface NgoRepository {
  suspend fun getNgoByUser(userId: String): DataResult<Ngo?>
  suspend fun getNgo(id: String): DataResult<Ngo?>
  suspend fun findNearby(latitude: Double, longitude: Double, radiusKilometres: Double): DataResult<List<NearbyNgo>>
  suspend fun createNgo(input: NgoInput): DataResult<Ngo>
  suspend fun updateNgo(id: String, input: NgoInput): DataResult<Ngo>
}

interface WorkerHotelRepository {
  suspend fun createJoinRequest(workerId: String, hotelId: String): DataResult<WorkerHotelLink>
  fun observeRequestStatus(workerId: String): Flow<DataResult<WorkerHotelLink?>>
  suspend fun getRequestsForHotel(hotelId: String, offset: Int, limit: Int): DataResult<PageResult<WorkerHotelLink>>
  suspend fun reviewRequest(linkId: String, status: WorkerHotelStatus): DataResult<WorkerHotelLink>
  suspend fun getApprovedWorkers(hotelId: String, offset: Int, limit: Int): DataResult<PageResult<WorkerHotelLink>>
}

interface DonationRepository {
  suspend fun createDonation(input: DonationInput): DataResult<Donation>
  suspend fun getDonation(id: String): DataResult<Donation?>
  fun observeDonation(id: String): Flow<DataResult<Donation?>>
  suspend fun listDonations(offset: Int, limit: Int): DataResult<PageResult<Donation>>
  suspend fun transitionStatus(id: String, status: DonationStatus, assignedWorkerId: String? = null): DataResult<Donation>
  suspend fun respondToAssignment(id: String, accept: Boolean): DataResult<Donation>
  suspend fun confirmReceipt(id: String): DataResult<Donation>
  fun observeHotelDonations(hotelId: String): Flow<DataResult<List<Donation>>>
  fun observeNgoDonations(ngoId: String): Flow<DataResult<List<Donation>>>
  fun observeWorkerDonations(workerId: String): Flow<DataResult<List<Donation>>>
}

interface NgoRequestRepository {
  suspend fun createRequest(input: NgoRequestInput): DataResult<NgoRequest>
  suspend fun getActiveRequests(offset: Int, limit: Int): DataResult<PageResult<NgoRequest>>
  suspend fun updateRequest(id: String, input: NgoRequestInput): DataResult<NgoRequest>
  suspend fun fulfilRequest(id: String): DataResult<NgoRequest>
}

interface WorkerLocationRepository {
  suspend fun upsertCurrentLocation(input: WorkerLocationInput): DataResult<WorkerLocation>
  fun observeActiveWorkerLocation(donationId: String): Flow<DataResult<WorkerLocation?>>
  suspend fun deleteCurrentLocation(donationId: String): DataResult<Unit>
}

interface ImageStorageRepository {
  suspend fun uploadImage(upload: ImageUpload): DataResult<String>
  suspend fun replaceImage(upload: ImageUpload): DataResult<String>
  suspend fun deleteImage(bucket: ImageBucket, ownerId: String): DataResult<Unit>
  suspend fun createSignedUrl(bucket: ImageBucket, ownerId: String): DataResult<String>
}

interface NotificationRepository {
  fun observeNotifications(userId: String): Flow<DataResult<List<AppNotification>>>
  suspend fun markRead(id: String): DataResult<Unit>
  suspend fun markAllRead(userId: String): DataResult<Unit>
}
interface PreferencesRepository {
  fun observeOnboardingCompleted(): Flow<Boolean>
  suspend fun setOnboardingCompleted(completed: Boolean)
  fun observeNotificationsEnabled(): Flow<Boolean>
  suspend fun setNotificationsEnabled(enabled: Boolean)
}





