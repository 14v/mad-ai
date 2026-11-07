package com.example.madai.core.database.model

import androidx.room.Embedded
import androidx.room.Relation
import com.example.madai.core.model.CurrentWeather
import com.example.madai.core.model.DailyWeather
import com.example.madai.core.model.Forecast
import com.example.madai.core.model.HourlyWeather
import com.example.madai.core.model.Temperature
import com.example.madai.core.model.WeatherCondition
import com.example.madai.core.model.WindSpeed

/** Current weather joined with its hourly and daily rows, loaded by Room in one transaction. */
data class PopulatedForecast(
    @Embedded val current: CurrentWeatherEntity,
    @Relation(parentColumn = "city_id", entityColumn = "city_id")
    val hourly: List<HourlyForecastEntity>,
    @Relation(parentColumn = "city_id", entityColumn = "city_id")
    val daily: List<DailyForecastEntity>,
)

fun PopulatedForecast.asExternalModel() = Forecast(
    cityId = current.cityId,
    current = CurrentWeather(
        time = current.time,
        temperature = Temperature(current.temperatureCelsius),
        apparentTemperature = Temperature(current.apparentTemperatureCelsius),
        relativeHumidity = current.relativeHumidity,
        windSpeed = WindSpeed(current.windSpeedKmh),
        windDirectionDegrees = current.windDirection,
        pressureHpa = current.pressureHpa,
        condition = WeatherCondition.fromWmoCode(current.weatherCode),
        isDay = current.isDay,
    ),
    // @Relation does not guarantee ordering.
    hourly = hourly.sortedBy { it.time }.map {
        HourlyWeather(
            time = it.time,
            temperature = Temperature(it.temperatureCelsius),
            condition = WeatherCondition.fromWmoCode(it.weatherCode),
            precipitationProbability = it.precipitationProbability,
            isDay = it.isDay,
        )
    },
    daily = daily.sortedBy { it.date }.map {
        DailyWeather(
            date = it.date,
            condition = WeatherCondition.fromWmoCode(it.weatherCode),
            temperatureMax = Temperature(it.temperatureMaxCelsius),
            temperatureMin = Temperature(it.temperatureMinCelsius),
            sunrise = it.sunrise,
            sunset = it.sunset,
            precipitationProbabilityMax = it.precipitationProbabilityMax,
            uvIndexMax = it.uvIndexMax,
        )
    },
    fetchedAt = current.fetchedAt,
)
