package com.foodsaver.app.core.navigation

import com.foodsaver.app.core.navigation.destination.HotelDonationDetailsRoute
import com.foodsaver.app.core.navigation.destination.SafeErrorRoute
import com.foodsaver.app.core.session.AppSessionState
import com.foodsaver.app.domain.model.AccountStatus
import com.foodsaver.app.domain.model.UserRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RouteArgumentsTest {
  @Test
  fun blankIdentifier_isInvalid() {
    assertTrue(RouteArguments.validateIdentifier(" ") is RouteArgumentResult.Invalid)
  }

  @Test
  fun donationDeepLink_mapsOnlyIdentifierForAllowedRole() {
    val result = DeepLinkRouteMapper.resolve(
      DeepLinkTarget.DonationDetails("donation-123"),
      authenticated(UserRole.HotelOwner),
    )

    assertEquals(HotelDonationDetailsRoute("donation-123"), result)
  }

  @Test
  fun protectedDeepLink_forWrongRole_returnsSafeError() {
    val result = DeepLinkRouteMapper.resolve(
      DeepLinkTarget.WorkerJoinRequests,
      authenticated(UserRole.Ngo),
    )

    assertTrue(result is SafeErrorRoute)
  }

  private fun authenticated(role: UserRole) = AppSessionState.Authenticated(
    userId = "user-test",
    role = role,
    accountStatus = AccountStatus.Active,
  )
}
