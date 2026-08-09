package com.foodsaver.app.domain.model

object WorkerApprovalRules {
  fun canReview(current: WorkerHotelStatus, requested: WorkerHotelStatus): Boolean =
    current == WorkerHotelStatus.Pending && requested in setOf(
      WorkerHotelStatus.Approved,
      WorkerHotelStatus.Rejected,
    )
}
