package com.foodsaver.app.feature.ngo

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.foodsaver.app.core.ui.components.buttons.*
import com.foodsaver.app.core.ui.components.cards.*
import com.foodsaver.app.core.ui.components.inputs.*
import com.foodsaver.app.data.demo.DemoState
import com.foodsaver.app.domain.model.DonationStatus
import com.foodsaver.app.feature.demo.*

@Composable fun NgoDashboardScreen(onPostRequest: () -> Unit, onOffers: () -> Unit, onDonation: (String) -> Unit, viewModel: DemoFrontendViewModel = hiltViewModel()) {
  val state by viewModel.state.collectAsStateWithLifecycle(); val donations = state.donations.filter { it.ngoId == state.currentNgoId }; val pending = donations.filter { it.status !in setOf(DonationStatus.Delivered, DonationStatus.Cancelled) }; val received = donations.count { it.status == DonationStatus.Delivered }; val partners = donations.filter { it.status == DonationStatus.Delivered }.map { it.hotelId }.distinct().size; val ngo = state.ngos.firstOrNull { it.id == state.currentNgoId }; val user = state.users.firstOrNull { it.id == state.currentUserId }
  DemoPage(ngo?.name ?: "NGO dashboard", "Good evening, ${user?.name?.substringBefore(' ') ?: "partner"}", headerIcon = Icons.Rounded.VolunteerActivism) {
    item { HeroCard("Meals for the community", "Post a need or review nearby hotel donations.", icon = Icons.Rounded.Restaurant, actionLabel = "Post Food Request", onAction = onPostRequest) }
    item { MetricRow(listOf(received.toString() to "Donations received", partners.toString() to "Hotel partners", pending.size.toString() to "Active")) }
    item { FoodSaverOutlinedButton("Review Donation Offers", onOffers, Modifier.fillMaxWidth(), leadingIcon = Icons.Rounded.Inbox) }
    items(pending, key = { it.id }) { d -> DonationCard(d.foodDescription, d.quantity, d.status.label(), destination = state.hotels.firstOrNull { it.id == d.hotelId }?.name ?: "Hotel", statusTone = d.status.tone(), onClick = { onDonation(d.id) }) }
  }
}

@Composable fun RequestListScreen(onPost: () -> Unit, onRequest: (String) -> Unit, viewModel: DemoFrontendViewModel = hiltViewModel()) {
  val state by viewModel.state.collectAsStateWithLifecycle()
  DemoPage("Food Requests", "Tell hotel partners what your community needs", headerIcon = Icons.Rounded.Campaign) {
    item { PrimaryButton("Post Food Request", onPost, Modifier.fillMaxWidth(), leadingIcon = Icons.Rounded.Add) }
    if (state.requests.isEmpty()) item { HeroCard("No requests yet", "Create a request to notify nearby hotels.", icon = Icons.Rounded.PostAdd) }
    items(state.requests, key = { it.id }) { r -> FoodRequestCard("Community food", r.quantity, r.description, status = r.status.name.lowercase().replaceFirstChar { it.uppercase() }, onClick = { onRequest(r.id) }) }
  }
}

@Composable fun PostRequestScreen(onCreated: (String) -> Unit, viewModel: DemoFrontendViewModel = hiltViewModel()) {
  var quantity by rememberSaveable { mutableStateOf("") }; var description by rememberSaveable { mutableStateOf("") }; var people by rememberSaveable { mutableStateOf("") }; var submitted by rememberSaveable { mutableStateOf(false) }
  LaunchedEffect(Unit) { viewModel.events.collect { if (it is DemoUiEvent.RequestCreated) onCreated(it.requestId) } }
  DemoPage("Post Food Request", "Share a clear community need", headerIcon = Icons.Rounded.PostAdd) {
    item { NumberField(quantity, { quantity = it }, "Quantity", errorMessage = if (submitted && quantity.isBlank()) "Required" else null) }
    item { MultiLineField(description, { description = it }, "Description", errorMessage = if (submitted && description.isBlank()) "Required" else null) }
    item { NumberField(people, { people = it }, "People to serve") }; item { DemoMap(showWorker = false) }
    item { PrimaryButton("Publish Request", { submitted = true; if (quantity.isNotBlank() && description.isNotBlank()) viewModel.postRequest(quantity, description, people) }, Modifier.fillMaxWidth()) }
  }
}

@Composable fun RequestDetailsScreen(requestId: String, editing: Boolean = false, viewModel: DemoFrontendViewModel = hiltViewModel()) {
  val state by viewModel.state.collectAsStateWithLifecycle(); val r = state.requests.firstOrNull { it.id == requestId } ?: return MissingEntityScreen("Request unavailable"); var description by rememberSaveable { mutableStateOf(r.description) }; var saved by remember { mutableStateOf(false) }
  DemoPage(if (editing) "Edit Request" else "Current Request", r.status.name, headerIcon = Icons.Rounded.Restaurant) {
    if (editing) item { MultiLineField(description, { description = it }, "Description") }; item { FoodRequestCard(r.foodType.displayName(), r.quantity, description, status = r.status.name) }
    item { InfoCard("Request details", listOf("Food type" to r.foodType.displayName(), "Location" to "Royapettah, Chennai", "Published" to "Today, 4:30 PM"), icon = Icons.Rounded.Info) }
    if (editing) item { PrimaryButton(if (saved) "Changes Saved" else "Save Changes", { saved = true }, Modifier.fillMaxWidth(), enabled = !saved) }
  }
}

@Composable fun OffersScreen(onOffer: (String) -> Unit, acceptedOnly: Boolean = false, viewModel: DemoFrontendViewModel = hiltViewModel()) {
  val state by viewModel.state.collectAsStateWithLifecycle(); val statuses = if (acceptedOnly) setOf(DonationStatus.Accepted, DonationStatus.Assigned, DonationStatus.InTransit, DonationStatus.Delivered) else setOf(DonationStatus.Pending); val offers = state.donations.filter { it.ngoId == state.currentNgoId && it.status in statuses }
  DemoPage(if (acceptedOnly) "Accepted Donations" else "Donation Offers", "From trusted hotel partners", headerIcon = Icons.Rounded.Inbox) {
    if (offers.isEmpty()) item { HeroCard("Nothing here yet", if (acceptedOnly) "Accepted donations will appear here." else "New hotel offers will appear here.", icon = Icons.Rounded.Inventory2) }
    items(offers, key = { it.id }) { d -> DonationCard(d.foodDescription, d.quantity, d.status.label(), destination = state.hotels.firstOrNull { it.id == d.hotelId }?.name ?: "Hotel", statusTone = d.status.tone(), onClick = { onOffer(d.id) }) }
  }
}

@Composable fun OfferDetailsScreen(donationId: String, onTracking: () -> Unit, onConfirm: () -> Unit, viewModel: DemoFrontendViewModel = hiltViewModel()) {
  val state by viewModel.state.collectAsStateWithLifecycle(); val d = state.donations.firstOrNull { it.id == donationId } ?: return MissingEntityScreen("Offer unavailable"); var declined by remember { mutableStateOf(false) }; val hotel = state.hotels.firstOrNull { it.id == d.hotelId }
  DemoPage("Donation Offer", d.status.label(), headerIcon = Icons.Rounded.VolunteerActivism) {
    item { DonationCard(d.foodDescription, d.quantity, d.status.label(), destination = state.hotels.firstOrNull { it.id == d.hotelId }?.name ?: "Hotel", statusTone = d.status.tone()) }; item { InfoCard("Hotel", listOf("Name" to (hotel?.name ?: "Hotel"), "Address" to (hotel?.address ?: "Unavailable"), "Pickup" to "Ready now"), icon = Icons.Rounded.Business) }
    when (d.status) {
      DonationStatus.Pending -> { item { PrimaryButton("Accept Donation", { viewModel.transitionDonation(d.id, DonationStatus.Accepted, successMessage = "Donation accepted") }, Modifier.fillMaxWidth()) }; item { FoodSaverOutlinedButton(if (declined) "Offer Declined" else "Decline", { declined = true; viewModel.transitionDonation(d.id, DonationStatus.Cancelled, successMessage = "Donation declined") }, Modifier.fillMaxWidth(), enabled = !declined) } }
      DonationStatus.Accepted, DonationStatus.Assigned, DonationStatus.InTransit -> item { PrimaryButton("Track Delivery", onTracking, Modifier.fillMaxWidth()) }
      DonationStatus.Delivered -> item { PrimaryButton(if (d.receiptConfirmedAt != null || d.id in state.receiptConfirmed) "Receipt Confirmed" else "Confirm Receipt", onConfirm, Modifier.fillMaxWidth(), enabled = d.receiptConfirmedAt == null && d.id !in state.receiptConfirmed) }
      else -> Unit
    }
  }
}

@Composable fun ConfirmReceiptScreen(donationId: String, onComplete: () -> Unit, viewModel: DemoFrontendViewModel = hiltViewModel()) {
  var packets by remember { mutableStateOf(false) }; var safe by remember { mutableStateOf(false) }
  DemoPage("Confirm Receipt", "Verify the donation handover", headerIcon = Icons.Rounded.FactCheck) {
    item { CheckLine("All food packets were received", packets) { packets = it } }; item { CheckLine("Packaging is safe and intact", safe) { safe = it } }
    item { PrimaryButton("Confirm Receipt", { viewModel.confirmReceipt(donationId, onComplete) }, Modifier.fillMaxWidth(), enabled = packets && safe) }
  }
}




