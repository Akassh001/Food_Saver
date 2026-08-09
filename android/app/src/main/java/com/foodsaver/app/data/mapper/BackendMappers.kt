package com.foodsaver.app.data.mapper

import com.foodsaver.app.data.remote.supabase.dto.*
import com.foodsaver.app.domain.model.*

fun UserDto.toDomain() = User(id, name, email, phone, role, photoUrl, status, createdAt, updatedAt)
fun HotelDto.toDomain() = Hotel(id, ownerId, name, description, address, latitude, longitude, photoUrl, foodType, capacity, phone, createdAt, updatedAt)
fun NgoDto.toDomain() = Ngo(id, userId, name, description, address, latitude, longitude, photoUrl, foodTypeNeeded, peopleServed, operatingHours, phone, createdAt, updatedAt)
fun NearbyNgoDto.toDomain() = NearbyNgo(
  id, name, description, address, latitude, longitude, photoUrl, foodTypeNeeded,
  peopleServed, operatingHours, phone, distanceKilometres,
)
fun WorkerHotelLinkDto.toDomain() = WorkerHotelLink(id, workerId, hotelId, status, requestedAt, reviewedAt, reviewedBy, createdAt, updatedAt)
fun NgoRequestDto.toDomain() = NgoRequest(id, ngoId, foodType, quantity, description, latitude, longitude, status, createdAt, updatedAt)
fun DonationDto.toDomain() = Donation(id, hotelId, ngoId, workerId, foodDescription, quantity, status, createdAt, acceptedAt, assignedAt, pickedUpAt, deliveredAt, cancelledAt, updatedAt, assignmentStatus, assignmentAcceptedAt, receiptConfirmedAt, receiptConfirmedBy)
fun WorkerLocationDto.toDomain() = WorkerLocation(id, workerId, donationId, latitude, longitude, accuracyMeters, updatedAt)
fun AppNotificationDto.toDomain() = AppNotification(id, userId, type, title, message, relatedEntityType, relatedEntityId, isRead, createdAt)

fun UserProfileUpdate.toDto() = UserProfileUpdateDto(name, email, phone, photoUrl)
fun HotelInput.toDto() = HotelInsertDto(ownerId, name, description, address, latitude, longitude, photoUrl, foodType, capacity, phone)
fun NgoInput.toDto() = NgoInsertDto(userId, name, description, address, latitude, longitude, photoUrl, foodTypeNeeded, peopleServed, operatingHours, phone)
fun NgoRequestInput.toInsertDto() = NgoRequestInsertDto(ngoId, foodType, quantity, description, latitude, longitude)
fun NgoRequestInput.toUpdateDto() = NgoRequestUpdateDto(foodType, quantity, description, latitude, longitude)
fun DonationInput.toDto() = DonationInsertDto(hotelId, ngoId, foodDescription, quantity)
fun WorkerLocationInput.toDto() = WorkerLocationUpsertDto(workerId, donationId, latitude, longitude, accuracyMeters)

