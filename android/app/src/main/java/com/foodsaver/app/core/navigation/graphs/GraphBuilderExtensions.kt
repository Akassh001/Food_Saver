package com.foodsaver.app.core.navigation.graphs

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.foodsaver.app.core.navigation.RouteArgumentResult
import com.foodsaver.app.core.navigation.RouteArguments
import com.foodsaver.app.core.navigation.ui.PlaceholderAction
import com.foodsaver.app.core.navigation.ui.PlaceholderScreen
import com.foodsaver.app.core.navigation.ui.RecoverableRouteErrorScreen

inline fun <reified T : Any> NavGraphBuilder.placeholderDestination(
  title: String,
  roleLabel: String,
  routeName: String,
  noinline onBack: () -> Unit,
  noinline identifier: ((T) -> String)? = null,
  noinline primaryActions: (T) -> List<PlaceholderAction> = { emptyList() },
  noinline secondaryActions: (T) -> List<PlaceholderAction> = { emptyList() },
) {
  composable<T> { backStackEntry ->
    val route = backStackEntry.toRoute<T>()
    val argumentResult = identifier?.invoke(route)?.let(RouteArguments::validateIdentifier)
    if (argumentResult is RouteArgumentResult.Invalid) {
      RecoverableRouteErrorScreen(argumentResult.message, onBack)
    } else {
      PlaceholderScreen(
        title = title,
        roleLabel = roleLabel,
        routeName = routeName,
        primaryActions = primaryActions(route),
        secondaryActions = secondaryActions(route),
      )
    }
  }
}
