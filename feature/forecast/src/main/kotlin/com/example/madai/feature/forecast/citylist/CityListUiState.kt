package com.example.madai.feature.forecast.citylist

import com.example.madai.core.model.City
import com.example.madai.core.model.CurrentWeather
import com.example.madai.core.model.DailyWeather
import com.example.madai.core.model.TemperatureUnit

/** One row of the city list. Weather fields are `null` until the first forecast download. */
data class CityWeatherSummary(val city: City, val current: CurrentWeather?, val today: DailyWeather?)

sealed interface CityListUiState {
    data object Loading : CityListUiState

    data class Success(
        val cities: List<CityWeatherSummary>,
        val selectedCityId: Long?,
        val temperatureUnit: TemperatureUnit,
        val isRefreshing: Boolean,
        val isOffline: Boolean,
        /** Just removed; the UI offers to undo it, then acknowledges. */
        val removedCity: City? = null,
    ) : CityListUiState
}
