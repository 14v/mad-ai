package com.example.madai.feature.forecast.citylist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.madai.core.data.repository.CityRepository
import com.example.madai.core.data.repository.ForecastRepository
import com.example.madai.core.data.repository.UserDataRepository
import com.example.madai.core.data.util.NetworkMonitor
import com.example.madai.core.data.util.SyncManager
import com.example.madai.core.model.City
import com.example.madai.feature.forecast.util.dropPast
import com.example.madai.feature.forecast.util.localDateTime
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.time.Clock
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CityListViewModel @Inject constructor(
    cityRepository: CityRepository,
    private val forecastRepository: ForecastRepository,
    userDataRepository: UserDataRepository,
    networkMonitor: NetworkMonitor,
    syncManager: SyncManager,
    private val clock: Clock,
) : ViewModel() {

    private val isManuallyRefreshing = MutableStateFlow(false)

    /** Each city's row updates independently when its forecast changes in the database. */
    private val summaries: Flow<List<CityWeatherSummary>> = cityRepository.savedCities
        .flatMapLatest { cities -> if (cities.isEmpty()) flowOf(emptyList()) else combineSummaries(cities) }

    val uiState: StateFlow<CityListUiState> = combine(
        summaries,
        userDataRepository.userData,
        networkMonitor.isOnline,
        isManuallyRefreshing,
        syncManager.isSyncing,
    ) { cities, userData, isOnline, refreshing, syncing ->
        CityListUiState.Success(
            cities = cities,
            selectedCityId = userData.selectedCityId,
            temperatureUnit = userData.temperatureUnit,
            // Show the indicator for background syncs too, so the list doesn't change "silently".
            isRefreshing = refreshing || syncing,
            isOffline = !isOnline,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000),
        initialValue = CityListUiState.Loading,
    )

    /** Pull-to-refresh: re-download every city, ignoring the freshness window. */
    fun refresh() {
        if (isManuallyRefreshing.value) return
        viewModelScope.launch {
            isManuallyRefreshing.value = true
            forecastRepository.refreshAll(force = true)
            isManuallyRefreshing.value = false
        }
    }

    private fun combineSummaries(cities: List<City>): Flow<List<CityWeatherSummary>> = combine(
        cities.map { city ->
            forecastRepository.observeForecast(city.id).map { forecast ->
                val upcoming = forecast?.dropPast(city.localDateTime(clock.now()))
                CityWeatherSummary(city = city, current = forecast?.current, today = upcoming?.daily?.firstOrNull())
            }
        },
    ) { it.toList() }
}
