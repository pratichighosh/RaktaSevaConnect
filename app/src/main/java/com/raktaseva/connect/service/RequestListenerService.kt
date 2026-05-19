package com.raktaseva.connect.service

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.raktaseva.connect.models.BloodRequest
import com.raktaseva.connect.models.RequestStatus
import com.raktaseva.connect.models.User
import com.raktaseva.connect.utils.GeohashUtil
import com.raktaseva.connect.utils.NotificationHelper

/**
 * Background service that listens for matching blood requests in real-time.
 * Uses Firestore snapshot listeners for < 5 second delivery.
 */
class RequestListenerService : Service() {

    private var listenerRegistration: ListenerRegistration? = null
    private var notificationHelper: NotificationHelper? = null
    private val processedRequests = mutableSetOf<String>()

    override fun onCreate() {
        super.onCreate()
        notificationHelper = NotificationHelper(this)
        startListening()
    }

    private fun startListening() {
        try {
            val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
            val firestore = FirebaseFirestore.getInstance()

            // Get current user's profile first
            firestore.collection("donors").document(uid).get()
                .addOnSuccessListener { doc ->
                    val user = doc.toObject(User::class.java) ?: return@addOnSuccessListener

                    if (!user.isEffectivelyAvailable()) {
                        Log.d("RequestListener", "User not available, not listening")
                        return@addOnSuccessListener
                    }

                    // Listen for active requests matching user's blood group
                    listenerRegistration = firestore.collection("requests")
                        .whereEqualTo("status", RequestStatus.ACTIVE.name)
                        .whereEqualTo("bloodGroup", user.bloodGroup)
                        .addSnapshotListener { snapshot, error ->
                            if (error != null) {
                                Log.e("RequestListener", "Listen error", error)
                                return@addSnapshotListener
                            }

                            snapshot?.documents?.forEach { doc ->
                                val request = doc.toObject(BloodRequest::class.java) ?: return@forEach

                                // Skip already processed
                                if (request.id in processedRequests) return@forEach

                                // Check proximity (10km radius)
                                val distance = GeohashUtil.distanceBetween(
                                    user.latitude, user.longitude,
                                    request.latitude, request.longitude
                                )

                                if (distance <= 10.0) {
                                    processedRequests.add(request.id)
                                    notificationHelper?.showEmergencyNotification(
                                        hospitalName = request.hospitalName,
                                        bloodGroup = request.bloodGroup,
                                        distance = GeohashUtil.formatDistance(distance),
                                        requestId = request.id
                                    )
                                    Log.d("RequestListener", "Emergency notification sent for ${request.id}")
                                }
                            }
                        }
                }
                .addOnFailureListener { e ->
                    Log.e("RequestListener", "Failed to get user profile", e)
                }
        } catch (e: Exception) {
            Log.e("RequestListener", "startListening failed", e)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        listenerRegistration?.remove()
    }
}
