package com.foodsaver.app.core.session

import com.foodsaver.app.domain.model.AccountStatus
import com.foodsaver.app.domain.model.UserRole
import org.junit.Assert.assertEquals
import org.junit.Test

class SessionRouteResolverTest {
  @Test
  fun loading_routesToSplash() {
    assertEquals(RootFlow.Splash, SessionRouteResolver.resolve(AppSessionState.Loading))
  }

  @Test
  fun firstRunUnauthenticated_routesToOnboarding() {
    assertEquals(
      RootFlow.Onboarding,
      SessionRouteResolver.resolve(AppSessionState.Unauthenticated(onboardingCompleted = false)),
    )
  }

  @Test
  fun incompleteProfile_routesToSetupRequired() {
    assertEquals(
      RootFlow.ProfileSetupRequired,
      SessionRouteResolver.resolve(AppSessionState.ProfileIncomplete),
    )
  }

  @Test
  fun sessionError_routesToSafeError() {
    assertEquals(
      RootFlow.SafeError,
      SessionRouteResolver.resolve(AppSessionState.Error("Profile reload failed")),
    )
  }
  @Test
  fun unauthenticatedUser_routesToPublicFlow() {
    assertEquals(
      RootFlow.Public,
      SessionRouteResolver.resolve(AppSessionState.Unauthenticated(onboardingCompleted = true)),
    )
  }

  @Test
  fun hotelOwner_routesToHotelFlow() {
    assertEquals(RootFlow.Hotel, resolve(UserRole.HotelOwner, AccountStatus.Active))
  }

  @Test
  fun ngo_routesToNgoFlow() {
    assertEquals(RootFlow.Ngo, resolve(UserRole.Ngo, AccountStatus.Active))
  }

  @Test
  fun pendingWorker_routesToApprovalPending() {
    assertEquals(RootFlow.WorkerPending, resolve(UserRole.DeliveryWorker, AccountStatus.Pending))
  }

  @Test
  fun approvedWorker_routesToWorkerFlow() {
    assertEquals(RootFlow.Worker, resolve(UserRole.DeliveryWorker, AccountStatus.Approved))
  }

  @Test
  fun rejectedWorker_routesToRejectionFlow() {
    assertEquals(RootFlow.WorkerRejected, resolve(UserRole.DeliveryWorker, AccountStatus.Rejected))
  }

  @Test
  fun unknownRole_routesToSafeError() {
    assertEquals(RootFlow.SafeError, resolve(UserRole.Unknown, AccountStatus.Unknown))
  }

  private fun resolve(role: UserRole, status: AccountStatus): RootFlow =
    SessionRouteResolver.resolve(
      AppSessionState.Authenticated(
        userId = "user-test",
        role = role,
        accountStatus = status,
      ),
    )
}
