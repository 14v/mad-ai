package com.example.madai.core.data.repository

import com.example.madai.core.model.TemperatureUnit
import com.example.madai.core.model.ThemeConfig
import com.example.madai.core.model.UserData
import com.example.madai.core.model.WindSpeedUnit
import kotlinx.coroutines.flow.Flow

interface UserDataRepository {
    val userData: Flow<UserData>

    suspend fun setTemperatureUnit(unit: TemperatureUnit)
    suspend fun setWindSpeedUnit(unit: WindSpeedUnit)
    suspend fun setThemeConfig(themeConfig: ThemeConfig)
    suspend fun setDynamicColor(enabled: Boolean)
    suspend fun setSelectedCityId(cityId: Long?)
}
