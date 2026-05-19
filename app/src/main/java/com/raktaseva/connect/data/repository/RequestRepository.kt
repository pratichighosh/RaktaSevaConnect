package com.raktaseva.connect.data.repository

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.raktaseva.connect.models.BloodRequest
import com.raktaseva.connect.models.DonorResponse
import com.raktaseva.connect.models.RequestStatus
import com.raktaseva.connect.models.ResponseStatus
import com.raktaseva.connect.utils.GeohashUtil
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RequestRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private val requestsCollection = firestore.collection("requests")

    suspend fun createRequest(request: BloodRequest): Result<String> {
        return try {
            val docRef = requestsCollection.document()
            val requestWithId = request.copy(
                id = docRef.id,
                requesterId = auth.currentUser?.uid ?: ""
            )
            docRef.set(requestWithId).await()
            Result.success(docRef.id)
        } catch (e: Exception) { Result.failure(e) }
    }

    fun observeActiveRequests(): Flow<List<BloodRequest>> = callbackFlow {
        val listener = requestsCollection
            .whereEqualTo("status", RequestStatus.ACTIVE.name)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("RequestRepo", "observeActiveRequests error", error)
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val requests = snapshot?.documents?.mapNotNull {
                    it.toObject(BloodRequest::class.java)
                }?.sortedByDescending { it.createdAt } ?: emptyList()
                trySend(requests)
            }
        awaitClose { listener.remove() }
    }

    fun observeNearbyRequests(
        bloodGroup: String, userLat: Double, userLng: Double, radiusKm: Double = 10.0
    ): Flow<List<Pair<BloodRequest, Double>>> = callbackFlow {
        val listener = requestsCollection
            .whereEqualTo("status", RequestStatus.ACTIVE.name)
            .whereEqualTo("bloodGroup", bloodGroup)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("RequestRepo", "observeNearbyRequests error", error)
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val requests = snapshot?.documents?.mapNotNull { doc ->
                    val request = doc.toObject(BloodRequest::class.java) ?: return@mapNotNull null
                    val distance = GeohashUtil.distanceBetween(
                        userLat, userLng, request.latitude, request.longitude
                    )
                    if (distance <= radiusKm) Pair(request, distance) else null
                }?.sortedWith(compareBy({ it.first.getUrgencyEnum().priority }, { it.second }))
                    ?: emptyList()
                trySend(requests)
            }
        awaitClose { listener.remove() }
    }

    suspend fun acceptRequest(requestId: String, donor: com.raktaseva.connect.models.User): Result<Unit> {
        return try {
            val response = DonorResponse(
                donorUid = donor.uid, donorName = donor.name,
                donorPhone = donor.phone, donorBloodGroup = donor.bloodGroup,
                requestId = requestId, status = ResponseStatus.ACCEPTED.name
            )
            requestsCollection.document(requestId)
                .collection("responses").document(donor.uid).set(response).await()
            val requestDoc = requestsCollection.document(requestId).get().await()
            val current = requestDoc.toObject(BloodRequest::class.java)
            if (current != null) {
                val updated = current.acceptedBy.toMutableList().apply { add(donor.uid) }
                requestsCollection.document(requestId).update("acceptedBy", updated).await()
            }
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun getRequestById(requestId: String): Result<BloodRequest> {
        return try {
            val doc = requestsCollection.document(requestId).get().await()
            Result.success(doc.toObject(BloodRequest::class.java) ?: throw Exception("Not found"))
        } catch (e: Exception) { Result.failure(e) }
    }

    fun observeRequest(requestId: String): Flow<BloodRequest?> = callbackFlow {
        val listener = requestsCollection.document(requestId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("RequestRepo", "observeRequest error", error)
                    trySend(null)
                    return@addSnapshotListener
                }
                trySend(snapshot?.toObject(BloodRequest::class.java))
            }
        awaitClose { listener.remove() }
    }

    suspend fun getRequestResponses(requestId: String): Result<List<DonorResponse>> {
        return try {
            val snapshot = requestsCollection.document(requestId)
                .collection("responses").get().await()
            Result.success(snapshot.documents.mapNotNull { it.toObject(DonorResponse::class.java) })
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun cancelRequest(requestId: String): Result<Unit> {
        return try {
            requestsCollection.document(requestId)
                .update("status", RequestStatus.CANCELLED.name).await()
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }
}
