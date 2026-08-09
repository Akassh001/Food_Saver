package com.foodsaver.app.feature.auth

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.foodsaver.app.core.ui.components.buttons.*
import com.foodsaver.app.core.ui.components.inputs.*
import com.foodsaver.app.core.ui.components.status.StatusChip
import com.foodsaver.app.core.ui.components.status.StatusTone
import com.foodsaver.app.core.ui.theme.FoodSaverSpacing
import com.foodsaver.app.data.demo.DemoPersona
import com.foodsaver.app.domain.model.UserRole
import com.foodsaver.app.domain.model.RegistrationInput
import com.foodsaver.app.domain.model.FoodType
import com.foodsaver.app.feature.demo.DemoFrontendViewModel
import com.foodsaver.app.feature.demo.DemoMap
import com.foodsaver.app.feature.demo.DemoPage
import com.foodsaver.app.feature.demo.HeroCard
import com.foodsaver.app.feature.demo.InfoCard

@Composable
fun OnboardingScreen(onComplete: () -> Unit) {
  var page by rememberSaveable { mutableIntStateOf(0) }
  val pages = listOf(
    Triple("Turn Surplus into Support", "Help hotels redirect safe surplus food to organisations serving people in need.", Icons.Rounded.VolunteerActivism),
    Triple("Coordinate Every Donation", "Connect hotels, NGOs and delivery workers through one transparent workflow.", Icons.Rounded.Hub),
    Triple("Track Every Delivery", "Follow food donations from offer to acceptance, pickup and final delivery.", Icons.Rounded.Route),
  )
  val current = pages[page]
  DemoPage(current.first, "Share Surplus. Serve Hope.", headerIcon = current.third) {
    item { HeroCard(current.first, current.second, icon = current.third) }
    item {
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
        pages.indices.forEach { index ->
          Surface(
            modifier = Modifier.padding(4.dp).size(if (index == page) 26.dp else 9.dp, 9.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = if (index == page) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
          ) {}
        }
      }
    }
    item {
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(FoodSaverSpacing.Small)) {
        FoodSaverTextButton("Skip", onComplete, Modifier.weight(1f))
        PrimaryButton(if (page == pages.lastIndex) "Get Started" else "Next", {
          if (page == pages.lastIndex) onComplete() else page += 1
        }, Modifier.weight(1f))
      }
    }
  }
}

@Composable
fun RoleSelectionScreen(onLogin: (UserRole) -> Unit, onRegister: (UserRole?) -> Unit) {
  var selected by rememberSaveable { mutableStateOf<UserRole?>(null) }
  val roles = UserRole.entries.filter { it != UserRole.Unknown }
  DemoPage("Choose your role", "Your experience is tailored to how you help.", headerIcon = Icons.Rounded.Groups) {
    items(roles.size) { index ->
      val role = roles[index]
      val description = when (role) {
        UserRole.HotelOwner -> "Share safe surplus food and coordinate deliveries."
        UserRole.DeliveryWorker -> "Deliver donations for your approved hotel."
        UserRole.Ngo -> "Receive food offers and post community needs."
        UserRole.Unknown -> ""
      }
      Card(
        onClick = { selected = role },
        colors = CardDefaults.cardColors(containerColor = if (selected == role) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface),
        border = if (selected == role) CardDefaults.outlinedCardBorder() else null,
        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 96.dp),
      ) {
        Row(Modifier.padding(FoodSaverSpacing.Large), verticalAlignment = Alignment.CenterVertically) {
          Icon(
            when (role) {
              UserRole.HotelOwner -> Icons.Rounded.Business
              UserRole.DeliveryWorker -> Icons.Rounded.DeliveryDining
              UserRole.Ngo -> Icons.Rounded.VolunteerActivism
              UserRole.Unknown -> Icons.Rounded.Person
            },
            null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(38.dp),
          )
          Spacer(Modifier.width(FoodSaverSpacing.Large))
          Column(Modifier.weight(1f)) {
            Text(role.displayName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(description, style = MaterialTheme.typography.bodyMedium)
          }
          RadioButton(selected == role, onClick = { selected = role })
        }
      }
    }
    item { PrimaryButton("Continue", { selected?.let(onLogin) }, Modifier.fillMaxWidth(), enabled = selected != null) }
    item { FoodSaverOutlinedButton("Create an account", { onRegister(selected) }, Modifier.fillMaxWidth()) }
  }
}

@Composable
fun LoginScreen(
  selectedRole: UserRole?,
  onForgotPassword: () -> Unit,
  onRegister: () -> Unit,
  viewModel: DemoFrontendViewModel = hiltViewModel(),
) {
  var email by rememberSaveable { mutableStateOf("") }
  var password by rememberSaveable { mutableStateOf("") }
  var visible by rememberSaveable { mutableStateOf(false) }
  var submitted by rememberSaveable { mutableStateOf(false) }
  DemoPage("Welcome back", selectedRole?.displayName ?: "Sign in to FoodSaver", headerIcon = Icons.Rounded.LockOpen) {
    item { selectedRole?.let { StatusChip(it.displayName, StatusTone.Info) } }
    item { EmailField(email, { email = it }, errorMessage = if (submitted && !email.contains("@")) "Enter a valid email" else null) }
    item { PasswordField(password, { password = it }, visible, { visible = it }, errorMessage = if (submitted && password.length < 4) "Enter your password" else null) }
    item { FoodSaverTextButton("Forgot password?", onForgotPassword, Modifier.fillMaxWidth()) }
    item {
      PrimaryButton("Login", {
        submitted = true
        if (email.contains("@") && password.length >= 4) viewModel.signIn(email, password, selectedRole.toPersona())
      }, Modifier.fillMaxWidth())
    }
    item { FoodSaverOutlinedButton("Create Account", onRegister, Modifier.fillMaxWidth()) }
    if (viewModel.isDemoMode) item {
      HorizontalDivider()
      Text("Demo accounts", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = FoodSaverSpacing.Medium))
      Text("Use a shortcut- no password is displayed or required.", style = MaterialTheme.typography.bodySmall)
    }
    if (viewModel.isDemoMode) item {
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(FoodSaverSpacing.Small)) {
        AssistChip({ viewModel.login(DemoPersona.HotelOwner) }, { Text("Hotel") }, leadingIcon = { Icon(Icons.Rounded.Business, null) }, modifier = Modifier.weight(1f))
        AssistChip({ viewModel.login(DemoPersona.ApprovedWorker) }, { Text("Worker") }, leadingIcon = { Icon(Icons.Rounded.DeliveryDining, null) }, modifier = Modifier.weight(1f))
        AssistChip({ viewModel.login(DemoPersona.Ngo) }, { Text("NGO") }, leadingIcon = { Icon(Icons.Rounded.Groups, null) }, modifier = Modifier.weight(1f))
      }
    }
  }
}

@Composable
fun ForgotPasswordScreen(onSent: () -> Unit, onBack: () -> Unit, viewModel: DemoFrontendViewModel = hiltViewModel()) {
  var email by rememberSaveable { mutableStateOf("") }
  var submitted by rememberSaveable { mutableStateOf(false) }
  DemoPage("Reset your password", "We will send secure recovery instructions.", headerIcon = Icons.Rounded.MarkEmailRead) {
    item { EmailField(email, { email = it }, errorMessage = if (submitted && !email.contains("@")) "Enter a valid email" else null) }
    item { PrimaryButton("Send Reset Link", { submitted = true; if (email.contains("@")) viewModel.requestPasswordReset(email, onSent) }, Modifier.fillMaxWidth()) }
    item { FoodSaverTextButton("Back to Login", onBack, Modifier.fillMaxWidth()) }
  }
}

@Composable
fun PasswordResetConfirmationScreen(onLogin: () -> Unit) {
  DemoPage("Check your email", "Password reset instructions are on their way.", headerIcon = Icons.Rounded.MarkEmailRead) {
    item { HeroCard("Reset link sent", "If an account exists for that email, you will receive instructions shortly.", icon = Icons.Rounded.CheckCircle) }
    item { PrimaryButton("Return to Login", onLogin, Modifier.fillMaxWidth()) }
  }
}

@Composable
fun RegistrationScreen(
  role: UserRole,
  onBack: () -> Unit,
  viewModel: DemoFrontendViewModel = hiltViewModel(),
) {
  var step by rememberSaveable { mutableIntStateOf(0) }
  var name by rememberSaveable { mutableStateOf("") }
  var email by rememberSaveable { mutableStateOf("") }
  var phone by rememberSaveable { mutableStateOf("") }
  var password by rememberSaveable { mutableStateOf("") }
  var confirm by rememberSaveable { mutableStateOf("") }
  var organisation by rememberSaveable { mutableStateOf("") }
  var selectedHotelId by rememberSaveable { mutableStateOf("") }
  var hotelExpanded by rememberSaveable { mutableStateOf(false) }
  var description by rememberSaveable { mutableStateOf("") }
  var capacity by rememberSaveable { mutableStateOf("") }
  var address by rememberSaveable { mutableStateOf("") }
  var imageSelected by rememberSaveable { mutableStateOf(false) }
  var accepted by rememberSaveable { mutableStateOf(false) }
  var submitted by rememberSaveable { mutableStateOf(false) }
  val registrationHotels by viewModel.registrationHotels.collectAsStateWithLifecycle()
  LaunchedEffect(role) { if (role == UserRole.DeliveryWorker) viewModel.loadRegistrationHotels() }
  val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { imageSelected = it != null }
  val title = when (role) {
    UserRole.HotelOwner -> "Hotel Owner Registration"
    UserRole.DeliveryWorker -> "Worker Registration"
    UserRole.Ngo -> "NGO Registration"
    UserRole.Unknown -> "Registration"
  }
  DemoPage(title, if (step < 4) "Step ${step + 1} of 4" else "Setup complete", headerIcon = Icons.Rounded.PersonAdd) {
    if (step < 4) item { LinearProgressIndicator(progress = { (step + 1) / 4f }, Modifier.fillMaxWidth()) }
    when (step) {
      0 -> {
        item { FoodSaverTextField(name, { name = it }, "Full name", errorMessage = if (submitted && name.isBlank()) "Required" else null) }
        item { EmailField(email, { email = it }) }
        item { PhoneField(phone, { phone = it }) }
        item { PasswordField(password, { password = it }, false, {}, label = "Password") }
        item { PasswordField(confirm, { confirm = it }, false, {}, label = "Confirm password", errorMessage = if (submitted && confirm != password) "Passwords must match" else null) }
      }
      1 -> {
        item {
          FoodSaverOutlinedButton(if (imageSelected) "Image selected" else "Choose profile image", {
            imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
          }, Modifier.fillMaxWidth(), leadingIcon = Icons.Rounded.AddAPhoto)
        }
        if (role == UserRole.DeliveryWorker) {
          val labels = registrationHotels.map { "${it.name} — ${it.address}" }
          val selectedLabel = registrationHotels.firstOrNull { it.id == selectedHotelId }?.let { "${it.name} — ${it.address}" }.orEmpty()
          item { FoodSaverDropdown("Select hotel", selectedLabel, labels, hotelExpanded, { hotelExpanded = it }, { label -> selectedHotelId = registrationHotels.first { "${it.name} — ${it.address}" == label }.id }, enabled = registrationHotels.isNotEmpty()) }
          if (registrationHotels.isEmpty()) item { Text("No hotels are available. Check your connection or ask a hotel to register first.", color = MaterialTheme.colorScheme.error) }
        } else item { FoodSaverTextField(organisation, { organisation = it }, if (role == UserRole.Ngo) "NGO name" else "Hotel name") }
        item { MultiLineField(description, { description = it }, "Description") }
        item { FoodSaverTextField(capacity, { capacity = it }, if (role == UserRole.Ngo) "People served per day" else if (role == UserRole.DeliveryWorker) "Preferred hotel" else "Donation capacity") }
        item { InfoCard("Food preference", listOf("Type" to "Vegetarian and non-vegetarian", "Hours" to "8:00 AM - 8:00 PM"), icon = Icons.Rounded.Restaurant) }
      }
      2 -> {
        item { FoodSaverTextField(address, { address = it }, "Address") }
        item { FoodSaverOutlinedButton("Use Current Location", { address = "T. Nagar, Chennai" }, Modifier.fillMaxWidth(), leadingIcon = Icons.Rounded.MyLocation) }
        item { DemoMap(showWorker = false) }
        item { InfoCard("Coordinates", listOf("Latitude" to "13.0418", "Longitude" to "80.2341")) }
      }
      3 -> {
        item { InfoCard("Account", listOf("Name" to name.ifBlank { "Demo user" }, "Email" to email.ifBlank { "demo@foodsaver.app" }, "Phone" to phone.ifBlank { "+91 90000 00000" })) }
        item { InfoCard(if (role == UserRole.Ngo) "Organisation" else "Profile", listOf("Name" to organisation.ifBlank { role.displayName }, "Address" to address.ifBlank { "Chennai" }, "Capacity" to capacity.ifBlank { "Not specified" })) }
        item {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(accepted, { accepted = it })
            Text("I confirm these details are accurate.", Modifier.weight(1f))
          }
        }
      }
      else -> {
        item { HeroCard("Account created", "Your FoodSaver profile has been created.", icon = Icons.Rounded.CheckCircle) }
        item { PrimaryButton("Go to Dashboard", { viewModel.signIn(email, password, role.toPersona(registration = true)) }, Modifier.fillMaxWidth()) }
      }
    }
    if (step < 4) item {
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(FoodSaverSpacing.Small)) {
        FoodSaverOutlinedButton(if (step == 0) "Cancel" else "Back", { if (step == 0) onBack() else step -= 1 }, Modifier.weight(1f))
        PrimaryButton(if (step == 3) "Create Account" else "Continue", {
          submitted = true
          val valid = when (step) {
            0 -> name.isNotBlank() && email.contains("@") && password.length >= 8 && password == confirm
            1 -> role != UserRole.DeliveryWorker || selectedHotelId.isNotBlank()
            3 -> accepted
            else -> true
          }
          if (valid) {
            submitted = false
            if (step == 3) {
              val input = when (role) {
                UserRole.HotelOwner -> RegistrationInput.HotelOwner(
                  email, password, name, phone, organisation, description.ifBlank { null }, address,
                  13.0418, 80.2341, FoodType.Both, capacity.ifBlank { null }, phone,
                )
                UserRole.Ngo -> RegistrationInput.Ngo(
                  email, password, name, phone, organisation, description.ifBlank { null }, address,
                  13.0527, 80.2609, FoodType.Both, capacity.toIntOrNull() ?: 1, "8:00 AM - 8:00 PM", phone,
                )
                UserRole.DeliveryWorker -> RegistrationInput.Worker(
                  email, password, name, phone, selectedHotelId,
                )
                UserRole.Unknown -> return@PrimaryButton
              }
              viewModel.register(input) { step += 1 }
            } else step += 1
          }
        }, Modifier.weight(1f))
      }
    }
  }
}

private fun UserRole?.toPersona(registration: Boolean = false): DemoPersona = when (this) {
  UserRole.HotelOwner -> DemoPersona.HotelOwner
  UserRole.DeliveryWorker -> if (registration) DemoPersona.PendingWorker else DemoPersona.ApprovedWorker
  UserRole.Ngo -> DemoPersona.Ngo
  UserRole.Unknown, null -> DemoPersona.HotelOwner
}




