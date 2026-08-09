package com.foodsaver.app.core.navigation

import androidx.compose.runtime.Immutable
import com.foodsaver.app.core.navigation.destination.AssignmentDetailsRoute
import com.foodsaver.app.core.navigation.destination.HotelDonationDetailsRoute
import com.foodsaver.app.core.navigation.destination.NgoHistoryDetailsRoute
import com.foodsaver.app.core.navigation.destination.NgoLiveDeliveryTrackingRoute
import com.foodsaver.app.core.navigation.destination.OfferDetailsRoute
import com.foodsaver.app.core.navigation.destination.PendingRequestsRoute
import com.foodsaver.app.core.navigation.destination.ReviewFoodRequestRoute
import com.foodsaver.app.core.navigation.destination.SafeErrorRoute
import com.foodsaver.app.core.navigation.destination.WorkerHistoryDetailsRoute
import com.foodsaver.app.core.session.AppSessionState
import com.foodsaver.app.domain.model.AccountStatus
import com.foodsaver.app.domain.model.UserRole

@Immutable
sealed interface DeepLinkTarget {
  data class DonationDetails(val donationId: String) : DeepLinkTarget
  data object WorkerJoinRequests : DeepLinkTarget
  data class AssignmentDetails(val donationId: String) : DeepLinkTarget
  data class LiveDeliveryTracking(val donationId: String) : DeepLinkTarget
  data class FoodRequestDetails(val requestId: String) : DeepLinkTarget
}

object DeepLinkRouteMapper {
  fun resolve(target: DeepLinkTarget, sessionState: AppSessionState): Any {
    val session = sessionState as? AppSessionState.Authenticated
      ?: return SafeErrorRoute("Sign in before opening this link.")

    return when (target) {
      is DeepLinkTarget.DonationDetails -> donationDetails(target.donationId, session.role)
      DeepLinkTarget.WorkerJoinRequests -> if (session.role == UserRole.HotelOwner) {
        PendingRequestsRoute
      } else {
        denied()
      }
      is DeepLinkTarget.AssignmentDetails -> if (
        session.role == UserRole.DeliveryWorker &&
        session.accountStatus in setOf(AccountStatus.Approved, AccountStatus.Active)
      ) {
        validId(target.donationId) { AssignmentDetailsRoute(it) }
      } else {
        denied()
      }
      is DeepLinkTarget.LiveDeliveryTracking -> when (session.role) {
        UserRole.HotelOwner -> validId(target.donationId) {
          com.foodsaver.app.core.navigation.destination.HotelLiveTrackingRoute(it)
        }
        UserRole.Ngo -> validId(target.donationId) { NgoLiveDeliveryTrackingRoute(it) }
        UserRole.DeliveryWorker -> validId(target.donationId) {
          com.foodsaver.app.core.navigation.destination.ActiveDeliveryRoute(it)
        }
        UserRole.Unknown -> denied()
      }
      is DeepLinkTarget.FoodRequestDetails -> if (session.role == UserRole.Ngo) {
        validId(target.requestId) { ReviewFoodRequestRoute(it) }
      } else {
        denied()
      }
    }
  }

  private fun donationDetails(id: String, role: UserRole): Any = when (role) {
    UserRole.HotelOwner -> validId(id) { HotelDonationDetailsRoute(it) }
    UserRole.DeliveryWorker -> validId(id) { WorkerHistoryDetailsRoute(it) }
    UserRole.Ngo -> validId(id) { NgoHistoryDetailsRoute(it) }
    UserRole.Unknown -> denied()
  }

  private inline fun validId(id: String, destination: (String) -> Any): Any =
    when (val result = RouteArguments.validateIdentifier(id)) {
      is RouteArgumentResult.Valid -> destination(result.value)
      is RouteArgumentResult.Invalid -> SafeErrorRoute(result.message)
    }

  private fun denied(): SafeErrorRoute = SafeErrorRoute(
    "This link is not available for your role or account status.",
  )
}
