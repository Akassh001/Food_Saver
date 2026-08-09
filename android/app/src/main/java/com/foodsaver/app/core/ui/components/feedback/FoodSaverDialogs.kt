package com.foodsaver.app.core.ui.components.feedback

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.automirrored.rounded.Help
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.foodsaver.app.core.ui.components.DesignSystemTestTags
import com.foodsaver.app.core.ui.components.buttons.FoodSaverTextButton
import com.foodsaver.app.core.ui.components.buttons.PrimaryButton
import com.foodsaver.app.core.ui.theme.FoodSaverTheme

@Composable
fun ConfirmationDialog(
  title: String,
  message: String,
  confirmLabel: String,
  onConfirm: () -> Unit,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
  dismissLabel: String = "Cancel",
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    modifier = modifier
      .testTag(DesignSystemTestTags.Dialog)
      .semantics { contentDescription = title },
    icon = { Icon(Icons.AutoMirrored.Rounded.Help, contentDescription = null) },
    title = { Text(title) },
    text = { Text(message) },
    confirmButton = { PrimaryButton(confirmLabel, onConfirm) },
    dismissButton = { FoodSaverTextButton(dismissLabel, onDismiss) },
    shape = MaterialTheme.shapes.large,
  )
}

@Composable
fun ErrorDialog(
  title: String,
  message: String,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
  actionLabel: String = "Try again",
  onAction: (() -> Unit)? = null,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    modifier = modifier.semantics { contentDescription = title },
    icon = {
      Icon(
        Icons.Rounded.Error,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.error,
      )
    },
    title = { Text(title) },
    text = { Text(message) },
    confirmButton = {
      PrimaryButton(actionLabel, onAction ?: onDismiss)
    },
    shape = MaterialTheme.shapes.large,
  )
}

@Composable
fun SuccessDialog(
  title: String,
  message: String,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
  actionLabel: String = "Done",
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    modifier = modifier.semantics { contentDescription = title },
    icon = {
      Icon(
        Icons.Rounded.CheckCircle,
        contentDescription = null,
        tint = FoodSaverTheme.colors.success,
      )
    },
    title = { Text(title) },
    text = { Text(message) },
    confirmButton = { PrimaryButton(actionLabel, onDismiss) },
    shape = MaterialTheme.shapes.large,
  )
}

@Preview(name = "Confirmation dialog", showBackground = true)
@Composable
private fun ConfirmationDialogPreview() {
  FoodSaverTheme {
    ConfirmationDialog("Confirm donation", "Send this offer to Serve Hope?", "Confirm", {}, {})
  }
}

@Preview(name = "Error dialog", showBackground = true)
@Composable
private fun ErrorDialogPreview() {
  FoodSaverTheme { ErrorDialog("Could not continue", "Check your connection and try again.", {}) }
}

@Preview(name = "Success dialog", showBackground = true)
@Composable
private fun SuccessDialogPreview() {
  FoodSaverTheme { SuccessDialog("Donation posted", "The NGO has been notified.", {}) }
}
