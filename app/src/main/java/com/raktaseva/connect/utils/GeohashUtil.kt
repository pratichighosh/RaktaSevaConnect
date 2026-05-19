package com.raktaseva.connect.utils

import kotlin.math.*

/**
 * Geohash utility for encoding lat/lng coordinates and performing
 * proximity-based queries on Firestore.
 *
 * Geohashing divides the Earth into a grid of cells. Nearby locations
 * share similar geohash prefixes, enabling efficient range queries.
 */
object GeohashUtil {

    private const val BASE32 = "0123456789bcdefghjkmnpqrstuvwxyz"
    private const val EARTH_RADIUS_KM = 6371.0

    /**
     * Encode latitude/longitude to a geohash string.
     * @param lat Latitude (-90 to 90)
     * @param lng Longitude (-180 to 180)
     * @param precision Number of characters in the geohash (default 7 ≈ ±76m)
     */
    fun encode(lat: Double, lng: Double, precision: Int = 7): String {
        val hash = StringBuilder()
        var minLat = -90.0
        var maxLat = 90.0
        var minLng = -180.0
        var maxLng = 180.0
        var isEven = true
        var bit = 0
        var ch = 0

        while (hash.length < precision) {
            if (isEven) {
                val mid = (minLng + maxLng) / 2.0
                if (lng >= mid) {
                    ch = ch or (1 shl (4 - bit))
                    minLng = mid
                } else {
                    maxLng = mid
                }
            } else {
                val mid = (minLat + maxLat) / 2.0
                if (lat >= mid) {
                    ch = ch or (1 shl (4 - bit))
                    minLat = mid
                } else {
                    maxLat = mid
                }
            }
            isEven = !isEven
            if (bit < 4) {
                bit++
            } else {
                hash.append(BASE32[ch])
                bit = 0
                ch = 0
            }
        }
        return hash.toString()
    }

    /**
     * Get geohash query bounds for a given center point and radius.
     * Returns a list of (start, end) geohash pairs that cover the search area.
     *
     * For a 10km radius, precision 5 (~5km cells) provides good coverage.
     */
    fun getSearchBounds(lat: Double, lng: Double, radiusKm: Double): List<Pair<String, String>> {
        // Determine appropriate precision based on radius
        val precision = when {
            radiusKm <= 0.5 -> 7
            radiusKm <= 2.0 -> 6
            radiusKm <= 20.0 -> 5
            radiusKm <= 80.0 -> 4
            else -> 3
        }

        val centerHash = encode(lat, lng, precision)
        val neighbors = getNeighbors(centerHash)
        val allHashes = (neighbors + centerHash).sorted()

        // Group contiguous geohashes into ranges
        return allHashes.map { hash ->
            val end = hash.dropLast(1) + BASE32[BASE32.indexOf(hash.last()) + 1].toString()
            Pair(hash, end)
        }
    }

    /**
     * Get the 8 neighboring geohash cells of the given geohash.
     */
    fun getNeighbors(geohash: String): List<String> {
        val (lat, lng) = decode(geohash)
        val (latErr, lngErr) = decodeError(geohash)

        val neighbors = mutableListOf<String>()
        val precision = geohash.length

        for (dLat in listOf(-1, 0, 1)) {
            for (dLng in listOf(-1, 0, 1)) {
                if (dLat == 0 && dLng == 0) continue
                val nLat = lat + dLat * latErr * 2
                val nLng = lng + dLng * lngErr * 2
                if (nLat in -90.0..90.0 && nLng in -180.0..180.0) {
                    neighbors.add(encode(nLat, nLng, precision))
                }
            }
        }
        return neighbors
    }

    /**
     * Decode a geohash back to approximate latitude/longitude.
     */
    fun decode(geohash: String): Pair<Double, Double> {
        var minLat = -90.0
        var maxLat = 90.0
        var minLng = -180.0
        var maxLng = 180.0
        var isEven = true

        for (c in geohash) {
            val cd = BASE32.indexOf(c)
            for (mask in listOf(16, 8, 4, 2, 1)) {
                if (isEven) {
                    val mid = (minLng + maxLng) / 2.0
                    if (cd and mask != 0) minLng = mid else maxLng = mid
                } else {
                    val mid = (minLat + maxLat) / 2.0
                    if (cd and mask != 0) minLat = mid else maxLat = mid
                }
                isEven = !isEven
            }
        }
        return Pair((minLat + maxLat) / 2.0, (minLng + maxLng) / 2.0)
    }

    private fun decodeError(geohash: String): Pair<Double, Double> {
        var latErr = 90.0
        var lngErr = 180.0
        var isEven = true

        for (c in geohash) {
            val cd = BASE32.indexOf(c)
            for (mask in listOf(16, 8, 4, 2, 1)) {
                if (isEven) lngErr /= 2.0 else latErr /= 2.0
                isEven = !isEven
            }
        }
        return Pair(latErr, lngErr)
    }

    /**
     * Calculate distance between two points using the Haversine formula.
     * @return Distance in kilometers.
     */
    fun distanceBetween(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
        val dLat = Math.toRadians(lat2 - lat1)
        val dLng = Math.toRadians(lng2 - lng1)
        val a = sin(dLat / 2).pow(2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLng / 2).pow(2)
        val c = 2 * asin(sqrt(a))
        return EARTH_RADIUS_KM * c
    }

    /**
     * Format distance for display.
     */
    fun formatDistance(distanceKm: Double): String {
        return when {
            distanceKm < 1.0 -> "${(distanceKm * 1000).toInt()}m away"
            distanceKm < 10.0 -> String.format("%.1f km away", distanceKm)
            else -> "${distanceKm.toInt()} km away"
        }
    }
}
