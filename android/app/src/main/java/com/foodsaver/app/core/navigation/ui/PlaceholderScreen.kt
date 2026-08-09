package com.foodsaver.app.core.navigation.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.foodsaver.app.core.ui.components.buttons.FoodSaverOutlinedButton
import com.foodsaver.app.core.ui.components.buttons.PrimaryButton
import com.foodsaver.app.core.ui.components.status.StatusChip
import com.foodsaver.app.core.ui.components.status.StatusTone
import com.foodsaver.app.core.ui.theme.FoodSaverSpacing
import com.foodsaver.app.core.ui.theme.FoodSaverTheme

class PlaceholderAction(
  val label: String,
  val onClick: () -> Unit,
)

@Composable
fun PlaceholderScreen(
  title: String,
  roleLabel: String,
  routeName: String,
  modifier: Modifier = Modifier,
  primaryActions: List<PlaceholderAction> = emptyList(),
  secondaryActions: List<PlaceholderAction> = emptyList(),
) {
  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(FoodSaverSpacing.ExtraLarge)
      .testTag(NavigationTestTags.Placeholder),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(FoodSaverSpacing.Large, Alignment.CenterVertically),
  ) {
    Text(
      text = title,
      modifier = Modifier.semantics { heading() },
      style = MaterialTheme.typography.headlineMedium,
      textAlign = TextAlign.Center,
    )
    Text(
      text = roleLabel,
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.primary,
    )
    StatusChip("Development placeholder", StatusTone.Info)
    Text(
      text = "Route: $routeName",
      style = MaterialTheme.typography.bodyMedium,
      textAlign = TextAlign.Center,
    )
    primaryActions.forEach { action ->
      PrimaryButton(action.label, action.onClick, Modifier.fillMaxWidth())
    }
    secondaryActions.forEach { action ->
      FoodSaverOutlinedButton(action.label, action.onClick, Modifier.fillMaxWidth())
    }
  }
}

@Composable
fun RecoverableRouteErrorScreen(
  message: String,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .fillMaxSize()
      .padding(FoodSaverSpacing.ExtraLarge)
      .testTag(NavigationTestTags.RouteError),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(FoodSaverSpacing.Large, Alignment.CenterVertically),
  ) {
    Text(
      "Unable to open this screen",
      modifier = Modifier.semantics { heading() },
      style = MaterialTheme.typography.headlineSmall,
      textAlign = TextAlign.Center,
    )
    Text(message, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
    PrimaryButton("Go back", onBack)
  }
}

@Preview(name = "Navigation placeholder", showBackground = true)
@Composable
private fun PlaceholderScreenPreview() {
  FoodSaverTheme {
    PlaceholderScreen(
      title = "Donation Details",
      roleLabel = "Hotel Owner",
      routeName = "HotelDonationDetails",
      primaryActions = listOf(PlaceholderAction("Continue", {})),
    )
  }
}

@Preview(name = "Recoverable route error", showBackground = true)
@Composable
private fun RouteErrorPreview() {
  FoodSaverTheme { RecoverableRouteErrorScreen("A required identifier is missing.", {}) }
}
