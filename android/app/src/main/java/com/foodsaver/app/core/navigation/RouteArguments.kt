package com.foodsaver.app.core.navigation

object RouteArguments {
  const val NgoId = "ngoId"
  const val DonationId = "donationId"
  const val WorkerId = "workerId"
  const val RequestId = "requestId"
  const val ProfileId = "profileId"

  fun validateIdentifier(value: String): RouteArgumentResult = if (value.isBlank()) {
    RouteArgumentResult.Invalid("A required identifier is missing.")
  } else {
    RouteArgumentResult.Valid(value)
  }
}

sealed interface RouteArgumentResult {
  data class Valid(val value: String) : RouteArgumentResult
  data class Invalid(val message: String) : RouteArgumentResult
}
