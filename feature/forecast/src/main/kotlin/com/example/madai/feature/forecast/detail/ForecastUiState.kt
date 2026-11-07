package com.example.madai.feature.forecast.detail

import com.example.madai.core.model.City
import com.example.madai.core.model.Forecast
import com.example.madai.core.model.TemperatureUnit
import com.example.madai.core.model.WindSpeedUnit

sealed interface ForecastUiState {
    data object Loading : ForecastUiState

    /** The city was removed (e.g. from another pane); the screen should close itself. */
    data object CityNotFound : ForecastUiState

    data class Success(
        val city: City,
        /** `null` until the first successful download. Past hours/days are already dropped. */
        val forecast: Forecast?,
        val temperatureUnit: TemperatureUnit,
        val windSpeedUnit: WindSpeedUnit,
        val isRefreshing: Boolean,
        val isOffline: Boolean,
        /** Set after a failed refresh; cleared by [ForecastViewModel.onRefreshErrorShown]. */
        val showRefreshError: Boolean,
    ) : ForecastUiState
}
