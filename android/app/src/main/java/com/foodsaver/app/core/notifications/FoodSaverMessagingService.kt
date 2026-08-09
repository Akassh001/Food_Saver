package com.foodsaver.app.core.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.foodsaver.app.R
import com.foodsaver.app.core.di.ApplicationScope
import com.foodsaver.app.domain.repository.UserRepository
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@AndroidEntryPoint
class FoodSaverMessagingService : FirebaseMessagingService() {
  @Inject lateinit var userRepository: UserRepository
  @Inject @ApplicationScope lateinit var applicationScope: CoroutineScope

  override fun onNewToken(token: String) {
    super.onNewToken(token)
    applicationScope.launch { userRepository.updateFcmToken(token) }
  }

  override fun onMessageReceived(message: RemoteMessage) {
    super.onMessageReceived(message)
    val title = message.notification?.title ?: message.data["title"] ?: getString(R.string.app_name)
    val body = message.notification?.body ?: message.data["message"] ?: return
    showNotification(title, body)
  }

  private fun showNotification(title: String, body: String) {
    val channelId = getString(R.string.default_notification_channel_id)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val manager = getSystemService(NotificationManager::class.java)
      manager.createNotificationChannel(
        NotificationChannel(channelId, getString(R.string.default_notification_channel_name), NotificationManager.IMPORTANCE_DEFAULT),
      )
    }
    val notification = NotificationCompat.Builder(this, channelId)
      .setSmallIcon(R.mipmap.ic_launcher)
      .setContentTitle(title)
      .setContentText(body)
      .setStyle(NotificationCompat.BigTextStyle().bigText(body))
      .setAutoCancel(true)
      .build()
    if (NotificationManagerCompat.from(this).areNotificationsEnabled()) {
      NotificationManagerCompat.from(this).notify(title.hashCode() xor body.hashCode(), notification)
    }
  }
}