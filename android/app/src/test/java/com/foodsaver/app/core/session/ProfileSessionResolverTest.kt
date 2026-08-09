package com.foodsaver.app.core.session

import com.foodsaver.app.core.common.AppError
import com.foodsaver.app.core.common.DataResult
import com.foodsaver.app.domain.model.*
import org.junit.Assert.*
import org.junit.Test

class ProfileSessionResolverTest {
  private fun user(role: UserRole, status: AccountStatus = AccountStatus.Active) = User(
    id = "user-id", name = "User", email = "user@example.test", phone = "1234567",
    role = role, photoUrl = null, accountStatus = status,
    createdAt = "2026-01-01T00:00:00Z", updatedAt = "2026-01-01T00:00:00Z",
  )

  @Test fun missingProfileRoutesToSetup() {
    assertEquals(AppSessionState.ProfileIncomplete, ProfileSessionResolver.resolve(DataResult.Success(null), true))
  }

  @Test fun userRoleAndStatusReachNavigationState() {
    val state = ProfileSessionResolver.resolve(DataResult.Success(user(UserRole.DeliveryWorker, AccountStatus.Pending)), true)
    assertEquals(RootFlow.WorkerPending, SessionRouteResolver.resolve(state))
  }

  @Test fun authFailureReturnsToPublicFlow() {
    val state = ProfileSessionResolver.resolve(DataResult.Failure(AppError.AuthenticationRequired), true)
    assertEquals(RootFlow.Public, SessionRouteResolver.resolve(state))
  }

  @Test fun networkFailureUsesSafeMessage() {
    val state = ProfileSessionResolver.resolve(DataResult.Failure(AppError.NetworkUnavailable), true)
    assertTrue(state is AppSessionState.Error)
    assertFalse((state as AppSessionState.Error).message.contains("Exception"))
  }
}
