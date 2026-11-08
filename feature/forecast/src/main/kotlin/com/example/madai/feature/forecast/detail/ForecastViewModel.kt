package com.example.madai.feature.forecast.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.madai.core.common.result.suspendRunCatching
import com.example.madai.core.data.repository.CityRepository
import com.example.madai.core.data.repository.ForecastRepository
import com.example.madai.core.data.repository.UserDataRepository
import com.example.madai.core.data.util.NetworkMonitor
import com.example.madai.feature.forecast.util.dropPast
import com.example.madai.feature.forecast.util.localDateTime
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlin.time.Clock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * The city id comes from the navigation key via assisted injection, so the ViewModel is
 * type-safe and doesn't depend on SavedStateHandle key strings.
 */
@HiltViewModel(assistedFactory = ForecastViewModel.Factory::class)
class ForecastViewModel @AssistedInject constructor(
    @Assisted private val cityId: Long,
    cityRepository: CityRepository,
    private val forecastRepository: ForecastRepository,
    private val userDataRepository: UserDataRepository,
    networkMonitor: NetworkMonitor,
    private val clock: Clock,
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(cityId: Long): ForecastViewModel
    }

    private val isRefreshing = MutableStateFlow(false)
    private val showRefreshError = MutableStateFlow(false)

    val uiState: StateFlow<ForecastUiState> = combine(
        cityRepository.observeCity(cityId),
        forecastRepository.observeForecast(cityId),
        userDataRepository.userData,
        networkMonitor.isOnline,
        combine(isRefreshing, showRefreshError, ::Pair),
    ) { city, forecast, userData, isOnline, (refreshing, refreshError) ->
        if (city == null) {
            ForecastUiState.CityNotFound
        } else {
            val now = clock.now()
            ForecastUiState.Success(
                city = city,
                forecast = forecast?.dropPast(city.localDateTime(now)),
                temperatureUnit = userData.temperatureUnit,
                windSpeedUnit = userData.windSpeedUnit,
                isRefreshing = refreshing,
                isOffline = !isOnline,
                showRefreshError = refreshError,
                now = now,
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000),
        initialValue = ForecastUiState.Loading,
    )

    init {
        // The last opened city is the one restored on next launch.
        viewModelScope.launch { userDataRepository.setSelectedCityId(cityId) }
        // Opening a city refreshes it only if the cached forecast is stale.
        refresh(force = false)
    }

    fun refresh(force: Boolean = true) {
        if (isRefreshing.value) return
        viewModelScope.launch {
            isRefreshing.value = true
            suspendRunCatching { forecastRepository.refresh(cityId, force) }
                .onFailure {
                    Timber.w(it, "Forecast refresh failed for city %d", cityId)
                    showRefreshError.value = true
                }
            isRefreshing.value = false
        }
    }

    fun onRefreshErrorShown() {
        showRefreshError.value = false
    }
}
