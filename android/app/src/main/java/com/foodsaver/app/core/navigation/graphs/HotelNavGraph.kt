package com.foodsaver.app.core.navigation.graphs

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.toRoute
import com.foodsaver.app.core.navigation.NavigationActions
import com.foodsaver.app.core.navigation.destination.*
import com.foodsaver.app.data.demo.DemoState
import com.foodsaver.app.domain.model.UserRole
import com.foodsaver.app.feature.demo.*
import com.foodsaver.app.feature.hotel.*

fun NavGraphBuilder.hotelNavGraph(navController: NavHostController) {
 val a=NavigationActions(navController)
 navigation<HotelGraphRoute>(startDestination=HotelHomeGraphRoute){
  navigation<HotelHomeGraphRoute>(startDestination=HotelDashboardRoute){
   composable<HotelDashboardRoute>{ HotelDashboardScreen({a.navigate(CreateDonationRoute(DemoState.NGO_ID))},{a.navigate(NearbyNgosListRoute)},{a.navigate(HotelDonationDetailsRoute(it))}) }
  }
  navigation<HotelFindNgosGraphRoute>(startDestination=NearbyNgosListRoute){
   composable<NearbyNgosListRoute>{ NearbyNgosScreen({a.navigate(NgoDetailsRoute(it))},{a.navigate(NearbyNgosMapRoute)}) }
   composable<NearbyNgosMapRoute>{ NearbyNgosScreen({a.navigate(NgoDetailsRoute(it))},{navController.navigateUp()},true) }
   composable<NgoDetailsRoute>{e->val r=e.toRoute<NgoDetailsRoute>();NgoDetailsScreen(r.ngoId, onDonate = {a.navigate(CreateDonationRoute(r.ngoId))})}
   composable<CreateDonationRoute>{e->val r=e.toRoute<CreateDonationRoute>();CreateDonationScreen(r.ngoId, onCreated = { a.navigate(HotelDonationDetailsRoute(it)) })}
  }
  navigation<HotelDonationsGraphRoute>(startDestination=HotelDonationListRoute){
   composable<HotelDonationListRoute>{DonationListScreen("My Donations", UserRole.HotelOwner, onDonation={a.navigate(HotelDonationDetailsRoute(it))})}
   composable<HotelDonationDetailsRoute>{e->val r=e.toRoute<HotelDonationDetailsRoute>();HotelDonationDetailsScreen(r.donationId,{a.navigate(AssignWorkerRoute(r.donationId))},{a.navigate(HotelLiveTrackingRoute(r.donationId))})}
   composable<AssignWorkerRoute>{e->val r=e.toRoute<AssignWorkerRoute>();AssignWorkerScreen(r.donationId, onAssigned = { navController.navigateUp() })}
   composable<HotelLiveTrackingRoute>{e->val r=e.toRoute<HotelLiveTrackingRoute>();TrackingScreen(r.donationId, UserRole.HotelOwner, onDelivered={a.navigate(HotelDonationCompletionRoute(r.donationId))})}
   composable<HotelDonationCompletionRoute>{CompletionScreen("Donation Complete","The food reached the partner NGO safely.",{a.navigate(HotelDashboardRoute)},{a.navigate(HotelDonationListRoute)})}
  }
  navigation<HotelStaffGraphRoute>(startDestination=StaffListRoute){
   composable<StaffListRoute>{StaffScreen(false, onWorker = { a.navigate(WorkerDetailsRoute(it)) }, onPending = { a.navigate(PendingRequestsRoute) })}
   composable<PendingRequestsRoute>{StaffScreen(true, onWorker = { a.navigate(WorkerDetailsRoute(it)) })}
   composable<WorkerDetailsRoute>{e->WorkerDetailsScreen(e.toRoute<WorkerDetailsRoute>().workerId)}
  }
  navigation<HotelProfileGraphRoute>(startDestination=HotelProfileRoute){
   composable<HotelProfileRoute>{ProfileScreen(UserRole.HotelOwner,{a.navigate(HotelSettingsRoute)},{a.navigate(EditHotelProfileRoute())},{})}
   composable<EditHotelProfileRoute>{EditProfileScreen()}
   composable<HotelSettingsRoute>{SettingsScreen({})}
   composable<HotelHelpRoute>{SimpleInfoScreen("Help","help")}
   composable<HotelAboutRoute>{SimpleInfoScreen("About FoodSaver","about")}
  }
 }
}


