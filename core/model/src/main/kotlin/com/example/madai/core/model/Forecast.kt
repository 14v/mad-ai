package com.example.madai.core.model

import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

/**
 * Weather forecast for a single city. All local date-times are in the city's time zone.
 *
 * @property fetchedAt when the data was downloaded; used to decide whether a refresh is due.
 */
data class Forecast(
    val cityId: Long,
    val current: CurrentWeather,
    val hourly: List<HourlyWeather>,
    val daily: List<DailyWeather>,
    val fetchedAt: Instant,
)

data class CurrentWeather(
    val time: LocalDateTime,
    val temperature: Temperature,
    val apparentTemperature: Temperature,
    val relativeHumidity: Int,
    val windSpeed: WindSpeed,
    val windDirectionDegrees: Int,
    val pressureHpa: Double,
    val condition: WeatherCondition,
    val isDay: Boolean,
)

data class HourlyWeather(
    val time: LocalDateTime,
    val temperature: Temperature,
    val condition: WeatherCondition,
    val precipitationProbability: Int?,
    val isDay: Boolean,
)

data class DailyWeather(
    val date: LocalDate,
    val condition: WeatherCondition,
    val temperatureMax: Temperature,
    val temperatureMin: Temperature,
    val sunrise: LocalDateTime?,
    val sunset: LocalDateTime?,
    val precipitationProbabilityMax: Int?,
    val uvIndexMax: Double?,
)
