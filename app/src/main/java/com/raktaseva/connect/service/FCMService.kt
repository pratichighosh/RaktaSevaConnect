package com.raktaseva.connect.service

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

/**
 * Firebase Cloud Messaging service for handling push notifications.
 * Saves FCM token to Firestore for targeted notifications.
 */
class FCMService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("FCMService", "New FCM token: $token")
        // Save token to Firestore when available
        // In a production app, this would update the user's FCM token
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        Log.d("FCMService", "Message received: ${message.data}")

        // Handle incoming FCM messages
        // For this version, real-time alerts are handled via Firestore listeners
        // This is reserved for future server-side push notification integration
        message.notification?.let { notification ->
            Log.d("FCMService", "Notification: ${notification.title} - ${notification.body}")
        }
    }
}
