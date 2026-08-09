package com.foodsaver.app.domain.model

data class UserProfileUpdate(val name: String, val email: String, val phone: String, val photoUrl: String?)
data class HotelInput(val ownerId: String, val name: String, val description: String?, val address: String, val latitude: Double, val longitude: Double, val photoUrl: String?, val foodType: FoodType, val capacity: String?, val phone: String)
data class NgoInput(val userId: String, val name: String, val description: String?, val address: String, val latitude: Double, val longitude: Double, val photoUrl: String?, val foodTypeNeeded: FoodType, val peopleServed: Int, val operatingHours: String, val phone: String)
data class NgoRequestInput(val ngoId: String, val foodType: FoodType, val quantity: String, val description: String, val latitude: Double?, val longitude: Double?)
data class DonationInput(val hotelId: String, val ngoId: String, val foodDescription: String, val quantity: String)
data class WorkerLocationInput(val workerId: String, val donationId: String, val latitude: Double, val longitude: Double, val accuracyMeters: Double?)

sealed interface RegistrationInput {
  val email: String
  val password: String
  val name: String
  val phone: String

  data class HotelOwner(
    override val email: String, override val password: String, override val name: String, override val phone: String,
    val hotelName: String, val description: String?, val address: String, val latitude: Double, val longitude: Double,
    val foodType: FoodType, val capacity: String?, val hotelPhone: String,
  ) : RegistrationInput

  data class Ngo(
    override val email: String, override val password: String, override val name: String, override val phone: String,
    val ngoName: String, val description: String?, val address: String, val latitude: Double, val longitude: Double,
    val foodTypeNeeded: FoodType, val peopleServed: Int, val operatingHours: String, val ngoPhone: String,
  ) : RegistrationInput

  data class Worker(
    override val email: String, override val password: String, override val name: String, override val phone: String,
    val selectedHotelId: String,
  ) : RegistrationInput
}
data class ImageUpload(val bucket: ImageBucket, val ownerId: String, val bytes: ByteArray, val mimeType: String)

enum class ImageBucket(val bucketName: String, val fileName: String) {
  Profile("profile-images", "profile.jpg"),
  Hotel("hotel-images", "cover.jpg"),
  Ngo("ngo-images", "cover.jpg"),
}

fun ImageUpload.storagePath(): String = "${ownerId}/${bucket.fileName}"

