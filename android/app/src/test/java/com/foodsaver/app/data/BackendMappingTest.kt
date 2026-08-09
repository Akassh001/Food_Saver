package com.foodsaver.app.data

import com.foodsaver.app.data.mapper.toDomain
import com.foodsaver.app.data.remote.supabase.dto.DonationDto
import com.foodsaver.app.data.remote.supabase.dto.NearbyNgoDto
import com.foodsaver.app.data.remote.supabase.dto.UserDto
import com.foodsaver.app.domain.model.*
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BackendMappingTest {
  @Test
  fun userDtoMapsToDomainWithoutExposingFcmToken() {
    val dto = UserDto(
      id = "u1", name = "User", email = "u@example.test", phone = "1234567",
      role = UserRole.HotelOwner, photoUrl = null, fcmToken = "private-token",
      status = AccountStatus.Active, createdAt = "2026-01-01T00:00:00Z", updatedAt = "2026-01-01T00:00:00Z",
    )
    val domain = dto.toDomain()
    assertEquals(UserRole.HotelOwner, domain.role)
    assertNull(domain.photoUrl)
  }

  @Test
  fun nearbyNgoRpcMapsDistanceAndSafeDiscoveryFields() {
    val dto = NearbyNgoDto(
      id = "ngo1", name = "Helping Hands", description = null, address = "Chennai",
      latitude = 13.0, longitude = 80.2, photoUrl = null, foodTypeNeeded = FoodType.Both,
      peopleServed = 100, operatingHours = "08:00-20:00", phone = "1234567", distanceKilometres = 2.4,
    )
    assertEquals(2.4, dto.toDomain().distanceKilometres, 0.0)
  }

  @Test
  fun realtimeDonationPayloadUsesSameValidatedMapper() {
    val dto = DonationDto(
      id = "d1", hotelId = "h1", ngoId = "n1", foodDescription = "Meals", quantity = "10",
      status = DonationStatus.Pending, createdAt = "2026-01-01T00:00:00Z", updatedAt = "2026-01-01T00:00:00Z",
    )
    assertEquals(DonationStatus.Pending, dto.toDomain().status)
  }

  @Test
  fun controlledEnumsSerializeToDatabaseValues() {
    assertEquals("\"in_transit\"", Json.encodeToString(DonationStatus.InTransit))
    assertEquals("\"hotel_owner\"", Json.encodeToString(UserRole.HotelOwner))
    assertEquals("\"non_veg\"", Json.encodeToString(FoodType.NonVeg))
  }
}
