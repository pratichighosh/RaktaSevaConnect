package com.raktaseva.connect.models

/**
 * Represents a donor's response to a blood request.
 * Stored as a sub-collection under "requests/{requestId}/responses".
 */
data class DonorResponse(
    val donorUid: String = "",
    val donorName: String = "",
    val donorPhone: String = "",
    val donorBloodGroup: String = "",
    val requestId: String = "",
    val status: String = ResponseStatus.ACCEPTED.name,
    val respondedAt: Long = System.currentTimeMillis()
) {
    fun getStatusEnum(): ResponseStatus = try {
        ResponseStatus.valueOf(status)
    } catch (_: Exception) {
        ResponseStatus.PENDING
    }
}
