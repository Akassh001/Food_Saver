package com.foodsaver.app.core.location

import com.foodsaver.app.core.di.ApplicationScope
import com.foodsaver.app.domain.model.WorkerLocationInput
import com.foodsaver.app.domain.repository.WorkerLocationRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

@Singleton
class WorkerLocationTracker @Inject constructor(
  private val source: AndroidLocationDataSource,
  private val repository: WorkerLocationRepository,
  @ApplicationScope private val scope: CoroutineScope,
) {
  private var activeDonationId: String? = null
  private var job: Job? = null

  fun start(workerId: String, donationId: String): Boolean {
    if (!source.hasForegroundPermission()) return false
    if (activeDonationId == donationId && job?.isActive == true) return true
    job?.cancel()
    activeDonationId = donationId
    job = scope.launch {
      source.locationUpdates()
        .catch { }
        .collect { location ->
          repository.upsertCurrentLocation(
            WorkerLocationInput(workerId, donationId, location.latitude, location.longitude, location.accuracy.toDouble()),
          )
        }
    }
    return true
  }

  fun stop(donationId: String) {
    if (activeDonationId != donationId) return
    job?.cancel()
    job = null
    activeDonationId = null
    scope.launch { repository.deleteCurrentLocation(donationId) }
  }
}