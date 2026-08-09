package com.foodsaver.app.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.foodsaver.app.core.navigation.destination.AcceptedDonationsRoute
import com.foodsaver.app.core.navigation.destination.AssignmentListRoute
import com.foodsaver.app.core.navigation.destination.DonationOffersRoute
import com.foodsaver.app.core.navigation.destination.FoodRequestListRoute
import com.foodsaver.app.core.navigation.destination.HotelDashboardRoute
import com.foodsaver.app.core.navigation.destination.HotelDonationListRoute
import com.foodsaver.app.core.navigation.destination.HotelDonationsGraphRoute
import com.foodsaver.app.core.navigation.destination.HotelFindNgosGraphRoute
import com.foodsaver.app.core.navigation.destination.HotelHomeGraphRoute
import com.foodsaver.app.core.navigation.destination.HotelProfileGraphRoute
import com.foodsaver.app.core.navigation.destination.HotelProfileRoute
import com.foodsaver.app.core.navigation.destination.HotelStaffGraphRoute
import com.foodsaver.app.core.navigation.destination.NearbyNgosListRoute
import com.foodsaver.app.core.navigation.destination.NgoDashboardRoute
import com.foodsaver.app.core.navigation.destination.NotificationsRoute
import com.foodsaver.app.core.navigation.destination.NgoDonationHistoryRoute
import com.foodsaver.app.core.navigation.destination.NgoDonationsGraphRoute
import com.foodsaver.app.core.navigation.destination.NgoHistoryGraphRoute
import com.foodsaver.app.core.navigation.destination.NgoHomeGraphRoute
import com.foodsaver.app.core.navigation.destination.NgoProfileGraphRoute
import com.foodsaver.app.core.navigation.destination.NgoProfileRoute
import com.foodsaver.app.core.navigation.destination.NgoRequestsGraphRoute
import com.foodsaver.app.core.navigation.destination.OnboardingRoute
import com.foodsaver.app.core.navigation.destination.RoleSelectionRoute
import com.foodsaver.app.core.navigation.destination.SplashRoute
import com.foodsaver.app.core.navigation.destination.StaffListRoute
import com.foodsaver.app.core.navigation.destination.WorkerDashboardRoute
import com.foodsaver.app.core.navigation.destination.WorkerDeliveriesGraphRoute
import com.foodsaver.app.core.navigation.destination.WorkerDeliveryHistoryRoute
import com.foodsaver.app.core.navigation.destination.WorkerHistoryGraphRoute
import com.foodsaver.app.core.navigation.destination.WorkerHomeGraphRoute
import com.foodsaver.app.core.navigation.destination.WorkerProfileGraphRoute
import com.foodsaver.app.core.navigation.destination.WorkerProfileRoute
import com.foodsaver.app.core.session.AppSessionState
import com.foodsaver.app.domain.model.UserRole

@Immutable
data class NavigationUiState(
  val title: String,
  val role: UserRole?,
  val showTopBar: Boolean,
  val showBottomBar: Boolean,
  val supportsBack: Boolean,
  val selectedBottomKey: String?,
)

@Composable
fun rememberNavigationUiState(
  navController: NavHostController,
  sessionState: AppSessionState,
): NavigationUiState {
  val backStackEntry by navController.currentBackStackEntryAsState()
  val destination = backStackEntry?.destination
  val role = (sessionState as? AppSessionState.Authenticated)?.role
  return NavigationUiState(
    title = DestinationMetadata.title(destination),
    role = role,
    showTopBar = destination != null && !destination.hasRoute<SplashRoute>() && !destination.hasRoute<OnboardingRoute>(),
    showBottomBar = DestinationMetadata.isPrimaryBottomDestination(destination),
    supportsBack = DestinationMetadata.supportsBack(destination),
    selectedBottomKey = DestinationMetadata.selectedBottomKey(destination),
  )
}

object DestinationMetadata {
  fun isPrimaryBottomDestination(destination: NavDestination?): Boolean = destination?.let {
    it.hasRoute<HotelDashboardRoute>() ||
      it.hasRoute<NearbyNgosListRoute>() ||
      it.hasRoute<HotelDonationListRoute>() ||
      it.hasRoute<StaffListRoute>() ||
      it.hasRoute<HotelProfileRoute>() ||
      it.hasRoute<WorkerDashboardRoute>() ||
      it.hasRoute<AssignmentListRoute>() ||
      it.hasRoute<WorkerDeliveryHistoryRoute>() ||
      it.hasRoute<WorkerProfileRoute>() ||
      it.hasRoute<NgoDashboardRoute>() ||
      it.hasRoute<FoodRequestListRoute>() ||
      it.hasRoute<DonationOffersRoute>() ||
      it.hasRoute<NgoDonationHistoryRoute>() ||
      it.hasRoute<NgoProfileRoute>()
  } ?: false

  fun supportsBack(destination: NavDestination?): Boolean = destination?.let {
    !isPrimaryBottomDestination(it) &&
      !it.hasRoute<RoleSelectionRoute>() &&
      !it.hasRoute<SplashRoute>() &&
      !it.hasRoute<OnboardingRoute>()
  } ?: false

  fun selectedBottomKey(destination: NavDestination?): String? = destination?.let { current ->
    when {
      current.inHierarchy<HotelHomeGraphRoute>() -> "hotel_home"
      current.inHierarchy<HotelFindNgosGraphRoute>() -> "hotel_ngos"
      current.inHierarchy<HotelDonationsGraphRoute>() -> "hotel_donations"
      current.inHierarchy<HotelStaffGraphRoute>() -> "hotel_staff"
      current.inHierarchy<HotelProfileGraphRoute>() -> "hotel_profile"
      current.inHierarchy<WorkerHomeGraphRoute>() -> "worker_home"
      current.inHierarchy<WorkerDeliveriesGraphRoute>() -> "worker_deliveries"
      current.inHierarchy<WorkerHistoryGraphRoute>() -> "worker_history"
      current.inHierarchy<WorkerProfileGraphRoute>() -> "worker_profile"
      current.inHierarchy<NgoHomeGraphRoute>() -> "ngo_home"
      current.inHierarchy<NgoRequestsGraphRoute>() -> "ngo_requests"
      current.inHierarchy<NgoDonationsGraphRoute>() -> "ngo_donations"
      current.inHierarchy<NgoHistoryGraphRoute>() -> "ngo_history"
      current.inHierarchy<NgoProfileGraphRoute>() -> "ngo_profile"
      else -> null
    }
  }

  fun title(destination: NavDestination?): String = when {
    destination == null -> "FoodSaver"
    destination.hasRoute<SplashRoute>() -> "FoodSaver"
    destination.hasRoute<OnboardingRoute>() -> "Welcome"
    destination.hasRoute<RoleSelectionRoute>() -> "Choose your role"
    destination.hasRoute<NotificationsRoute>() -> "Notifications"
    destination.hasRoute<HotelDashboardRoute>() -> "Hotel Home"
    destination.hasRoute<NearbyNgosListRoute>() -> "Find NGOs"
    destination.hasRoute<HotelDonationListRoute>() -> "Donations"
    destination.hasRoute<StaffListRoute>() -> "Staff"
    destination.hasRoute<HotelProfileRoute>() -> "Hotel Profile"
    destination.hasRoute<WorkerDashboardRoute>() -> "Worker Home"
    destination.hasRoute<AssignmentListRoute>() -> "Deliveries"
    destination.hasRoute<WorkerDeliveryHistoryRoute>() -> "History"
    destination.hasRoute<WorkerProfileRoute>() -> "Worker Profile"
    destination.hasRoute<NgoDashboardRoute>() -> "NGO Home"
    destination.hasRoute<FoodRequestListRoute>() -> "Requests"
    destination.hasRoute<DonationOffersRoute>() -> "Donations"
    destination.hasRoute<AcceptedDonationsRoute>() -> "Accepted Donations"
    destination.hasRoute<NgoDonationHistoryRoute>() -> "History"
    destination.hasRoute<NgoProfileRoute>() -> "NGO Profile"
    else -> destination.route
      ?.substringAfterLast('.')
      ?.substringBefore('/')
      ?.substringBefore('?')
      ?.removeSuffix("Route")
      ?.replace(Regex("([a-z0-9])([A-Z])"), "$1 $2")
      ?: "FoodSaver"
  }

  private inline fun <reified T : Any> NavDestination.inHierarchy(): Boolean = hierarchy.any { it.hasRoute<T>() }
}

