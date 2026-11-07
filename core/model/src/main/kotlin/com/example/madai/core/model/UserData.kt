package com.example.madai.core.model

/** User-configurable app settings. */
data class UserData(
    val temperatureUnit: TemperatureUnit,
    val windSpeedUnit: WindSpeedUnit,
    val themeConfig: ThemeConfig,
    val useDynamicColor: Boolean,
    /** City shown on launch; `null` until the user picks one. */
    val selectedCityId: Long?,
)

enum class ThemeConfig { FOLLOW_SYSTEM, LIGHT, DARK }
