package com.foodsaver.app.core.navigation.destination

import kotlinx.serialization.Serializable

@Serializable data object NgoHomeGraphRoute
@Serializable data object NgoRequestsGraphRoute
@Serializable data object NgoDonationsGraphRoute
@Serializable data object NgoHistoryGraphRoute
@Serializable data object NgoProfileGraphRoute

@Serializable data object NgoDashboardRoute
@Serializable data object FoodRequestListRoute
@Serializable data object PostFoodRequestRoute
@Serializable data class ReviewFoodRequestRoute(val requestId: String)
@Serializable data class CurrentFoodRequestRoute(val requestId: String)
@Serializable data class EditFoodRequestRoute(val requestId: String)
@Serializable data object DonationOffersRoute
@Serializable data class OfferDetailsRoute(val donationId: String)
@Serializable data object AcceptedDonationsRoute
@Serializable data class NgoLiveDeliveryTrackingRoute(val donationId: String)
@Serializable data class ConfirmReceiptRoute(val donationId: String)
@Serializable data class NgoDonationCompletionRoute(val donationId: String)
@Serializable data object NgoDonationHistoryRoute
@Serializable data class NgoHistoryDetailsRoute(val donationId: String)
@Serializable data object NgoProfileRoute
@Serializable data class EditNgoProfileRoute(val profileId: String? = null)
@Serializable data object NgoSettingsRoute
@Serializable data object NgoHelpRoute
@Serializable data object NgoAboutRoute
