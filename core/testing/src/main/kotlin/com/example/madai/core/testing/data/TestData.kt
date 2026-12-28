package com.example.madai.core.testing.data

import com.example.madai.core.model.City
import com.example.madai.core.model.CurrentWeather
import com.example.madai.core.model.DailyWeather
import com.example.madai.core.model.Forecast
import com.example.madai.core.model.HourlyWeather
import com.example.madai.core.model.Temperature
import com.example.madai.core.model.WeatherCondition
import com.example.madai.core.model.WindSpeed
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

val tokyo = City(
    id = 1850147,
    name = "Tokyo",
    region = "Tokyo",
    country = "Japan",
    countryCode = "JP",
    latitude = 35.6895,
    longitude = 139.69171,
    timeZone = "Asia/Tokyo",
)

val newcastle = City(
    id = 2155472,
    name = "Newcastle",
    region = "New South Wales",
    country = "Australia",
    countryCode = "AU",
    latitude = -32.92953,
    longitude = 151.7801,
    timeZone = "Australia/Sydney",
)

val rioDeJaneiro = City(
    id = 3451190,
    name = "Rio de Janeiro",
    region = "Rio de Janeiro",
    country = "Brazil",
    countryCode = "BR",
    latitude = -22.90642,
    longitude = -43.18223,
    timeZone = "America/Sao_Paulo",
)

fun testForecast(cityId: Long, temperatureCelsius: Double = 3.5) = Forecast(
    cityId = cityId,
    current = CurrentWeather(
        time = LocalDateTime(2026, 11, 7, 18, 30),
        temperature = Temperature(temperatureCelsius),
        apparentTemperature = Temperature(temperatureCelsius - 3),
        relativeHumidity = 86,
        windSpeed = WindSpeed(7.9),
        windDirectionDegrees = 141,
        pressureHpa = 1027.1,
        condition = WeatherCondition.OVERCAST,
        isDay = false,
    ),
    hourly = (18..23).map { hour ->
        HourlyWeather(
            time = LocalDateTime(2026, 11, 7, hour, 0),
            temperature = Temperature(temperatureCelsius - (hour - 18) * 0.4),
            condition = WeatherCondition.OVERCAST,
            precipitationProbability = 5 * (hour - 18),
            isDay = false,
        )
    },
    daily = (7..13).map { day ->
        DailyWeather(
            date = LocalDate(2026, 11, day),
            condition = if (day % 2 == 0) WeatherCondition.RAIN else WeatherCondition.PARTLY_CLOUDY,
            temperatureMax = Temperature(6.0 + day % 3),
            temperatureMin = Temperature(1.0 + day % 2),
            sunrise = LocalDateTime(2026, 11, day, 7, 13),
            sunset = LocalDateTime(2026, 11, day, 16, 25),
            precipitationProbabilityMax = (day * 7) % 100,
            uvIndexMax = 1.5,
        )
    },
    fetchedAt = Instant.fromEpochSeconds(1_800_000_000),
)
