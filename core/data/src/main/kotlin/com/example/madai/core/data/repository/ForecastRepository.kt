package com.example.madai.core.data.repository

import com.example.madai.core.model.Forecast
import kotlinx.coroutines.flow.Flow

interface ForecastRepository {
    /** Cached forecast for [cityId]; `null` until the first successful refresh. */
    fun observeForecast(cityId: Long): Flow<Forecast?>

    /**
     * Downloads a fresh forecast into the cache. Skipped when the cached data is still fresh,
     * unless [force] is set (e.g. pull-to-refresh).
     * @throws Exception on network failure. The cached data is left untouched.
     */
    suspend fun refresh(cityId: Long, force: Boolean = false)

    /** Refreshes all saved cities concurrently. @return `true` if every refresh succeeded. */
    suspend fun refreshAll(force: Boolean = false): Boolean
}
