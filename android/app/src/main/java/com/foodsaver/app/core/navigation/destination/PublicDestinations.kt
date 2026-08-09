package com.foodsaver.app.core.navigation.destination

import com.foodsaver.app.domain.model.UserRole
import kotlinx.serialization.Serializable

@Serializable data object AuthGraphRoute
@Serializable data object RegistrationGraphRoute
@Serializable data object OnboardingRoute
@Serializable data object RoleSelectionRoute
@Serializable data class LoginRoute(val selectedRole: UserRole? = null)
@Serializable data object ForgotPasswordRoute
@Serializable data object PasswordResetConfirmationRoute
@Serializable data class RegistrationEntryRoute(val selectedRole: UserRole? = null)
@Serializable data object HotelRegistrationEntryRoute
@Serializable data object WorkerRegistrationEntryRoute
@Serializable data object NgoRegistrationEntryRoute
