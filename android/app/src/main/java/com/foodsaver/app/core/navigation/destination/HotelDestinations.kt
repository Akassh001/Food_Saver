package com.foodsaver.app.core.navigation.destination

import kotlinx.serialization.Serializable

@Serializable data object HotelHomeGraphRoute
@Serializable data object HotelFindNgosGraphRoute
@Serializable data object HotelDonationsGraphRoute
@Serializable data object HotelStaffGraphRoute
@Serializable data object HotelProfileGraphRoute

@Serializable data object HotelDashboardRoute
@Serializable data object NearbyNgosListRoute
@Serializable data object NearbyNgosMapRoute
@Serializable data class NgoDetailsRoute(val ngoId: String)
@Serializable data class CreateDonationRoute(val ngoId: String)
@Serializable data object HotelDonationListRoute
@Serializable data class HotelDonationDetailsRoute(val donationId: String)
@Serializable data class AssignWorkerRoute(val donationId: String)
@Serializable data class HotelLiveTrackingRoute(val donationId: String)
@Serializable data class HotelDonationCompletionRoute(val donationId: String)
@Serializable data object StaffListRoute
@Serializable data class WorkerDetailsRoute(val workerId: String)
@Serializable data object PendingRequestsRoute
@Serializable data object HotelProfileRoute
@Serializable data class EditHotelProfileRoute(val profileId: String? = null)
@Serializable data object HotelSettingsRoute
@Serializable data object HotelHelpRoute
@Serializable data object HotelAboutRoute
