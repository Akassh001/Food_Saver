package com.foodsaver.app.core.ui.components.buttons

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.foodsaver.app.core.ui.components.DesignSystemTestTags
import com.foodsaver.app.core.ui.theme.FoodSaverDimensions
import com.foodsaver.app.core.ui.theme.FoodSaverTheme

@Composable
fun PrimaryButton(
  label: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  leadingIcon: ImageVector? = null,
) {
  FilledActionButton(
    label = label,
    onClick = onClick,
    modifier = modifier.testTag(DesignSystemTestTags.PrimaryButton),
    enabled = enabled,
    leadingIcon = leadingIcon,
    containerColor = MaterialTheme.colorScheme.primary,
    contentColor = MaterialTheme.colorScheme.onPrimary,
  )
}

@Composable
fun SecondaryButton(
  label: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  leadingIcon: ImageVector? = null,
) {
  FilledActionButton(
    label = label,
    onClick = onClick,
    modifier = modifier,
    enabled = enabled,
    leadingIcon = leadingIcon,
    containerColor = MaterialTheme.colorScheme.secondaryContainer,
    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
  )
}

@Composable
fun FoodSaverOutlinedButton(
  label: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  leadingIcon: ImageVector? = null,
) {
  OutlinedButton(
    onClick = onClick,
    modifier = modifier
      .defaultMinSize(minHeight = FoodSaverDimensions.MinimumTouchTarget)
      .semantics { contentDescription = label },
    enabled = enabled,
  ) {
    ActionButtonContent(label = label, leadingIcon = leadingIcon)
  }
}

@Composable
fun FoodSaverTextButton(
  label: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
) {
  TextButton(
    onClick = onClick,
    modifier = modifier
      .defaultMinSize(minHeight = FoodSaverDimensions.MinimumTouchTarget)
      .semantics { contentDescription = label },
    enabled = enabled,
  ) {
    Text(text = label)
  }
}

@Composable
fun DestructiveButton(
  label: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
) {
  FilledActionButton(
    label = label,
    onClick = onClick,
    modifier = modifier,
    enabled = enabled,
    containerColor = MaterialTheme.colorScheme.error,
    contentColor = MaterialTheme.colorScheme.onError,
  )
}

@Composable
fun FoodSaverIconButton(
  icon: ImageVector,
  contentDescription: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
) {
  IconButton(
    onClick = onClick,
    modifier = modifier.size(FoodSaverDimensions.MinimumTouchTarget),
    enabled = enabled,
    colors = IconButtonDefaults.iconButtonColors(contentColor = MaterialTheme.colorScheme.primary),
  ) {
    Icon(imageVector = icon, contentDescription = contentDescription)
  }
}

@Composable
fun LoadingButton(
  label: String,
  onClick: () -> Unit,
  loading: Boolean,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
) {
  Button(
    onClick = onClick,
    modifier = modifier
      .defaultMinSize(minHeight = FoodSaverDimensions.MinimumTouchTarget)
      .testTag(DesignSystemTestTags.LoadingButton)
      .semantics { contentDescription = if (loading) "$label, loading" else label },
    enabled = enabled && !loading,
  ) {
    if (loading) {
      CircularProgressIndicator(
        modifier = Modifier.size(FoodSaverDimensions.IconSmall),
        color = MaterialTheme.colorScheme.onPrimary,
        strokeWidth = FoodSaverDimensions.DividerThickness * 2,
      )
    } else {
      Text(text = label)
    }
  }
}

@Composable
private fun FilledActionButton(
  label: String,
  onClick: () -> Unit,
  containerColor: Color,
  contentColor: Color,
  modifier: Modifier,
  enabled: Boolean,
  leadingIcon: ImageVector? = null,
) {
  Button(
    onClick = onClick,
    modifier = modifier
      .defaultMinSize(minHeight = FoodSaverDimensions.MinimumTouchTarget)
      .semantics { contentDescription = label },
    enabled = enabled,
    colors = ButtonDefaults.buttonColors(
      containerColor = containerColor,
      contentColor = contentColor,
    ),
  ) {
    ActionButtonContent(label = label, leadingIcon = leadingIcon)
  }
}

@Composable
private fun RowScope.ActionButtonContent(label: String, leadingIcon: ImageVector?) {
  if (leadingIcon != null) {
    Icon(
      imageVector = leadingIcon,
      contentDescription = null,
      modifier = Modifier.size(ButtonDefaults.IconSize),
    )
    androidx.compose.foundation.layout.Spacer(Modifier.size(ButtonDefaults.IconSpacing))
  }
  Text(text = label)
}

@Preview(name = "FoodSaver buttons", showBackground = true)
@Composable
private fun FoodSaverButtonsPreview() {
  FoodSaverTheme {
    androidx.compose.foundation.layout.Column {
      PrimaryButton("Donate food", onClick = {}, leadingIcon = Icons.Rounded.Favorite)
      SecondaryButton("View details", onClick = {})
      FoodSaverOutlinedButton("Not now", onClick = {})
      FoodSaverTextButton("Learn more", onClick = {})
      DestructiveButton("Cancel donation", onClick = {})
      FoodSaverIconButton(Icons.Rounded.Favorite, "Save", onClick = {})
      LoadingButton("Submitting", onClick = {}, loading = true)
    }
  }
}
