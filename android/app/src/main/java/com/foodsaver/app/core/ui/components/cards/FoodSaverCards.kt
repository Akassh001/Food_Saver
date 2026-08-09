package com.foodsaver.app.core.ui.components.cards

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.DeliveryDining
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import coil3.compose.AsyncImage
import com.foodsaver.app.core.ui.components.status.StatusChip
import com.foodsaver.app.core.ui.components.status.StatusTone
import com.foodsaver.app.core.ui.theme.FoodSaverDimensions
import com.foodsaver.app.core.ui.theme.FoodSaverSpacing
import com.foodsaver.app.core.ui.theme.FoodSaverTheme

@Composable
fun HotelCard(
  name: String,
  address: String,
  modifier: Modifier = Modifier,
  imageUrl: String? = null,
  supportingText: String? = null,
  onClick: (() -> Unit)? = null,
) {
  ProfileCard(
    title = name,
    subtitle = address,
    supportingText = supportingText,
    imageUrl = imageUrl,
    fallbackIcon = Icons.Rounded.Business,
    accentColor = FoodSaverTheme.colors.hotelAccent,
    contentDescription = "Hotel $name",
    modifier = modifier,
    onClick = onClick,
  )
}

@Composable
fun NgoCard(
  name: String,
  description: String,
  modifier: Modifier = Modifier,
  distance: String? = null,
  imageUrl: String? = null,
  onClick: (() -> Unit)? = null,
) {
  ProfileCard(
    title = name,
    subtitle = description,
    supportingText = distance,
    imageUrl = imageUrl,
    fallbackIcon = Icons.Rounded.Groups,
    accentColor = FoodSaverTheme.colors.ngoAccent,
    contentDescription = "NGO $name",
    modifier = modifier,
    onClick = onClick,
  )
}

@Composable
fun WorkerCard(
  name: String,
  phone: String,
  modifier: Modifier = Modifier,
  status: String? = null,
  imageUrl: String? = null,
  onClick: (() -> Unit)? = null,
) {
  ProfileCard(
    title = name,
    subtitle = phone,
    supportingText = status,
    imageUrl = imageUrl,
    fallbackIcon = Icons.Rounded.DeliveryDining,
    accentColor = FoodSaverTheme.colors.workerAccent,
    contentDescription = "Delivery worker $name",
    modifier = modifier,
    onClick = onClick,
  )
}

@Composable
fun DonationCard(
  foodDescription: String,
  quantity: String,
  status: String,
  modifier: Modifier = Modifier,
  destination: String? = null,
  statusTone: StatusTone = StatusTone.Neutral,
  onClick: (() -> Unit)? = null,
) {
  BaseCard(
    contentDescription = "Donation of $quantity $foodDescription, status $status",
    modifier = modifier,
    onClick = onClick,
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      CardIcon(Icons.Rounded.Favorite, MaterialTheme.colorScheme.primaryContainer)
      Spacer(Modifier.width(FoodSaverSpacing.Medium))
      Column(modifier = Modifier.weight(1f)) {
        Text(foodDescription, style = MaterialTheme.typography.titleMedium)
        Text(quantity, style = MaterialTheme.typography.bodyMedium)
        destination?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
      }
      StatusChip(status, statusTone)
    }
  }
}

@Composable
fun FoodRequestCard(
  foodType: String,
  quantity: String,
  description: String,
  modifier: Modifier = Modifier,
  status: String? = null,
  onClick: (() -> Unit)? = null,
) {
  BaseCard(
    contentDescription = "Food request for $quantity $foodType",
    modifier = modifier,
    onClick = onClick,
  ) {
    Row(verticalAlignment = Alignment.Top) {
      CardIcon(Icons.Rounded.Restaurant, MaterialTheme.colorScheme.secondaryContainer)
      Spacer(Modifier.width(FoodSaverSpacing.Medium))
      Column(modifier = Modifier.weight(1f)) {
        Text(foodType, style = MaterialTheme.typography.titleMedium)
        Text(quantity, style = MaterialTheme.typography.labelLarge)
        Text(description, style = MaterialTheme.typography.bodyMedium, maxLines = 2)
      }
      status?.let { StatusChip(it, StatusTone.Info) }
    }
  }
}

@Composable
fun NotificationCard(
  title: String,
  message: String,
  time: String,
  modifier: Modifier = Modifier,
  unread: Boolean = false,
  onClick: (() -> Unit)? = null,
) {
  BaseCard(
    contentDescription = "Notification $title. $message. $time",
    modifier = modifier,
    onClick = onClick,
    containerColor = if (unread) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
  ) {
    Row(verticalAlignment = Alignment.Top) {
      CardIcon(Icons.Rounded.Notifications, MaterialTheme.colorScheme.tertiaryContainer)
      Spacer(Modifier.width(FoodSaverSpacing.Medium))
      Column(modifier = Modifier.weight(1f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(title, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
          if (unread) {
            Box(
              Modifier
                .size(FoodSaverSpacing.Small)
                .background(MaterialTheme.colorScheme.primary, CircleShape),
            )
          }
        }
        Text(message, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Text(time, style = MaterialTheme.typography.labelSmall)
      }
    }
  }
}

@Composable
fun AssignmentCard(
  pickup: String,
  destination: String,
  foodSummary: String,
  modifier: Modifier = Modifier,
  distance: String? = null,
  onClick: (() -> Unit)? = null,
) {
  BaseCard(
    contentDescription = "Assignment from $pickup to $destination",
    modifier = modifier,
    onClick = onClick,
  ) {
    Row(verticalAlignment = Alignment.Top) {
      CardIcon(Icons.AutoMirrored.Rounded.Assignment, MaterialTheme.colorScheme.primaryContainer)
      Spacer(Modifier.width(FoodSaverSpacing.Medium))
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(FoodSaverSpacing.ExtraSmall)) {
        Text(foodSummary, style = MaterialTheme.typography.titleMedium)
        Text("Pickup: $pickup", style = MaterialTheme.typography.bodyMedium)
        Text("Destination: $destination", style = MaterialTheme.typography.bodyMedium)
        distance?.let { Text(it, style = MaterialTheme.typography.labelLarge) }
      }
    }
  }
}

@Composable
fun MetricCard(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
  supportingText: String? = null,
  icon: ImageVector = Icons.Rounded.Favorite,
) {
  BaseCard(
    contentDescription = "$label: $value",
    modifier = modifier,
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      CardIcon(icon, MaterialTheme.colorScheme.secondaryContainer)
      Spacer(Modifier.width(FoodSaverSpacing.Medium))
      Column {
        Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelLarge)
        supportingText?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
      }
    }
  }
}

@Composable
private fun ProfileCard(
  title: String,
  subtitle: String,
  supportingText: String?,
  imageUrl: String?,
  fallbackIcon: ImageVector,
  accentColor: Color,
  contentDescription: String,
  modifier: Modifier,
  onClick: (() -> Unit)?,
) {
  BaseCard(contentDescription, modifier, onClick) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Box(
        Modifier
          .width(FoodSaverSpacing.ExtraSmall)
          .height(FoodSaverDimensions.AvatarLarge)
          .background(accentColor, MaterialTheme.shapes.extraLarge),
      )
      Spacer(Modifier.width(FoodSaverSpacing.Medium))
      if (imageUrl != null) {
        AsyncImage(
          model = imageUrl,
          contentDescription = "$title profile photo",
          modifier = Modifier
            .size(FoodSaverDimensions.AvatarLarge)
            .clip(MaterialTheme.shapes.medium),
        )
      } else {
        CardIcon(fallbackIcon, accentColor.copy(alpha = 0.16f), FoodSaverDimensions.AvatarLarge)
      }
      Spacer(Modifier.width(FoodSaverSpacing.Medium))
      Column(modifier = Modifier.weight(1f)) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
        supportingText?.let { Text(it, style = MaterialTheme.typography.labelMedium, color = accentColor) }
      }
    }
  }
}

@Composable
private fun BaseCard(
  contentDescription: String,
  modifier: Modifier = Modifier,
  onClick: (() -> Unit)? = null,
  containerColor: Color = MaterialTheme.colorScheme.surface,
  content: @Composable () -> Unit,
) {
  Card(
    modifier = modifier
      .fillMaxWidth()
      .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
      .semantics(mergeDescendants = true) { this.contentDescription = contentDescription },
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = containerColor),
    elevation = CardDefaults.cardElevation(defaultElevation = FoodSaverDimensions.CardElevation),
  ) {
    Box(modifier = Modifier.padding(FoodSaverSpacing.Large)) { content() }
  }
}

@Composable
private fun CardIcon(
  icon: ImageVector,
  background: Color,
  size: androidx.compose.ui.unit.Dp = FoodSaverDimensions.AvatarMedium,
) {
  Box(
    modifier = Modifier
      .size(size)
      .background(background, MaterialTheme.shapes.medium),
    contentAlignment = Alignment.Center,
  ) {
    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
  }
}

@Preview(name = "FoodSaver cards", showBackground = true)
@Composable
private fun FoodSaverCardsPreview() {
  FoodSaverTheme {
    Column(
      modifier = Modifier.padding(FoodSaverSpacing.Large),
      verticalArrangement = Arrangement.spacedBy(FoodSaverSpacing.Medium),
    ) {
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
}
