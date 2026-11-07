package com.example.madai.core.datastore

import androidx.datastore.core.DataStore
import com.example.madai.core.model.TemperatureUnit
import com.example.madai.core.model.ThemeConfig
import com.example.madai.core.model.UserData
import com.example.madai.core.model.WindSpeedUnit
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Exposes user settings as domain [UserData]; the persisted format stays internal to this module. */
class BreezePreferencesDataSource @Inject internal constructor(
    private val userPreferences: DataStore<UserPreferences>,
) {
    val userData: Flow<UserData> = userPreferences.data.map { it.asUserData() }

    suspend fun setTemperatureUnit(unit: TemperatureUnit) = update {
        copy(temperatureUnit = TemperatureUnitPref.valueOf(unit.name))
    }

    suspend fun setWindSpeedUnit(unit: WindSpeedUnit) = update {
        copy(windSpeedUnit = WindSpeedUnitPref.valueOf(unit.name))
    }

    suspend fun setThemeConfig(themeConfig: ThemeConfig) = update {
        copy(
            theme = when (themeConfig) {
                ThemeConfig.FOLLOW_SYSTEM -> ThemePref.SYSTEM
                ThemeConfig.LIGHT -> ThemePref.LIGHT
                ThemeConfig.DARK -> ThemePref.DARK
            },
        )
    }

    suspend fun setDynamicColor(enabled: Boolean) = update { copy(useDynamicColor = enabled) }

    suspend fun setSelectedCityId(cityId: Long?) = update { copy(selectedCityId = cityId) }

    private suspend fun update(transform: UserPreferences.() -> UserPreferences) {
        userPreferences.updateData { it.transform() }
    }
}

private fun UserPreferences.asUserData() = UserData(
    temperatureUnit = TemperatureUnit.valueOf(temperatureUnit.name),
    windSpeedUnit = WindSpeedUnit.valueOf(windSpeedUnit.name),
    themeConfig = when (theme) {
        ThemePref.SYSTEM -> ThemeConfig.FOLLOW_SYSTEM
        ThemePref.LIGHT -> ThemeConfig.LIGHT
        ThemePref.DARK -> ThemeConfig.DARK
    },
    useDynamicColor = useDynamicColor,
    selectedCityId = selectedCityId,
)
