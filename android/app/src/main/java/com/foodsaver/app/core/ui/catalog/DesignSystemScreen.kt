package com.foodsaver.app.core.ui.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.foodsaver.app.core.ui.components.buttons.DestructiveButton
import com.foodsaver.app.core.ui.components.buttons.FoodSaverIconButton
import com.foodsaver.app.core.ui.components.buttons.FoodSaverOutlinedButton
import com.foodsaver.app.core.ui.components.buttons.FoodSaverTextButton
import com.foodsaver.app.core.ui.components.buttons.LoadingButton
import com.foodsaver.app.core.ui.components.buttons.PrimaryButton
import com.foodsaver.app.core.ui.components.buttons.SecondaryButton
import com.foodsaver.app.core.ui.components.cards.AssignmentCard
import com.foodsaver.app.core.ui.components.cards.DonationCard
import com.foodsaver.app.core.ui.components.cards.FoodRequestCard
import com.foodsaver.app.core.ui.components.cards.HotelCard
import com.foodsaver.app.core.ui.components.cards.MetricCard
import com.foodsaver.app.core.ui.components.cards.NgoCard
import com.foodsaver.app.core.ui.components.cards.NotificationCard
import com.foodsaver.app.core.ui.components.cards.WorkerCard
import com.foodsaver.app.core.ui.components.common.Avatar
import com.foodsaver.app.core.ui.components.common.FoodSaverDivider
import com.foodsaver.app.core.ui.components.common.NotificationBadge
import com.foodsaver.app.core.ui.components.common.SectionHeader
import com.foodsaver.app.core.ui.components.feedback.CircularLoader
import com.foodsaver.app.core.ui.components.feedback.ConfirmationBottomSheet
import com.foodsaver.app.core.ui.components.feedback.ConfirmationDialog
import com.foodsaver.app.core.ui.components.feedback.ErrorDialog
import com.foodsaver.app.core.ui.components.feedback.ErrorState
import com.foodsaver.app.core.ui.components.feedback.FoodSaverBottomSheet
import com.foodsaver.app.core.ui.components.feedback.NoDataState
import com.foodsaver.app.core.ui.components.feedback.NoInternetState
import com.foodsaver.app.core.ui.components.feedback.PermissionRequiredState
import com.foodsaver.app.core.ui.components.feedback.SkeletonCard
import com.foodsaver.app.core.ui.components.feedback.SkeletonList
import com.foodsaver.app.core.ui.components.feedback.SuccessDialog
import com.foodsaver.app.core.ui.components.inputs.EmailField
import com.foodsaver.app.core.ui.components.inputs.FoodSaverCheckbox
import com.foodsaver.app.core.ui.components.inputs.FoodSaverDropdown
import com.foodsaver.app.core.ui.components.inputs.FoodSaverTextField
import com.foodsaver.app.core.ui.components.inputs.MultiLineField
import com.foodsaver.app.core.ui.components.inputs.NumberField
import com.foodsaver.app.core.ui.components.inputs.PasswordField
import com.foodsaver.app.core.ui.components.inputs.PhoneField
import com.foodsaver.app.core.ui.components.inputs.RadioCard
import com.foodsaver.app.core.ui.components.inputs.SearchField
import com.foodsaver.app.core.ui.components.inputs.ToggleSwitch
import com.foodsaver.app.core.ui.components.navigation.BottomNavigationItem
import com.foodsaver.app.core.ui.components.navigation.FoodSaverBottomNavigation
import com.foodsaver.app.core.ui.components.navigation.FoodSaverTopAppBar
import com.foodsaver.app.core.ui.components.status.ApprovalBadge
import com.foodsaver.app.core.ui.components.status.ApprovalState
import com.foodsaver.app.core.ui.components.status.DonationTimeline
import com.foodsaver.app.core.ui.components.status.LiveIndicator
import com.foodsaver.app.core.ui.components.status.StatusChip
import com.foodsaver.app.core.ui.components.status.StatusTone
import com.foodsaver.app.core.ui.components.status.TimelineStep
import com.foodsaver.app.core.ui.components.status.TimelineStepState
import com.foodsaver.app.core.ui.theme.FoodSaverDimensions
import com.foodsaver.app.core.ui.theme.FoodSaverSpacing
import com.foodsaver.app.core.ui.theme.FoodSaverTheme

private val CatalogNavigationItems = listOf(
  BottomNavigationItem("home", "Home", Icons.Rounded.Home),
  BottomNavigationItem("donations", "Donations", Icons.Rounded.Favorite),
  BottomNavigationItem("history", "History", Icons.Rounded.History),
  BottomNavigationItem("profile", "Profile", Icons.Rounded.Person),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DesignSystemScreen(modifier: Modifier = Modifier) {
  var text by remember { mutableStateOf("") }
  var passwordVisible by remember { mutableStateOf(false) }
  var checked by remember { mutableStateOf(true) }
  var selectedRole by remember { mutableStateOf("Hotel Owner") }
  var notificationsEnabled by remember { mutableStateOf(true) }
  var dropdownExpanded by remember { mutableStateOf(false) }
  var selectedFoodType by remember { mutableStateOf("Vegetarian") }
  var selectedNavigation by remember { mutableStateOf("home") }
  var dialog by remember { mutableStateOf<CatalogDialog?>(null) }
  var showGenericSheet by remember { mutableStateOf(false) }
  var showConfirmationSheet by remember { mutableStateOf(false) }
  val genericSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val confirmationSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  Scaffold(
    modifier = modifier
      .fillMaxSize()
      .safeDrawingPadding(),
    topBar = {
      FoodSaverTopAppBar(
        title = "FoodSaver Design System",
        actions = {
          NotificationBadge(count = 3) {
            FoodSaverIconButton(Icons.Rounded.Notifications, "Notifications", {})
          }
        },
      )
    },
    bottomBar = {
      FoodSaverBottomNavigation(
        items = CatalogNavigationItems,
        selectedKey = selectedNavigation,
        onItemSelected = { selectedNavigation = it.key },
      )
    },
  ) { contentPadding ->
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .imePadding(),
      contentPadding = androidx.compose.foundation.layout.PaddingValues(
        start = FoodSaverSpacing.Large,
        top = contentPadding.calculateTopPadding() + FoodSaverSpacing.Large,
        end = FoodSaverSpacing.Large,
        bottom = contentPadding.calculateBottomPadding() + FoodSaverSpacing.Huge,
      ),
      verticalArrangement = Arrangement.spacedBy(FoodSaverSpacing.ExtraLarge),
    ) {
      item { BrandSection() }
      item { TypographySection() }
      item { ColorSection() }
      item { SpacingSection() }
      item {
        CatalogSection("Buttons") {
          PrimaryButton("Primary button", {}, Modifier.fillMaxWidth())
          SecondaryButton("Secondary button", {}, Modifier.fillMaxWidth())
          FoodSaverOutlinedButton("Outlined button", {}, Modifier.fillMaxWidth())
          FoodSaverTextButton("Text button", {})
          DestructiveButton("Destructive button", {}, Modifier.fillMaxWidth())
          FoodSaverIconButton(Icons.Rounded.Favorite, "Favorite", {})
          LoadingButton("Loading button", {}, loading = true, Modifier.fillMaxWidth())
        }
      }
      item {
        CatalogSection("Inputs") {
          FoodSaverTextField(text, { text = it }, "Text field")
          EmailField(text, { text = it })
          PasswordField(text, { text = it }, passwordVisible, { passwordVisible = it })
          PhoneField(text, { text = it })
          SearchField(text, { text = it })
          NumberField(text, { text = it }, "Number field")
          MultiLineField(text, { text = it }, "Multi-line field")
          FoodSaverDropdown(
            label = "Food type",
            selectedValue = selectedFoodType,
            options = listOf("Vegetarian", "Non-vegetarian", "Both"),
            expanded = dropdownExpanded,
            onExpandedChange = { dropdownExpanded = it },
            onOptionSelected = { selectedFoodType = it },
          )
          FoodSaverCheckbox(checked, { checked = it }, "Checkbox")
          RadioCard(selectedRole == "Hotel Owner", { selectedRole = "Hotel Owner" }, "Hotel Owner")
          RadioCard(selectedRole == "NGO", { selectedRole = "NGO" }, "NGO")
          ToggleSwitch(
            notificationsEnabled,
            { notificationsEnabled = it },
            "Toggle switch",
            supportingText = "Receive important updates",
          )
        }
      }
      item {
        CatalogSection("Cards") {
          HotelCard("Green Leaf Hotel", "MG Road", supportingText = "Vegetarian and mixed")
          NgoCard("Serve Hope Foundation", "Meals for 120 people", distance = "2.4 km")
          WorkerCard("Aarav Kumar", "+91 90000 00000", status = "Approved")
          DonationCard("Fresh vegetable meals", "24 servings", "In transit", statusTone = StatusTone.Info)
          FoodRequestCard("Cooked meals", "40 servings", "Needed before 8 PM", status = "Open")
          NotificationCard("Donation accepted", "Serve Hope accepted your offer", "2 min ago", unread = true)
          AssignmentCard("Green Leaf Hotel", "Serve Hope Foundation", "24 meals", distance = "4.1 km")
          MetricCard("Meals shared", "1,248", supportingText = "This month")
        }
      }
      item {
        CatalogSection("Status") {
          Row(horizontalArrangement = Arrangement.spacedBy(FoodSaverSpacing.Small)) {
            StatusChip("Pending", StatusTone.Warning)
            StatusChip("Accepted", StatusTone.Success)
          }
          ApprovalBadge(ApprovalState.Approved)
          DonationTimeline(
            listOf(
              TimelineStep("Accepted", state = TimelineStepState.Completed),
              TimelineStep("Assigned", "Worker notified", TimelineStepState.Current),
              TimelineStep("Delivered", state = TimelineStepState.Upcoming),
            ),
          )
          LiveIndicator()
        }
      }
      item {
        CatalogSection("Dialogs") {
          PrimaryButton("Confirmation dialog", { dialog = CatalogDialog.Confirmation })
          PrimaryButton("Error dialog", { dialog = CatalogDialog.Error })
          PrimaryButton("Success dialog", { dialog = CatalogDialog.Success })
        }
      }
      item {
        CatalogSection("Bottom sheets") {
          FoodSaverOutlinedButton("Generic bottom sheet", { showGenericSheet = true })
          FoodSaverOutlinedButton("Confirmation bottom sheet", { showConfirmationSheet = true })
        }
      }
      item {
        CatalogSection("Loading") {
          CircularLoader()
          SkeletonCard()
          SkeletonList(Modifier.height(FoodSaverDimensions.CatalogListHeight), itemCount = 2)
        }
      }
      item {
        CatalogSection("Empty states") {
          NoDataState("No donations yet", "New donations will appear here.")
          NoInternetState(onRetry = {})
          ErrorState(message = "We could not load this content.", onRetry = {})
          PermissionRequiredState("Location", "Location helps find nearby NGOs.", {})
        }
      }
      item {
        CatalogSection("Common components") {
          SectionHeader("Nearby NGOs", actionLabel = "See all", onAction = {})
          FoodSaverDivider()
          Avatar("Hotel owner avatar", initials = "FS")
          NotificationBadge(12) { Avatar("Notification center", initials = "N") }
        }
      }
    }
  }

  when (dialog) {
    CatalogDialog.Confirmation -> ConfirmationDialog(
      "Confirm donation",
      "Send this offer to Serve Hope?",
      "Confirm",
      onConfirm = { dialog = null },
      onDismiss = { dialog = null },
    )
    CatalogDialog.Error -> ErrorDialog(
      "Could not continue",
      "Check your connection and try again.",
      onDismiss = { dialog = null },
    )
    CatalogDialog.Success -> SuccessDialog(
      "Donation posted",
      "The NGO has been notified.",
      onDismiss = { dialog = null },
    )
    null -> Unit
  }

  if (showGenericSheet) {
    FoodSaverBottomSheet(
      onDismissRequest = { showGenericSheet = false },
      sheetState = genericSheetState,
      contentDescription = "Generic bottom sheet",
    ) {
      CatalogSection("Generic bottom sheet") {
        Text("Any reusable sheet content can be placed here.")
        PrimaryButton("Done", { showGenericSheet = false }, Modifier.fillMaxWidth())
      }
    }
  }

  if (showConfirmationSheet) {
    ConfirmationBottomSheet(
      title = "Cancel donation?",
      message = "This action cannot be undone.",
      confirmLabel = "Confirm",
      onConfirm = { showConfirmationSheet = false },
      onDismiss = { showConfirmationSheet = false },
      sheetState = confirmationSheetState,
    )
  }
}

@Composable
private fun BrandSection() {
  CatalogSection("Brand") {
    Text("FoodSaver", style = MaterialTheme.typography.displaySmall)
    Text("Share Surplus. Serve Hope.", style = MaterialTheme.typography.titleLarge)
  }
}

@Composable
private fun TypographySection() {
  CatalogSection("Typography") {
    Text("Headline large", style = MaterialTheme.typography.headlineLarge)
    Text("Headline medium", style = MaterialTheme.typography.headlineMedium)
    Text("Title large", style = MaterialTheme.typography.titleLarge)
    Text("Body large supports dynamic font scaling.", style = MaterialTheme.typography.bodyLarge)
    Text("Label large", style = MaterialTheme.typography.labelLarge)
  }
}

@Composable
private fun ColorSection() {
  CatalogSection("Colors") {
    ColorSwatch("Emerald primary", MaterialTheme.colorScheme.primary)
    ColorSwatch("Orange secondary", MaterialTheme.colorScheme.secondary)
    ColorSwatch("Indigo NGO accent", FoodSaverTheme.colors.ngoAccent)
    ColorSwatch("Success", FoodSaverTheme.colors.success)
    ColorSwatch("Warning", FoodSaverTheme.colors.warning)
    ColorSwatch("Information", FoodSaverTheme.colors.info)
    ColorSwatch("Error", MaterialTheme.colorScheme.error)
  }
}

@Composable
private fun ColorSwatch(label: String, color: Color) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(FoodSaverSpacing.Medium),
  ) {
    Box(
      Modifier
        .size(FoodSaverDimensions.MinimumTouchTarget)
        .background(color, MaterialTheme.shapes.small),
    )
    Text(label, style = MaterialTheme.typography.bodyLarge)
  }
}

@Composable
private fun SpacingSection() {
  val spacing = listOf(
    "4 dp" to FoodSaverSpacing.ExtraSmall,
    "8 dp" to FoodSaverSpacing.Small,
    "12 dp" to FoodSaverSpacing.Medium,
    "16 dp" to FoodSaverSpacing.Large,
    "24 dp" to FoodSaverSpacing.ExtraLarge,
    "32 dp" to FoodSaverSpacing.Huge,
    "48 dp" to FoodSaverSpacing.Giant,
  )
  CatalogSection("Spacing") {
    spacing.forEach { (label, size) ->
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          Modifier
            .fillMaxWidth(0.25f)
            .height(size)
            .background(MaterialTheme.colorScheme.primary),
        )
        Text(label, modifier = Modifier.padding(start = FoodSaverSpacing.Medium))
      }
    }
  }
}

@Composable
private fun CatalogSection(
  title: String,
  content: @Composable () -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(FoodSaverSpacing.Medium),
  ) {
    SectionHeader(title)
    content()
  }
}

private enum class CatalogDialog { Confirmation, Error, Success }

@Preview(name = "Design system - light", showBackground = true, widthDp = 412, heightDp = 892)
@Composable
private fun DesignSystemLightPreview() {
  FoodSaverTheme(darkTheme = false) { DesignSystemScreen() }
}

@Preview(name = "Design system - dark", showBackground = true, widthDp = 412, heightDp = 892)
@Composable
private fun DesignSystemDarkPreview() {
  FoodSaverTheme(darkTheme = true) { DesignSystemScreen() }
}
