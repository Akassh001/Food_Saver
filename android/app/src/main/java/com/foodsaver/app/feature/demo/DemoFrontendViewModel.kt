package com.foodsaver.app.feature.demo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.foodsaver.app.data.demo.*
import com.foodsaver.app.domain.model.*
import com.foodsaver.app.domain.repository.DonationRepository
import com.foodsaver.app.domain.repository.AuthRepository
import com.foodsaver.app.data.remote.supabase.SupabaseConfig
import com.foodsaver.app.domain.repository.NgoRequestRepository
import com.foodsaver.app.domain.repository.WorkerHotelRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

sealed interface DemoUiEvent {
  data class DonationCreated(val donationId: String) : DemoUiEvent
  data class RequestCreated(val requestId: String) : DemoUiEvent
}

@HiltViewModel
class DemoFrontendViewModel @Inject constructor(
  private val controller: DemoController,
  private val messages: com.foodsaver.app.core.ui.UiMessageBus,
  private val authRepository: AuthRepository,
  private val config: SupabaseConfig,
  networkMonitor: com.foodsaver.app.core.network.NetworkMonitor,
  private val donationRepository: DonationRepository,
  private val hotelRepository: com.foodsaver.app.domain.repository.HotelRepository,
  private val workerHotelRepository: WorkerHotelRepository,
  private val ngoRequestRepository: NgoRequestRepository,
  private val workerLocationRepository: com.foodsaver.app.domain.repository.WorkerLocationRepository,
  private val locationTracker: com.foodsaver.app.core.location.WorkerLocationTracker,
) : ViewModel() {
  val state: StateFlow<DemoState> = controller.state
  val isDemoMode: Boolean = config.demoMode
  val isOnline = networkMonitor.isOnline.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), true)
  private val mutableRegistrationHotels = MutableStateFlow<List<RegistrationHotel>>(emptyList())
  val registrationHotels = mutableRegistrationHotels.asStateFlow()
  private val mutableTrackedLocations = MutableStateFlow<Map<String, WorkerLocation?>>(emptyMap())
  val trackedLocations = mutableTrackedLocations.asStateFlow()
  private val observedLocations = mutableSetOf<String>()
  private val mutableEvents = MutableSharedFlow<DemoUiEvent>(extraBufferCapacity = 8)
  val events: SharedFlow<DemoUiEvent> = mutableEvents.asSharedFlow()

  fun login(persona: DemoPersona) = controller.switchPersona(persona)
  fun signIn(email: String, password: String, demoPersona: DemoPersona) {
    if (isDemoMode) return login(demoPersona)
    viewModelScope.launch {
      if (!requireBackend()) return@launch
      when (authRepository.signIn(email, password)) {
        is com.foodsaver.app.core.common.DataResult.Success -> messages.emit("Signed in")
        is com.foodsaver.app.core.common.DataResult.Failure -> messages.emit("Unable to sign in. Check your credentials and connection.")
      }
    }
  }
  fun register(input: RegistrationInput, onSuccess: () -> Unit = {}) {
    viewModelScope.launch {
      if (!requireBackend()) return@launch
      when (authRepository.signUp(input)) {
        is com.foodsaver.app.core.common.DataResult.Success -> { messages.emit("Account created"); onSuccess() }
        is com.foodsaver.app.core.common.DataResult.Failure -> messages.emit("Unable to create the account. Review the details or sign in if it already exists.")
      }
    }
  }
  fun requestPasswordReset(email: String, onSuccess: () -> Unit = {}) {
    viewModelScope.launch {
      if (!requireBackend()) return@launch
      when (authRepository.requestPasswordReset(email)) {
        is com.foodsaver.app.core.common.DataResult.Success -> { messages.emit("Password reset email sent"); onSuccess() }
        is com.foodsaver.app.core.common.DataResult.Failure -> messages.emit("Unable to send the reset email")
      }
    }
  }
  fun loadRegistrationHotels() {
    viewModelScope.launch {
      when (val result = hotelRepository.listRegistrationHotels()) {
        is com.foodsaver.app.core.common.DataResult.Success -> mutableRegistrationHotels.value = result.data
        is com.foodsaver.app.core.common.DataResult.Failure -> messages.emit("Unable to load hotels")
      }
    }
  }

  fun switchPersona(persona: DemoPersona) = controller.switchPersona(persona)
  fun logout() {
    if (isDemoMode) controller.switchPersona(null) else viewModelScope.launch { authRepository.signOut() }
  }
  fun resetDemo() {
    controller.reset()
    messages.tryEmit("Demo data reset")
  }

  fun createDonation(ngoId: String, description: String, quantity: String) {
    viewModelScope.launch {
      if (!requireBackend()) return@launch
      when (val result = donationRepository.createDonation(DonationInput(state.value.currentHotelId ?: return@launch, ngoId, description.trim(), quantity.trim()))) {
        is com.foodsaver.app.core.common.DataResult.Success -> mutableEvents.emit(DemoUiEvent.DonationCreated(result.data.id))
        is com.foodsaver.app.core.common.DataResult.Failure -> messages.emit("Check the donation details and try again")
      }
    }
  }

  fun transitionDonation(id: String, status: DonationStatus, workerId: String? = null, successMessage: String, onSuccess: () -> Unit = {}) {
    viewModelScope.launch {
      if (!requireBackend()) return@launch
      when (donationRepository.transitionStatus(id, status, workerId)) {
        is com.foodsaver.app.core.common.DataResult.Success -> { messages.emit(successMessage); onSuccess() }
        is com.foodsaver.app.core.common.DataResult.Failure -> messages.emit("That action is not available for the current status")
      }
    }
  }

  fun observeLocation(donationId: String) {
    if (!observedLocations.add(donationId)) return
    viewModelScope.launch {
      workerLocationRepository.observeActiveWorkerLocation(donationId).collect { result ->
        if (result is com.foodsaver.app.core.common.DataResult.Success) {
          mutableTrackedLocations.value = mutableTrackedLocations.value + (donationId to result.data)
        }
      }
    }
  }

  fun markPickedUp(id: String, onSuccess: () -> Unit) {
    val workerId = state.value.currentWorkerId ?: return
    transitionDonation(id, DonationStatus.InTransit, successMessage = "Pickup confirmed") {
      if (!locationTracker.start(workerId, id)) messages.tryEmit("Location permission is required for live tracking.")
      onSuccess()
    }
  }

  fun markDelivered(id: String, onSuccess: () -> Unit) {
    transitionDonation(id, DonationStatus.Delivered, successMessage = "Delivery completed") {
      locationTracker.stop(id)
      onSuccess()
    }
  }
  fun acceptAssignment(id: String) {
    viewModelScope.launch {
      if (!requireBackend()) return@launch
      when (donationRepository.respondToAssignment(id, true)) {
        is com.foodsaver.app.core.common.DataResult.Success -> messages.emit("Assignment accepted")
        is com.foodsaver.app.core.common.DataResult.Failure -> messages.emit("Assignment is no longer available")
      }
    }
  }

  fun declineAssignment(id: String) {
    viewModelScope.launch { if (requireBackend()) donationRepository.respondToAssignment(id, false) }
  }

  fun confirmReceipt(id: String, onSuccess: () -> Unit = {}) {
    viewModelScope.launch {
      if (!requireBackend()) return@launch
      when (donationRepository.confirmReceipt(id)) {
        is com.foodsaver.app.core.common.DataResult.Success -> { messages.emit("Receipt confirmed"); onSuccess() }
        is com.foodsaver.app.core.common.DataResult.Failure -> messages.emit("Receipt could not be confirmed")
      }
    }
  }

  fun reviewWorker(linkId: String, status: WorkerHotelStatus) {
    viewModelScope.launch {
      if (!requireBackend()) return@launch
      when (workerHotelRepository.reviewRequest(linkId, status)) {
        is com.foodsaver.app.core.common.DataResult.Success -> messages.emit("Worker request ${status.name.lowercase()}")
        is com.foodsaver.app.core.common.DataResult.Failure -> messages.emit("Unable to update this request")
      }
    }
  }

  fun postRequest(quantity: String, description: String, people: String) {
    viewModelScope.launch {
      if (!requireBackend()) return@launch
      val draftDescription = if (people.isBlank()) description else "$description - Intended for $people people"
      val input = NgoRequestInput(state.value.currentNgoId ?: return@launch, FoodType.Both, quantity.trim(), draftDescription.trim(), 13.0527, 80.2609)
      when (val result = ngoRequestRepository.createRequest(input)) {
        is com.foodsaver.app.core.common.DataResult.Success -> mutableEvents.emit(DemoUiEvent.RequestCreated(result.data.id))
        is com.foodsaver.app.core.common.DataResult.Failure -> messages.emit("Check the request details and try again")
      }
    }
  }


  private suspend fun requireBackend(): Boolean {
    if (isDemoMode || isOnline.value) return true
    messages.emit("You are offline. Reconnect before continuing.")
    return false
  }

  fun markNotificationRead(id: String) = controller.markNotificationRead(id)
  fun markAllNotificationsRead() = controller.markAllNotificationsRead()
  fun updateProfile(name: String, phone: String) {
    controller.updateProfile(name.trim(), phone.trim())
    messages.tryEmit("Profile updated")
  }
}




