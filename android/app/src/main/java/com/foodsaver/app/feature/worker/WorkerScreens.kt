package com.foodsaver.app.feature.worker

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.foodsaver.app.core.ui.components.buttons.*
import com.foodsaver.app.core.ui.components.cards.*
import com.foodsaver.app.core.ui.components.status.*
import com.foodsaver.app.data.demo.DemoState
import com.foodsaver.app.domain.model.DonationStatus
import com.foodsaver.app.domain.model.WorkerAssignmentStatus
import com.foodsaver.app.feature.demo.*

@Composable
fun WorkerDashboardScreen(onAssignment: (String) -> Unit, onDeliveries: () -> Unit, viewModel: DemoFrontendViewModel = hiltViewModel()) {
  val state by viewModel.state.collectAsStateWithLifecycle()
  val worker = state.users.firstOrNull { it.id == state.currentWorkerId } ?: return MissingEntityScreen("Worker profile is loading")
  val completed = state.donations.count { it.workerId == worker.id && it.status == DonationStatus.Delivered }
  val available = state.donations.filter { it.workerId == worker.id && it.status in setOf(DonationStatus.Assigned, DonationStatus.InTransit) }
  DemoPage("Hello, " + worker.name.substringBefore(' '), "Ready to deliver hope?", headerIcon = Icons.Rounded.DeliveryDining) {
    item { HeroCard("Every delivery matters", "Safely connect surplus food with communities that need it.", icon = Icons.Rounded.Route, actionLabel = "View Deliveries", onAction = onDeliveries) }
    item { MetricRow(listOf(completed.toString() to "Completed", available.size.toString() to "Active")) }
    item { Text("Current assignments", style = MaterialTheme.typography.titleLarge) }
    if (available.isEmpty()) item { HeroCard("No active assignment", "Approved assignments will appear here.", icon = Icons.Rounded.Inventory2) }
    items(available, key = { it.id }) { donation ->
      AssignmentCard("Marina Grand Hotel", state.ngos.firstOrNull { it.id == donation.ngoId }?.name ?: "Partner NGO", donation.quantity, distance = donation.status.label(), onClick = { onAssignment(donation.id) })
    }
  }
}

@Composable
fun AssignmentListScreen(onAssignment: (String) -> Unit, viewModel: DemoFrontendViewModel = hiltViewModel()) {
  val state by viewModel.state.collectAsStateWithLifecycle()
  val donations = state.donations.filter { it.workerId == state.currentWorkerId && it.status != DonationStatus.Delivered }
  DemoPage("My Deliveries", "Assignments from approved hotels", headerIcon = Icons.Rounded.Assignment) {
    if (donations.isEmpty()) item { HeroCard("No assignments", "New delivery work will appear here.", icon = Icons.Rounded.Inventory2) }
    items(donations, key = { it.id }) { donation -> AssignmentCard("Marina Grand Hotel", state.ngos.firstOrNull { it.id == donation.ngoId }?.name ?: "Partner NGO", donation.quantity, distance = donation.status.label(), onClick = { onAssignment(donation.id) }) }
  }
}

@Composable
fun AssignmentDetailsScreen(donationId: String, onPickup: () -> Unit, viewModel: DemoFrontendViewModel = hiltViewModel()) {
  val state by viewModel.state.collectAsStateWithLifecycle()
  val donation = state.donations.firstOrNull { it.id == donationId } ?: return MissingEntityScreen("Assignment unavailable")
  val accepted = donation.assignmentStatus == WorkerAssignmentStatus.Accepted || donationId in state.acceptedAssignments || donation.status == DonationStatus.InTransit
  var declined by remember { mutableStateOf(false) }
  val hotel = state.hotels.firstOrNull { it.id == donation.hotelId }
  val ngo = state.ngos.firstOrNull { it.id == donation.ngoId }
  DemoPage("Assignment Details", donation.status.label(), headerIcon = Icons.Rounded.AssignmentTurnedIn) {
    item { DonationCard(donation.foodDescription, donation.quantity, donation.status.label(), destination = "Helping Hands Chennai", statusTone = donation.status.tone()) }
    item { InfoCard("Pickup", listOf("Hotel" to (hotel?.name ?: "Hotel"), "Address" to (hotel?.address ?: "Unavailable"), "Contact" to (hotel?.phone ?: "Unavailable")), icon = Icons.Rounded.Store) }
    item { InfoCard("Drop-off", listOf("NGO" to (ngo?.name ?: "Partner NGO"), "Address" to (ngo?.address ?: "Unavailable"), "Quantity" to donation.quantity), icon = Icons.Rounded.VolunteerActivism) }
    if (!accepted && donation.status == DonationStatus.Assigned) item { PrimaryButton("Accept Assignment", { viewModel.acceptAssignment(donation.id) }, Modifier.fillMaxWidth()) }
    item { FoodSaverOutlinedButton(if (accepted) "Open Pickup Map" else if (declined) "Assignment Declined" else "Decline Assignment", if (accepted) onPickup else ({ declined = true; viewModel.declineAssignment(donation.id) }), Modifier.fillMaxWidth(), enabled = !declined) }
  }
}

@Composable
fun PickupScreen(donationId: String, onPickedUp: () -> Unit, viewModel: DemoFrontendViewModel = hiltViewModel()) {
  val state by viewModel.state.collectAsStateWithLifecycle()
  val donation = state.donations.firstOrNull { it.id == donationId } ?: return MissingEntityScreen("Assignment unavailable")
  val hotel = state.hotels.firstOrNull { it.id == donation.hotelId } ?: return MissingEntityScreen("Hotel profile is loading")
  val context = LocalContext.current
  val markPickedUp = { viewModel.markPickedUp(donationId, onPickedUp) }
  val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
    if (result.values.any { it }) markPickedUp()
  }
  DemoPage("Pickup", "${hotel.name} — ${hotel.address}", headerIcon = Icons.Rounded.Store) {
    item { DemoMap() }
    item { InfoCard("Pickup checklist", listOf("Food" to donation.foodDescription, "Quantity" to donation.quantity, "Contact" to hotel.phone), icon = Icons.Rounded.FactCheck) }
    item { CallButton(hotel.phone, Modifier.fillMaxWidth()) }
    item { PrimaryButton("Mark as Picked Up", {
      val permitted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED || ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
      if (permitted) markPickedUp() else permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
    }, Modifier.fillMaxWidth()) }
  }
}

@Composable
fun DeliveryConfirmationScreen(donationId: String, onComplete: () -> Unit, viewModel: DemoFrontendViewModel = hiltViewModel()) {
  var sealed by remember { mutableStateOf(false) }; var handed by remember { mutableStateOf(false) }
  DemoPage("Confirm Delivery", "Complete the handover checklist", headerIcon = Icons.Rounded.TaskAlt) {
    item { CheckLine("Food packets match the assignment", sealed) { sealed = it } }
    item { CheckLine("NGO representative received the food", handed) { handed = it } }
    item { PrimaryButton("Confirm Delivery", { viewModel.markDelivered(donationId, onComplete) }, Modifier.fillMaxWidth(), enabled = sealed && handed) }
  }
}






