package com.example.madai.feature.forecast.citylist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.madai.core.data.repository.CityRepository
import com.example.madai.core.data.repository.ForecastRepository
import com.example.madai.core.data.repository.UserDataRepository
import com.example.madai.core.data.util.NetworkMonitor
import com.example.madai.core.data.util.SyncManager
import com.example.madai.core.domain.CityRemoval
import com.example.madai.core.domain.RemoveCityUseCase
import com.example.madai.core.domain.RestoreCityUseCase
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
    private val removeCity: RemoveCityUseCase,
    private val restoreCity: RestoreCityUseCase,
    private val clock: Clock,
) : ViewModel() {

    private val isManuallyRefreshing = MutableStateFlow(false)
    private val lastRemoval = MutableStateFlow<CityRemoval?>(null)

    /** Each city's row updates independently when its forecast changes in the database. */
    private val summaries: Flow<List<CityWeatherSummary>> = cityRepository.savedCities
        .flatMapLatest { cities -> if (cities.isEmpty()) flowOf(emptyList()) else combineSummaries(cities) }

    val uiState: StateFlow<CityListUiState> = combine(
        summaries,
        userDataRepository.userData,
        networkMonitor.isOnline,
        // Show the indicator for background syncs too, so the list doesn't change "silently".
        combine(isManuallyRefreshing, syncManager.isSyncing) { refreshing, syncing -> refreshing || syncing },
        lastRemoval,
    ) { cities, userData, isOnline, refreshing, removal ->
        CityListUiState.Success(
            cities = cities,
            selectedCityId = userData.selectedCityId,
            temperatureUnit = userData.temperatureUnit,
            isRefreshing = refreshing,
            isOffline = !isOnline,
            removedCity = removal?.city,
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

    fun onRemoveCity(cityId: Long) {
        viewModelScope.launch {
            // null: already removed, so keep the undo offer of the first call.
            removeCity(cityId)?.let { lastRemoval.value = it }
        }
    }

    fun onUndoRemoveCity() {
        val removal = lastRemoval.value ?: return
        lastRemoval.value = null
        viewModelScope.launch { restoreCity(removal) }
    }

    /** The undo offer expired or was dismissed. */
    fun onRemovedCityShown() {
        lastRemoval.value = null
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
