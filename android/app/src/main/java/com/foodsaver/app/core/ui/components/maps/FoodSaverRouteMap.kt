package com.foodsaver.app.core.ui.components.maps

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapEffect
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberUpdatedMarkerState
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState

@Composable
fun FoodSaverRouteMap(
  hotelLatitude: Double,
  hotelLongitude: Double,
  ngoLatitude: Double,
  ngoLongitude: Double,
  workerLatitude: Double? = null,
  workerLongitude: Double? = null,
  modifier: Modifier = Modifier,
) {
  val hotel = remember(hotelLatitude, hotelLongitude) { LatLng(hotelLatitude, hotelLongitude) }
  val ngo = remember(ngoLatitude, ngoLongitude) { LatLng(ngoLatitude, ngoLongitude) }
  val worker = if (workerLatitude != null && workerLongitude != null) LatLng(workerLatitude, workerLongitude) else null
  val camera = rememberCameraPositionState()
  val hotelMarker = rememberUpdatedMarkerState(hotel)
  val ngoMarker = rememberUpdatedMarkerState(ngo)
  val workerMarker = if (worker != null) rememberUpdatedMarkerState(worker) else null
  Card(modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(2.dp)) {
    GoogleMap(Modifier.fillMaxWidth().height(230.dp), cameraPositionState = camera) {
      Marker(hotelMarker, title = "Pickup hotel")
      Marker(ngoMarker, title = "Destination NGO")
      workerMarker?.let { Marker(it, title = "Delivery worker") }
      Polyline(points = listOf(hotel, worker ?: ngo, ngo))
      MapEffect(hotel, ngo, worker) { map ->
        val bounds = com.google.android.gms.maps.model.LatLngBounds.builder().include(hotel).include(ngo).apply { worker?.let(::include) }.build()
        map.moveCamera(CameraUpdateFactory.newLatLngBounds(bounds, 72))
      }
    }
  }
}