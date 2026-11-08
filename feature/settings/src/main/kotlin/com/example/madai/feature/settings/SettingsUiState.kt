package com.example.madai.feature.settings

import com.example.madai.core.model.TemperatureUnit
import com.example.madai.core.model.ThemeConfig
import com.example.madai.core.model.WindSpeedUnit

sealed interface SettingsUiState {
    data object Loading : SettingsUiState

    data class Success(
        val temperatureUnit: TemperatureUnit,
        val windSpeedUnit: WindSpeedUnit,
        val themeConfig: ThemeConfig,
        val useDynamicColor: Boolean,
    ) : SettingsUiState
}
