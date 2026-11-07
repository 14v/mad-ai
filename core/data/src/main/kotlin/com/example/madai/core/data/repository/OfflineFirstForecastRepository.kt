package com.example.madai.core.data.repository

import android.database.sqlite.SQLiteConstraintException
import com.example.madai.core.common.result.suspendRunCatching
import com.example.madai.core.data.model.asEntities
import com.example.madai.core.database.dao.CityDao
import com.example.madai.core.database.dao.ForecastDao
import com.example.madai.core.database.model.asExternalModel
import com.example.madai.core.model.Forecast
import com.example.madai.core.network.BreezeNetworkDataSource
import javax.inject.Inject
import kotlin.time.Clock
import kotlin.time.Duration.Companion.minutes
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/** Open-Meteo updates its models roughly every 15–60 minutes; refreshing more often is wasted traffic. */
internal val FORECAST_MAX_AGE = 30.minutes

/**
 * Offline-first: the UI observes Room only, the network merely refreshes Room.
 * All functions are main-safe (Room and Ktor dispatch internally).
 */
internal class OfflineFirstForecastRepository @Inject constructor(
    private val cityDao: CityDao,
    private val forecastDao: ForecastDao,
    private val network: BreezeNetworkDataSource,
    private val clock: Clock,
) : ForecastRepository {

    override fun observeForecast(cityId: Long): Flow<Forecast?> = forecastDao.observeForecast(cityId)
        .map { it?.asExternalModel() }
        .distinctUntilChanged()

    override suspend fun refresh(cityId: Long, force: Boolean) {
        val city = cityDao.getCity(cityId) ?: return
        if (!force && isFresh(cityId)) return

        val forecast = network.getForecast(city.latitude, city.longitude)
        val entities = forecast.asEntities(cityId = cityId, fetchedAt = clock.now())
        try {
            forecastDao.replaceForecast(entities.current, entities.hourly, entities.daily)
        } catch (_: SQLiteConstraintException) {
            // The city was removed while the request was in flight; nothing to store.
        }
    }

    override suspend fun refreshAll(force: Boolean): Boolean = coroutineScope {
        cityDao.getCities()
            .map { city -> async { suspendRunCatching { refresh(city.id, force) } } }
            .awaitAll()
            .all { it.isSuccess }
    }

    private suspend fun isFresh(cityId: Long): Boolean {
        val fetchedAt = forecastDao.getFetchedAt(cityId) ?: return false
        return clock.now() - fetchedAt < FORECAST_MAX_AGE
    }
}
