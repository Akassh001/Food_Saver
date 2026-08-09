package com.foodsaver.app.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class AccountStatus {
  @SerialName("pending")
  Pending,
  @SerialName("approved")
  Approved,
  @SerialName("active")
  Active,
  @SerialName("rejected")
  Rejected,
  @SerialName("unknown")
  Unknown,
}
