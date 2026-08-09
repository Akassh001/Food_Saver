package com.foodsaver.app.feature.demo

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.foodsaver.app.core.ui.components.buttons.*
import com.foodsaver.app.core.ui.components.cards.*
import com.foodsaver.app.core.ui.components.inputs.*
import com.foodsaver.app.core.ui.components.maps.FoodSaverRouteMap
import com.foodsaver.app.core.ui.components.status.*
import com.foodsaver.app.core.ui.theme.FoodSaverSpacing
import com.foodsaver.app.data.demo.*
import com.foodsaver.app.domain.model.*

@Composable
fun DonationListScreen(
  title: String,
  role: UserRole,
  onDonation: (String) -> Unit,
  viewModel: DemoFrontendViewModel = hiltViewModel(),
) {
  val state by viewModel.state.collectAsStateWithLifecycle()
  var selected by rememberSaveable { mutableStateOf("All") }
  var query by rememberSaveable { mutableStateOf("") }
  val tabs = listOf("All", "Active", "Completed", "Cancelled")
  val filtered = state.donations.filter {
    val tabMatch = when (selected) {
      "Active" -> it.status !in setOf(DonationStatus.Delivered, DonationStatus.Cancelled)
      "Completed" -> it.status == DonationStatus.Delivered
      "Cancelled" -> it.status == DonationStatus.Cancelled
      else -> true
    }
    tabMatch && (it.foodDescription.contains(query, true) || it.quantity.contains(query, true))
  }
  DemoPage(title, filtered.size.toString() + " donations", headerIcon = Icons.Rounded.Inventory2) {
    item { SearchField(query, { query = it }, placeholder = "Search donations") }
    item {
      ScrollableTabRow(selectedTabIndex = tabs.indexOf(selected), edgePadding = 0.dp) {
        tabs.forEach { tab -> Tab(selected == tab, { selected = tab }, text = { Text(tab) }) }
      }
    }
    if (filtered.isEmpty()) item { HeroCard("No donations here", "New donation activity will appear in this list.", icon = Icons.Rounded.Inventory2) }
    items(filtered, key = { it.id }) { donation ->
      val destination = when (role) {
        UserRole.HotelOwner -> state.ngos.firstOrNull { it.id == donation.ngoId }?.name
        UserRole.Ngo -> state.hotels.firstOrNull { it.id == donation.hotelId }?.name
        UserRole.DeliveryWorker -> state.ngos.firstOrNull { it.id == donation.ngoId }?.name
        UserRole.Unknown -> null
      }
      DonationCard(donation.foodDescription, donation.quantity, donation.status.label(), destination = destination, statusTone = donation.status.tone(), onClick = { onDonation(donation.id) })
    }
  }
}

@Composable
fun TrackingScreen(
  donationId: String,
  role: UserRole,
  onDelivered: (() -> Unit)? = null,
  viewModel: DemoFrontendViewModel = hiltViewModel(),
) {
  val state by viewModel.state.collectAsStateWithLifecycle()
  val donation = state.donations.firstOrNull { it.id == donationId }
  if (donation == null) return MissingEntityScreen("Delivery not found")
  val worker = state.users.firstOrNull { it.id == donation.workerId } ?: state.users.firstOrNull { it.id == state.currentWorkerId } ?: return MissingEntityScreen("Worker profile is loading")
  val hotel = state.hotels.firstOrNull { it.id == donation.hotelId } ?: return MissingEntityScreen("Hotel profile is loading")
  val ngo = state.ngos.firstOrNull { it.id == donation.ngoId } ?: return MissingEntityScreen("NGO profile is loading")
  val trackedLocations by viewModel.trackedLocations.collectAsStateWithLifecycle()
  LaunchedEffect(donationId) { viewModel.observeLocation(donationId) }
  val liveLocation = trackedLocations[donationId]
  var progress by remember { mutableFloatStateOf(if (donation.status == DonationStatus.Delivered) 1f else .56f) }
  LaunchedEffect(donation.status) {
    if (donation.status == DonationStatus.InTransit) repeat(4) {
      kotlinx.coroutines.delay(900)
      progress = (progress + .07f).coerceAtMost(.84f)
    }
  }
  val remaining = (4.8f * (1f - progress)).coerceAtLeast(0f)
  DemoPage("Live Delivery", if (donation.status == DonationStatus.Delivered) "Arrived safely" else "On the way - approx. 12 min", headerIcon = Icons.Rounded.Route) {
    item {
      Row(verticalAlignment = Alignment.CenterVertically) {
        LiveIndicator(label = if (donation.status == DonationStatus.Delivered) "Delivery completed" else if (viewModel.isDemoMode) "Location simulation" else "Live location")
        Spacer(Modifier.weight(1f))
        StatusChip(donation.status.label(), donation.status.tone())
      }
    }
    item {
      if (viewModel.isDemoMode) DemoMap(showWorker = true, progress = progress)
      else FoodSaverRouteMap(hotel.latitude, hotel.longitude, ngo.latitude, ngo.longitude, liveLocation?.latitude, liveLocation?.longitude)
    }
    item { InfoCard("Journey", listOf("Pickup" to hotel.name, "Destination" to ngo.name, if (viewModel.isDemoMode) "Distance remaining" to String.format("%.1f km", remaining) else "Location status" to if (liveLocation == null) "Waiting for worker location" else "Live", "Last updated" to (liveLocation?.updatedAt ?: "Not available")), icon = Icons.Rounded.Directions) }
    item { WorkerCard(worker.name, worker.phone, status = "Assigned driver") }
    item { CallButton(worker.phone, Modifier.fillMaxWidth()) }
    item { DonationProgress(donation) }
    if (role == UserRole.DeliveryWorker && donation.status == DonationStatus.InTransit) {
      item {
        PrimaryButton("Mark as Delivered", {
          viewModel.markDelivered(donation.id) { onDelivered?.invoke() }
        }, Modifier.fillMaxWidth())
      }
    }
  }
}

@Composable
fun CompletionScreen(title: String, message: String, onHome: () -> Unit, onHistory: () -> Unit) {
  DemoPage(title, "Share Surplus. Serve Hope.", headerIcon = Icons.Rounded.CheckCircle) {
    item { HeroCard(title, message, icon = Icons.Rounded.CheckCircle) }
    item { PrimaryButton("Return Home", onHome, Modifier.fillMaxWidth()) }
    item { FoodSaverOutlinedButton("View History", onHistory, Modifier.fillMaxWidth()) }
  }
}

@Composable
fun ProfileScreen(
  role: UserRole,
  onSettings: () -> Unit,
  onEdit: () -> Unit,
  onLogout: () -> Unit,
  viewModel: DemoFrontendViewModel = hiltViewModel(),
) {
  val state by viewModel.state.collectAsStateWithLifecycle()
  val user = state.users.firstOrNull { it.id == state.currentUserId } ?: return MissingEntityScreen("Profile is loading")
  val hotel = when (role) {
    UserRole.HotelOwner -> state.hotels.firstOrNull { it.ownerId == user.id }
    UserRole.DeliveryWorker -> state.workerLinks.firstOrNull { it.workerId == user.id }?.let { link -> state.hotels.firstOrNull { it.id == link.hotelId } }
    else -> null
  }
  val ngo = state.ngos.firstOrNull { it.userId == user.id }
  val org = ngo?.name ?: hotel?.name ?: "FoodSaver"
  val address = ngo?.address ?: hotel?.address ?: "Not available"
  DemoPage(user.name, org, headerIcon = Icons.Rounded.AccountCircle) {
    item {
      HeroCard(org, when (role) {
        UserRole.HotelOwner -> hotel?.description.orEmpty()
        UserRole.DeliveryWorker -> "${state.workerLinks.firstOrNull { it.workerId == user.id }?.status?.name ?: "Unlinked"} delivery worker"
        UserRole.Ngo -> ngo?.description.orEmpty()
        UserRole.Unknown -> ""
      }, icon = Icons.Rounded.AccountCircle)
    }
    item { InfoCard("Contact", listOf("Email" to user.email, "Phone" to user.phone, "Address" to address)) }
    item { FoodSaverOutlinedButton("Edit Profile", onEdit, Modifier.fillMaxWidth(), leadingIcon = Icons.Rounded.Edit) }
    item { FoodSaverOutlinedButton("Settings", onSettings, Modifier.fillMaxWidth(), leadingIcon = Icons.Rounded.Settings) }
    item { DestructiveButton("Logout", { viewModel.logout(); onLogout() }, Modifier.fillMaxWidth()) }
  }
}

@Composable
fun EditProfileScreen(viewModel: DemoFrontendViewModel = hiltViewModel()) {
  val state by viewModel.state.collectAsStateWithLifecycle()
  val user = state.users.firstOrNull { it.id == state.currentUserId } ?: return MissingEntityScreen("Profile is loading")
  var name by rememberSaveable(user.id) { mutableStateOf(user.name) }
  var phone by rememberSaveable(user.id) { mutableStateOf(user.phone) }
  DemoPage("Edit Profile", "Update your contact information.", headerIcon = Icons.Rounded.Edit) {
    item { FoodSaverTextField(name, { name = it }, "Name") }
    item { PhoneField(phone, { phone = it }) }
    item { InfoCard("Organisation details", listOf("Food preference" to "Both", "Capacity" to "150 portions", "Location" to "Chennai")) }
    item { PrimaryButton("Save Changes", { viewModel.updateProfile(name, phone) }, Modifier.fillMaxWidth()) }
  }
}

@Composable
fun SettingsScreen(onLogout: () -> Unit, viewModel: DemoFrontendViewModel = hiltViewModel()) {
  val state by viewModel.state.collectAsStateWithLifecycle()
  var notifications by rememberSaveable { mutableStateOf(true) }
  DemoPage("Settings", "Preferences, privacy and demonstration tools", headerIcon = Icons.Rounded.Settings) {
    item {
      Card {
        Row(Modifier.fillMaxWidth().padding(FoodSaverSpacing.Large), verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Rounded.Notifications, null)
          Spacer(Modifier.width(FoodSaverSpacing.Medium))
          Column(Modifier.weight(1f)) {
            Text("Notifications", style = MaterialTheme.typography.titleMedium)
            Text("Donation and delivery updates", style = MaterialTheme.typography.bodySmall)
          }
          Switch(notifications, { notifications = it })
        }
      }
    }
    item { InfoCard("Privacy and location", listOf("Location permission" to "Demo simulation", "Background tracking" to "Only during active delivery", "Session storage" to "Supabase SDK / in-memory demo"), icon = Icons.Rounded.PrivacyTip) }
    item { InfoCard("About FoodSaver", listOf("Version" to "1.0.0-demo", "Platform" to "Native Android", "Support" to "support@foodsaver.demo"), icon = Icons.Rounded.Info) }
    if (viewModel.isDemoMode) item { DemoPersonaSwitcher(state.persona, viewModel::switchPersona, viewModel::resetDemo) }
    item { DestructiveButton("Logout", { viewModel.logout(); onLogout() }, Modifier.fillMaxWidth()) }
  }
}

@Composable
fun NotificationsScreen(onDonation: (String) -> Unit, viewModel: DemoFrontendViewModel = hiltViewModel()) {
  val state by viewModel.state.collectAsStateWithLifecycle()
  val unread = state.notifications.count { !it.isRead }
  DemoPage("Notifications", unread.toString() + " unread updates", headerIcon = Icons.Rounded.Notifications) {
    item { FoodSaverOutlinedButton("Mark All as Read", viewModel::markAllNotificationsRead, Modifier.fillMaxWidth()) }
    if (state.notifications.isEmpty()) item { HeroCard("No notifications", "Important donation updates will appear here.", icon = Icons.Rounded.NotificationsOff) }
    items(state.notifications, key = { it.id }) { note ->
      NotificationCard(note.title, note.message, note.timeLabel, unread = !note.isRead, onClick = {
        viewModel.markNotificationRead(note.id)
        note.donationId?.let(onDonation)
      })
    }
  }
}

@Composable
fun SimpleInfoScreen(title: String, kind: String) {
  var issue by rememberSaveable { mutableStateOf("") }
  var saved by rememberSaveable { mutableStateOf(false) }
  DemoPage(title, "FoodSaver support and information", headerIcon = if (kind == "help") Icons.Rounded.Help else Icons.Rounded.Info) {
    item {
      HeroCard(
        if (kind == "help") "How can we help?" else "Share Surplus. Serve Hope.",
        if (kind == "help") "Find answers about donations, approvals, delivery tracking and account access." else "FoodSaver connects hotels, delivery workers and NGOs to redirect safe surplus food.",
        icon = if (kind == "help") Icons.Rounded.SupportAgent else Icons.Rounded.VolunteerActivism,
      )
    }
    if (kind == "help") {
      item { InfoCard("Common questions", listOf("How do donations work?" to "Offer - accept - assign - deliver", "When is location shared?" to "Only during active delivery", "Need support?" to "support@foodsaver.demo")) }
      item { MultiLineField(issue, { issue = it; saved = false }, "Report issue (demo UI only)", minLines = 3) }
      item { FoodSaverOutlinedButton(if (saved) "Draft Saved" else "Save Support Draft", { saved = true }, Modifier.fillMaxWidth(), enabled = issue.isNotBlank() && !saved) }
    } else {
      item { InfoCard("Application", listOf("Version" to "1.0.0-demo", "Built with" to "Kotlin and Jetpack Compose", "Backend" to "Supabase", "Notifications" to "Firebase Cloud Messaging")) }
    }
  }
}

@Composable
fun CallButton(phone: String, modifier: Modifier = Modifier) {
  val context = LocalContext.current
  FoodSaverOutlinedButton("Call", {
    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + Uri.encode(phone))))
  }, modifier, leadingIcon = Icons.Rounded.Phone)
}

@Composable
fun CheckLine(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
  Row(Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp), verticalAlignment = Alignment.CenterVertically) {
    Checkbox(checked, onChange)
    Text(label, Modifier.weight(1f))
  }
}

@Composable
fun MissingEntityScreen(title: String) {
  DemoPage(title, "The requested item is unavailable.", headerIcon = Icons.Rounded.Error) {
    item { HeroCard(title, "Return to the previous screen and choose an available item.", icon = Icons.Rounded.ErrorOutline) }
  }
}

fun FoodType.displayName(): String = when (this) {
  FoodType.Veg -> "Vegetarian"
  FoodType.NonVeg -> "Non-vegetarian"
  FoodType.Both -> "Both"
}





