package com.example.madai.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.example.madai.core.database.model.CurrentWeatherEntity
import com.example.madai.core.database.model.DailyForecastEntity
import com.example.madai.core.database.model.HourlyForecastEntity
import com.example.madai.core.database.model.PopulatedForecast
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow

@Dao
interface ForecastDao {
    @Transaction
    @Query("SELECT * FROM current_weather WHERE city_id = :cityId")
    fun observeForecast(cityId: Long): Flow<PopulatedForecast?>

    @Query("SELECT fetched_at FROM current_weather WHERE city_id = :cityId")
    suspend fun getFetchedAt(cityId: Long): Instant?

    /** Atomically swaps the stored forecast so observers never see a half-written state. */
    @Transaction
    suspend fun replaceForecast(
        current: CurrentWeatherEntity,
        hourly: List<HourlyForecastEntity>,
        daily: List<DailyForecastEntity>,
    ) {
        deleteHourly(current.cityId)
        deleteDaily(current.cityId)
        upsertCurrent(current)
        upsertHourly(hourly)
        upsertDaily(daily)
    }

    @Upsert
    suspend fun upsertCurrent(current: CurrentWeatherEntity)

    @Upsert
    suspend fun upsertHourly(hourly: List<HourlyForecastEntity>)

    @Upsert
    suspend fun upsertDaily(daily: List<DailyForecastEntity>)

    @Query("DELETE FROM hourly_forecast WHERE city_id = :cityId")
    suspend fun deleteHourly(cityId: Long)

    @Query("DELETE FROM daily_forecast WHERE city_id = :cityId")
    suspend fun deleteDaily(cityId: Long)
}
