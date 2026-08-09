package com.foodsaver.app.core.session

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.foodsaver.app.data.remote.supabase.SupabaseConfig
import com.foodsaver.app.domain.repository.UserRepository
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class AppSessionViewModel @Inject constructor(
  private val sessionProvider: AppSessionProvider,
  networkMonitor: com.foodsaver.app.core.network.NetworkMonitor,
  messageBus: com.foodsaver.app.core.ui.UiMessageBus,
  private val userRepository: UserRepository,
  private val config: SupabaseConfig,
) : ViewModel() {
  val sessionState: StateFlow<AppSessionState> = sessionProvider.sessionState
  val messages = messageBus.messages
  val isOnline = networkMonitor.isOnline.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), true)

  init {
    viewModelScope.launch {
      sessionState.collect { state ->
        if (state is AppSessionState.Authenticated) registerFcmToken()
      }
    }
  }

  private fun registerFcmToken() {
    if (config.demoMode || !config.isConfigured) return
    FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
      viewModelScope.launch { userRepository.updateFcmToken(token) }
    }
  }

  fun completeOnboarding() {
    viewModelScope.launch { sessionProvider.completeOnboarding() }
  }

  fun logout() {
    viewModelScope.launch { sessionProvider.signOut() }
  }

  fun reloadProfile() {
    sessionProvider.reloadProfile()
  }
}
