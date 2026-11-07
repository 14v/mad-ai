package com.example.madai.core.model

/** Temperature stored in a canonical unit; converted only at the presentation edge. */
@JvmInline
value class Temperature(val celsius: Double) {
    fun valueIn(unit: TemperatureUnit): Double = when (unit) {
        TemperatureUnit.CELSIUS -> celsius
        TemperatureUnit.FAHRENHEIT -> celsius * 9 / 5 + 32
    }
}

/** Wind speed stored in km/h; converted only at the presentation edge. */
@JvmInline
value class WindSpeed(val kmh: Double) {
    fun valueIn(unit: WindSpeedUnit): Double = when (unit) {
        WindSpeedUnit.KMH -> kmh
        WindSpeedUnit.MS -> kmh / 3.6
        WindSpeedUnit.MPH -> kmh / 1.609344
    }
}

enum class TemperatureUnit { CELSIUS, FAHRENHEIT }

enum class WindSpeedUnit { KMH, MS, MPH }
