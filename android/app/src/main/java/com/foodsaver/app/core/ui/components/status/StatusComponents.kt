package com.foodsaver.app.core.ui.components.status

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.foodsaver.app.core.ui.components.DesignSystemTestTags
import com.foodsaver.app.core.ui.theme.FoodSaverDimensions
import com.foodsaver.app.core.ui.theme.FoodSaverSpacing
import com.foodsaver.app.core.ui.theme.FoodSaverTheme

enum class StatusTone { Neutral, Success, Warning, Info, Error }

enum class ApprovalState { Pending, Approved, Rejected }

enum class TimelineStepState { Completed, Current, Upcoming }

@Immutable
data class TimelineStep(
  val title: String,
  val description: String? = null,
  val state: TimelineStepState,
)

@Composable
fun StatusChip(
  label: String,
  tone: StatusTone,
  modifier: Modifier = Modifier,
) {
  val colors = statusColors(tone)
  AssistChip(
    onClick = {},
    label = { Text(label) },
    modifier = modifier
      .defaultMinSize(minHeight = FoodSaverDimensions.MinimumTouchTarget)
      .testTag(DesignSystemTestTags.StatusChip)
      .semantics { contentDescription = "Status: $label" },
    colors = AssistChipDefaults.assistChipColors(
      containerColor = colors.container,
      labelColor = colors.content,
    ),
    border = null,
  )
}

@Composable
fun ApprovalBadge(
  state: ApprovalState,
  modifier: Modifier = Modifier,
) {
  val label: String
  val tone: StatusTone
  val icon: ImageVector
  when (state) {
    ApprovalState.Pending -> {
      label = "Pending approval"
      tone = StatusTone.Warning
      icon = Icons.Rounded.HourglassTop
    }
    ApprovalState.Approved -> {
      label = "Approved"
      tone = StatusTone.Success
      icon = Icons.Rounded.CheckCircle
    }
    ApprovalState.Rejected -> {
      label = "Rejected"
      tone = StatusTone.Error
      icon = Icons.Rounded.Error
    }
  }
  val colors = statusColors(tone)
  Surface(
    modifier = modifier.semantics { contentDescription = label },
    shape = MaterialTheme.shapes.extraLarge,
    color = colors.container,
    contentColor = colors.content,
  ) {
    Row(
      modifier = Modifier.padding(
        horizontal = FoodSaverSpacing.Medium,
        vertical = FoodSaverSpacing.Small,
      ),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(FoodSaverSpacing.Small),
    ) {
      Icon(icon, contentDescription = null, modifier = Modifier.size(FoodSaverDimensions.IconSmall))
      Text(label, style = MaterialTheme.typography.labelLarge)
    }
  }
}

@Composable
fun DonationTimeline(
  steps: List<TimelineStep>,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.semantics { contentDescription = "Donation progress timeline" },
  ) {
    steps.forEachIndexed { index, step ->
      TimelineRow(step = step)
      if (index < steps.lastIndex) {
        Box(
          Modifier
            .padding(start = FoodSaverSpacing.Medium)
            .width(FoodSaverDimensions.DividerThickness * 2)
            .height(FoodSaverSpacing.ExtraLarge)
            .background(MaterialTheme.colorScheme.outlineVariant),
        )
      }
    }
  }
}

@Composable
private fun TimelineRow(step: TimelineStep) {
  val color = when (step.state) {
    TimelineStepState.Completed -> FoodSaverTheme.colors.donationDelivered
    TimelineStepState.Current -> MaterialTheme.colorScheme.primary
    TimelineStepState.Upcoming -> MaterialTheme.colorScheme.outline
  }
  Row(
    verticalAlignment = Alignment.Top,
    horizontalArrangement = Arrangement.spacedBy(FoodSaverSpacing.Medium),
  ) {
    Box(
      modifier = Modifier
        .size(FoodSaverSpacing.ExtraLarge)
        .background(color, CircleShape),
      contentAlignment = Alignment.Center,
    ) {
      if (step.state == TimelineStepState.Completed) {
        Icon(
          Icons.Rounded.CheckCircle,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.surface,
          modifier = Modifier.size(FoodSaverDimensions.IconSmall),
        )
      }
    }
    Column {
      Text(step.title, style = MaterialTheme.typography.titleSmall)
      step.description?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
    }
  }
}

@Composable
fun LiveIndicator(
  modifier: Modifier = Modifier,
  label: String = "Live",
) {
  val transition = rememberInfiniteTransition(label = "live indicator")
  val alpha by transition.animateFloat(
    initialValue = 0.45f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 900),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "live pulse",
  )
  Surface(
    modifier = modifier.semantics { contentDescription = "$label updates active" },
    shape = MaterialTheme.shapes.extraLarge,
    color = FoodSaverTheme.colors.successContainer,
    contentColor = FoodSaverTheme.colors.onSuccessContainer,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = FoodSaverSpacing.Medium, vertical = FoodSaverSpacing.Small),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        Modifier
          .size(FoodSaverSpacing.Small)
          .alpha(alpha)
          .background(FoodSaverTheme.colors.success, CircleShape),
      )
      Spacer(Modifier.width(FoodSaverSpacing.Small))
      Text(label, style = MaterialTheme.typography.labelLarge)
    }
  }
}

private data class StatusColors(val container: Color, val content: Color)

@Composable
private fun statusColors(tone: StatusTone): StatusColors = when (tone) {
  StatusTone.Neutral -> StatusColors(
    MaterialTheme.colorScheme.surfaceVariant,
    MaterialTheme.colorScheme.onSurfaceVariant,
  )
  StatusTone.Success -> StatusColors(
    FoodSaverTheme.colors.successContainer,
    FoodSaverTheme.colors.onSuccessContainer,
  )
  StatusTone.Warning -> StatusColors(
    FoodSaverTheme.colors.warningContainer,
    FoodSaverTheme.colors.onWarningContainer,
  )
  StatusTone.Info -> StatusColors(
    FoodSaverTheme.colors.infoContainer,
    FoodSaverTheme.colors.onInfoContainer,
  )
  StatusTone.Error -> StatusColors(
    MaterialTheme.colorScheme.errorContainer,
    MaterialTheme.colorScheme.onErrorContainer,
  )
}

@Preview(name = "Status components", showBackground = true)
@Composable
private fun StatusComponentsPreview() {
  FoodSaverTheme {
    Column(
      modifier = Modifier.padding(FoodSaverSpacing.Large),
      verticalArrangement = Arrangement.spacedBy(FoodSaverSpacing.Medium),
    ) {
      StatusChip("In transit", StatusTone.Info)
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
}
