package com.foodsaver.app.feature.demo

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.foodsaver.app.BuildConfig
import com.foodsaver.app.core.ui.components.buttons.FoodSaverOutlinedButton
import com.foodsaver.app.core.ui.components.buttons.PrimaryButton
import com.foodsaver.app.core.ui.components.status.*
import com.foodsaver.app.core.ui.theme.FoodSaverSpacing
import com.foodsaver.app.data.demo.DemoPersona
import com.foodsaver.app.domain.model.Donation
import com.foodsaver.app.domain.model.DonationStatus

@Composable
fun DemoPage(
  title: String,
  subtitle: String,
  modifier: Modifier = Modifier,
  headerIcon: ImageVector = Icons.Rounded.Favorite,
  content: LazyListScope.() -> Unit,
) {
  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(FoodSaverSpacing.Large),
    verticalArrangement = Arrangement.spacedBy(FoodSaverSpacing.Medium),
  ) {
    item {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.primaryContainer,
          modifier = Modifier.size(56.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(headerIcon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
          }
        }
        Spacer(Modifier.width(FoodSaverSpacing.Medium))
        Column(Modifier.weight(1f)) {
          Text(title, modifier = Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
          Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
      }
    }
    content()
    item { Spacer(Modifier.height(FoodSaverSpacing.ExtraLarge)) }
  }
}

@Composable
fun HeroCard(
  title: String,
  message: String,
  modifier: Modifier = Modifier,
  icon: ImageVector = Icons.Rounded.VolunteerActivism,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
) {
  Card(
    modifier = modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    elevation = CardDefaults.cardElevation(2.dp),
  ) {
    Column(Modifier.padding(FoodSaverSpacing.ExtraLarge), verticalArrangement = Arrangement.spacedBy(FoodSaverSpacing.Medium)) {
      Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(36.dp))
      Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
      Text(message, style = MaterialTheme.typography.bodyLarge)
      if (actionLabel != null && onAction != null) PrimaryButton(actionLabel, onAction, Modifier.fillMaxWidth())
    }
  }
}

@Composable
fun InfoCard(
  title: String,
  lines: List<Pair<String, String>>,
  modifier: Modifier = Modifier,
  icon: ImageVector = Icons.Rounded.Info,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
) {
  Card(modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(1.dp)) {
    Column(Modifier.padding(FoodSaverSpacing.Large), verticalArrangement = Arrangement.spacedBy(FoodSaverSpacing.Small)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(FoodSaverSpacing.Small))
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
      }
      lines.forEach { (label, value) ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
          Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
          Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
      }
      if (actionLabel != null && onAction != null) {
        FoodSaverOutlinedButton(actionLabel, onAction, Modifier.fillMaxWidth())
      }
    }
  }
}

@Composable
fun MetricRow(items: List<Pair<String, String>>) {
  Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(FoodSaverSpacing.Small)) {
    items.take(3).forEach { (value, label) ->
      Card(Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(Modifier.padding(FoodSaverSpacing.Medium), horizontalAlignment = Alignment.CenterHorizontally) {
          Text(value, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
          Text(label, style = MaterialTheme.typography.labelMedium, maxLines = 2)
        }
      }
    }
  }
}

@Composable
fun DemoMap(
  modifier: Modifier = Modifier,
  showWorker: Boolean = true,
  progress: Float = 0.55f,
) {
  var recentered by remember { mutableStateOf(false) }
  Card(modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(2.dp)) {
    Box(
      Modifier
        .fillMaxWidth()
        .height(230.dp)
        .background(MaterialTheme.colorScheme.surfaceVariant),
    ) {
      val road = MaterialTheme.colorScheme.outlineVariant
      val route = MaterialTheme.colorScheme.primary
      Canvas(Modifier.fillMaxSize()) {
        for (index in 0..5) {
          drawLine(road, Offset(0f, size.height * (index + 1) / 7), Offset(size.width, size.height * index / 7), strokeWidth = 7f, cap = StrokeCap.Round)
        }
        for (index in 0..4) {
          drawLine(road, Offset(size.width * (index + 1) / 6, 0f), Offset(size.width * index / 6, size.height), strokeWidth = 5f, cap = StrokeCap.Round)
        }
        val path = Path().apply {
          moveTo(size.width * .16f, size.height * .72f)
          cubicTo(size.width * .30f, size.height * .42f, size.width * .58f, size.height * .62f, size.width * .82f, size.height * .25f)
        }
        drawPath(path, route, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 10f, cap = StrokeCap.Round))
      }
      MapMarker("H", "Hotel", MaterialTheme.colorScheme.primary, Modifier.align(Alignment.BottomStart).padding(start = 38.dp, bottom = 42.dp))
      MapMarker("N", "NGO", MaterialTheme.colorScheme.tertiary, Modifier.align(Alignment.TopEnd).padding(top = 34.dp, end = 36.dp))
      if (showWorker) {
        MapMarker("W", "Worker", MaterialTheme.colorScheme.secondary, Modifier.offset(x = (120 + 80 * progress).dp, y = (105 - 35 * progress).dp))
      }
      Surface(
        modifier = Modifier.align(Alignment.TopStart).padding(FoodSaverSpacing.Medium),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface.copy(alpha = .94f),
      ) {
        Text(if (recentered) "Route recentered" else "Chennai route preview", Modifier.padding(horizontal = FoodSaverSpacing.Medium, vertical = FoodSaverSpacing.Small), style = MaterialTheme.typography.labelLarge)
      }
      FloatingActionButton(
        onClick = { recentered = !recentered },
        modifier = Modifier.align(Alignment.BottomEnd).padding(FoodSaverSpacing.Medium).size(48.dp),
        containerColor = MaterialTheme.colorScheme.surface,
      ) {
        Icon(Icons.Rounded.MyLocation, contentDescription = "Recenter map")
      }
    }
  }
}

@Composable
private fun MapMarker(label: String, description: String, color: Color, modifier: Modifier) {
  Surface(modifier = modifier.size(42.dp), shape = CircleShape, color = color, shadowElevation = 4.dp) {
    Box(contentAlignment = Alignment.Center) {
      Text(label, color = MaterialTheme.colorScheme.surface, fontWeight = FontWeight.Bold)
    }
  }
}

@Composable
fun DonationProgress(donation: Donation) {
  val statuses = listOf(
    DonationStatus.Pending to "Offer sent",
    DonationStatus.Accepted to "NGO accepted",
    DonationStatus.Assigned to "Worker assigned",
    DonationStatus.InTransit to "Picked up",
    DonationStatus.Delivered to "Delivered",
  )
  val currentIndex = statuses.indexOfFirst { it.first == donation.status }.coerceAtLeast(0)
  DonationTimeline(statuses.mapIndexed { index, (_, label) ->
    TimelineStep(
      title = label,
      description = if (index == currentIndex) "Current status" else null,
      state = when {
        donation.status == DonationStatus.Cancelled && index == 0 -> TimelineStepState.Current
        index < currentIndex -> TimelineStepState.Completed
        index == currentIndex -> TimelineStepState.Current
        else -> TimelineStepState.Upcoming
      },
    )
  })
}

fun DonationStatus.label(): String = when (this) {
  DonationStatus.Pending -> "Pending"
  DonationStatus.Accepted -> "Accepted"
  DonationStatus.Assigned -> "Assigned"
  DonationStatus.InTransit -> "In transit"
  DonationStatus.Delivered -> "Delivered"
  DonationStatus.Cancelled -> "Cancelled"
}

fun DonationStatus.tone(): StatusTone = when (this) {
  DonationStatus.Pending -> StatusTone.Warning
  DonationStatus.Accepted, DonationStatus.Delivered -> StatusTone.Success
  DonationStatus.Assigned, DonationStatus.InTransit -> StatusTone.Info
  DonationStatus.Cancelled -> StatusTone.Error
}

@Composable
fun DemoPersonaSwitcher(
  selected: DemoPersona?,
  onSelect: (DemoPersona) -> Unit,
  onReset: () -> Unit,
) {
  if (!BuildConfig.DEBUG) return
  Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
    Column(Modifier.padding(FoodSaverSpacing.Large), verticalArrangement = Arrangement.spacedBy(FoodSaverSpacing.Small)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Rounded.Science, contentDescription = null)
        Spacer(Modifier.width(FoodSaverSpacing.Small))
        Text("Demo controls", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.weight(1f))
        StatusChip("Demo", StatusTone.Info)
      }
      DemoPersona.entries.forEach { persona ->
        FilterChip(
          selected = selected == persona,
          onClick = { onSelect(persona) },
          label = { Text(persona.label) },
          leadingIcon = if (selected == persona) ({ Icon(Icons.Rounded.Check, contentDescription = null) }) else null,
          modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
        )
      }
      FoodSaverOutlinedButton("Reset demo data", onReset, Modifier.fillMaxWidth())
    }
  }
}


