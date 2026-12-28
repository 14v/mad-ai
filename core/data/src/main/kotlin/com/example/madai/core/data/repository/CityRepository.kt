package com.example.madai.core.data.repository

import com.example.madai.core.model.City
import kotlinx.coroutines.flow.Flow

interface CityRepository {
    /** Saved cities in the order they were added. Backed by the local database. */
    val savedCities: Flow<List<City>>

    fun observeCity(id: Long): Flow<City?>

    /**
     * Online-only search; results are not cached.
     * @throws Exception on network failure.
     */
    suspend fun searchCities(query: String): List<City>

    /** Saves [city]; does nothing if it is already saved. */
    suspend fun saveCity(city: City)

    /** @return what was removed, for [restoreCity]; `null` if the city wasn't saved. */
    suspend fun removeCity(id: Long): RemovedCity?

    /**
     * Undoes [removeCity]: the city returns to its original place with its cached forecast, so undo works offline.
     * Does nothing if the city has been saved again in the meantime.
     */
    suspend fun restoreCity(removed: RemovedCity)
}

/** A snapshot of a removed city. Implementations carry whatever their repository needs to restore it. */
interface RemovedCity {
    val city: City
}
