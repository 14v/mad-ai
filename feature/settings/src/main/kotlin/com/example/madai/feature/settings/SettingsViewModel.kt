package com.example.madai.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.madai.core.data.repository.UserDataRepository
import com.example.madai.core.model.TemperatureUnit
import com.example.madai.core.model.ThemeConfig
import com.example.madai.core.model.WindSpeedUnit
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Settings are read straight from DataStore and written back immediately — no "Save" button.
 * The rest of the app observes the same flow, so a change is applied everywhere at once
 * (e.g. the theme switches while this screen is still open).
 */
@HiltViewModel
class SettingsViewModel @Inject constructor(private val userDataRepository: UserDataRepository) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = userDataRepository.userData
        .map {
            SettingsUiState.Success(
                temperatureUnit = it.temperatureUnit,
                windSpeedUnit = it.windSpeedUnit,
                themeConfig = it.themeConfig,
                useDynamicColor = it.useDynamicColor,
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000),
            initialValue = SettingsUiState.Loading,
        )

    fun setTemperatureUnit(unit: TemperatureUnit) {
        viewModelScope.launch { userDataRepository.setTemperatureUnit(unit) }
    }

    fun setWindSpeedUnit(unit: WindSpeedUnit) {
        viewModelScope.launch { userDataRepository.setWindSpeedUnit(unit) }
    }

    fun setThemeConfig(themeConfig: ThemeConfig) {
        viewModelScope.launch { userDataRepository.setThemeConfig(themeConfig) }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { userDataRepository.setDynamicColor(enabled) }
    }
}
