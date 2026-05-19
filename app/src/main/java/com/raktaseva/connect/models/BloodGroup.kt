package com.raktaseva.connect.models

/**
 * Enum representing all blood groups.
 * Used for donor registration and blood request matching.
 */
enum class BloodGroup(val display: String) {
    A_POSITIVE("A+"),
    A_NEGATIVE("A-"),
    B_POSITIVE("B+"),
    B_NEGATIVE("B-"),
    O_POSITIVE("O+"),
    O_NEGATIVE("O-"),
    AB_POSITIVE("AB+"),
    AB_NEGATIVE("AB-");

    companion object {
        fun fromDisplay(display: String): BloodGroup {
            return entries.firstOrNull { it.display == display } ?: A_POSITIVE
        }

        fun allDisplayValues(): List<String> = entries.map { it.display }
    }
}

/**
 * Urgency level for blood requests.
 */
enum class Urgency(val display: String, val priority: Int) {
    CRITICAL("Critical", 0),
    HIGH("High", 1),
    MEDIUM("Medium", 2),
    LOW("Low", 3)
}

/**
 * Status of a blood request.
 */
enum class RequestStatus(val display: String) {
    ACTIVE("Active"),
    FULFILLED("Fulfilled"),
    CANCELLED("Cancelled"),
    EXPIRED("Expired")
}

/**
 * Status of a donor's response to a request.
 */
enum class ResponseStatus(val display: String) {
    PENDING("Pending"),
    ACCEPTED("Accepted"),
    DECLINED("Declined")
}
