package com.foodsaver.app.core.ui.components.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Badge
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import coil3.compose.AsyncImage
import com.foodsaver.app.core.ui.components.buttons.FoodSaverTextButton
import com.foodsaver.app.core.ui.theme.FoodSaverDimensions
import com.foodsaver.app.core.ui.theme.FoodSaverSpacing
import com.foodsaver.app.core.ui.theme.FoodSaverTheme

@Composable
fun SectionHeader(
  title: String,
  modifier: Modifier = Modifier,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .defaultMinSize(minHeight = FoodSaverDimensions.MinimumTouchTarget),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(
      text = title,
      modifier = Modifier.weight(1f),
      style = MaterialTheme.typography.titleLarge,
      maxLines = 2,
      overflow = TextOverflow.Ellipsis,
    )
    if (actionLabel != null && onAction != null) {
      FoodSaverTextButton(actionLabel, onAction)
    }
  }
}

@Composable
fun FoodSaverDivider(modifier: Modifier = Modifier) {
  HorizontalDivider(
    modifier = modifier,
    thickness = FoodSaverDimensions.DividerThickness,
    color = DividerDefaults.color,
  )
}

@Composable
fun Avatar(
  contentDescription: String,
  modifier: Modifier = Modifier,
  imageUrl: String? = null,
  initials: String? = null,
  size: androidx.compose.ui.unit.Dp = FoodSaverDimensions.AvatarMedium,
) {
  Box(
    modifier = modifier
      .size(size)
      .clip(CircleShape)
      .background(MaterialTheme.colorScheme.primaryContainer)
      .semantics { this.contentDescription = contentDescription },
    contentAlignment = Alignment.Center,
  ) {
    when {
      imageUrl != null -> AsyncImage(
        model = imageUrl,
        contentDescription = contentDescription,
        modifier = Modifier.matchParentSize(),
      )
      !initials.isNullOrBlank() -> Text(
        text = initials.take(2).uppercase(),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onPrimaryContainer,
      )
      else -> Icon(
        Icons.Rounded.Person,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onPrimaryContainer,
      )
    }
  }
}

@Composable
fun NotificationBadge(
  count: Int,
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  Box(
    modifier = modifier.semantics {
      contentDescription = if (count > 0) "$count unread notifications" else "No unread notifications"
    },
  ) {
    content()
    if (count > 0) {
      Badge(modifier = Modifier.align(Alignment.TopEnd)) {
        Text(if (count > 99) "99+" else count.toString())
      }
    }
  }
}

@Preview(name = "Section header", showBackground = true)
@Composable
private fun SectionHeaderPreview() {
  FoodSaverTheme { SectionHeader("Nearby NGOs", actionLabel = "See all", onAction = {}) }
}

@Preview(name = "Divider", showBackground = true)
@Composable
private fun DividerPreview() {
  FoodSaverTheme { FoodSaverDivider() }
}

@Preview(name = "Avatar", showBackground = true)
@Composable
private fun AvatarPreview() {
  FoodSaverTheme { Avatar("Aarav profile", initials = "AK") }
}

@Preview(name = "Notification badge", showBackground = true)
@Composable
private fun NotificationBadgePreview() {
  FoodSaverTheme {
    NotificationBadge(3) {
      Avatar("Notifications", initials = "FS")
    }
  }
}
