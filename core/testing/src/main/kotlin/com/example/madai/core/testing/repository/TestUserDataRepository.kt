package com.example.madai.core.testing.repository

import com.example.madai.core.data.repository.UserDataRepository
import com.example.madai.core.model.TemperatureUnit
import com.example.madai.core.model.ThemeConfig
import com.example.madai.core.model.UserData
import com.example.madai.core.model.WindSpeedUnit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

val defaultUserData = UserData(
    temperatureUnit = TemperatureUnit.CELSIUS,
    windSpeedUnit = WindSpeedUnit.KMH,
    themeConfig = ThemeConfig.FOLLOW_SYSTEM,
    useDynamicColor = true,
    selectedCityId = null,
)

/** Test only. In-memory [UserDataRepository]. */
class TestUserDataRepository(initial: UserData = defaultUserData) : UserDataRepository {
    override val userData = MutableStateFlow(initial)

    override suspend fun setTemperatureUnit(unit: TemperatureUnit) = userData.update { it.copy(temperatureUnit = unit) }
    override suspend fun setWindSpeedUnit(unit: WindSpeedUnit) = userData.update { it.copy(windSpeedUnit = unit) }
    override suspend fun setThemeConfig(themeConfig: ThemeConfig) =
        userData.update { it.copy(themeConfig = themeConfig) }
    override suspend fun setDynamicColor(enabled: Boolean) = userData.update { it.copy(useDynamicColor = enabled) }
    override suspend fun setSelectedCityId(cityId: Long?) = userData.update { it.copy(selectedCityId = cityId) }
}
