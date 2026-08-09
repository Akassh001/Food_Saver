package com.foodsaver.app.core.ui.components.feedback

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.LocationOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.foodsaver.app.core.ui.components.DesignSystemTestTags
import com.foodsaver.app.core.ui.components.buttons.PrimaryButton
import com.foodsaver.app.core.ui.theme.FoodSaverDimensions
import com.foodsaver.app.core.ui.theme.FoodSaverSpacing
import com.foodsaver.app.core.ui.theme.FoodSaverTheme

@Composable
fun NoDataState(
  title: String,
  message: String,
  modifier: Modifier = Modifier,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
) {
  EmptyState(
    icon = Icons.Rounded.FolderOpen,
    iconDescription = "No data",
    title = title,
    message = message,
    modifier = modifier,
    actionLabel = actionLabel,
    onAction = onAction,
  )
}

@Composable
fun NoInternetState(
  modifier: Modifier = Modifier,
  onRetry: (() -> Unit)? = null,
) {
  EmptyState(
    icon = Icons.Rounded.CloudOff,
    iconDescription = "No internet connection",
    title = "You're offline",
    message = "Check your connection and try again.",
    modifier = modifier,
    actionLabel = if (onRetry != null) "Try again" else null,
    onAction = onRetry,
  )
}

@Composable
fun ErrorState(
  message: String,
  modifier: Modifier = Modifier,
  title: String = "Something went wrong",
  onRetry: (() -> Unit)? = null,
) {
  EmptyState(
    icon = Icons.Rounded.ErrorOutline,
    iconDescription = "Error",
    title = title,
    message = message,
    modifier = modifier,
    actionLabel = if (onRetry != null) "Try again" else null,
    onAction = onRetry,
  )
}

@Composable
fun PermissionRequiredState(
  permissionName: String,
  explanation: String,
  onGrantPermission: () -> Unit,
  modifier: Modifier = Modifier,
) {
  EmptyState(
    icon = Icons.Rounded.LocationOff,
    iconDescription = "$permissionName permission required",
    title = "$permissionName permission needed",
    message = explanation,
    modifier = modifier,
    actionLabel = "Allow permission",
    onAction = onGrantPermission,
  )
}

@Composable
private fun EmptyState(
  icon: ImageVector,
  iconDescription: String,
  title: String,
  message: String,
  modifier: Modifier,
  actionLabel: String?,
  onAction: (() -> Unit)?,
) {
  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(FoodSaverSpacing.ExtraLarge)
      .testTag(DesignSystemTestTags.EmptyState)
      .semantics { contentDescription = "$title. $message" },
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(FoodSaverSpacing.Medium),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = iconDescription,
      modifier = Modifier.size(FoodSaverDimensions.AvatarLarge),
      tint = MaterialTheme.colorScheme.primary,
    )
    Text(title, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
    Text(message, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
    if (actionLabel != null && onAction != null) {
      PrimaryButton(actionLabel, onAction)
    }
  }
}

@Preview(name = "No data", showBackground = true)
@Composable
private fun NoDataStatePreview() {
  FoodSaverTheme { NoDataState("No donations yet", "New donations will appear here.") }
}

@Preview(name = "No internet", showBackground = true)
@Composable
private fun NoInternetStatePreview() {
  FoodSaverTheme { NoInternetState(onRetry = {}) }
}

@Preview(name = "Error state", showBackground = true)
@Composable
private fun ErrorStatePreview() {
  FoodSaverTheme { ErrorState(message = "We could not load this content.", onRetry = {}) }
}

@Preview(name = "Permission required", showBackground = true)
@Composable
private fun PermissionRequiredStatePreview() {
  FoodSaverTheme {
    PermissionRequiredState("Location", "Location helps find nearby NGOs.", {})
  }
}
