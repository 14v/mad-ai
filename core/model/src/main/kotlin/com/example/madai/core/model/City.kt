package com.example.madai.core.model

/**
 * A geographic location the user can get a forecast for.
 *
 * @property id stable identifier from the geocoding provider (GeoNames id).
 * @property region first-level administrative area (state, province…), if known.
 */
data class City(
    val id: Long,
    val name: String,
    val region: String?,
    val country: String?,
    val countryCode: String?,
    val latitude: Double,
    val longitude: Double,
    val timeZone: String,
)
