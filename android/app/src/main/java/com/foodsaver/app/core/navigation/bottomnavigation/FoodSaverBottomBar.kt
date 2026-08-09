package com.foodsaver.app.core.navigation.bottomnavigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.foodsaver.app.core.ui.components.navigation.BottomNavigationItem
import com.foodsaver.app.core.ui.components.navigation.FoodSaverBottomNavigation

@Composable
fun FoodSaverBottomBar(
  destinations: List<RoleBottomDestination>,
  selectedKey: String?,
  onDestinationSelected: (RoleBottomDestination) -> Unit,
  modifier: Modifier = Modifier,
) {
  val uiItems = destinations.map { destination ->
    BottomNavigationItem(
      key = destination.key,
      label = destination.label,
      icon = if (destination.key == selectedKey) {
        destination.selectedIcon
      } else {
        destination.unselectedIcon
      },
    )
  }

  FoodSaverBottomNavigation(
    items = uiItems,
    selectedKey = selectedKey.orEmpty(),
    onItemSelected = { selected ->
      destinations.firstOrNull { it.key == selected.key }?.let(onDestinationSelected)
    },
    modifier = modifier,
  )
}
