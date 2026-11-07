package com.example.madai.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.madai.core.database.dao.CityDao
import com.example.madai.core.database.dao.ForecastDao
import com.example.madai.core.database.model.CityEntity
import com.example.madai.core.database.model.CurrentWeatherEntity
import com.example.madai.core.database.model.DailyForecastEntity
import com.example.madai.core.database.model.HourlyForecastEntity
import com.example.madai.core.database.util.Converters

/**
 * Schema changes: bump [version], add an `@AutoMigration` (or a manual Migration), and commit the
 * generated JSON in `schemas/`.
 */
@Database(
    entities = [
        CityEntity::class,
        CurrentWeatherEntity::class,
        HourlyForecastEntity::class,
        DailyForecastEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
@TypeConverters(Converters::class)
internal abstract class BreezeDatabase : RoomDatabase() {
    abstract fun cityDao(): CityDao
    abstract fun forecastDao(): ForecastDao
}
