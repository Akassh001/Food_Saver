package com.foodsaver.app.core.ui.components.feedback

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.foodsaver.app.core.ui.components.buttons.FoodSaverOutlinedButton
import com.foodsaver.app.core.ui.components.buttons.PrimaryButton
import com.foodsaver.app.core.ui.theme.FoodSaverSpacing
import com.foodsaver.app.core.ui.theme.FoodSaverTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodSaverBottomSheet(
  onDismissRequest: () -> Unit,
  sheetState: SheetState,
  contentDescription: String,
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  ModalBottomSheet(
    onDismissRequest = onDismissRequest,
    sheetState = sheetState,
    modifier = modifier.semantics { this.contentDescription = contentDescription },
    contentWindowInsets = { WindowInsets.navigationBars.union(WindowInsets.ime) },
    shape = MaterialTheme.shapes.extraLarge,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(
          start = FoodSaverSpacing.ExtraLarge,
          end = FoodSaverSpacing.ExtraLarge,
          bottom = FoodSaverSpacing.ExtraLarge,
        ),
    ) {
      content()
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfirmationBottomSheet(
  title: String,
  message: String,
  confirmLabel: String,
  onConfirm: () -> Unit,
  onDismiss: () -> Unit,
  sheetState: SheetState,
  modifier: Modifier = Modifier,
  dismissLabel: String = "Cancel",
) {
  FoodSaverBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    contentDescription = title,
    modifier = modifier,
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(FoodSaverSpacing.Large)) {
      Text(title, style = MaterialTheme.typography.headlineSmall)
      Text(message, style = MaterialTheme.typography.bodyLarge)
      PrimaryButton(confirmLabel, onConfirm, Modifier.fillMaxWidth())
      FoodSaverOutlinedButton(dismissLabel, onDismiss, Modifier.fillMaxWidth())
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(name = "Confirmation bottom sheet", showBackground = true)
@Composable
private fun ConfirmationBottomSheetPreview() {
  FoodSaverTheme {
    ConfirmationBottomSheet(
      title = "Cancel donation?",
      message = "This action cannot be undone.",
      confirmLabel = "Cancel donation",
      onConfirm = {},
      onDismiss = {},
      sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    )
  }
}
