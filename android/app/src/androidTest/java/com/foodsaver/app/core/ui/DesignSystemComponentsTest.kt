package com.foodsaver.app.core.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.foodsaver.app.core.ui.components.DesignSystemTestTags
import com.foodsaver.app.core.ui.components.buttons.PrimaryButton
import com.foodsaver.app.core.ui.components.feedback.ConfirmationDialog
import com.foodsaver.app.core.ui.components.feedback.NoDataState
import com.foodsaver.app.core.ui.components.feedback.SkeletonCard
import com.foodsaver.app.core.ui.components.inputs.FoodSaverCheckbox
import com.foodsaver.app.core.ui.components.inputs.FoodSaverTextField
import com.foodsaver.app.core.ui.components.status.StatusChip
import com.foodsaver.app.core.ui.components.status.StatusTone
import com.foodsaver.app.core.ui.theme.FoodSaverTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class DesignSystemComponentsTest {
  @get:Rule
  val composeRule = createComposeRule()

  @Test
  fun primaryButton_isAccessibleAndInvokesAction() {
    var clicked = false
    composeRule.setContent {
      FoodSaverTheme { PrimaryButton("Continue", { clicked = true }) }
    }

    composeRule.onNodeWithTag(DesignSystemTestTags.PrimaryButton)
      .assertIsDisplayed()
      .assertIsEnabled()
      .performClick()

    assertTrue(clicked)
  }

  @Test
  fun textField_acceptsInput() {
    var value = ""
    composeRule.setContent {
      FoodSaverTheme {
        FoodSaverTextField(value, { value = it }, "Food description")
      }
    }

    composeRule.onNodeWithTag(DesignSystemTestTags.TextField).performTextInput("Fresh meals")
    composeRule.onNodeWithTag(DesignSystemTestTags.TextField).assertTextContains("Fresh meals")
  }

  @Test
  fun checkbox_invokesStateChange() {
    var checked = false
    composeRule.setContent {
      FoodSaverTheme {
        FoodSaverCheckbox(checked, { checked = it }, "Confirm food safety")
      }
    }

    composeRule.onNodeWithTag(DesignSystemTestTags.Checkbox).performClick()
    assertTrue(checked)
  }

  @Test
  fun statusChip_displaysStatus() {
    composeRule.setContent {
      FoodSaverTheme { StatusChip("In transit", StatusTone.Info) }
    }

    composeRule.onNodeWithTag(DesignSystemTestTags.StatusChip).assertIsDisplayed()
    composeRule.onNodeWithText("In transit").assertExists()
  }

  @Test
  fun confirmationDialog_displaysAndConfirms() {
    var confirmed = false
    composeRule.setContent {
      FoodSaverTheme {
        ConfirmationDialog(
          title = "Confirm donation",
          message = "Send this offer?",
          confirmLabel = "Confirm",
          onConfirm = { confirmed = true },
          onDismiss = {},
        )
      }
    }

    composeRule.onNodeWithTag(DesignSystemTestTags.Dialog).assertIsDisplayed()
    composeRule.onNodeWithText("Confirm").performClick()
    assertTrue(confirmed)
  }

  @Test
  fun emptyState_displaysMessage() {
    composeRule.setContent {
      FoodSaverTheme {
        NoDataState("No donations yet", "New donations will appear here.")
      }
    }

    composeRule.onNodeWithTag(DesignSystemTestTags.EmptyState).assertIsDisplayed()
    composeRule.onNodeWithText("No donations yet").assertExists()
  }

  @Test
  fun loadingState_hasAccessibleSemantics() {
    composeRule.setContent {
      FoodSaverTheme { SkeletonCard() }
    }

    composeRule.onNodeWithTag(DesignSystemTestTags.LoadingState).assertIsDisplayed()
  }
}
