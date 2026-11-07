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

    suspend fun removeCity(id: Long)
}
