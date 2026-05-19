package com.raktaseva.connect.models

/**
 * Represents a registered blood donor.
 * Stored in Firestore "donors" collection.
 */
data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val bloodGroup: String = BloodGroup.A_POSITIVE.display,
    val lastDonationDate: Long = 0L,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val geohash: String = "",
    val isAvailable: Boolean = true,
    val fcmToken: String = "",
    val createdAt: Long = System.currentTimeMillis()
) {
    /**
     * Check if the donor is eligible to donate (>= 90 days since last donation).
     */
    fun isEligibleToDonate(): Boolean {
        if (lastDonationDate == 0L) return true
        val daysSinceDonation = (System.currentTimeMillis() - lastDonationDate) / (1000 * 60 * 60 * 24)
        return daysSinceDonation >= 90
    }

    /**
     * Days remaining before donor becomes eligible again.
     */
    fun daysUntilEligible(): Int {
        if (lastDonationDate == 0L) return 0
        val daysSinceDonation = (System.currentTimeMillis() - lastDonationDate) / (1000 * 60 * 60 * 24)
        return maxOf(0, (90 - daysSinceDonation).toInt())
    }

    /**
     * Effective availability: must be toggled available AND eligible.
     */
    fun isEffectivelyAvailable(): Boolean = isAvailable && isEligibleToDonate()
}
