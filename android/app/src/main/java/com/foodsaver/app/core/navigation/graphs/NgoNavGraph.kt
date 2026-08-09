package com.foodsaver.app.core.navigation.graphs
import androidx.navigation.*
import androidx.navigation.compose.*
import com.foodsaver.app.core.navigation.NavigationActions
import com.foodsaver.app.core.navigation.destination.*
import com.foodsaver.app.domain.model.DonationStatus
import com.foodsaver.app.domain.model.UserRole
import com.foodsaver.app.feature.demo.*
import com.foodsaver.app.feature.ngo.*
fun NavGraphBuilder.ngoNavGraph(navController:NavHostController){val a=NavigationActions(navController);navigation<NgoGraphRoute>(startDestination=NgoHomeGraphRoute){
 navigation<NgoHomeGraphRoute>(startDestination=NgoDashboardRoute){composable<NgoDashboardRoute>{NgoDashboardScreen({a.navigate(PostFoodRequestRoute)},{a.navigate(DonationOffersRoute)},{a.navigate(OfferDetailsRoute(it))})}}
 navigation<NgoRequestsGraphRoute>(startDestination=FoodRequestListRoute){
  composable<FoodRequestListRoute>{RequestListScreen({a.navigate(PostFoodRequestRoute)},{a.navigate(CurrentFoodRequestRoute(it))})};composable<PostFoodRequestRoute>{PostRequestScreen(onCreated = { a.navigate(CurrentFoodRequestRoute(it)) })}
  composable<ReviewFoodRequestRoute>{e->RequestDetailsScreen(e.toRoute<ReviewFoodRequestRoute>().requestId)};composable<CurrentFoodRequestRoute>{e->RequestDetailsScreen(e.toRoute<CurrentFoodRequestRoute>().requestId)};composable<EditFoodRequestRoute>{e->RequestDetailsScreen(e.toRoute<EditFoodRequestRoute>().requestId,true)}
 }
 navigation<NgoDonationsGraphRoute>(startDestination=DonationOffersRoute){
  composable<DonationOffersRoute>{OffersScreen({a.navigate(OfferDetailsRoute(it))})};composable<AcceptedDonationsRoute>{OffersScreen({a.navigate(OfferDetailsRoute(it))},true)}
  composable<OfferDetailsRoute>{e->val r=e.toRoute<OfferDetailsRoute>();OfferDetailsScreen(r.donationId,{a.navigate(NgoLiveDeliveryTrackingRoute(r.donationId))},{a.navigate(ConfirmReceiptRoute(r.donationId))})}
  composable<NgoLiveDeliveryTrackingRoute>{e->val r=e.toRoute<NgoLiveDeliveryTrackingRoute>();TrackingScreen(r.donationId, UserRole.Ngo, onDelivered={a.navigate(ConfirmReceiptRoute(r.donationId))})}
  composable<ConfirmReceiptRoute>{e->val r=e.toRoute<ConfirmReceiptRoute>();ConfirmReceiptScreen(r.donationId, onComplete = { a.navigate(NgoDonationCompletionRoute(r.donationId)) })}
  composable<NgoDonationCompletionRoute>{CompletionScreen("Receipt Confirmed","Donation impact has been added to your metrics.",{a.navigate(NgoDashboardRoute)},{a.navigate(NgoDonationHistoryRoute)})}
 }
 navigation<NgoHistoryGraphRoute>(startDestination=NgoDonationHistoryRoute){composable<NgoDonationHistoryRoute>{DonationListScreen("Donation History", UserRole.Ngo, onDonation = { a.navigate(NgoHistoryDetailsRoute(it)) })};composable<NgoHistoryDetailsRoute>{e->OfferDetailsScreen(e.toRoute<NgoHistoryDetailsRoute>().donationId,{},{})}}
 navigation<NgoProfileGraphRoute>(startDestination=NgoProfileRoute){composable<NgoProfileRoute>{ProfileScreen(UserRole.Ngo,{a.navigate(NgoSettingsRoute)},{a.navigate(EditNgoProfileRoute())},{})};composable<EditNgoProfileRoute>{EditProfileScreen()};composable<NgoSettingsRoute>{SettingsScreen({})};composable<NgoHelpRoute>{SimpleInfoScreen("Help","help")};composable<NgoAboutRoute>{SimpleInfoScreen("About FoodSaver","about")}}
}}

