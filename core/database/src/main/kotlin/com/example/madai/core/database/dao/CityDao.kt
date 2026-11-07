package com.example.madai.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.madai.core.database.model.CityEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CityDao {
    @Query("SELECT * FROM cities ORDER BY added_at ASC")
    fun observeCities(): Flow<List<CityEntity>>

    @Query("SELECT * FROM cities WHERE id = :id")
    fun observeCity(id: Long): Flow<CityEntity?>

    @Query("SELECT * FROM cities")
    suspend fun getCities(): List<CityEntity>

    @Upsert
    suspend fun upsertCity(city: CityEntity)

    @Query("DELETE FROM cities WHERE id = :id")
    suspend fun deleteCity(id: Long)
}
