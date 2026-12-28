package com.example.madai.core.data.testdoubles

import com.example.madai.core.database.dao.CityDao
import com.example.madai.core.database.model.CityEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/** Test only. In-memory [CityDao] — avoids Robolectric in repository tests. */
class TestCityDao : CityDao {
    private val entities = MutableStateFlow<Map<Long, CityEntity>>(emptyMap())

    override fun observeCities(): Flow<List<CityEntity>> = entities.map { it.values.sortedBy(CityEntity::addedAt) }

    override fun observeCity(id: Long): Flow<CityEntity?> = entities.map { it[id] }

    override suspend fun getCity(id: Long): CityEntity? = entities.value[id]

    override suspend fun getCities(): List<CityEntity> = entities.value.values.toList()

    override suspend fun insertOrIgnoreCity(city: CityEntity): Long {
        if (city.id in entities.value) return -1
        entities.update { it + (city.id to city) }
        return city.id
    }

    override suspend fun deleteCity(id: Long) = entities.update { it - id }
}
