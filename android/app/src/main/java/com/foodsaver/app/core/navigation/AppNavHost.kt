package com.foodsaver.app.core.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.foodsaver.app.core.navigation.bottomnavigation.FoodSaverBottomBar
import com.foodsaver.app.core.navigation.bottomnavigation.RoleBottomDestinations
import com.foodsaver.app.core.navigation.destination.HotelGraphRoute
import com.foodsaver.app.core.navigation.destination.HotelProfileGraphRoute
import com.foodsaver.app.core.navigation.destination.NgoGraphRoute
import com.foodsaver.app.core.navigation.destination.NotificationsRoute
import com.foodsaver.app.core.navigation.destination.NgoProfileGraphRoute
import com.foodsaver.app.core.navigation.destination.ProfileSetupRequiredRoute
import com.foodsaver.app.core.navigation.destination.RegistrationEntryRoute
import com.foodsaver.app.core.navigation.destination.SafeErrorRoute
import com.foodsaver.app.core.navigation.destination.SelectAnotherHotelRoute
import com.foodsaver.app.core.navigation.destination.SplashRoute
import com.foodsaver.app.core.navigation.destination.WorkerApprovalPendingRoute
import com.foodsaver.app.core.navigation.destination.WorkerGraphRoute
import com.foodsaver.app.core.navigation.destination.WorkerProfileGraphRoute
import com.foodsaver.app.core.navigation.destination.WorkerRequestApprovedRoute
import com.foodsaver.app.core.navigation.destination.WorkerRequestRejectedRoute
import com.foodsaver.app.core.navigation.graphs.hotelNavGraph
import com.foodsaver.app.core.navigation.graphs.ngoNavGraph
import com.foodsaver.app.core.navigation.graphs.publicNavGraph
import com.foodsaver.app.core.navigation.graphs.workerNavGraph
import com.foodsaver.app.core.navigation.ui.NavigationTestTags
import com.foodsaver.app.core.navigation.ui.ProfileSetupRequiredScreen
import com.foodsaver.app.core.navigation.ui.SafeErrorScreen
import com.foodsaver.app.core.navigation.ui.SplashScreen
import com.foodsaver.app.core.navigation.ui.WorkerPendingScreen
import com.foodsaver.app.core.navigation.ui.WorkerRejectedScreen
import com.foodsaver.app.core.session.AppSessionState
import com.foodsaver.app.domain.model.AccountStatus
import com.foodsaver.app.domain.model.UserRole
import com.foodsaver.app.core.ui.components.navigation.FoodSaverTopAppBar
import com.foodsaver.app.feature.demo.CompletionScreen
import com.foodsaver.app.feature.auth.RegistrationScreen
import com.foodsaver.app.feature.demo.NotificationsScreen

@Composable
fun AppNavHost(
  sessionState: AppSessionState,
  onCompleteOnboarding: () -> Unit,
  onLogout: () -> Unit,
  onReloadProfile: () -> Unit,
  modifier: Modifier = Modifier,
  navController: NavHostController = rememberNavController(),
) {
  val actions = remember(navController) { NavigationActions(navController) }
  val navigationState = rememberNavigationUiState(navController, sessionState)
  val bottomDestinations = RoleBottomDestinations.forRole(navigationState.role)

  LaunchedEffect(sessionState) {
    actions.synchronizeSession(sessionState)
  }

  val homeKey = navigationState.role
    ?.let(RoleBottomDestinations::homeForRole)
    ?.key
  BackHandler(
    enabled = navigationState.showBottomBar &&
      homeKey != null &&
      navigationState.selectedBottomKey != homeKey,
  ) {
    navigationState.role?.let(actions::navigateHome)
  }

  Scaffold(
    modifier = modifier,
    topBar = {
      if (navigationState.showTopBar) {
        FoodSaverTopAppBar(
          title = navigationState.title,
          onNavigateBack = if (navigationState.supportsBack) ({ actions.navigateUp() }) else null,
          actions = {
            val role = navigationState.role
            val profileDestination = bottomDestinations.lastOrNull()
            if (role != null) {
              IconButton(onClick = { actions.navigate(NotificationsRoute) }) {
                Icon(Icons.Rounded.Notifications, contentDescription = "Open notifications")
              }
            }
            if (role != null && profileDestination != null) {
              IconButton(
                onClick = {
                  if (profileDestination.key != navigationState.selectedBottomKey) {
                    actions.navigateBottom(profileDestination, role)
                  }
                },
              ) {
                Icon(Icons.Rounded.Person, contentDescription = "Open profile")
              }
            }
          },
        )
      }
    },
    bottomBar = {
      if (navigationState.showBottomBar && navigationState.role != null) {
        FoodSaverBottomBar(
          destinations = bottomDestinations,
          selectedKey = navigationState.selectedBottomKey,
          onDestinationSelected = { destination ->
            if (destination.key != navigationState.selectedBottomKey) {
              actions.navigateBottom(destination, navigationState.role)
            }
          },
          modifier = Modifier.testTag(NavigationTestTags.BottomBar),
        )
      }
    },
  ) { contentPadding ->
    NavHost(
      navController = navController,
      startDestination = SplashRoute,
      modifier = Modifier.padding(contentPadding),
    ) {
      composable<SplashRoute> { SplashScreen() }
      publicNavGraph(navController, onCompleteOnboarding)

      when (val state = sessionState) {
        is AppSessionState.Authenticated -> when (state.role) {
          UserRole.HotelOwner -> hotelNavGraph(navController)
          UserRole.Ngo -> ngoNavGraph(navController)
          UserRole.DeliveryWorker -> when (state.accountStatus) {
            AccountStatus.Pending -> composable<WorkerApprovalPendingRoute> {
              WorkerPendingScreen(onLogout)
            }
            AccountStatus.Rejected -> {
              composable<WorkerRequestRejectedRoute> {
                WorkerRejectedScreen(
                  onSelectAnotherHotel = { actions.navigate(SelectAnotherHotelRoute) },
                  onLogout = onLogout,
                )
              }
              composable<SelectAnotherHotelRoute> {
                RegistrationScreen(UserRole.DeliveryWorker, onBack = navController::navigateUp)
              }
            }
            AccountStatus.Approved, AccountStatus.Active -> {
              workerNavGraph(navController)
              composable<WorkerRequestApprovedRoute> {
                CompletionScreen("Worker Approved", "Marina Grand Hotel approved your delivery profile.", { actions.navigate(WorkerGraphRoute) }, { actions.navigate(WorkerGraphRoute) })
              }
            }
            AccountStatus.Unknown -> Unit
          }
          UserRole.Unknown -> Unit
        }
        AppSessionState.Loading,
        is AppSessionState.Unauthenticated,
        AppSessionState.ProfileIncomplete,
        is AppSessionState.Error,
        -> Unit
      }

      composable<NotificationsRoute> {
        NotificationsScreen(onDonation = { id ->
          when ((sessionState as? AppSessionState.Authenticated)?.role) {
            UserRole.HotelOwner -> actions.navigate(com.foodsaver.app.core.navigation.destination.HotelDonationDetailsRoute(id))
            UserRole.DeliveryWorker -> actions.navigate(com.foodsaver.app.core.navigation.destination.AssignmentDetailsRoute(id))
            UserRole.Ngo -> actions.navigate(com.foodsaver.app.core.navigation.destination.OfferDetailsRoute(id))
            else -> Unit
          }
        })
      }
      composable<ProfileSetupRequiredRoute> {
        ProfileSetupRequiredScreen(onLogout = onLogout, onReload = onReloadProfile)
      }
      composable<SafeErrorRoute> { entry ->
        SafeErrorScreen(
          message = entry.toRoute<SafeErrorRoute>().message,
          onLogout = onLogout,
          onReload = onReloadProfile,
        )
      }
    }
  }
}





