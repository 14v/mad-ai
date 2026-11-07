package com.example.madai.core.network.ktor

import com.example.madai.core.network.BreezeNetworkDataSource
import com.example.madai.core.network.model.NetworkCity
import com.example.madai.core.network.model.NetworkForecast
import com.example.madai.core.network.model.NetworkGeocodingResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import javax.inject.Inject
import javax.inject.Singleton

private const val GEOCODING_URL = "https://geocoding-api.open-meteo.com/v1/search"
private const val FORECAST_URL = "https://api.open-meteo.com/v1/forecast"

private val CURRENT_FIELDS = listOf(
    "temperature_2m",
    "apparent_temperature",
    "relative_humidity_2m",
    "is_day",
    "weather_code",
    "wind_speed_10m",
    "wind_direction_10m",
    "pressure_msl",
)
private val HOURLY_FIELDS = listOf("temperature_2m", "weather_code", "precipitation_probability", "is_day")
private val DAILY_FIELDS = listOf(
    "weather_code",
    "temperature_2m_max",
    "temperature_2m_min",
    "sunrise",
    "sunset",
    "precipitation_probability_max",
    "uv_index_max",
)
private const val FORECAST_DAYS = 10
private const val FORECAST_HOURS = 24

/** [BreezeNetworkDataSource] backed by the free, key-less Open-Meteo API. */
@Singleton
internal class KtorBreezeNetwork @Inject constructor(private val client: HttpClient) : BreezeNetworkDataSource {

    override suspend fun searchCities(query: String, count: Int, language: String): List<NetworkCity> =
        client.get(GEOCODING_URL) {
            parameter("name", query)
            parameter("count", count)
            parameter("language", language)
            parameter("format", "json")
        }.body<NetworkGeocodingResponse>().results

    override suspend fun getForecast(latitude: Double, longitude: Double): NetworkForecast = client.get(FORECAST_URL) {
        parameter("latitude", latitude)
        parameter("longitude", longitude)
        parameter("current", CURRENT_FIELDS.joinToString(","))
        parameter("hourly", HOURLY_FIELDS.joinToString(","))
        parameter("daily", DAILY_FIELDS.joinToString(","))
        parameter("timezone", "auto")
        parameter("forecast_days", FORECAST_DAYS)
        parameter("forecast_hours", FORECAST_HOURS)
    }.body()
}
