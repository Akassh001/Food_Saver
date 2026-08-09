package com.foodsaver.app.feature.foundation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.foodsaver.app.core.ui.theme.FoodSaverTheme
import org.junit.Rule
import org.junit.Test

class FoundationScreenTest {
  @get:Rule
  val composeRule = createComposeRule()

  @Test
  fun foundationMessageIsDisplayed() {
    composeRule.setContent {
      FoodSaverTheme {
        FoundationScreen(uiState = FoundationUiState())
      }
    }

    composeRule.onNodeWithText("FoodSaver").assertIsDisplayed()
    composeRule.onNodeWithText("Native Android foundation is ready.").assertIsDisplayed()
  }
}
