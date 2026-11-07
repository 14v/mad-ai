package com.example.madai.core.ui

import com.example.madai.core.model.Temperature
import com.example.madai.core.model.TemperatureUnit
import com.example.madai.core.model.WindSpeed
import com.example.madai.core.model.WindSpeedUnit
import kotlin.math.roundToInt

/** "4°" — the unit is implied by the user's setting, as in most weather apps. */
fun Temperature.format(unit: TemperatureUnit): String = "${valueIn(unit).roundToInt()}°"

fun WindSpeed.format(unit: WindSpeedUnit): String {
    val label = when (unit) {
        WindSpeedUnit.KMH -> "km/h"
        WindSpeedUnit.MS -> "m/s"
        WindSpeedUnit.MPH -> "mph"
    }
    return "${valueIn(unit).roundToInt()} $label"
}

/** Converts an ISO 3166-1 alpha-2 code ("DE") into its flag emoji (🇩🇪) via regional indicator symbols. */
fun countryFlagEmoji(countryCode: String?): String? {
    val code = countryCode?.uppercase()?.takeIf { it.length == 2 && it.all { c -> c in 'A'..'Z' } } ?: return null
    return code.map { Character.toChars(0x1F1E6 + (it - 'A')).concatToString() }.joinToString("")
}
