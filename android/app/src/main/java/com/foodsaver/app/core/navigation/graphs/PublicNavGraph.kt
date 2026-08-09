package com.foodsaver.app.core.navigation.graphs

import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.toRoute
import com.foodsaver.app.core.navigation.NavigationActions
import com.foodsaver.app.core.navigation.destination.*
import com.foodsaver.app.domain.model.UserRole
import com.foodsaver.app.feature.auth.*

fun NavGraphBuilder.publicNavGraph(
  navController: NavHostController,
  onCompleteOnboarding: () -> Unit,
) {
  val actions = NavigationActions(navController)
  navigation<PublicGraphRoute>(startDestination = RoleSelectionRoute) {
    composable<OnboardingRoute> { OnboardingScreen(onCompleteOnboarding) }
    composable<RoleSelectionRoute> {
      RoleSelectionScreen(
        onLogin = { actions.navigate(LoginRoute(it)) },
        onRegister = { actions.navigate(RegistrationEntryRoute(it)) },
      )
    }
    authNavGraph(navController)
    registrationNavGraph(navController)
  }
}

private fun NavGraphBuilder.authNavGraph(navController: NavHostController) {
  val actions = NavigationActions(navController)
  navigation<AuthGraphRoute>(startDestination = LoginRoute()) {
    composable<LoginRoute> { entry ->
      val route = entry.toRoute<LoginRoute>()
      LoginScreen(
        selectedRole = route.selectedRole,
        onForgotPassword = { actions.navigate(ForgotPasswordRoute) },
        onRegister = { actions.navigate(RegistrationEntryRoute(route.selectedRole)) },
      )
    }
    composable<ForgotPasswordRoute> {
      ForgotPasswordScreen(
        onSent = { actions.navigate(PasswordResetConfirmationRoute) },
        onBack = navController::navigateUp,
      )
    }
    composable<PasswordResetConfirmationRoute> {
      PasswordResetConfirmationScreen {
        actions.navigateReplacing(LoginRoute(), AuthGraphRoute)
      }
    }
  }
}

private fun NavGraphBuilder.registrationNavGraph(navController: NavHostController) {
  val actions = NavigationActions(navController)
  navigation<RegistrationGraphRoute>(startDestination = RegistrationEntryRoute()) {
    composable<RegistrationEntryRoute> { entry ->
      val role = entry.toRoute<RegistrationEntryRoute>().selectedRole
      if (role != null && role != UserRole.Unknown) {
        LaunchedEffect(role) {
          actions.navigateReplacing(
            when (role) {
              UserRole.HotelOwner -> HotelRegistrationEntryRoute
              UserRole.DeliveryWorker -> WorkerRegistrationEntryRoute
              UserRole.Ngo -> NgoRegistrationEntryRoute
              UserRole.Unknown -> RegistrationEntryRoute()
            },
            RegistrationEntryRoute(),
          )
        }
      } else {
        RoleSelectionScreen(
          onLogin = {
            actions.navigate(
              when (it) {
                UserRole.HotelOwner -> HotelRegistrationEntryRoute
                UserRole.DeliveryWorker -> WorkerRegistrationEntryRoute
                UserRole.Ngo -> NgoRegistrationEntryRoute
                UserRole.Unknown -> RegistrationEntryRoute()
              },
            )
          },
          onRegister = {},
        )
      }
    }
    composable<HotelRegistrationEntryRoute> {
      RegistrationScreen(UserRole.HotelOwner, navController::navigateUp)
    }
    composable<WorkerRegistrationEntryRoute> {
      RegistrationScreen(UserRole.DeliveryWorker, navController::navigateUp)
    }
    composable<NgoRegistrationEntryRoute> {
      RegistrationScreen(UserRole.Ngo, navController::navigateUp)
    }
  }
}