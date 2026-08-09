package com.foodsaver.app.data

import com.foodsaver.app.core.common.*
import com.foodsaver.app.data.remote.supabase.SupabaseErrorMapper
import com.foodsaver.app.domain.model.*
import java.io.IOException
import org.junit.Assert.*
import org.junit.Test

class DataFoundationTest {
  private val mapper = SupabaseErrorMapper()

  @Test fun mapsNetworkAndPermissionFailuresSafely() {
    assertEquals(AppError.NetworkUnavailable, mapper.map(IOException()))
    assertEquals(AppError.PermissionDenied, mapper.map(IllegalStateException("42501")))
  }

  @Test fun donationLifecycleRejectsInvalidSkipsAndTerminalTransitions() {
    assertTrue(DonationLifecycle.canTransition(DonationStatus.Pending, DonationStatus.Accepted))
    assertFalse(DonationLifecycle.canTransition(DonationStatus.Pending, DonationStatus.Delivered))
    assertFalse(DonationLifecycle.canTransition(DonationStatus.Delivered, DonationStatus.Cancelled))
  }

  @Test fun workerApprovalAllowsOnlyPendingReview() {
    assertTrue(WorkerApprovalRules.canReview(WorkerHotelStatus.Pending, WorkerHotelStatus.Approved))
    assertFalse(WorkerApprovalRules.canReview(WorkerHotelStatus.Approved, WorkerHotelStatus.Rejected))
    assertFalse(WorkerApprovalRules.canReview(WorkerHotelStatus.Pending, WorkerHotelStatus.Pending))
  }

  @Test fun paginationUsesBoundedLookahead() {
    val page = pageOf(listOf(1, 2, 3), offset = 0, limit = 2)
    assertEquals(listOf(1, 2), page.items)
    assertTrue(page.hasMore)
    assertEquals(2, page.nextOffset)
  }

  @Test fun storagePathNeverUsesAndroidContentUri() {
    val upload = ImageUpload(ImageBucket.Hotel, "hotel-id", byteArrayOf(1), "image/jpeg")
    assertEquals("hotel-id/cover.jpg", upload.storagePath())
  }

  @Test fun resultTypesCarrySuccessAndSafeFailure() {
    assertEquals(7, (DataResult.Success(7) as DataResult.Success).data)
    assertEquals(AppError.Conflict, (DataResult.Failure(AppError.Conflict)).error)
  }
}
