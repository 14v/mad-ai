package com.example.madai.core.data.testdoubles

import com.example.madai.core.network.BreezeNetworkDataSource
import com.example.madai.core.network.model.NetworkCity
import com.example.madai.core.network.model.NetworkForecast
import java.io.IOException
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

/** Test only. [BreezeNetworkDataSource] with canned responses. */
class TestBreezeNetworkDataSource : BreezeNetworkDataSource {
    var cities: List<NetworkCity> = emptyList()
    var forecast: NetworkForecast = testNetworkForecast()

    /** Coordinates for which [getForecast] fails, to simulate partial outages. */
    val failingLatitudes = mutableSetOf<Double>()
    var searchCalls = 0
        private set
    var forecastCalls = 0
        private set

    override suspend fun searchCities(query: String, count: Int, language: String): List<NetworkCity> {
        searchCalls++
        return cities.filter { it.name.contains(query, ignoreCase = true) }
    }

    override suspend fun getForecast(latitude: Double, longitude: Double): NetworkForecast {
        forecastCalls++
        if (latitude in failingLatitudes) throw IOException("Simulated network failure")
        return forecast
    }
}

fun testNetworkForecast(temperature: Double = 3.5) = NetworkForecast(
    timezone = "Europe/Berlin",
    utcOffsetSeconds = 3600,
    current = NetworkForecast.Current(
        time = LocalDateTime(2026, 11, 7, 18, 30),
        temperature = temperature,
        apparentTemperature = 0.5,
        relativeHumidity = 86,
        isDay = 0,
        weatherCode = 3,
        windSpeed = 7.9,
        windDirection = 141,
        pressure = 1027.1,
    ),
    hourly = NetworkForecast.Hourly(
        time = listOf(LocalDateTime(2026, 11, 7, 18, 0), LocalDateTime(2026, 11, 7, 19, 0)),
        temperature = listOf(3.9, null),
        weatherCode = listOf(3, 3),
        precipitationProbability = listOf(null, 10),
        isDay = listOf(0, 0),
    ),
    daily = NetworkForecast.Daily(
        time = listOf(LocalDate(2026, 11, 7), LocalDate(2026, 11, 8)),
        weatherCode = listOf(51, 45),
        temperatureMax = listOf(6.2, 7.6),
        temperatureMin = listOf(1.1, 1.1),
        sunrise = listOf(LocalDateTime(2026, 11, 7, 7, 13), null),
        sunset = listOf(LocalDateTime(2026, 11, 7, 16, 25), null),
        precipitationProbabilityMax = listOf(0, null),
        uvIndexMax = listOf(1.85, null),
    ),
)
