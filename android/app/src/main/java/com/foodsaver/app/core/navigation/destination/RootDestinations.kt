package com.foodsaver.app.core.navigation.destination

import kotlinx.serialization.Serializable

@Serializable data object SplashRoute
@Serializable data object PublicGraphRoute
@Serializable data object HotelGraphRoute
@Serializable data object WorkerGraphRoute
@Serializable data object NgoGraphRoute
@Serializable data object WorkerApprovalPendingRoute
@Serializable data object WorkerRequestApprovedRoute
@Serializable data object WorkerRequestRejectedRoute
@Serializable data object SelectAnotherHotelRoute
@Serializable data object NotificationsRoute
@Serializable data object ProfileSetupRequiredRoute
@Serializable data class SafeErrorRoute(val message: String = "We could not open this destination safely.")

