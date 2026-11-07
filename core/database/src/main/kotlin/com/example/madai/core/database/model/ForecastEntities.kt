package com.example.madai.core.database.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

/** Current conditions; one row per city. Deleting the city cascades to all forecast tables. */
@Entity(
    tableName = "current_weather",
    foreignKeys = [
        ForeignKey(
            entity = CityEntity::class,
            parentColumns = ["id"],
            childColumns = ["city_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class CurrentWeatherEntity(
    @PrimaryKey @ColumnInfo(name = "city_id") val cityId: Long,
    val time: LocalDateTime,
    @ColumnInfo(name = "temperature_c") val temperatureCelsius: Double,
    @ColumnInfo(name = "apparent_temperature_c") val apparentTemperatureCelsius: Double,
    @ColumnInfo(name = "relative_humidity") val relativeHumidity: Int,
    @ColumnInfo(name = "wind_speed_kmh") val windSpeedKmh: Double,
    @ColumnInfo(name = "wind_direction") val windDirection: Int,
    @ColumnInfo(name = "pressure_hpa") val pressureHpa: Double,
    @ColumnInfo(name = "weather_code") val weatherCode: Int,
    @ColumnInfo(name = "is_day") val isDay: Boolean,
    @ColumnInfo(name = "fetched_at") val fetchedAt: Instant,
)

@Entity(
    tableName = "hourly_forecast",
    primaryKeys = ["city_id", "time"],
    foreignKeys = [
        ForeignKey(
            entity = CityEntity::class,
            parentColumns = ["id"],
            childColumns = ["city_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class HourlyForecastEntity(
    @ColumnInfo(name = "city_id") val cityId: Long,
    val time: LocalDateTime,
    @ColumnInfo(name = "temperature_c") val temperatureCelsius: Double,
    @ColumnInfo(name = "weather_code") val weatherCode: Int,
    @ColumnInfo(name = "precipitation_probability") val precipitationProbability: Int?,
    @ColumnInfo(name = "is_day") val isDay: Boolean,
)

@Entity(
    tableName = "daily_forecast",
    primaryKeys = ["city_id", "date"],
    foreignKeys = [
        ForeignKey(
            entity = CityEntity::class,
            parentColumns = ["id"],
            childColumns = ["city_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class DailyForecastEntity(
    @ColumnInfo(name = "city_id") val cityId: Long,
    val date: LocalDate,
    @ColumnInfo(name = "weather_code") val weatherCode: Int,
    @ColumnInfo(name = "temperature_max_c") val temperatureMaxCelsius: Double,
    @ColumnInfo(name = "temperature_min_c") val temperatureMinCelsius: Double,
    val sunrise: LocalDateTime?,
    val sunset: LocalDateTime?,
    @ColumnInfo(name = "precipitation_probability_max") val precipitationProbabilityMax: Int?,
    @ColumnInfo(name = "uv_index_max") val uvIndexMax: Double?,
)
