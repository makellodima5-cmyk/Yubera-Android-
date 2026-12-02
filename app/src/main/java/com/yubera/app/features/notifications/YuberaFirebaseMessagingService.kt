package com.yubera.app.features.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.yubera.app.MainActivity
import com.yubera.app.R
import com.yubera.app.core.notifications.PushRegistrationManager
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class YuberaFirebaseMessagingService : FirebaseMessagingService() {
    @Inject lateinit var pushRegistrationManager: PushRegistrationManager

    override fun onNewToken(token: String) {
        pushRegistrationManager.scheduleRegisterToken(token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        if (!pushRegistrationManager.isRegisteredForCurrentAccount()) return
        val data = message.data
        val title = data["title"]?.take(120)?.ifBlank { null } ?: "YUBERA"
        val body = data["body"]?.take(1400)?.ifBlank { null } ?: "Новое уведомление"
        showNotification(title, body, data["notificationId"])
    }

    private fun showNotification(title: String, body: String, notificationId: String?) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return

        val manager = getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ID,
                    "Уведомления YUBERA",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply { description = "Новые уведомления проекта YUBERA" }
            )
        }

        val intent = Intent(this, MainActivity::class.java).apply {
            action = MainActivity.ACTION_OPEN_NOTIFICATIONS
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            notificationId?.hashCode() ?: System.currentTimeMillis().toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_yubera)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        NotificationManagerCompat.from(this).notify(
            notificationId?.hashCode() ?: System.currentTimeMillis().toInt(),
            notification
        )
    }

    private companion object {
        const val CHANNEL_ID = "yubera_admin_updates"
    }
}
