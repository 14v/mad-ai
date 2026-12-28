package com.example.madai.feature.forecast.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.madai.core.designsystem.component.BreezeLoadingWheel
import com.example.madai.core.designsystem.component.BreezeMessage
import com.example.madai.core.designsystem.component.PreviewDevices
import com.example.madai.core.designsystem.icon.BreezeIcons
import com.example.madai.core.designsystem.theme.BreezeTheme
import com.example.madai.core.model.City
import com.example.madai.core.model.CurrentWeather
import com.example.madai.core.model.DailyWeather
import com.example.madai.core.model.Forecast
import com.example.madai.core.model.HourlyWeather
import com.example.madai.core.model.Temperature
import com.example.madai.core.model.TemperatureUnit
import com.example.madai.core.model.WeatherCondition
import com.example.madai.core.model.WindSpeed
import com.example.madai.core.model.WindSpeedUnit
import com.example.madai.core.ui.OfflineBanner
import com.example.madai.core.ui.WeatherScene
import com.example.madai.core.ui.weatherBackgroundBrush
import com.example.madai.feature.forecast.R
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

@Composable
fun ForecastRoute(
    cityId: Long,
    /** `false` when shown next to the city list, where a back button would be redundant. */
    showBackButton: Boolean,
    onBackClick: () -> Unit,
    onCityMissing: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ForecastViewModel = hiltViewModel<ForecastViewModel, ForecastViewModel.Factory>(
        key = cityId.toString(),
    ) { factory -> factory.create(cityId) },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnCityMissing by rememberUpdatedState(onCityMissing)
    LaunchedEffect(uiState) {
        if (uiState == ForecastUiState.CityNotFound) currentOnCityMissing()
    }
    ForecastScreen(
        uiState = uiState,
        showBackButton = showBackButton,
        onBackClick = onBackClick,
        onRefresh = { viewModel.refresh(force = true) },
        onRefreshErrorDismiss = viewModel::onRefreshErrorShown,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ForecastScreen(
    uiState: ForecastUiState,
    showBackButton: Boolean,
    onBackClick: () -> Unit,
    onRefresh: () -> Unit,
    onRefreshErrorDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val success = uiState as? ForecastUiState.Success
    val current = success?.forecast?.current
    val snackbarHostState = remember { SnackbarHostState() }
    val refreshErrorMessage = stringResource(R.string.feature_forecast_refresh_failed)
    val currentOnRefreshErrorDismiss by rememberUpdatedState(onRefreshErrorDismiss)

    // Only use a snackbar when there's data on screen; otherwise the empty state shows the error.
    LaunchedEffect(success?.showRefreshError) {
        if (success?.showRefreshError == true) {
            if (success.forecast != null) snackbarHostState.showSnackbar(refreshErrorMessage)
            currentOnRefreshErrorDismiss()
        }
    }

    Box(
        modifier
            .fillMaxSize()
            .background(weatherBackgroundBrush(current?.condition, current?.isDay ?: true)),
    ) {
        if (current != null) {
            WeatherScene(
                condition = current.condition,
                isDay = current.isDay,
                windSpeed = current.windSpeed,
                windDirectionDegrees = current.windDirectionDegrees,
            )
        }
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = {},
                    navigationIcon = {
                        if (showBackButton) {
                            IconButton(onClick = onBackClick) {
                                Icon(
                                    painterResource(BreezeIcons.ArrowBack),
                                    stringResource(R.string.feature_forecast_back),
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                )
            },
        ) { innerPadding ->
            when (uiState) {
                ForecastUiState.Loading, ForecastUiState.CityNotFound -> BreezeLoadingWheel(
                    contentDescription = stringResource(R.string.feature_forecast_loading),
                    modifier = Modifier.padding(innerPadding),
                )

                is ForecastUiState.Success -> PullToRefreshBox(
                    isRefreshing = uiState.isRefreshing,
                    onRefresh = onRefresh,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    ForecastContent(uiState, onRetry = onRefresh)
                }
            }
        }
    }
}

@Composable
private fun ForecastContent(state: ForecastUiState.Success, onRetry: () -> Unit) {
    val forecast = state.forecast
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Readable line length on tablets: cap content width instead of stretching.
        val contentModifier = Modifier
            .widthIn(max = 720.dp)
            .fillMaxWidth()
        item { OfflineBanner(visible = state.isOffline, modifier = contentModifier) }
        when {
            forecast != null -> {
                val today = forecast.daily.firstOrNull()
                item {
                    CurrentConditions(
                        city = state.city,
                        current = forecast.current,
                        today = today,
                        fetchedAt = forecast.fetchedAt,
                        now = state.now,
                        unit = state.temperatureUnit,
                        modifier = contentModifier,
                    )
                }
                if (forecast.hourly.isNotEmpty()) {
                    item { HourlyForecast(forecast.hourly, state.temperatureUnit, contentModifier) }
                }
                if (forecast.daily.isNotEmpty()) {
                    item { DailyForecast(forecast.daily, state.temperatureUnit, contentModifier) }
                }
                item {
                    WeatherDetails(
                        current = forecast.current,
                        today = today,
                        temperatureUnit = state.temperatureUnit,
                        windSpeedUnit = state.windSpeedUnit,
                        modifier = contentModifier,
                    )
                }
            }

            state.isRefreshing -> item {
                BreezeLoadingWheel(
                    contentDescription = stringResource(R.string.feature_forecast_loading),
                    modifier = Modifier.padding(top = 96.dp),
                )
            }

            else -> item {
                BreezeMessage(
                    icon = BreezeIcons.CloudOff,
                    title = stringResource(R.string.feature_forecast_no_data_title),
                    body = stringResource(R.string.feature_forecast_no_data_body),
                    actionLabel = stringResource(R.string.feature_forecast_retry),
                    onAction = onRetry,
                )
            }
        }
    }
}

@PreviewDevices
@Composable
private fun ForecastScreenPreview() {
    val city = City(1, "Berlin", "Berlin", "Germany", "DE", 52.5, 13.4, "Europe/Berlin")
    val forecast = Forecast(
        cityId = 1,
        current = CurrentWeather(
            time = LocalDateTime(2026, 11, 8, 12, 0),
            temperature = Temperature(7.4),
            apparentTemperature = Temperature(4.1),
            relativeHumidity = 76,
            windSpeed = WindSpeed(14.0),
            windDirectionDegrees = 230,
            pressureHpa = 1018.0,
            condition = WeatherCondition.PARTLY_CLOUDY,
            isDay = true,
        ),
        hourly = (12..23).map {
            HourlyWeather(
                LocalDateTime(2026, 11, 8, it, 0),
                Temperature(7.0 - (it - 12) * 0.5),
                WeatherCondition.CLEAR,
                it * 2,
                it < 17,
            )
        },
        daily = (8..17).map {
            DailyWeather(
                date = LocalDate(2026, 11, it),
                condition = WeatherCondition.entries[it % 13],
                temperatureMax = Temperature(5.0 + it % 4),
                temperatureMin = Temperature(-1.0 + it % 3),
                sunrise = LocalDateTime(2026, 11, it, 7, 15),
                sunset = LocalDateTime(2026, 11, it, 16, 22),
                precipitationProbabilityMax = (it * 9) % 100,
                uvIndexMax = 1.4,
            )
        },
        fetchedAt = Instant.parse("2026-11-08T11:55:00Z"),
    )
    BreezeTheme {
        ForecastScreen(
            uiState = ForecastUiState.Success(
                city = city,
                forecast = forecast,
                temperatureUnit = TemperatureUnit.CELSIUS,
                windSpeedUnit = WindSpeedUnit.KMH,
                isRefreshing = false,
                isOffline = false,
                showRefreshError = false,
                now = Instant.parse("2026-11-08T12:00:00Z"),
            ),
            showBackButton = true,
            onBackClick = {},
            onRefresh = {},
            onRefreshErrorDismiss = {},
        )
    }
}
