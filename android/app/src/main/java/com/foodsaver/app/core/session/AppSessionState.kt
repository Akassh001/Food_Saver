package com.foodsaver.app.core.session

import androidx.compose.runtime.Immutable
import com.foodsaver.app.domain.model.AccountStatus
import com.foodsaver.app.domain.model.UserRole

@Immutable
sealed interface AppSessionState {
  data object Loading : AppSessionState

  data class Unauthenticated(
    val onboardingCompleted: Boolean,
  ) : AppSessionState

  data class Authenticated(
    val userId: String,
    val role: UserRole,
    val accountStatus: AccountStatus,
  ) : AppSessionState

  data object ProfileIncomplete : AppSessionState

  data class Error(val message: String) : AppSessionState
}

enum class RootFlow {
  Splash,
  Onboarding,
  Public,
  Hotel,
  WorkerPending,
  WorkerRejected,
  Worker,
  Ngo,
  ProfileSetupRequired,
  SafeError,
}

object SessionRouteResolver {
  fun resolve(state: AppSessionState): RootFlow = when (state) {
    AppSessionState.Loading -> RootFlow.Splash
    is AppSessionState.Unauthenticated -> if (state.onboardingCompleted) {
      RootFlow.Public
    } else {
      RootFlow.Onboarding
    }
    is AppSessionState.Authenticated -> resolveAuthenticated(state)
    AppSessionState.ProfileIncomplete -> RootFlow.ProfileSetupRequired
    is AppSessionState.Error -> RootFlow.SafeError
  }

  private fun resolveAuthenticated(state: AppSessionState.Authenticated): RootFlow = when (state.role) {
    UserRole.HotelOwner -> RootFlow.Hotel
    UserRole.Ngo -> RootFlow.Ngo
    UserRole.DeliveryWorker -> when (state.accountStatus) {
      AccountStatus.Pending -> RootFlow.WorkerPending
      AccountStatus.Approved, AccountStatus.Active -> RootFlow.Worker
      AccountStatus.Rejected -> RootFlow.WorkerRejected
      AccountStatus.Unknown -> RootFlow.SafeError
    }
    UserRole.Unknown -> RootFlow.SafeError
  }
}
