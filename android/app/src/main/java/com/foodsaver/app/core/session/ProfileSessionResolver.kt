package com.foodsaver.app.core.session

import com.foodsaver.app.core.common.AppError
import com.foodsaver.app.core.common.DataResult
import com.foodsaver.app.domain.model.User

object ProfileSessionResolver {
  fun resolve(result: DataResult<User?>, onboardingCompleted: Boolean): AppSessionState = when (result) {
    is DataResult.Success -> result.data?.let { profile ->
      AppSessionState.Authenticated(
        userId = profile.id,
        role = profile.role,
        accountStatus = profile.accountStatus,
      )
    } ?: AppSessionState.ProfileIncomplete
    is DataResult.Failure -> when (result.error) {
      AppError.AuthenticationRequired -> AppSessionState.Unauthenticated(onboardingCompleted)
      AppError.NotFound -> AppSessionState.ProfileIncomplete
      else -> AppSessionState.Error(PROFILE_MESSAGE)
    }
  }

  const val PROFILE_MESSAGE =
    "Your session is active, but FoodSaver could not safely load your profile. Check your connection and try again."
}
