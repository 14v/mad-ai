package com.example.madai.core.data.model

import com.example.madai.core.database.model.CityEntity
import com.example.madai.core.database.model.CurrentWeatherEntity
import com.example.madai.core.database.model.DailyForecastEntity
import com.example.madai.core.database.model.HourlyForecastEntity
import com.example.madai.core.model.City
import com.example.madai.core.network.model.NetworkCity
import com.example.madai.core.network.model.NetworkForecast
import kotlin.time.Instant

private const val UNKNOWN_TIME_ZONE = "UTC"

internal fun NetworkCity.asExternalModel() = City(
    id = id,
    name = name,
    region = admin1,
    country = country,
    countryCode = countryCode,
    latitude = latitude,
    longitude = longitude,
    timeZone = timezone ?: UNKNOWN_TIME_ZONE,
)

internal fun City.asEntity(addedAt: Instant) = CityEntity(
    id = id,
    name = name,
    region = region,
    country = country,
    countryCode = countryCode,
    latitude = latitude,
    longitude = longitude,
    timeZone = timeZone,
    addedAt = addedAt,
)

internal class ForecastEntities(
    val current: CurrentWeatherEntity,
    val hourly: List<HourlyForecastEntity>,
    val daily: List<DailyForecastEntity>,
)

/**
 * Converts the column-oriented API response into rows.
 * Rows missing a required value (the API returns `null` beyond a model's horizon) are dropped.
 */
internal fun NetworkForecast.asEntities(cityId: Long, fetchedAt: Instant) = ForecastEntities(
    current = CurrentWeatherEntity(
        cityId = cityId,
        time = current.time,
        temperatureCelsius = current.temperature,
        apparentTemperatureCelsius = current.apparentTemperature,
        relativeHumidity = current.relativeHumidity,
        windSpeedKmh = current.windSpeed,
        windDirection = current.windDirection,
        pressureHpa = current.pressure,
        weatherCode = current.weatherCode,
        isDay = current.isDay == 1,
        fetchedAt = fetchedAt,
    ),
    hourly = hourly.time.mapIndexedNotNull { i, time ->
        HourlyForecastEntity(
            cityId = cityId,
            time = time,
            temperatureCelsius = hourly.temperature.getOrNull(i) ?: return@mapIndexedNotNull null,
            weatherCode = hourly.weatherCode.getOrNull(i) ?: return@mapIndexedNotNull null,
            precipitationProbability = hourly.precipitationProbability.getOrNull(i),
            isDay = hourly.isDay.getOrNull(i) == 1,
        )
    },
    daily = daily.time.mapIndexedNotNull { i, date ->
        DailyForecastEntity(
            cityId = cityId,
            date = date,
            weatherCode = daily.weatherCode.getOrNull(i) ?: return@mapIndexedNotNull null,
            temperatureMaxCelsius = daily.temperatureMax.getOrNull(i) ?: return@mapIndexedNotNull null,
            temperatureMinCelsius = daily.temperatureMin.getOrNull(i) ?: return@mapIndexedNotNull null,
            sunrise = daily.sunrise.getOrNull(i),
            sunset = daily.sunset.getOrNull(i),
            precipitationProbabilityMax = daily.precipitationProbabilityMax.getOrNull(i),
            uvIndexMax = daily.uvIndexMax.getOrNull(i),
        )
    },
)
