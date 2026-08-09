package com.foodsaver.app.core.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.os.Looper
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.Priority
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

@Singleton
class AndroidLocationDataSource @Inject constructor(
  @ApplicationContext private val context: Context,
  private val client: FusedLocationProviderClient,
) {
  fun hasForegroundPermission(): Boolean {
    val fineLocation = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
    val coarseLocation = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
    return fineLocation == PackageManager.PERMISSION_GRANTED || coarseLocation == PackageManager.PERMISSION_GRANTED
  }

  @SuppressLint("MissingPermission")
  fun locationUpdates(): Flow<android.location.Location> = callbackFlow {
    if (!hasForegroundPermission()) {
      close(SecurityException("location_permission_required"))
      return@callbackFlow
    }
    val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 10_000L)
      .setMinUpdateIntervalMillis(5_000L)
      .build()
    val callback = object : LocationCallback() {
      override fun onLocationResult(result: LocationResult) {
        result.lastLocation?.let(::trySend)
      }
    }
    client.requestLocationUpdates(request, callback, Looper.getMainLooper())
    awaitClose { client.removeLocationUpdates(callback) }
  }
}