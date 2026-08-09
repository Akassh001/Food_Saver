package com.foodsaver.app.core.ui.components.navigation

import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.foodsaver.app.core.ui.theme.FoodSaverDimensions
import com.foodsaver.app.core.ui.theme.FoodSaverTheme

@Immutable
data class BottomNavigationItem(
  val key: String,
  val label: String,
  val icon: ImageVector,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodSaverTopAppBar(
  title: String,
  modifier: Modifier = Modifier,
  onNavigateBack: (() -> Unit)? = null,
  actions: @Composable () -> Unit = {},
) {
  TopAppBar(
    title = { Text(title, maxLines = 1) },
    modifier = modifier.semantics { contentDescription = "$title top app bar" },
    navigationIcon = {
      if (onNavigateBack != null) {
        IconButton(onClick = onNavigateBack) {
          Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Navigate back")
        }
      }
    },
    actions = { actions() },
    colors = TopAppBarDefaults.topAppBarColors(
      containerColor = MaterialTheme.colorScheme.surface,
      titleContentColor = MaterialTheme.colorScheme.onSurface,
    ),
  )
}

@Composable
fun FoodSaverBottomNavigation(
  items: List<BottomNavigationItem>,
  selectedKey: String,
  onItemSelected: (BottomNavigationItem) -> Unit,
  modifier: Modifier = Modifier,
) {
  NavigationBar(
    modifier = modifier.heightIn(min = FoodSaverDimensions.BottomNavigationHeight),
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    items.forEach { item ->
      val selected = item.key == selectedKey
      NavigationBarItem(
        selected = selected,
        onClick = { onItemSelected(item) },
        icon = { Icon(item.icon, contentDescription = null) },
        label = { Text(item.label) },
        modifier = Modifier.semantics {
          contentDescription = "${item.label} navigation item"
        },
        colors = NavigationBarItemDefaults.colors(
          indicatorColor = MaterialTheme.colorScheme.primaryContainer,
        ),
      )
    }
  }
}

private val PreviewItems = listOf(
  BottomNavigationItem("home", "Home", Icons.Rounded.Home),
  BottomNavigationItem("donations", "Donations", Icons.Rounded.Favorite),
  BottomNavigationItem("history", "History", Icons.Rounded.History),
  BottomNavigationItem("profile", "Profile", Icons.Rounded.Person),
)

@OptIn(ExperimentalMaterial3Api::class)
@Preview(name = "Top app bar", showBackground = true)
@Composable
private fun TopAppBarPreview() {
  FoodSaverTheme { FoodSaverTopAppBar("FoodSaver", onNavigateBack = {}) }
}

@Preview(name = "Bottom navigation", showBackground = true)
@Composable
private fun BottomNavigationPreview() {
  FoodSaverTheme {
    FoodSaverBottomNavigation(PreviewItems, "home", {})
  }
}
