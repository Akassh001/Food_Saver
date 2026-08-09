package com.foodsaver.app.core.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

@Singleton
class NetworkMonitor @Inject constructor(
  @ApplicationContext context: Context,
) {
  private val connectivity = context.getSystemService(ConnectivityManager::class.java)

  val isOnline: Flow<Boolean> = callbackFlow {
    fun connected(): Boolean = connectivity.activeNetwork
      ?.let(connectivity::getNetworkCapabilities)
      ?.let { capabilities ->
        capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
          capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
      } == true

    val callback = object : ConnectivityManager.NetworkCallback() {
      override fun onAvailable(network: Network) { trySend(connected()) }
      override fun onLost(network: Network) { trySend(connected()) }
      override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
        trySend(connected())
      }
    }
    trySend(connected())
    connectivity.registerDefaultNetworkCallback(callback)
    awaitClose { connectivity.unregisterNetworkCallback(callback) }
  }.distinctUntilChanged()
}