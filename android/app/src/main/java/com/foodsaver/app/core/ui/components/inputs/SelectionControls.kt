package com.foodsaver.app.core.ui.components.inputs

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.foodsaver.app.core.ui.components.DesignSystemTestTags
import com.foodsaver.app.core.ui.theme.FoodSaverDimensions
import com.foodsaver.app.core.ui.theme.FoodSaverSpacing
import com.foodsaver.app.core.ui.theme.FoodSaverTheme

@Composable
fun FoodSaverCheckbox(
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  label: String,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .defaultMinSize(minHeight = FoodSaverDimensions.MinimumTouchTarget)
      .clickable(enabled = enabled) { onCheckedChange(!checked) }
      .testTag(DesignSystemTestTags.Checkbox)
      .semantics { contentDescription = label },
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Checkbox(
      checked = checked,
      onCheckedChange = null,
      enabled = enabled,
    )
    Spacer(Modifier.width(FoodSaverSpacing.Small))
    Text(text = label, style = MaterialTheme.typography.bodyLarge)
  }
}

@Composable
fun RadioCard(
  selected: Boolean,
  onClick: () -> Unit,
  title: String,
  modifier: Modifier = Modifier,
  description: String? = null,
  enabled: Boolean = true,
) {
  Card(
    onClick = onClick,
    modifier = modifier
      .fillMaxWidth()
      .defaultMinSize(minHeight = FoodSaverDimensions.MinimumTouchTarget)
      .semantics { contentDescription = title },
    enabled = enabled,
    colors = CardDefaults.cardColors(
      containerColor = if (selected) {
        MaterialTheme.colorScheme.primaryContainer
      } else {
        MaterialTheme.colorScheme.surface
      },
    ),
    border = CardDefaults.outlinedCardBorder(enabled),
  ) {
    Row(
      modifier = Modifier.padding(FoodSaverSpacing.Large),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      RadioButton(selected = selected, onClick = null, enabled = enabled)
      Spacer(Modifier.width(FoodSaverSpacing.Medium))
      Column(verticalArrangement = Arrangement.spacedBy(FoodSaverSpacing.ExtraSmall)) {
        Text(text = title, style = MaterialTheme.typography.titleMedium)
        description?.let {
          Text(text = it, style = MaterialTheme.typography.bodyMedium)
        }
      }
    }
  }
}

@Composable
fun ToggleSwitch(
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  label: String,
  modifier: Modifier = Modifier,
  supportingText: String? = null,
  enabled: Boolean = true,
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .defaultMinSize(minHeight = FoodSaverDimensions.MinimumTouchTarget)
      .clickable(enabled = enabled) { onCheckedChange(!checked) }
      .semantics { contentDescription = label },
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(FoodSaverSpacing.ExtraSmall),
    ) {
      Text(text = label, style = MaterialTheme.typography.bodyLarge)
      supportingText?.let {
        Text(text = it, style = MaterialTheme.typography.bodySmall)
      }
    }
    Spacer(Modifier.width(FoodSaverSpacing.Large))
    Switch(checked = checked, onCheckedChange = null, enabled = enabled)
  }
}

@Preview(name = "Selection controls", showBackground = true)
@Composable
private fun SelectionControlsPreview() {
  FoodSaverTheme {
    Column(modifier = Modifier.padding(FoodSaverSpacing.Large)) {
      FoodSaverCheckbox(true, {}, "I confirm the food is safe")
      RadioCard(true, {}, "Hotel Owner", description = "Donate surplus food")
      ToggleSwitch(true, {}, "Notifications", supportingText = "Donation updates")
    }
  }
}
