package com.raktaseva.connect.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import com.raktaseva.connect.models.User
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository handling authentication operations.
 * Uses Firebase Auth for user management and Firestore for donor profiles.
 */
@Singleton
class AuthRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val messaging: FirebaseMessaging
) {

    val currentFirebaseUser: FirebaseUser?
        get() = auth.currentUser

    val isLoggedIn: Boolean
        get() = auth.currentUser != null

    /**
     * Observe authentication state changes.
     */
    fun authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser)
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    /**
     * Register a new donor with email/password and create their profile.
     */
    suspend fun signUp(
        email: String,
        password: String,
        name: String,
        phone: String,
        bloodGroup: String,
        lastDonationDate: Long,
        latitude: Double,
        longitude: Double,
        geohash: String
    ): Result<User> {
        return try {
            // Create auth account
            val authResult = auth.createUserWithEmailAndPassword(email, password).await()
            val uid = authResult.user?.uid ?: throw Exception("Failed to create account")

            // Get FCM token
            val fcmToken = try {
                messaging.token.await()
            } catch (_: Exception) {
                ""
            }

            // Create donor profile
            val user = User(
                uid = uid,
                name = name,
                email = email,
                phone = phone,
                bloodGroup = bloodGroup,
                lastDonationDate = lastDonationDate,
                latitude = latitude,
                longitude = longitude,
                geohash = geohash,
                isAvailable = true,
                fcmToken = fcmToken,
                createdAt = System.currentTimeMillis()
            )

            firestore.collection("donors").document(uid).set(user).await()
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Sign in with email and password.
     */
    suspend fun signIn(email: String, password: String): Result<FirebaseUser> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val user = result.user ?: throw Exception("Sign in failed")

            // Update FCM token on sign in
            try {
                val fcmToken = messaging.token.await()
                firestore.collection("donors").document(user.uid)
                    .update("fcmToken", fcmToken).await()
            } catch (_: Exception) {
                // Non-critical failure
            }

            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Sign out the current user.
     */
    fun signOut() {
        auth.signOut()
    }

    /**
     * Get the current user's donor profile from Firestore.
     */
    suspend fun getCurrentUserProfile(): Result<User> {
        return try {
            val uid = auth.currentUser?.uid ?: throw Exception("Not logged in")
            val doc = firestore.collection("donors").document(uid).get().await()
            val user = doc.toObject(User::class.java) ?: throw Exception("Profile not found")
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
