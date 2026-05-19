package com.raktaseva.connect.models

/**
 * Represents an emergency blood request.
 * Stored in Firestore "requests" collection.
 */
data class BloodRequest(
    val id: String = "",
    val requesterId: String = "",
    val hospitalName: String = "",
    val patientName: String = "",
    val bloodGroup: String = BloodGroup.A_POSITIVE.display,
    val unitsNeeded: Int = 1,
    val urgency: String = Urgency.HIGH.name,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val geohash: String = "",
    val contactPhone: String = "",
    val additionalNotes: String = "",
    val status: String = RequestStatus.ACTIVE.name,
    val createdAt: Long = System.currentTimeMillis(),
    val acceptedBy: List<String> = emptyList()
) {
    fun getUrgencyEnum(): Urgency = try {
        Urgency.valueOf(urgency)
    } catch (_: Exception) {
        Urgency.HIGH
    }

    fun getStatusEnum(): RequestStatus = try {
        RequestStatus.valueOf(status)
    } catch (_: Exception) {
        RequestStatus.ACTIVE
    }

    fun isActive(): Boolean = getStatusEnum() == RequestStatus.ACTIVE
}
