package com.foodsaver.app.feature.hotel

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.foodsaver.app.core.ui.components.buttons.*
import com.foodsaver.app.core.ui.components.cards.*
import com.foodsaver.app.core.ui.components.inputs.*
import com.foodsaver.app.core.ui.components.status.*
import com.foodsaver.app.core.ui.theme.FoodSaverSpacing
import com.foodsaver.app.data.demo.DemoState
import com.foodsaver.app.domain.model.*
import com.foodsaver.app.feature.demo.*

@Composable
fun HotelDashboardScreen(
  onDonate: () -> Unit,
  onNgos: () -> Unit,
  onDonation: (String) -> Unit,
  viewModel: DemoFrontendViewModel = hiltViewModel(),
) {
  val state by viewModel.state.collectAsStateWithLifecycle()
  val owner = state.users.firstOrNull { it.id == state.currentUserId }
  if (owner == null) return MissingEntityScreen("Hotel profile is loading")
  val completedDonations = state.donations.filter { it.status == DonationStatus.Delivered }
  val completed = completedDonations.size
  val supportedNgos = completedDonations.map { it.ngoId }.distinct().size
  val hotel = state.hotels.firstOrNull { it.ownerId == owner.id }
  val active = state.donations.firstOrNull { it.status !in setOf(DonationStatus.Delivered, DonationStatus.Cancelled) }
  DemoPage("Good evening, " + owner.name.substringBefore(' '), hotel?.name ?: "Hotel dashboard", headerIcon = Icons.Rounded.Dashboard) {
    item { HeroCard("Share food. Create impact.", "Your surplus can support a community meal today.", actionLabel = "Donate Food Now", onAction = onDonate) }
    item { MetricRow(listOf(completed.toString() to "Completed", state.donations.count { it.status !in setOf(DonationStatus.Delivered, DonationStatus.Cancelled) }.toString() to "Active", supportedNgos.toString() to "NGOs supported")) }
    active?.let { donation ->
      item {
        Text("Active donation", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        DonationCard(donation.foodDescription, donation.quantity, donation.status.label(), destination = state.ngos.firstOrNull { it.id == donation.ngoId }?.name, statusTone = donation.status.tone(), onClick = { onDonation(donation.id) })
      }
    }
    item {
      Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text("Nearby NGOs", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        FoodSaverTextButton("View All", onNgos)
      }
    }
    items(state.ngos.take(2), key = { it.id }) { ngo ->
      NgoCard(ngo.name, ngo.description.orEmpty(), distance = "Nearby", onClick = onNgos)
    }
    item { Text("Recent activity", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
    items(state.notifications.take(3), key = { it.id }) { note -> NotificationCard(note.title, note.message, note.timeLabel, unread = !note.isRead) }
  }
}

@Composable
fun NearbyNgosScreen(
  onNgo: (String) -> Unit,
  onToggle: () -> Unit,
  mapOnly: Boolean = false,
  viewModel: DemoFrontendViewModel = hiltViewModel(),
) {
  val state by viewModel.state.collectAsStateWithLifecycle()
  var query by rememberSaveable { mutableStateOf("") }
  var radius by rememberSaveable { mutableIntStateOf(10) }
  val filtered = state.ngos.filter { it.name.contains(query, true) || it.address.contains(query, true) }
  DemoPage(if (mapOnly) "Nearby NGOs Map" else "Nearby NGOs", radius.toString() + " km around Marina Grand Hotel", headerIcon = Icons.Rounded.Map) {
    item { SearchField(query, { query = it }, placeholder = "Search NGOs or areas") }
    item {
      Row(horizontalArrangement = Arrangement.spacedBy(FoodSaverSpacing.Small)) {
        FilterChip(radius == 5, { radius = 5 }, { Text("5 km") })
        FilterChip(radius == 10, { radius = 10 }, { Text("10 km") })
        FilterChip(radius == 20, { radius = 20 }, { Text("20 km") })
      }
    }
    item { FoodSaverOutlinedButton(if (mapOnly) "Show List" else "Show Map", onToggle, Modifier.fillMaxWidth(), leadingIcon = if (mapOnly) Icons.Rounded.List else Icons.Rounded.Map) }
    if (mapOnly) item { DemoMap(showWorker = false) }
    if (filtered.isEmpty()) item { HeroCard("No NGOs found", "Try another search or increase the radius.", icon = Icons.Rounded.SearchOff) }
    items(filtered, key = { it.id }) { ngo ->
      val distance = 2.4 + filtered.indexOf(ngo) * 1.8
      NgoCard(ngo.name, ngo.address + " - " + ngo.foodTypeNeeded.displayName() + " - " + ngo.peopleServed + " people", distance = if (viewModel.isDemoMode) distance.toString() + " km - Open" else "Within selected radius", onClick = { onNgo(ngo.id) })
    }
  }
}

@Composable
fun NgoDetailsScreen(ngoId: String, onDonate: () -> Unit, viewModel: DemoFrontendViewModel = hiltViewModel()) {
  val state by viewModel.state.collectAsStateWithLifecycle()
  val ngo = state.ngos.firstOrNull { it.id == ngoId }
  if (ngo == null) return MissingEntityScreen("NGO unavailable")
  DemoPage(ngo.name, if (viewModel.isDemoMode) "2.4 km away - Open now" else ngo.address, headerIcon = Icons.Rounded.VolunteerActivism) {
    item { HeroCard(ngo.name, ngo.description.orEmpty(), icon = Icons.Rounded.Groups) }
    item { InfoCard("Organisation details", listOf("Address" to ngo.address, "Food needed" to ngo.foodTypeNeeded.displayName(), "People served" to (ngo.peopleServed.toString() + " daily"), "Hours" to ngo.operatingHours)) }
    item { DemoMap(showWorker = false) }
    state.requests.firstOrNull { it.ngoId == ngo.id && it.status == NgoRequestStatus.Open }?.let {
      item { FoodRequestCard(it.foodType.displayName(), it.quantity, it.description, status = "Open") }
    }
    item {
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(FoodSaverSpacing.Small)) {
        CallButton(ngo.phone, Modifier.weight(1f))
        PrimaryButton("Offer Food", onDonate, Modifier.weight(1f), leadingIcon = Icons.Rounded.Favorite)
      }
    }
  }
}

@Composable
fun CreateDonationScreen(
  ngoId: String,
  onCreated: (String) -> Unit,
  viewModel: DemoFrontendViewModel = hiltViewModel(),
) {
  val state by viewModel.state.collectAsStateWithLifecycle()
  val ngo = state.ngos.firstOrNull { it.id == ngoId } ?: state.ngos.first()
  var food by rememberSaveable { mutableStateOf("") }
  var quantity by rememberSaveable { mutableStateOf("") }
  var portions by rememberSaveable { mutableStateOf("25") }
  var notes by rememberSaveable { mutableStateOf("") }
  var safe by rememberSaveable { mutableStateOf(false) }
  var packed by rememberSaveable { mutableStateOf(false) }
  var submitted by rememberSaveable { mutableStateOf(false) }
  LaunchedEffect(Unit) { viewModel.events.collect { if (it is DemoUiEvent.DonationCreated) onCreated(it.donationId) } }
  DemoPage("Create Donation", "Offer food to " + ngo.name, headerIcon = Icons.Rounded.Restaurant) {
    item { NgoCard(ngo.name, ngo.address, distance = "2.4 km") }
    item { MultiLineField(food, { food = it }, "Food description", errorMessage = if (submitted && food.isBlank()) "Describe the food" else null) }
    item { FoodSaverTextField(quantity, { quantity = it }, "Quantity", placeholder = "25 food packets", errorMessage = if (submitted && quantity.isBlank()) "Enter a quantity" else null) }
    item { NumberField(portions, { portions = it.filter(Char::isDigit) }, "Approximate portions") }
    item { InfoCard("Pickup details", listOf("Food type" to "Both", "Prepared" to "Today, 7:00 PM", "Preferred pickup" to "Within 30 minutes")) }
    item { MultiLineField(notes, { notes = it }, "Notes (optional)", minLines = 3) }
    item {
      CheckLine("Food was prepared and stored safely", safe) { safe = it }
      CheckLine("Food is packed for transport", packed) { packed = it }
    }
    item {
      PrimaryButton("Review and Send Donation", {
        submitted = true
        if (food.isNotBlank() && quantity.isNotBlank() && safe && packed) viewModel.createDonation(ngo.id, food, quantity)
      }, Modifier.fillMaxWidth())
    }
  }
}

@Composable
fun HotelDonationDetailsScreen(
  donationId: String,
  onAssign: () -> Unit,
  onTrack: () -> Unit,
  viewModel: DemoFrontendViewModel = hiltViewModel(),
) {
  val state by viewModel.state.collectAsStateWithLifecycle()
  val donation = state.donations.firstOrNull { it.id == donationId }
  if (donation == null) return MissingEntityScreen("Donation not found")
  val ngo = state.ngos.firstOrNull { it.id == donation.ngoId }
  val worker = state.users.firstOrNull { it.id == donation.workerId }
  DemoPage("Donation " + donation.id.take(8).uppercase(), ngo?.name ?: "Donation details", headerIcon = Icons.Rounded.Inventory2) {
    item { StatusChip(donation.status.label(), donation.status.tone()) }
    item { InfoCard("Food information", listOf("Food" to donation.foodDescription, "Quantity" to donation.quantity, "Prepared" to "Today, 7:00 PM", "Pickup" to "Within 30 minutes"), icon = Icons.Rounded.Restaurant) }
    ngo?.let { item { NgoCard(it.name, it.address, distance = "2.4 km") } }
    worker?.let { item { WorkerCard(it.name, it.phone, status = "Assigned") } }
    item { DonationProgress(donation) }
    item {
      when (donation.status) {
        DonationStatus.Pending -> DestructiveButton("Cancel Donation", { viewModel.transitionDonation(donation.id, DonationStatus.Cancelled, successMessage = "Donation cancelled") }, Modifier.fillMaxWidth())
        DonationStatus.Accepted -> PrimaryButton("Assign Worker", onAssign, Modifier.fillMaxWidth())
        DonationStatus.Assigned -> InfoCard("Worker notified", listOf("Worker" to (worker?.name ?: "Assigned worker"), "Status" to "Awaiting pickup"), actionLabel = "View Assignment", onAction = onTrack)
        DonationStatus.InTransit -> PrimaryButton("Track Live Delivery", onTrack, Modifier.fillMaxWidth(), leadingIcon = Icons.Rounded.LocationOn)
        DonationStatus.Delivered -> HeroCard("Delivery complete", if (donation.receiptConfirmedAt != null || donation.id in state.receiptConfirmed) "Food received and confirmed by the NGO." else "Food delivered. NGO confirmation is pending.", icon = Icons.Rounded.CheckCircle)
        DonationStatus.Cancelled -> HeroCard("Donation cancelled", "No further action is required.", icon = Icons.Rounded.Cancel)
      }
    }
  }
}

@Composable
fun AssignWorkerScreen(donationId: String, onAssigned: () -> Unit, viewModel: DemoFrontendViewModel = hiltViewModel()) {
  val state by viewModel.state.collectAsStateWithLifecycle()
  val worker = state.workerLinks.firstOrNull { it.status == WorkerHotelStatus.Approved }?.let { link -> state.users.firstOrNull { it.id == link.workerId } }
    ?: return MissingEntityScreen("No approved workers")
  var selected by rememberSaveable { mutableStateOf<String?>(null) }
  DemoPage("Assign Worker", "Choose an approved worker for this donation.", headerIcon = Icons.Rounded.PersonPinCircle) {
    item {
      val donation = state.donations.firstOrNull { it.id == donationId }
      DonationCard(donation?.foodDescription ?: "Food donation", donation?.quantity ?: "25 packets", "Accepted", statusTone = StatusTone.Success)
    }
    item {
      Card(onClick = { selected = worker.id }, colors = CardDefaults.cardColors(containerColor = if (selected == worker.id) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(FoodSaverSpacing.Large)) {
          val completedByWorker = state.donations.count { it.workerId == worker.id && it.status == DonationStatus.Delivered }
          WorkerCard(worker.name, worker.phone, status = "Available Ã¢â‚¬â€ $completedByWorker completed")
          RadioButton(selected == worker.id, { selected = worker.id })
        }
      }
    }
    item {
      PrimaryButton("Assign ${worker.name}", {
        selected?.let {
          viewModel.transitionDonation(donationId, DonationStatus.Assigned, it, "Worker assigned", onAssigned)
        }
      }, Modifier.fillMaxWidth(), enabled = selected != null)
    }
  }
}

@Composable
fun StaffScreen(pendingOnly: Boolean, onWorker: (String) -> Unit, onPending: (() -> Unit)? = null, viewModel: DemoFrontendViewModel = hiltViewModel()) {
  val state by viewModel.state.collectAsStateWithLifecycle()
  val links = state.workerLinks.filter { if (pendingOnly) it.status == WorkerHotelStatus.Pending else it.status == WorkerHotelStatus.Approved }
  DemoPage(if (pendingOnly) "Pending Requests" else "Staff Management", if (pendingOnly) "Review worker join requests" else "Approved delivery team", headerIcon = Icons.Rounded.Groups) {
    item {
      Row(horizontalArrangement = Arrangement.spacedBy(FoodSaverSpacing.Small)) {
        StatusChip(state.workerLinks.count { it.status == WorkerHotelStatus.Approved }.toString() + " Approved", StatusTone.Success)
        StatusChip(state.workerLinks.count { it.status == WorkerHotelStatus.Pending }.toString() + " Pending", StatusTone.Warning)
      }
    }
    if (links.isEmpty()) item { HeroCard("No worker requests", "New join requests will appear here.", icon = Icons.Rounded.PersonSearch) }
    items(links, key = { it.id }) { link ->
      val worker = state.users.firstOrNull { it.id == link.workerId } ?: return@items
      WorkerCard(worker.name, worker.phone, status = link.status.name, onClick = { onWorker(worker.id) })
      if (pendingOnly) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(FoodSaverSpacing.Small)) {
          FoodSaverOutlinedButton("Reject", { viewModel.reviewWorker(link.id, WorkerHotelStatus.Rejected) }, Modifier.weight(1f))
          PrimaryButton("Approve", { viewModel.reviewWorker(link.id, WorkerHotelStatus.Approved) }, Modifier.weight(1f))
        }
      }
    }
  }
}

@Composable
fun WorkerDetailsScreen(workerId: String, viewModel: DemoFrontendViewModel = hiltViewModel()) {
  val state by viewModel.state.collectAsStateWithLifecycle()
  val worker = state.users.firstOrNull { it.id == workerId } ?: return MissingEntityScreen("Worker not found")
  DemoPage(worker.name, "Delivery worker profile", headerIcon = Icons.Rounded.DeliveryDining) {
    item { WorkerCard(worker.name, worker.phone, status = state.workerLinks.firstOrNull { it.workerId == worker.id }?.status?.name) }
    val completed = state.donations.count { it.workerId == worker.id && it.status == DonationStatus.Delivered }
    val active = state.donations.count { it.workerId == worker.id && it.status !in setOf(DonationStatus.Delivered, DonationStatus.Cancelled) }
    val hotelName = state.workerLinks.firstOrNull { it.workerId == worker.id }?.let { link -> state.hotels.firstOrNull { it.id == link.hotelId }?.name }.orEmpty()
    item { InfoCard("Performance", listOf("Completed deliveries" to completed.toString(), "Active assignments" to active.toString(), "Linked hotel" to hotelName)) }
    item { CallButton(worker.phone, Modifier.fillMaxWidth()) }
  }
}





