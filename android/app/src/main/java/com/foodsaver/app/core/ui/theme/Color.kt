package com.foodsaver.app.core.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

internal val Emerald40 = Color(0xFF006C46)
internal val Emerald80 = Color(0xFF62DBA2)
internal val OnEmerald = Color(0xFFFFFFFF)
internal val EmeraldContainer = Color(0xFF8CF8BE)
internal val OnEmeraldContainer = Color(0xFF002114)

internal val Orange40 = Color(0xFF9A4600)
internal val Orange80 = Color(0xFFFFB77D)
internal val OrangeContainer = Color(0xFFFFDCC3)
internal val OnOrangeContainer = Color(0xFF321200)

internal val Indigo40 = Color(0xFF4D5DAD)
internal val Indigo80 = Color(0xFFBAC3FF)
internal val IndigoContainer = Color(0xFFDDE1FF)
internal val OnIndigoContainer = Color(0xFF07174B)

internal val Neutral10 = Color(0xFF191C1A)
internal val Neutral20 = Color(0xFF2E312F)
internal val Neutral90 = Color(0xFFE1E3DF)
internal val Neutral95 = Color(0xFFEFF1ED)
internal val Neutral99 = Color(0xFFFBFDF9)
internal val White = Color(0xFFFFFFFF)

internal val SuccessLight = Color(0xFF176B3A)
internal val SuccessDark = Color(0xFF7DDA9D)
internal val WarningLight = Color(0xFF895200)
internal val WarningDark = Color(0xFFFFB95C)
internal val InfoLight = Color(0xFF365CA8)
internal val InfoDark = Color(0xFFAEC6FF)

@Immutable
data class FoodSaverSemanticColors(
  val success: Color,
  val onSuccess: Color,
  val successContainer: Color,
  val onSuccessContainer: Color,
  val warning: Color,
  val onWarning: Color,
  val warningContainer: Color,
  val onWarningContainer: Color,
  val info: Color,
  val onInfo: Color,
  val infoContainer: Color,
  val onInfoContainer: Color,
  val hotelAccent: Color,
  val workerAccent: Color,
  val ngoAccent: Color,
  val donationPending: Color,
  val donationAccepted: Color,
  val donationAssigned: Color,
  val donationInTransit: Color,
  val donationDelivered: Color,
  val donationCancelled: Color,
  val skeleton: Color,
)

internal val LightSemanticColors = FoodSaverSemanticColors(
  success = SuccessLight,
  onSuccess = White,
  successContainer = Color(0xFFB9F3C9),
  onSuccessContainer = Color(0xFF00210D),
  warning = WarningLight,
  onWarning = White,
  warningContainer = Color(0xFFFFDDB4),
  onWarningContainer = Color(0xFF2B1700),
  info = InfoLight,
  onInfo = White,
  infoContainer = Color(0xFFD9E2FF),
  onInfoContainer = Color(0xFF001A43),
  hotelAccent = Emerald40,
  workerAccent = Orange40,
  ngoAccent = Indigo40,
  donationPending = WarningLight,
  donationAccepted = Emerald40,
  donationAssigned = Indigo40,
  donationInTransit = InfoLight,
  donationDelivered = SuccessLight,
  donationCancelled = Color(0xFFBA1A1A),
  skeleton = Neutral90,
)

internal val DarkSemanticColors = FoodSaverSemanticColors(
  success = SuccessDark,
  onSuccess = Color(0xFF00391A),
  successContainer = Color(0xFF005229),
  onSuccessContainer = Color(0xFFB9F3C9),
  warning = WarningDark,
  onWarning = Color(0xFF482900),
  warningContainer = Color(0xFF683C00),
  onWarningContainer = Color(0xFFFFDDB4),
  info = InfoDark,
  onInfo = Color(0xFF002E6A),
  infoContainer = Color(0xFF19448F),
  onInfoContainer = Color(0xFFD9E2FF),
  hotelAccent = Emerald80,
  workerAccent = Orange80,
  ngoAccent = Indigo80,
  donationPending = WarningDark,
  donationAccepted = Emerald80,
  donationAssigned = Indigo80,
  donationInTransit = InfoDark,
  donationDelivered = SuccessDark,
  donationCancelled = Color(0xFFFFB4AB),
  skeleton = Color(0xFF3F4944),
)
