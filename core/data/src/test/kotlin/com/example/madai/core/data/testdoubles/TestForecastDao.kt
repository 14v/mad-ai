package com.example.madai.core.data.testdoubles

import com.example.madai.core.database.dao.ForecastDao
import com.example.madai.core.database.model.CurrentWeatherEntity
import com.example.madai.core.database.model.DailyForecastEntity
import com.example.madai.core.database.model.HourlyForecastEntity
import com.example.madai.core.database.model.PopulatedForecast
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/** Test only. In-memory [ForecastDao]; inherits the real `replaceForecast` transaction logic. */
class TestForecastDao : ForecastDao {
    private val current = MutableStateFlow<Map<Long, CurrentWeatherEntity>>(emptyMap())
    private val hourly = MutableStateFlow<List<HourlyForecastEntity>>(emptyList())
    private val daily = MutableStateFlow<List<DailyForecastEntity>>(emptyList())

    override fun observeForecast(cityId: Long): Flow<PopulatedForecast?> = current.map { map ->
        map[cityId]?.let { entity ->
            PopulatedForecast(
                current = entity,
                hourly = hourly.value.filter { it.cityId == cityId },
                daily = daily.value.filter { it.cityId == cityId },
            )
        }
    }

    override suspend fun getFetchedAt(cityId: Long): Instant? = current.value[cityId]?.fetchedAt

    override suspend fun upsertCurrent(current: CurrentWeatherEntity) =
        this.current.update { it + (current.cityId to current) }

    override suspend fun upsertHourly(hourly: List<HourlyForecastEntity>) = this.hourly.update { it + hourly }

    override suspend fun upsertDaily(daily: List<DailyForecastEntity>) = this.daily.update { it + daily }

    override suspend fun deleteHourly(cityId: Long) = hourly.update { rows -> rows.filterNot { it.cityId == cityId } }

    override suspend fun deleteDaily(cityId: Long) = daily.update { rows -> rows.filterNot { it.cityId == cityId } }
}
