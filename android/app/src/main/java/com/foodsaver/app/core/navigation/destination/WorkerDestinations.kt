package com.foodsaver.app.core.navigation.destination

import kotlinx.serialization.Serializable

@Serializable data object WorkerHomeGraphRoute
@Serializable data object WorkerDeliveriesGraphRoute
@Serializable data object WorkerHistoryGraphRoute
@Serializable data object WorkerProfileGraphRoute

@Serializable data object WorkerDashboardRoute
@Serializable data object AssignmentListRoute
@Serializable data class AssignmentDetailsRoute(val donationId: String)
@Serializable data class PickupMapRoute(val donationId: String)
@Serializable data class ActiveDeliveryRoute(val donationId: String)
@Serializable data class DeliveryConfirmationRoute(val donationId: String)
@Serializable data class DeliveryCompletedRoute(val donationId: String)
@Serializable data object WorkerDeliveryHistoryRoute
@Serializable data class WorkerHistoryDetailsRoute(val donationId: String)
@Serializable data object WorkerProfileRoute
@Serializable data class EditWorkerProfileRoute(val profileId: String? = null)
@Serializable data object WorkerSettingsRoute
@Serializable data object WorkerHelpRoute
@Serializable data object WorkerAboutRoute
