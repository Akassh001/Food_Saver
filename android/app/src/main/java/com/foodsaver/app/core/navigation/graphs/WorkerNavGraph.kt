package com.foodsaver.app.core.navigation.graphs
import androidx.navigation.*
import androidx.navigation.compose.*
import com.foodsaver.app.core.navigation.NavigationActions
import com.foodsaver.app.core.navigation.destination.*
import com.foodsaver.app.domain.model.UserRole
import com.foodsaver.app.feature.demo.*
import com.foodsaver.app.feature.worker.*
fun NavGraphBuilder.workerNavGraph(navController:NavHostController){val a=NavigationActions(navController);navigation<WorkerGraphRoute>(startDestination=WorkerHomeGraphRoute){
 navigation<WorkerHomeGraphRoute>(startDestination=WorkerDashboardRoute){composable<WorkerDashboardRoute>{WorkerDashboardScreen({a.navigate(AssignmentDetailsRoute(it))},{a.navigate(AssignmentListRoute)})}}
 navigation<WorkerDeliveriesGraphRoute>(startDestination=AssignmentListRoute){
  composable<AssignmentListRoute>{AssignmentListScreen(onAssignment = { a.navigate(AssignmentDetailsRoute(it)) })}
  composable<AssignmentDetailsRoute>{e->val r=e.toRoute<AssignmentDetailsRoute>();AssignmentDetailsScreen(r.donationId, onPickup = { a.navigate(PickupMapRoute(r.donationId)) })}
  composable<PickupMapRoute>{e->val r=e.toRoute<PickupMapRoute>();PickupScreen(r.donationId, onPickedUp = { a.navigate(ActiveDeliveryRoute(r.donationId)) })}
  composable<ActiveDeliveryRoute>{e->val r=e.toRoute<ActiveDeliveryRoute>();TrackingScreen(r.donationId, UserRole.DeliveryWorker, onDelivered={a.navigate(DeliveryConfirmationRoute(r.donationId))})}
  composable<DeliveryConfirmationRoute>{e->val r=e.toRoute<DeliveryConfirmationRoute>();DeliveryConfirmationScreen(r.donationId, onComplete = { a.navigate(DeliveryCompletedRoute(r.donationId)) })}
  composable<DeliveryCompletedRoute>{CompletionScreen("Delivery Complete","Thank you for delivering hope safely.",{a.navigate(WorkerDashboardRoute)},{a.navigate(WorkerDeliveryHistoryRoute)})}
 }
 navigation<WorkerHistoryGraphRoute>(startDestination=WorkerDeliveryHistoryRoute){
  composable<WorkerDeliveryHistoryRoute>{DonationListScreen("Delivery History", UserRole.DeliveryWorker, onDonation={a.navigate(WorkerHistoryDetailsRoute(it))})}
  composable<WorkerHistoryDetailsRoute>{e->AssignmentDetailsScreen(e.toRoute<WorkerHistoryDetailsRoute>().donationId,{})}
 }
 navigation<WorkerProfileGraphRoute>(startDestination=WorkerProfileRoute){
  composable<WorkerProfileRoute>{ProfileScreen(UserRole.DeliveryWorker,{a.navigate(WorkerSettingsRoute)},{a.navigate(EditWorkerProfileRoute())},{})}
  composable<EditWorkerProfileRoute>{EditProfileScreen()};composable<WorkerSettingsRoute>{SettingsScreen({})};composable<WorkerHelpRoute>{SimpleInfoScreen("Help","help")};composable<WorkerAboutRoute>{SimpleInfoScreen("About FoodSaver","about")}
 }
}}

