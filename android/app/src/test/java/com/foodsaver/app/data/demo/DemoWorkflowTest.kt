package com.foodsaver.app.data.demo

import com.foodsaver.app.core.common.DataResult
import com.foodsaver.app.domain.model.*
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class DemoWorkflowTest {
 @Test fun completeCrossRoleDonationWorkflowSharesOneState() = runTest {
  val store=DemoStore(); val repo=DemoDonationRepository(store)
  store.switchPersona(DemoPersona.HotelOwner)
  val created=(repo.createDonation(DonationInput(DemoState.HOTEL_ID,DemoState.NGO_ID,"Vegetable biryani","25 food packets")) as DataResult.Success).data
  assertEquals(DonationStatus.Pending,created.status)
  store.switchPersona(DemoPersona.Ngo)
  assertTrue(store.state.value.donations.any{it.id==created.id})
  assertTrue(repo.transitionStatus(created.id,DonationStatus.Accepted,null) is DataResult.Success)
  store.switchPersona(DemoPersona.HotelOwner)
  assertTrue(repo.transitionStatus(created.id,DonationStatus.Assigned,DemoState.WORKER_ID) is DataResult.Success)
  store.switchPersona(DemoPersona.ApprovedWorker);assertTrue(repo.respondToAssignment(created.id,true) is DataResult.Success)
  assertEquals(WorkerAssignmentStatus.Accepted, store.state.value.donations.first { it.id == created.id }.assignmentStatus)
  assertTrue(repo.transitionStatus(created.id,DonationStatus.InTransit,DemoState.WORKER_ID) is DataResult.Success)
  assertTrue(repo.transitionStatus(created.id,DonationStatus.Delivered,DemoState.WORKER_ID) is DataResult.Success)
  store.switchPersona(DemoPersona.Ngo);store.confirmReceipt(created.id)
  assertEquals(DonationStatus.Delivered,store.state.value.donations.first{it.id==created.id}.status)
  assertTrue(created.id in store.state.value.receiptConfirmed)
 }

 @Test fun invalidDonationAndIllegalTransitionAreRejected() = runTest {
  val store=DemoStore();val repo=DemoDonationRepository(store)
  assertTrue(repo.createDonation(DonationInput(DemoState.HOTEL_ID,DemoState.NGO_ID,"","")) is DataResult.Failure)
  assertTrue(repo.transitionStatus(DemoState.ACTIVE_DONATION_ID,DonationStatus.Accepted,null) is DataResult.Failure)
 }

 @Test fun roleStatesNotificationsAndResetAreDeterministic() {
  val store=DemoStore();store.switchPersona(DemoPersona.PendingWorker);assertEquals(DemoState.PENDING_WORKER_ID,store.state.value.currentUserId)
  store.switchPersona(DemoPersona.RejectedWorker);assertEquals(DemoState.REJECTED_WORKER_ID,store.state.value.currentUserId)
  store.markAllNotificationsRead();assertTrue(store.state.value.notifications.all{it.isRead})
  store.reset();assertNull(store.state.value.persona);assertTrue(store.state.value.notifications.any{!it.isRead})
 }

 @Test fun workerDeclineReturnsDonationForReassignment() = runTest {
  val store = DemoStore(); val repo = DemoDonationRepository(store)
  store.switchPersona(DemoPersona.HotelOwner)
  val created = (repo.createDonation(DonationInput(DemoState.HOTEL_ID, DemoState.NGO_ID, "Meals", "10 packets")) as DataResult.Success).data
  store.switchPersona(DemoPersona.Ngo); repo.transitionStatus(created.id, DonationStatus.Accepted)
  store.switchPersona(DemoPersona.HotelOwner); repo.transitionStatus(created.id, DonationStatus.Assigned, DemoState.WORKER_ID)
  store.switchPersona(DemoPersona.ApprovedWorker)
  assertTrue(repo.respondToAssignment(created.id, false) is DataResult.Success)
  val declined = store.state.value.donations.first { it.id == created.id }
  assertEquals(DonationStatus.Accepted, declined.status)
  assertNull(declined.workerId)
  assertNull(declined.assignmentStatus)
 }

 @Test fun pickupRequiresAcceptedAssignmentAndReceiptRequiresOwningNgo() = runTest {
  val store = DemoStore(); val repo = DemoDonationRepository(store)
  store.switchPersona(DemoPersona.HotelOwner)
  val created = (repo.createDonation(DonationInput(DemoState.HOTEL_ID, DemoState.NGO_ID, "Meals", "10 packets")) as DataResult.Success).data
  store.switchPersona(DemoPersona.Ngo); repo.transitionStatus(created.id, DonationStatus.Accepted)
  store.switchPersona(DemoPersona.HotelOwner); repo.transitionStatus(created.id, DonationStatus.Assigned, DemoState.WORKER_ID)
  store.switchPersona(DemoPersona.ApprovedWorker)
  assertTrue(repo.transitionStatus(created.id, DonationStatus.InTransit) is DataResult.Failure)
  repo.respondToAssignment(created.id, true)
  repo.transitionStatus(created.id, DonationStatus.InTransit)
  repo.transitionStatus(created.id, DonationStatus.Delivered)
  assertTrue(repo.confirmReceipt(created.id) is DataResult.Failure)
  store.switchPersona(DemoPersona.Ngo)
  assertTrue(repo.confirmReceipt(created.id) is DataResult.Success)
  assertNotNull(store.state.value.donations.first { it.id == created.id }.receiptConfirmedAt)
 }}
