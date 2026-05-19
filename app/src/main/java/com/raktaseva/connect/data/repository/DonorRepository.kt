package com.raktaseva.connect.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.raktaseva.connect.models.User
import com.raktaseva.connect.utils.GeohashUtil
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DonorRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private val donorsCollection = firestore.collection("donors")

    suspend fun updateLocation(uid: String, lat: Double, lng: Double): Result<Unit> {
        return try {
            val geohash = GeohashUtil.encode(lat, lng)
            donorsCollection.document(uid).update(
                mapOf("latitude" to lat, "longitude" to lng, "geohash" to geohash)
            ).await()
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun updateAvailability(uid: String, available: Boolean): Result<Unit> {
        return try {
            donorsCollection.document(uid).update("isAvailable", available).await()
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun updateLastDonationDate(uid: String, date: Long): Result<Unit> {
        return try {
            val daysSince = (System.currentTimeMillis() - date) / (1000 * 60 * 60 * 24)
            donorsCollection.document(uid).update(
                mapOf("lastDonationDate" to date, "isAvailable" to (daysSince >= 90))
            ).await()
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun getNearbyDonors(
        bloodGroup: String, centerLat: Double, centerLng: Double, radiusKm: Double = 10.0
    ): Result<List<Pair<User, Double>>> {
        return try {
            val bounds = GeohashUtil.getSearchBounds(centerLat, centerLng, radiusKm)
            val allDonors = mutableListOf<Pair<User, Double>>()
            for ((start, end) in bounds) {
                val snapshot = donorsCollection
                    .whereEqualTo("bloodGroup", bloodGroup)
                    .whereEqualTo("isAvailable", true)
                    .whereGreaterThanOrEqualTo("geohash", start)
                    .whereLessThan("geohash", end)
                    .get().await()
                for (doc in snapshot.documents) {
                    val donor = doc.toObject(User::class.java) ?: continue
                    if (!donor.isEligibleToDonate()) continue
                    val distance = GeohashUtil.distanceBetween(centerLat, centerLng, donor.latitude, donor.longitude)
                    if (distance <= radiusKm) allDonors.add(Pair(donor, distance))
                }
            }
            Result.success(allDonors.sortedBy { it.second })
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun getDonorProfile(uid: String): Result<User> {
        return try {
            val doc = donorsCollection.document(uid).get().await()
            Result.success(doc.toObject(User::class.java) ?: throw Exception("Not found"))
        } catch (e: Exception) { Result.failure(e) }
    }

    fun observeDonorProfile(uid: String): Flow<User?> = callbackFlow {
        val listener = donorsCollection.document(uid).addSnapshotListener { snapshot, error ->
            if (error != null) {
                android.util.Log.e("DonorRepo", "observeDonorProfile error", error)
                trySend(null)
                return@addSnapshotListener
            }
            trySend(snapshot?.toObject(User::class.java))
        }
        awaitClose { listener.remove() }
    }

    suspend fun updateProfile(uid: String, updates: Map<String, Any>): Result<Unit> {
        return try {
            donorsCollection.document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }
}
