package com.example.madai.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.madai.core.database.model.CityEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CityDao {
    @Query("SELECT * FROM cities ORDER BY added_at ASC")
    fun observeCities(): Flow<List<CityEntity>>

    @Query("SELECT * FROM cities WHERE id = :id")
    fun observeCity(id: Long): Flow<CityEntity?>

    @Query("SELECT * FROM cities WHERE id = :id")
    suspend fun getCity(id: Long): CityEntity?

    @Query("SELECT * FROM cities")
    suspend fun getCities(): List<CityEntity>

    /** Keeps the original row (and its `added_at` ordering) if the city is already saved. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertOrIgnoreCity(city: CityEntity): Long

    @Query("DELETE FROM cities WHERE id = :id")
    suspend fun deleteCity(id: Long)
}
