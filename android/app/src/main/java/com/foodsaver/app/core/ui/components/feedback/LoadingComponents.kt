package com.foodsaver.app.core.ui.components.feedback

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.foodsaver.app.core.ui.components.DesignSystemTestTags
import com.foodsaver.app.core.ui.theme.FoodSaverDimensions
import com.foodsaver.app.core.ui.theme.FoodSaverSpacing
import com.foodsaver.app.core.ui.theme.FoodSaverTheme

@Composable
fun CircularLoader(
  modifier: Modifier = Modifier,
  contentDescription: String = "Loading",
) {
  Box(
    modifier = modifier
      .size(FoodSaverDimensions.MinimumTouchTarget)
      .semantics { this.contentDescription = contentDescription },
    contentAlignment = Alignment.Center,
  ) {
    CircularProgressIndicator(modifier = Modifier.size(FoodSaverDimensions.IconLarge))
  }
}

@Composable
fun SkeletonCard(
  modifier: Modifier = Modifier,
  contentDescription: String = "Loading content",
) {
  val transition = rememberInfiniteTransition(label = "skeleton")
  val alpha by transition.animateFloat(
    initialValue = 0.35f,
    targetValue = 0.8f,
    animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
    label = "skeleton alpha",
  )
  Card(
    modifier = modifier
      .fillMaxWidth()
      .testTag(DesignSystemTestTags.LoadingState)
      .semantics { this.contentDescription = contentDescription },
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = FoodSaverDimensions.CardElevation),
  ) {
    Row(
      modifier = Modifier.padding(FoodSaverSpacing.Large),
      horizontalArrangement = Arrangement.spacedBy(FoodSaverSpacing.Medium),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      SkeletonBlock(
        Modifier
          .size(FoodSaverDimensions.AvatarLarge)
          .alpha(alpha),
      )
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(FoodSaverSpacing.Small),
      ) {
        SkeletonBlock(Modifier.fillMaxWidth(0.7f).height(FoodSaverDimensions.SkeletonLineHeight).alpha(alpha))
        SkeletonBlock(Modifier.fillMaxWidth().height(FoodSaverDimensions.SkeletonLineHeight).alpha(alpha))
        SkeletonBlock(Modifier.fillMaxWidth(0.45f).height(FoodSaverDimensions.SkeletonLineHeight).alpha(alpha))
      }
    }
  }
}

@Composable
fun SkeletonList(
  modifier: Modifier = Modifier,
  itemCount: Int = 3,
) {
  LazyColumn(
    modifier = modifier.semantics { contentDescription = "Loading list" },
    verticalArrangement = Arrangement.spacedBy(FoodSaverSpacing.Medium),
  ) {
    items((0 until itemCount).toList(), key = { it }) {
      SkeletonCard()
    }
  }
}

@Composable
private fun SkeletonBlock(modifier: Modifier) {
  Box(modifier.background(FoodSaverTheme.colors.skeleton, MaterialTheme.shapes.small))
}

@Preview(name = "Circular loader", showBackground = true)
@Composable
private fun CircularLoaderPreview() {
  FoodSaverTheme { CircularLoader(Modifier.padding(FoodSaverSpacing.Large)) }
}

@Preview(name = "Skeleton card", showBackground = true)
@Composable
private fun SkeletonCardPreview() {
  FoodSaverTheme { SkeletonCard(Modifier.padding(FoodSaverSpacing.Large)) }
}

@Preview(name = "Skeleton list", showBackground = true, heightDp = 500)
@Composable
private fun SkeletonListPreview() {
  FoodSaverTheme { SkeletonList(Modifier.padding(FoodSaverSpacing.Large)) }
}
