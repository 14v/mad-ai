package com.example.madai.core.network.model

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Open-Meteo forecast response. Hourly and daily blocks are column-oriented
 * (parallel arrays indexed by `time`). Values are always metric; unit conversion happens in the UI.
 */
@Serializable
data class NetworkForecast(
    val timezone: String,
    @SerialName("utc_offset_seconds") val utcOffsetSeconds: Int,
    val current: Current,
    val hourly: Hourly,
    val daily: Daily,
) {
    @Serializable
    data class Current(
        val time: LocalDateTime,
        @SerialName("temperature_2m") val temperature: Double,
        @SerialName("apparent_temperature") val apparentTemperature: Double,
        @SerialName("relative_humidity_2m") val relativeHumidity: Int,
        @SerialName("is_day") val isDay: Int,
        @SerialName("weather_code") val weatherCode: Int,
        @SerialName("wind_speed_10m") val windSpeed: Double,
        @SerialName("wind_direction_10m") val windDirection: Int,
        @SerialName("pressure_msl") val pressure: Double,
    )

    @Serializable
    data class Hourly(
        val time: List<LocalDateTime>,
        @SerialName("temperature_2m") val temperature: List<Double?>,
        @SerialName("weather_code") val weatherCode: List<Int?>,
        @SerialName("precipitation_probability") val precipitationProbability: List<Int?>,
        @SerialName("is_day") val isDay: List<Int?>,
    )

    @Serializable
    data class Daily(
        val time: List<LocalDate>,
        @SerialName("weather_code") val weatherCode: List<Int?>,
        @SerialName("temperature_2m_max") val temperatureMax: List<Double?>,
        @SerialName("temperature_2m_min") val temperatureMin: List<Double?>,
        val sunrise: List<LocalDateTime?>,
        val sunset: List<LocalDateTime?>,
        @SerialName("precipitation_probability_max") val precipitationProbabilityMax: List<Int?>,
        @SerialName("uv_index_max") val uvIndexMax: List<Double?>,
    )
}
