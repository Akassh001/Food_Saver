package com.foodsaver.app.core.navigation

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.testing.TestNavHostController
import com.foodsaver.app.core.navigation.destination.HotelDashboardRoute
import com.foodsaver.app.core.navigation.destination.HotelDonationDetailsRoute
import com.foodsaver.app.core.navigation.destination.HotelDonationListRoute
import com.foodsaver.app.core.navigation.destination.HotelGraphRoute
import com.foodsaver.app.core.navigation.destination.RoleSelectionRoute
import com.foodsaver.app.core.navigation.destination.SplashRoute
import com.foodsaver.app.core.navigation.ui.NavigationTestTags
import com.foodsaver.app.core.session.AppSessionState
import com.foodsaver.app.core.ui.theme.FoodSaverTheme
import com.foodsaver.app.domain.model.AccountStatus
import com.foodsaver.app.domain.model.UserRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class AppNavigationTest {
  @get:Rule
  val composeRule = createComposeRule()

  private lateinit var navController: TestNavHostController
  private lateinit var sessionState: MutableState<AppSessionState>

  @Before
  fun setUp() {
    sessionState = mutableStateOf(hotelSession())
    composeRule.setContent {
      val context = LocalContext.current
      navController = remember(context) { TestNavHostController(context).apply {
        navigatorProvider.addNavigator(ComposeNavigator())
      } }
      FoodSaverTheme {
        AppNavHost(
          sessionState = sessionState.value,
          onCompleteOnboarding = {
            sessionState.value = AppSessionState.Unauthenticated(onboardingCompleted = true)
          },
          onLogout = {
            sessionState.value = AppSessionState.Unauthenticated(onboardingCompleted = true)
          },
          onReloadProfile = { sessionState.value = AppSessionState.Loading },
          navController = navController,
        )
      }
    }
    waitForRoute<HotelDashboardRoute>()
  }

  @Test
  fun bottomNavigationSelection_opensSelectedTab() {
    composeRule.onNodeWithContentDescription("Donations navigation item").performClick()
    waitForRoute<HotelDonationListRoute>()
  }

  @Test
  fun reselectingActiveTab_doesNotDuplicateDestination() {
    val before = navController.currentBackStack.value.count {
      it.destination.hasRoute<HotelDashboardRoute>()
    }
    composeRule.onNodeWithContentDescription("Home navigation item").performClick()
    composeRule.waitForIdle()
    val after = navController.currentBackStack.value.count {
      it.destination.hasRoute<HotelDashboardRoute>()
    }

    assertEquals(before, after)
  }

  @Test
  fun backFromDetail_returnsToParent() {
    composeRule.runOnIdle {
      navController.navigate(HotelDonationDetailsRoute("donation-test"))
    }
    waitForRoute<HotelDonationDetailsRoute>()

    composeRule.onNodeWithContentDescription("Navigate back").performClick()
    waitForRoute<HotelDashboardRoute>()
  }

  @Test
  fun logout_clearsProtectedBackStack() {
    composeRule.runOnIdle {
      sessionState.value = AppSessionState.Unauthenticated(onboardingCompleted = true)
    }
    waitForRoute<RoleSelectionRoute>()

    val protectedRouteRemains = navController.currentBackStack.value.any {
      it.destination.hasRoute<HotelGraphRoute>() || it.destination.hasRoute<HotelDashboardRoute>()
    }
    assertFalse(protectedRouteRemains)
  }

  @Test
  fun bottomBar_isHiddenOnDetailScreen() {
    composeRule.runOnIdle {
      navController.navigate(HotelDonationDetailsRoute("donation-test"))
    }
    waitForRoute<HotelDonationDetailsRoute>()

    composeRule.onNodeWithTag(NavigationTestTags.BottomBar).assertDoesNotExist()
  }

  @Test
  fun missingRouteArgument_showsRecoverableError() {
    composeRule.runOnIdle {
      navController.navigate(HotelDonationDetailsRoute(""))
    }
    composeRule.onNodeWithTag(NavigationTestTags.RouteError).assertIsDisplayed()
    composeRule.onNodeWithText("Go back").assertIsDisplayed()
  }

  @Test
  fun splash_isRemovedAfterSessionResolution() {
    val splashPresent = navController.currentBackStack.value.any {
      it.destination.hasRoute<SplashRoute>()
    }
    assertFalse(splashPresent)
    assertTrue(navController.currentBackStackEntry?.destination?.hasRoute<HotelDashboardRoute>() == true)
  }

  private inline fun <reified T : Any> waitForRoute() {
    composeRule.waitUntil(timeoutMillis = 5_000) {
      navController.currentBackStackEntry?.destination?.hasRoute<T>() == true
    }
  }

  private fun hotelSession() = AppSessionState.Authenticated(
    userId = "hotel-user-test",
    role = UserRole.HotelOwner,
    accountStatus = AccountStatus.Active,
  )
}
