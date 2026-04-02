package com.example.parkinglot.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.parkinglot.R
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class FirebaseMessagingService : FirebaseMessagingService() {
    override fun onNewToken(token: String) {
        Log.d("FCM_TOKEN", "Refreshed token: $token")
        // Send the token to your app server or store it locally
        // You can use a ViewModel or other state management to expose this token to your Composables
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        Log.d("FCM_MESSAGE", "From: ${remoteMessage.from}")

        val notification = remoteMessage.notification
        val title = notification?.title ?: "Thông báo mới"
        val body = notification?.body ?: "Không có nội dung"

        Log.d("FCM_MESSAGE", "Notification Body: $body")

        showNotification(title, body)
    }

    private fun showNotification(title: String, message: String) {
        val channelId = getString(R.string.default_notification_channel_id)
        val notificationId = System.currentTimeMillis().toInt()

        val notificationManager =
            getSystemService(NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Default Channel",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(notificationId, notification)
    }
}