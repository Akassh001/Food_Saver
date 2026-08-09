package com.foodsaver.app.core.ui.components.inputs

import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.text.KeyboardOptions
import com.foodsaver.app.core.ui.components.DesignSystemTestTags
import com.foodsaver.app.core.ui.theme.FoodSaverDimensions
import com.foodsaver.app.core.ui.theme.FoodSaverTheme

@Composable
fun FoodSaverTextField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  readOnly: Boolean = false,
  errorMessage: String? = null,
  placeholder: String? = null,
  leadingIcon: ImageVector? = null,
  trailingContent: (@Composable () -> Unit)? = null,
  keyboardType: KeyboardType = KeyboardType.Text,
  singleLine: Boolean = true,
  minLines: Int = 1,
) {
  OutlinedTextField(
    value = value,
    onValueChange = onValueChange,
    modifier = modifier
      .fillMaxWidth()
      .defaultMinSize(minHeight = FoodSaverDimensions.MinimumTouchTarget)
      .testTag(DesignSystemTestTags.TextField)
      .semantics { contentDescription = label },
    enabled = enabled,
    readOnly = readOnly,
    label = { Text(label) },
    placeholder = placeholder?.let { { Text(it) } },
    leadingIcon = leadingIcon?.let {
      { Icon(imageVector = it, contentDescription = null) }
    },
    trailingIcon = trailingContent,
    supportingText = errorMessage?.let { { Text(it) } },
    isError = errorMessage != null,
    keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
    singleLine = singleLine,
    minLines = minLines,
    shape = MaterialTheme.shapes.medium,
  )
}

@Composable
fun EmailField(
  value: String,
  onValueChange: (String) -> Unit,
  modifier: Modifier = Modifier,
  label: String = "Email address",
  errorMessage: String? = null,
) {
  FoodSaverTextField(
    value = value,
    onValueChange = onValueChange,
    label = label,
    modifier = modifier,
    errorMessage = errorMessage,
    leadingIcon = Icons.Rounded.Email,
    keyboardType = KeyboardType.Email,
  )
}

@Composable
fun PasswordField(
  value: String,
  onValueChange: (String) -> Unit,
  passwordVisible: Boolean,
  onPasswordVisibilityChange: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
  label: String = "Password",
  errorMessage: String? = null,
) {
  OutlinedTextField(
    value = value,
    onValueChange = onValueChange,
    modifier = modifier
      .fillMaxWidth()
      .defaultMinSize(minHeight = FoodSaverDimensions.MinimumTouchTarget)
      .semantics { contentDescription = label },
    label = { Text(label) },
    leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
    trailingIcon = {
      IconButton(onClick = { onPasswordVisibilityChange(!passwordVisible) }) {
        Icon(
          imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
          contentDescription = if (passwordVisible) "Hide password" else "Show password",
        )
      }
    },
    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
    supportingText = errorMessage?.let { { Text(it) } },
    isError = errorMessage != null,
    singleLine = true,
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
    shape = MaterialTheme.shapes.medium,
  )
}

@Composable
fun PhoneField(
  value: String,
  onValueChange: (String) -> Unit,
  modifier: Modifier = Modifier,
  label: String = "Phone number",
  errorMessage: String? = null,
) {
  FoodSaverTextField(
    value = value,
    onValueChange = onValueChange,
    label = label,
    modifier = modifier,
    errorMessage = errorMessage,
    leadingIcon = Icons.Rounded.Phone,
    keyboardType = KeyboardType.Phone,
  )
}

@Composable
fun SearchField(
  value: String,
  onValueChange: (String) -> Unit,
  modifier: Modifier = Modifier,
  placeholder: String = "Search",
) {
  FoodSaverTextField(
    value = value,
    onValueChange = onValueChange,
    label = "Search",
    modifier = modifier,
    placeholder = placeholder,
    leadingIcon = Icons.Rounded.Search,
  )
}

@Composable
fun NumberField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  modifier: Modifier = Modifier,
  errorMessage: String? = null,
) {
  FoodSaverTextField(
    value = value,
    onValueChange = onValueChange,
    label = label,
    modifier = modifier,
    errorMessage = errorMessage,
    keyboardType = KeyboardType.Decimal,
  )
}

@Composable
fun MultiLineField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  modifier: Modifier = Modifier,
  errorMessage: String? = null,
  minLines: Int = 4,
) {
  FoodSaverTextField(
    value = value,
    onValueChange = onValueChange,
    label = label,
    modifier = modifier,
    errorMessage = errorMessage,
    singleLine = false,
    minLines = minLines,
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodSaverDropdown(
  label: String,
  selectedValue: String,
  options: List<String>,
  expanded: Boolean,
  onExpandedChange: (Boolean) -> Unit,
  onOptionSelected: (String) -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
) {
  ExposedDropdownMenuBox(
    expanded = expanded,
    onExpandedChange = { if (enabled) onExpandedChange(it) },
    modifier = modifier.fillMaxWidth(),
  ) {
    OutlinedTextField(
      value = selectedValue,
      onValueChange = {},
      modifier = Modifier
        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled)
        .fillMaxWidth()
        .semantics { contentDescription = label },
      readOnly = true,
      enabled = enabled,
      label = { Text(label) },
      trailingIcon = {
        ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
      },
      shape = MaterialTheme.shapes.medium,
    )
    ExposedDropdownMenu(
      expanded = expanded,
      onDismissRequest = { onExpandedChange(false) },
    ) {
      options.forEach { option ->
        DropdownMenuItem(
          text = { Text(option) },
          onClick = {
            onOptionSelected(option)
            onExpandedChange(false)
          },
          leadingIcon = if (option == selectedValue) {
            { Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null) }
          } else {
            null
          },
        )
      }
    }
  }
}

@Preview(name = "FoodSaver inputs", showBackground = true)
@Composable
private fun FoodSaverFieldsPreview() {
  FoodSaverTheme {
    androidx.compose.foundation.layout.Column {
      FoodSaverTextField("Fresh meals", {}, "Food description")
      EmailField("owner@example.org", {})
      PasswordField("secret", {}, false, {})
      PhoneField("+91 90000 00000", {})
      SearchField("", {})
      NumberField("24", {}, "Servings")
      MultiLineField("Ready for pickup", {}, "Notes")
      FoodSaverDropdown("Food type", "Vegetarian", listOf("Vegetarian"), false, {}, {})
    }
  }
}
