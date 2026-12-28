package com.example.madai.core.testing.repository

import com.example.madai.core.data.repository.ForecastRepository
import com.example.madai.core.model.Forecast
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/** Test only. In-memory [ForecastRepository] that records refreshes. */
class TestForecastRepository : ForecastRepository {
    private val forecasts = MutableStateFlow<Map<Long, Forecast>>(emptyMap())

    /** Set to make [refresh] throw. */
    var refreshError: Throwable? = null
    val refreshedCityIds = mutableListOf<Long>()

    /** Test-only: pushes a forecast as if it had been fetched. */
    fun sendForecast(forecast: Forecast) = forecasts.update { it + (forecast.cityId to forecast) }

    override fun observeForecast(cityId: Long): Flow<Forecast?> = forecasts.map { it[cityId] }

    override suspend fun refresh(cityId: Long, force: Boolean) {
        refreshError?.let { throw it }
        refreshedCityIds += cityId
    }

    var refreshAllCalls = 0
        private set

    override suspend fun refreshAll(force: Boolean): Boolean {
        refreshAllCalls++
        return refreshError == null
    }
}
