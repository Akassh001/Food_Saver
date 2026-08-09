package com.foodsaver.app.core.navigation.bottomnavigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Business
import androidx.compose.material.icons.outlined.DeliveryDining
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector
import com.foodsaver.app.core.navigation.destination.HotelDonationsGraphRoute
import com.foodsaver.app.core.navigation.destination.HotelFindNgosGraphRoute
import com.foodsaver.app.core.navigation.destination.HotelHomeGraphRoute
import com.foodsaver.app.core.navigation.destination.HotelProfileGraphRoute
import com.foodsaver.app.core.navigation.destination.HotelStaffGraphRoute
import com.foodsaver.app.core.navigation.destination.NgoDonationsGraphRoute
import com.foodsaver.app.core.navigation.destination.NgoHistoryGraphRoute
import com.foodsaver.app.core.navigation.destination.NgoHomeGraphRoute
import com.foodsaver.app.core.navigation.destination.NgoProfileGraphRoute
import com.foodsaver.app.core.navigation.destination.NgoRequestsGraphRoute
import com.foodsaver.app.core.navigation.destination.WorkerDeliveriesGraphRoute
import com.foodsaver.app.core.navigation.destination.WorkerHistoryGraphRoute
import com.foodsaver.app.core.navigation.destination.WorkerHomeGraphRoute
import com.foodsaver.app.core.navigation.destination.WorkerProfileGraphRoute
import com.foodsaver.app.domain.model.UserRole

@Immutable
data class RoleBottomDestination(
  val key: String,
  val label: String,
  val route: Any,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
)

object RoleBottomDestinations {
  val hotel = listOf(
    RoleBottomDestination("hotel_home", "Home", HotelHomeGraphRoute, Icons.Filled.Home, Icons.Outlined.Home),
    RoleBottomDestination("hotel_ngos", "Find NGOs", HotelFindNgosGraphRoute, Icons.Filled.Search, Icons.Outlined.Search),
    RoleBottomDestination("hotel_donations", "Donations", HotelDonationsGraphRoute, Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder),
    RoleBottomDestination("hotel_staff", "Staff", HotelStaffGraphRoute, Icons.Filled.Groups, Icons.Outlined.Groups),
    RoleBottomDestination("hotel_profile", "Profile", HotelProfileGraphRoute, Icons.Filled.Business, Icons.Outlined.Business),
  )

  val worker = listOf(
    RoleBottomDestination("worker_home", "Home", WorkerHomeGraphRoute, Icons.Filled.Home, Icons.Outlined.Home),
    RoleBottomDestination("worker_deliveries", "Deliveries", WorkerDeliveriesGraphRoute, Icons.Filled.DeliveryDining, Icons.Outlined.DeliveryDining),
    RoleBottomDestination("worker_history", "History", WorkerHistoryGraphRoute, Icons.Filled.History, Icons.Outlined.History),
    RoleBottomDestination("worker_profile", "Profile", WorkerProfileGraphRoute, Icons.Filled.Person, Icons.Outlined.Person),
  )

  val ngo = listOf(
    RoleBottomDestination("ngo_home", "Home", NgoHomeGraphRoute, Icons.Filled.Home, Icons.Outlined.Home),
    RoleBottomDestination("ngo_requests", "Requests", NgoRequestsGraphRoute, Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder),
    RoleBottomDestination("ngo_donations", "Donations", NgoDonationsGraphRoute, Icons.Filled.DeliveryDining, Icons.Outlined.DeliveryDining),
    RoleBottomDestination("ngo_history", "History", NgoHistoryGraphRoute, Icons.Filled.History, Icons.Outlined.History),
    RoleBottomDestination("ngo_profile", "Profile", NgoProfileGraphRoute, Icons.Filled.Person, Icons.Outlined.Person),
  )

  fun forRole(role: UserRole?): List<RoleBottomDestination> = when (role) {
    UserRole.HotelOwner -> hotel
    UserRole.DeliveryWorker -> worker
    UserRole.Ngo -> ngo
    UserRole.Unknown, null -> emptyList()
  }

  fun homeForRole(role: UserRole): RoleBottomDestination? = forRole(role).firstOrNull()
}
