package com.foodsaver.app.core.navigation

import androidx.navigation.NavHostController
import com.foodsaver.app.core.navigation.bottomnavigation.RoleBottomDestination
import com.foodsaver.app.core.navigation.bottomnavigation.RoleBottomDestinations
import com.foodsaver.app.core.navigation.destination.HotelGraphRoute
import com.foodsaver.app.core.navigation.destination.NgoGraphRoute
import com.foodsaver.app.core.navigation.destination.OnboardingRoute
import com.foodsaver.app.core.navigation.destination.ProfileSetupRequiredRoute
import com.foodsaver.app.core.navigation.destination.RoleSelectionRoute
import com.foodsaver.app.core.navigation.destination.SafeErrorRoute
import com.foodsaver.app.core.navigation.destination.SplashRoute
import com.foodsaver.app.core.navigation.destination.WorkerApprovalPendingRoute
import com.foodsaver.app.core.navigation.destination.WorkerGraphRoute
import com.foodsaver.app.core.navigation.destination.WorkerRequestRejectedRoute
import com.foodsaver.app.core.session.AppSessionState
import com.foodsaver.app.core.session.RootFlow
import com.foodsaver.app.core.session.SessionRouteResolver
import com.foodsaver.app.domain.model.UserRole

class NavigationActions(
  private val navController: NavHostController,
) {
  fun synchronizeSession(state: AppSessionState) {
    val route = when (SessionRouteResolver.resolve(state)) {
      RootFlow.Splash -> SplashRoute
      RootFlow.Onboarding -> OnboardingRoute
      RootFlow.Public -> RoleSelectionRoute
      RootFlow.Hotel -> HotelGraphRoute
      RootFlow.WorkerPending -> WorkerApprovalPendingRoute
      RootFlow.WorkerRejected -> WorkerRequestRejectedRoute
      RootFlow.Worker -> WorkerGraphRoute
      RootFlow.Ngo -> NgoGraphRoute
      RootFlow.ProfileSetupRequired -> ProfileSetupRequiredRoute
      RootFlow.SafeError -> SafeErrorRoute(
        message = (state as? AppSessionState.Error)?.message
          ?: "Your role or account status is not supported.",
      )
    }

    if (SessionRouteResolver.resolve(state) == RootFlow.Splash) return

    navController.navigate(route) {
      popUpTo(navController.graph.id) { inclusive = true }
      launchSingleTop = true
    }
  }

  fun navigate(route: Any) {
    navController.navigate(route) { launchSingleTop = true }
  }

  fun navigateReplacing(route: Any, popUpToRoute: Any) {
    navController.navigate(route) {
      popUpTo(popUpToRoute) { inclusive = true }
      launchSingleTop = true
    }
  }

  fun navigateBottom(destination: RoleBottomDestination, role: UserRole) {
    val home = RoleBottomDestinations.homeForRole(role) ?: return
    navController.navigate(destination.route) {
      popUpTo(home.route) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  fun navigateHome(role: UserRole) {
    RoleBottomDestinations.homeForRole(role)?.let { navigateBottom(it, role) }
  }

  fun navigateUp(): Boolean = navController.navigateUp()
}
