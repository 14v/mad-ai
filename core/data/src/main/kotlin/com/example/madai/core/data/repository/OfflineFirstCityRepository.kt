package com.example.madai.core.data.repository

import com.example.madai.core.data.model.asEntity
import com.example.madai.core.data.model.asExternalModel
import com.example.madai.core.database.dao.CityDao
import com.example.madai.core.database.dao.ForecastDao
import com.example.madai.core.database.model.CityEntity
import com.example.madai.core.database.model.PopulatedForecast
import com.example.madai.core.database.model.asExternalModel
import com.example.madai.core.model.City
import com.example.madai.core.network.BreezeNetworkDataSource
import java.util.Locale
import javax.inject.Inject
import kotlin.time.Clock
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/** The geocoding API needs at least 2 characters to return anything meaningful. */
internal const val MIN_SEARCH_QUERY_LENGTH = 2

internal class OfflineFirstCityRepository @Inject constructor(
    private val cityDao: CityDao,
    private val forecastDao: ForecastDao,
    private val network: BreezeNetworkDataSource,
    private val clock: Clock,
) : CityRepository {

    override val savedCities: Flow<List<City>> = cityDao.observeCities()
        .map { entities -> entities.map { it.asExternalModel() } }
        .distinctUntilChanged()

    override fun observeCity(id: Long): Flow<City?> = cityDao.observeCity(id)
        .map { it?.asExternalModel() }
        .distinctUntilChanged()

    override suspend fun searchCities(query: String): List<City> {
        val trimmed = query.trim()
        if (trimmed.length < MIN_SEARCH_QUERY_LENGTH) return emptyList()
        return network.searchCities(trimmed, language = Locale.getDefault().language)
            .map { it.asExternalModel() }
    }

    override suspend fun saveCity(city: City) {
        cityDao.insertOrIgnoreCity(city.asEntity(addedAt = clock.now()))
    }

    override suspend fun removeCity(id: Long): RemovedCity? {
        val entity = cityDao.getCity(id) ?: return null
        // Deleting the city cascades to its forecast, so read that first.
        val forecast = forecastDao.observeForecast(id).first()
        cityDao.deleteCity(id)
        return RemovedCityEntities(entity, forecast)
    }

    override suspend fun restoreCity(removed: RemovedCity) {
        require(removed is RemovedCityEntities) { "Not created by this repository: $removed" }
        val inserted = cityDao.insertOrIgnoreCity(removed.entity) != ROW_IGNORED
        if (inserted && removed.forecast != null) {
            forecastDao.replaceForecast(
                current = removed.forecast.current,
                hourly = removed.forecast.hourly,
                daily = removed.forecast.daily,
            )
        }
    }
}

/** What Room returns from an insert skipped by `OnConflictStrategy.IGNORE`. */
private const val ROW_IGNORED = -1L

private class RemovedCityEntities(val entity: CityEntity, val forecast: PopulatedForecast?) : RemovedCity {
    override val city: City = entity.asExternalModel()
}
