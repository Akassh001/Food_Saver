package com.foodsaver.app.core.navigation.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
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
import com.foodsaver.app.core.ui.components.feedback.CircularLoader
import com.foodsaver.app.core.ui.components.status.ApprovalBadge
import com.foodsaver.app.core.ui.components.status.ApprovalState
import com.foodsaver.app.core.ui.theme.FoodSaverSpacing
import com.foodsaver.app.core.ui.theme.FoodSaverTheme

@Composable
fun SplashScreen(modifier: Modifier = Modifier) {
  Column(
    modifier = modifier
      .fillMaxSize()
      .padding(FoodSaverSpacing.ExtraLarge)
      .testTag(NavigationTestTags.Splash),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(FoodSaverSpacing.Medium, Alignment.CenterVertically),
  ) {
    Text(
      "FoodSaver",
      modifier = Modifier.semantics { heading() },
      style = MaterialTheme.typography.displaySmall,
    )
    Text("Share Surplus. Serve Hope.", style = MaterialTheme.typography.titleLarge)
    CircularLoader(contentDescription = "Loading session")
  }
}

@Composable
fun WorkerPendingScreen(
  onLogout: () -> Unit,
  modifier: Modifier = Modifier,
) {
  SessionMessageScreen(
    title = "Approval pending",
    message = "Your hotel owner needs to approve your worker request before deliveries are available.",
    badge = { ApprovalBadge(ApprovalState.Pending) },
    primaryLabel = "Log out",
    onPrimary = onLogout,
    modifier = modifier,
  )
}

@Composable
fun WorkerRejectedScreen(
  onSelectAnotherHotel: () -> Unit,
  onLogout: () -> Unit,
  modifier: Modifier = Modifier,
) {
  SessionMessageScreen(
    title = "Request not approved",
    message = "You can choose another hotel or log out.",
    badge = { ApprovalBadge(ApprovalState.Rejected) },
    primaryLabel = "Select another hotel",
    onPrimary = onSelectAnotherHotel,
    secondaryLabel = "Log out",
    onSecondary = onLogout,
    modifier = modifier,
  )
}

@Composable
fun ProfileSetupRequiredScreen(
  onLogout: () -> Unit,
  onReload: () -> Unit,
  modifier: Modifier = Modifier,
) {
  SessionMessageScreen(
    title = "Profile setup required",
    message = "Your account is signed in, but its FoodSaver profile is incomplete or unavailable.",
    primaryLabel = "Reload profile",
    onPrimary = onReload,
    secondaryLabel = "Log out",
    onSecondary = onLogout,
    modifier = modifier,
  )
}

@Composable
fun SafeErrorScreen(
  message: String,
  onLogout: () -> Unit,
  onReload: () -> Unit,
  modifier: Modifier = Modifier,
) {
  SessionMessageScreen(
    title = "FoodSaver couldn't continue",
    message = message,
    primaryLabel = "Reload profile",
    onPrimary = onReload,
    secondaryLabel = "Log out",
    onSecondary = onLogout,
    modifier = modifier,
  )
}

@Composable
private fun SessionMessageScreen(
  title: String,
  message: String,
  primaryLabel: String,
  onPrimary: () -> Unit,
  modifier: Modifier,
  badge: (@Composable () -> Unit)? = null,
  secondaryLabel: String? = null,
  onSecondary: (() -> Unit)? = null,
) {
  Column(
    modifier = modifier
      .fillMaxSize()
      .padding(FoodSaverSpacing.ExtraLarge),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(FoodSaverSpacing.Large, Alignment.CenterVertically),
  ) {
    Text(
      title,
      modifier = Modifier.semantics { heading() },
      style = MaterialTheme.typography.headlineMedium,
      textAlign = TextAlign.Center,
    )
    badge?.invoke()
    Text(message, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
    PrimaryButton(primaryLabel, onPrimary)
    if (secondaryLabel != null && onSecondary != null) {
      FoodSaverOutlinedButton(secondaryLabel, onSecondary)
    }
  }
}

@Preview(name = "Splash", showBackground = true)
@Composable
private fun SplashPreview() {
  FoodSaverTheme { SplashScreen() }
}

@Preview(name = "Worker pending", showBackground = true)
@Composable
private fun WorkerPendingPreview() {
  FoodSaverTheme { WorkerPendingScreen({}) }
}
