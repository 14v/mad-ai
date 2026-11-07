package com.example.madai.core.datastore

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * On-disk representation of user settings.
 *
 * Deliberately separate from the domain model: renaming a domain enum must not corrupt stored data.
 * Every field has a default so that new fields can be added without a migration.
 */
@Serializable
internal data class UserPreferences(
    val temperatureUnit: TemperatureUnitPref = TemperatureUnitPref.CELSIUS,
    val windSpeedUnit: WindSpeedUnitPref = WindSpeedUnitPref.KMH,
    val theme: ThemePref = ThemePref.SYSTEM,
    val useDynamicColor: Boolean = true,
    val selectedCityId: Long? = null,
)

@Serializable
internal enum class TemperatureUnitPref {
    @SerialName("celsius")
    CELSIUS,

    @SerialName("fahrenheit")
    FAHRENHEIT,
}

@Serializable
internal enum class WindSpeedUnitPref {
    @SerialName("kmh")
    KMH,

    @SerialName("ms")
    MS,

    @SerialName("mph")
    MPH,
}

@Serializable
internal enum class ThemePref {
    @SerialName("system")
    SYSTEM,

    @SerialName("light")
    LIGHT,

    @SerialName("dark")
    DARK,
}
