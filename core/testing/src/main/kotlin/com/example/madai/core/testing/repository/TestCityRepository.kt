package com.example.madai.core.testing.repository

import com.example.madai.core.data.repository.CityRepository
import com.example.madai.core.data.repository.RemovedCity
import com.example.madai.core.model.City
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/** Test only. In-memory [CityRepository] with configurable search results. */
class TestCityRepository : CityRepository {
    private val cities = MutableStateFlow<List<City>>(emptyList())

    /** Results returned by [searchCities]; set [searchError] to make it throw instead. */
    var searchResults: List<City> = emptyList()
    var searchError: Throwable? = null

    override val savedCities: Flow<List<City>> = cities

    override fun observeCity(id: Long): Flow<City?> = cities.map { list -> list.find { it.id == id } }

    override suspend fun searchCities(query: String): List<City> {
        searchError?.let { throw it }
        return searchResults
    }

    override suspend fun saveCity(city: City) = cities.update { list ->
        if (list.any { it.id == city.id }) list else list + city
    }

    override suspend fun removeCity(id: Long): RemovedCity? {
        val index = cities.value.indexOfFirst { it.id == id }
        if (index == -1) return null
        val removed = TestRemovedCity(cities.value[index], index)
        cities.update { it - removed.city }
        return removed
    }

    override suspend fun restoreCity(removed: RemovedCity) = cities.update { list ->
        val index = (removed as TestRemovedCity).index.coerceAtMost(list.size)
        if (list.any { it.id == removed.city.id }) {
            list
        } else {
            list.take(index) + removed.city + list.drop(index)
        }
    }
}

/** Test only. Remembers the position so [TestCityRepository] can restore it. */
private class TestRemovedCity(override val city: City, val index: Int) : RemovedCity
