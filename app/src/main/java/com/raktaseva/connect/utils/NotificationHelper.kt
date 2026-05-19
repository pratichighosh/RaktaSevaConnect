package com.raktaseva.connect.utils

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import androidx.core.app.NotificationCompat
import com.raktaseva.connect.MainActivity
import com.raktaseva.connect.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Helper for creating and managing notifications.
 * Handles emergency blood request alerts with high priority.
 */
@Singleton
class NotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        const val CHANNEL_EMERGENCY = "emergency_alerts"
        const val CHANNEL_GENERAL = "general_notifications"
        const val NOTIFICATION_ID_EMERGENCY = 1001
        const val NOTIFICATION_ID_GENERAL = 2001
    }

    init {
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Emergency channel - high importance with sound and vibration
        val emergencyChannel = NotificationChannel(
            CHANNEL_EMERGENCY,
            "Emergency Blood Requests",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Urgent blood donation requests near you"
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 500, 200, 500, 200, 500)
            setSound(
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM),
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
                    .build()
            )
            enableLights(true)
            lightColor = 0xFFDC2626.toInt() // Emergency red
        }

        // General channel
        val generalChannel = NotificationChannel(
            CHANNEL_GENERAL,
            "General Notifications",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "General app notifications"
        }

        notificationManager.createNotificationChannel(emergencyChannel)
        notificationManager.createNotificationChannel(generalChannel)
    }

    /**
     * Show an emergency blood request notification.
     */
    fun showEmergencyNotification(
        hospitalName: String,
        bloodGroup: String,
        distance: String,
        requestId: String
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("requestId", requestId)
            putExtra("navigateTo", "request_detail")
        }

        val pendingIntent = PendingIntent.getActivity(
            context, requestId.hashCode(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_EMERGENCY)
            .setSmallIcon(R.drawable.ic_blood_drop)
            .setContentTitle("🚨 Emergency: $bloodGroup Blood Needed!")
            .setContentText("$hospitalName • $distance")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("$hospitalName urgently needs $bloodGroup blood donors. You are $distance from the hospital. Tap to respond.")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setVibrate(longArrayOf(0, 500, 200, 500, 200, 500))
            .setColor(0xFFDC2626.toInt())
            .build()

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(requestId.hashCode(), notification)
    }

    /**
     * Show a general notification (e.g., request accepted).
     */
    fun showGeneralNotification(title: String, message: String) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_GENERAL)
            .setSmallIcon(R.drawable.ic_blood_drop)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID_GENERAL, notification)
    }
}
