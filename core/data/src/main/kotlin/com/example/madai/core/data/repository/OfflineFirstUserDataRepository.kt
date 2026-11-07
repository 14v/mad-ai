package com.example.madai.core.data.repository

import com.example.madai.core.datastore.BreezePreferencesDataSource
import com.example.madai.core.model.TemperatureUnit
import com.example.madai.core.model.ThemeConfig
import com.example.madai.core.model.UserData
import com.example.madai.core.model.WindSpeedUnit
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

internal class OfflineFirstUserDataRepository @Inject constructor(
    private val preferences: BreezePreferencesDataSource,
) : UserDataRepository {
    override val userData: Flow<UserData> = preferences.userData

    override suspend fun setTemperatureUnit(unit: TemperatureUnit) = preferences.setTemperatureUnit(unit)
    override suspend fun setWindSpeedUnit(unit: WindSpeedUnit) = preferences.setWindSpeedUnit(unit)
    override suspend fun setThemeConfig(themeConfig: ThemeConfig) = preferences.setThemeConfig(themeConfig)
    override suspend fun setDynamicColor(enabled: Boolean) = preferences.setDynamicColor(enabled)
    override suspend fun setSelectedCityId(cityId: Long?) = preferences.setSelectedCityId(cityId)
}
