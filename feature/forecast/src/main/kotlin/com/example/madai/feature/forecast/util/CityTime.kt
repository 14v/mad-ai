package com.example.madai.feature.forecast.util

import com.example.madai.core.model.City
import com.example.madai.core.model.Forecast
import kotlin.time.Instant
import kotlinx.datetime.IllegalTimeZoneException
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/** The city's wall-clock time. Falls back to the device zone if the stored zone id is unknown. */
internal fun City.localDateTime(now: Instant): LocalDateTime {
    val zone = try {
        TimeZone.of(timeZone)
    } catch (_: IllegalTimeZoneException) {
        TimeZone.currentSystemDefault()
    }
    return now.toLocalDateTime(zone)
}

/**
 * Cached forecasts age: drop hours and days that are already in the past for the city, so an
 * offline user opening the app tomorrow doesn't see yesterday as "Today".
 */
internal fun Forecast.dropPast(cityNow: LocalDateTime): Forecast {
    val currentHourStart = LocalDateTime(cityNow.date, kotlinx.datetime.LocalTime(cityNow.hour, 0))
    return copy(
        hourly = hourly.filter { it.time >= currentHourStart },
        daily = daily.filter { it.date >= cityNow.date },
    )
}
