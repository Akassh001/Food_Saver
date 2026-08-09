package com.foodsaver.app.domain.model

import androidx.annotation.Keep
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Keep
@Serializable
enum class UserRole(val displayName: String) {
  @SerialName("hotel_owner")
  HotelOwner("Hotel Owner"),
  @SerialName("worker")
  DeliveryWorker("Delivery Worker"),
  @SerialName("ngo")
  Ngo("NGO"),
  @SerialName("unknown")
  Unknown("Unknown role"),
}
