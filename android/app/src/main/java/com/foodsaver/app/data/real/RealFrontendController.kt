package com.foodsaver.app.data.real

import com.foodsaver.app.core.common.DataResult
import com.foodsaver.app.core.di.ApplicationScope
import com.foodsaver.app.data.demo.DemoController
import com.foodsaver.app.data.demo.DemoPersona
import com.foodsaver.app.data.demo.DemoState
import com.foodsaver.app.data.repository.*
import com.foodsaver.app.domain.model.*
import com.foodsaver.app.domain.repository.AuthenticationState
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Singleton
class RealFrontendController @Inject constructor(
  private val auth: SupabaseAuthRepository,
  private val users: SupabaseUserRepository,
  private val hotels: SupabaseHotelRepository,
  private val ngos: SupabaseNgoRepository,
  private val links: SupabaseWorkerHotelRepository,
  private val donations: SupabaseDonationRepository,
  private val requests: SupabaseNgoRequestRepository,
  @ApplicationScope private val scope: CoroutineScope,
) : DemoController {
  private val mutableState = MutableStateFlow(emptyState())
  override val state: StateFlow<DemoState> = mutableState.asStateFlow()

  init {
    scope.launch {
      auth.observeAuthenticationState().collectLatest { authentication ->
        when (authentication) {
          is AuthenticationState.SignedIn -> observeAuthenticated(authentication.userId)
          else -> mutableState.value = emptyState()
        }
      }
    }
  }

  private suspend fun observeAuthenticated(userId: String) {
    users.observeCurrentUserProfile().collectLatest { result ->
      val user = (result as? DataResult.Success)?.data ?: return@collectLatest
      mutableState.value = emptyState().copy(users = listOf(user), backendCurrentUserId = user.id)
      when (user.role) {
        UserRole.HotelOwner -> observeHotel(user)
        UserRole.Ngo -> observeNgo(user)
        UserRole.DeliveryWorker -> observeWorker(user)
        UserRole.Unknown -> Unit
      }
    }
  }

  private suspend fun observeHotel(user: User) {
    val hotel = (hotels.getHotelByOwner(user.id) as? DataResult.Success)?.data ?: return
    val nearby = (ngos.findNearby(hotel.latitude, hotel.longitude, 50.0) as? DataResult.Success)?.data.orEmpty().map { it.toNgo() }
    val workerLinks = (links.getRequestsForHotel(hotel.id, 0, 100) as? DataResult.Success)?.data?.items.orEmpty()
    val workerUsers = workerLinks.mapNotNull { (users.getUser(it.workerId) as? DataResult.Success)?.data }
    val activeRequests = (requests.getActiveRequests(0, 100) as? DataResult.Success)?.data?.items.orEmpty()
    mutableState.update { it.copy(users = listOf(user) + workerUsers, hotels = listOf(hotel), ngos = nearby, workerLinks = workerLinks, requests = activeRequests) }
    donations.observeHotelDonations(hotel.id).collectLatest { result ->
      (result as? DataResult.Success)?.data?.let { rows -> mutableState.update { it.copy(donations = rows, revision = it.revision + 1) } }
    }
  }

  private suspend fun observeNgo(user: User) {
    val ngo = (ngos.getNgoByUser(user.id) as? DataResult.Success)?.data ?: return
    val activeRequests = (requests.getActiveRequests(0, 100) as? DataResult.Success)?.data?.items.orEmpty()
    mutableState.update { it.copy(ngos = listOf(ngo), requests = activeRequests) }
    donations.observeNgoDonations(ngo.id).collectLatest { result ->
      (result as? DataResult.Success)?.data?.let { rows ->
        val hotelRows = rows.map { it.hotelId }.distinct().mapNotNull { (hotels.getHotel(it) as? DataResult.Success)?.data }
        mutableState.update { it.copy(hotels = hotelRows, donations = rows, revision = it.revision + 1) }
      }
    }
  }

  private suspend fun observeWorker(user: User) {
    val link = (links.observeRequestStatus(user.id).first() as? DataResult.Success)?.data
    val hotel = link?.let { (hotels.getHotel(it.hotelId) as? DataResult.Success)?.data }
    mutableState.update { it.copy(hotels = listOfNotNull(hotel), workerLinks = listOfNotNull(link)) }
    donations.observeWorkerDonations(user.id).collectLatest { result ->
      (result as? DataResult.Success)?.data?.let { rows ->
        val ngoRows = rows.map { it.ngoId }.distinct().mapNotNull { (ngos.getNgo(it) as? DataResult.Success)?.data }
        mutableState.update { it.copy(ngos = ngoRows, donations = rows, revision = it.revision + 1) }
      }
    }
  }

  override fun switchPersona(persona: DemoPersona?) = Unit
  override fun reset() = Unit
  override fun acceptAssignment(donationId: String) = Unit
  override fun confirmReceipt(donationId: String) = Unit
  override fun markNotificationRead(id: String) = Unit
  override fun markAllNotificationsRead() = Unit
  override fun updateProfile(name: String, phone: String) {
    val current = state.value.users.firstOrNull { it.id == state.value.currentUserId } ?: return
    scope.launch { users.updateSafeProfileFields(UserProfileUpdate(name, current.email, phone, current.photoUrl)) }
  }

  private fun NearbyNgo.toNgo() = Ngo(id, "", name, description, address, latitude, longitude, photoUrl, foodTypeNeeded, peopleServed, operatingHours, phone, "", "")

  private fun emptyState() = DemoState(
    users = emptyList(), hotels = emptyList(), ngos = emptyList(), workerLinks = emptyList(), requests = emptyList(),
    donations = emptyList(), locations = emptyList(), notifications = emptyList(),
  )
}
