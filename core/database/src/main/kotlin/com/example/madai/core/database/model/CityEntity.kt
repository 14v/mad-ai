package com.example.madai.core.database.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.madai.core.model.City
import kotlin.time.Instant

/** A city the user saved. */
@Entity(tableName = "cities")
data class CityEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val region: String?,
    val country: String?,
    @ColumnInfo(name = "country_code") val countryCode: String?,
    val latitude: Double,
    val longitude: Double,
    @ColumnInfo(name = "time_zone") val timeZone: String,
    @ColumnInfo(name = "added_at") val addedAt: Instant,
)

fun CityEntity.asExternalModel() = City(
    id = id,
    name = name,
    region = region,
    country = country,
    countryCode = countryCode,
    latitude = latitude,
    longitude = longitude,
    timeZone = timeZone,
)
