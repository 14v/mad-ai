package com.example.madai.feature.forecast.citylist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.madai.core.designsystem.component.BreezeLoadingWheel
import com.example.madai.core.designsystem.component.BreezeMessage
import com.example.madai.core.designsystem.component.PreviewThemes
import com.example.madai.core.designsystem.icon.BreezeIcons
import com.example.madai.core.designsystem.theme.BreezeTheme
import com.example.madai.core.model.City
import com.example.madai.core.model.TemperatureUnit
import com.example.madai.core.ui.OfflineBanner
import com.example.madai.core.ui.countryFlagEmoji
import com.example.madai.core.ui.format
import com.example.madai.core.ui.iconRes
import com.example.madai.core.ui.labelRes
import com.example.madai.feature.forecast.R

@Composable
fun CityListRoute(
    onCityClick: (cityId: Long) -> Unit,
    onManageCitiesClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CityListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    CityListScreen(
        uiState = uiState,
        onCityClick = onCityClick,
        onManageCitiesClick = onManageCitiesClick,
        onSettingsClick = onSettingsClick,
        onRefresh = viewModel::refresh,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CityListScreen(
    uiState: CityListUiState,
    onCityClick: (cityId: Long) -> Unit,
    onManageCitiesClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.feature_forecast_cities_title)) },
                actions = {
                    IconButton(onClick = onManageCitiesClick) {
                        Icon(
                            painterResource(BreezeIcons.Search),
                            stringResource(R.string.feature_forecast_manage_cities),
                        )
                    }
                    IconButton(onClick = onSettingsClick) {
                        Icon(
                            painterResource(BreezeIcons.Settings),
                            stringResource(R.string.feature_forecast_settings),
                        )
                    }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onManageCitiesClick,
                icon = { Icon(painterResource(BreezeIcons.Add), contentDescription = null) },
                text = { Text(stringResource(R.string.feature_forecast_add_city)) },
            )
        },
    ) { innerPadding ->
        when (uiState) {
            CityListUiState.Loading -> BreezeLoadingWheel(
                contentDescription = stringResource(R.string.feature_forecast_loading),
                modifier = Modifier.padding(innerPadding),
            )

            is CityListUiState.Success -> PullToRefreshBox(
                isRefreshing = uiState.isRefreshing,
                onRefresh = onRefresh,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                CityList(uiState, onCityClick, onManageCitiesClick)
            }
        }
    }
}

@Composable
private fun CityList(
    uiState: CityListUiState.Success,
    onCityClick: (cityId: Long) -> Unit,
    onAddCityClick: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        // Bottom padding keeps the last card clear of the FAB.
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { OfflineBanner(visible = uiState.isOffline, modifier = Modifier.fillMaxWidth()) }
        if (uiState.cities.isEmpty()) {
            item {
                BreezeMessage(
                    icon = BreezeIcons.LocationCity,
                    title = stringResource(R.string.feature_forecast_no_cities_title),
                    body = stringResource(R.string.feature_forecast_no_cities_body),
                    actionLabel = stringResource(R.string.feature_forecast_add_city),
                    onAction = onAddCityClick,
                )
            }
        }
        items(uiState.cities, key = { it.city.id }) { summary ->
            CityWeatherCard(
                summary = summary,
                unit = uiState.temperatureUnit,
                selected = summary.city.id == uiState.selectedCityId,
                onClick = { onCityClick(summary.city.id) },
                modifier = Modifier.animateItem(),
            )
        }
    }
}

@Composable
private fun CityWeatherCard(
    summary: CityWeatherSummary,
    unit: TemperatureUnit,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = if (selected) {
            CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        } else {
            CardDefaults.cardColors()
        },
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = listOfNotNull(
                        countryFlagEmoji(summary.city.countryCode),
                        summary.city.name,
                    ).joinToString(" "),
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                summary.current?.let { current ->
                    Text(
                        text = stringResource(current.condition.labelRes()),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                summary.today?.let { today ->
                    Text(
                        text = stringResource(
                            R.string.feature_forecast_high_low,
                            today.temperatureMax.format(unit),
                            today.temperatureMin.format(unit),
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            summary.current?.let { current ->
                Icon(
                    painter = painterResource(current.condition.iconRes(current.isDay)),
                    contentDescription = null,
                    modifier = Modifier.size(40.dp),
                    tint = MaterialTheme.colorScheme.primary,
                )
                Text(text = current.temperature.format(unit), style = MaterialTheme.typography.displaySmall)
            } ?: Spacer(Modifier.size(40.dp))
        }
    }
}

@PreviewThemes
@Composable
private fun CityListScreenPreview() {
    val city = City(1, "Berlin", "Berlin", "Germany", "DE", 52.5, 13.4, "Europe/Berlin")
    BreezeTheme {
        CityListScreen(
            uiState = CityListUiState.Success(
                cities = listOf(
                    CityWeatherSummary(city, current = null, today = null),
                    CityWeatherSummary(city.copy(id = 2, name = "Tokyo", countryCode = "JP"), null, null),
                ),
                selectedCityId = 1,
                temperatureUnit = TemperatureUnit.CELSIUS,
                isRefreshing = false,
                isOffline = true,
            ),
            onCityClick = {},
            onManageCitiesClick = {},
            onSettingsClick = {},
            onRefresh = {},
        )
    }
}
