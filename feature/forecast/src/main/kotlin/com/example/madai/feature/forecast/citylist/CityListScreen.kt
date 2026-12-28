package com.example.madai.feature.forecast.citylist

import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.gestures.animateTo
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.madai.core.designsystem.component.BreezeLoadingWheel
import com.example.madai.core.designsystem.component.BreezeMessage
import com.example.madai.core.designsystem.component.PreviewThemes
import com.example.madai.core.designsystem.icon.BreezeIcons
import com.example.madai.core.designsystem.theme.BreezeTheme
import com.example.madai.core.model.City
import com.example.madai.core.model.CurrentWeather
import com.example.madai.core.model.Temperature
import com.example.madai.core.model.TemperatureUnit
import com.example.madai.core.model.WeatherCondition
import com.example.madai.core.model.WindSpeed
import com.example.madai.core.ui.OfflineBanner
import com.example.madai.core.ui.countryFlagEmoji
import com.example.madai.core.ui.format
import com.example.madai.core.ui.iconRes
import com.example.madai.core.ui.labelRes
import com.example.madai.feature.forecast.R
import kotlin.math.roundToInt
import kotlinx.datetime.LocalDateTime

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
        onRemoveCity = viewModel::onRemoveCity,
        onUndoRemoveCity = viewModel::onUndoRemoveCity,
        onRemovedCityDismiss = viewModel::onRemovedCityShown,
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
    onRemoveCity: (cityId: Long) -> Unit,
    onUndoRemoveCity: () -> Unit,
    onRemovedCityDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    RemovedCitySnackbar(
        removedCity = (uiState as? CityListUiState.Success)?.removedCity,
        hostState = snackbarHostState,
        onUndo = onUndoRemoveCity,
        onDismiss = onRemovedCityDismiss,
    )

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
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
                CityList(uiState, onCityClick, onManageCitiesClick, onRemoveCity)
            }
        }
    }
}

/** Offers to undo the last removal. Removing another city replaces the offer. */
@Composable
private fun RemovedCitySnackbar(
    removedCity: City?,
    hostState: SnackbarHostState,
    onUndo: () -> Unit,
    onDismiss: () -> Unit,
) {
    val message = removedCity?.let { stringResource(R.string.feature_forecast_city_removed, it.name) }
    val undoLabel = stringResource(R.string.feature_forecast_undo)
    val currentOnUndo by rememberUpdatedState(onUndo)
    val currentOnDismiss by rememberUpdatedState(onDismiss)

    LaunchedEffect(removedCity?.id) {
        if (message == null) return@LaunchedEffect
        when (hostState.showSnackbar(message, actionLabel = undoLabel, duration = SnackbarDuration.Long)) {
            SnackbarResult.ActionPerformed -> currentOnUndo()
            SnackbarResult.Dismissed -> currentOnDismiss()
        }
    }
}

@Composable
private fun CityList(
    uiState: CityListUiState.Success,
    onCityClick: (cityId: Long) -> Unit,
    onAddCityClick: () -> Unit,
    onRemoveCity: (cityId: Long) -> Unit,
) {
    // At most one card shows its remove button at a time.
    var revealedCityId by remember { mutableStateOf<Long?>(null) }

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
            val removeLabel = stringResource(R.string.feature_forecast_remove_city, summary.city.name)
            val revealed = summary.city.id == revealedCityId
            SwipeToRevealRemove(
                revealed = revealed,
                onRevealedChange = { reveal ->
                    if (reveal) {
                        revealedCityId = summary.city.id
                    } else if (revealedCityId == summary.city.id) {
                        revealedCityId = null
                    }
                },
                removeLabel = removeLabel,
                onRemove = {
                    // A city brought back by undo starts closed.
                    revealedCityId = null
                    onRemoveCity(summary.city.id)
                },
                modifier = Modifier.animateItem(),
            ) {
                CityWeatherCard(
                    summary = summary,
                    unit = uiState.temperatureUnit,
                    selected = summary.city.id == uiState.selectedCityId,
                    onClick = { if (revealed) revealedCityId = null else onCityClick(summary.city.id) },
                    // Swiping isn't possible with a screen reader or switch access.
                    modifier = Modifier.semantics {
                        customActions = listOf(
                            CustomAccessibilityAction(removeLabel) {
                                onRemoveCity(summary.city.id)
                                true
                            },
                        )
                    },
                )
            }
        }
    }
}

private val RemoveButtonWidth = 88.dp
private val RemoveButtonGap = 8.dp

/** Swipe towards the start edge to reveal a remove button; only tapping the button removes. */
@Composable
private fun SwipeToRevealRemove(
    revealed: Boolean,
    onRevealedChange: (Boolean) -> Unit,
    removeLabel: String,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val revealDistance = with(LocalDensity.current) { (RemoveButtonWidth + RemoveButtonGap).toPx() }
    // The value is whether the remove button is revealed.
    val state = remember(revealDistance) {
        AnchoredDraggableState(
            initialValue = revealed,
            anchors = DraggableAnchors {
                false at 0f
                true at -revealDistance
            },
        )
    }
    val currentOnRevealedChange by rememberUpdatedState(onRevealedChange)
    LaunchedEffect(state, state.settledValue) { currentOnRevealedChange(state.settledValue) }
    LaunchedEffect(state, revealed) { if (state.settledValue != revealed) state.animateTo(revealed) }

    // Absent while closed: it would show through at the card's rounded corners and be focusable.
    val buttonVisible by remember(state) { derivedStateOf { state.requireOffset() < 0f } }

    Box(modifier) {
        if (buttonVisible) {
            Box(Modifier.matchParentSize(), contentAlignment = Alignment.CenterEnd) {
                RemoveButton(label = removeLabel, onClick = onRemove)
            }
        }
        Box(
            Modifier
                .offset { IntOffset(x = state.requireOffset().roundToInt(), y = 0) }
                .anchoredDraggable(state, Orientation.Horizontal),
        ) {
            content()
        }
    }
}

@Composable
private fun RemoveButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .width(RemoveButtonWidth)
            .fillMaxHeight()
            .semantics { contentDescription = label },
        shape = CardDefaults.shape,
        color = MaterialTheme.colorScheme.errorContainer,
    ) {
        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(painterResource(BreezeIcons.Delete), contentDescription = null)
            Text(
                text = stringResource(R.string.feature_forecast_remove),
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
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
                    tint = Color.Unspecified,
                )
                Text(
                    text = current.temperature.format(unit),
                    style = MaterialTheme.typography.displaySmall,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    modifier = Modifier.widthIn(min = temperatureColumnWidth()),
                )
            } ?: Spacer(Modifier.size(40.dp))
        }
    }
}

/** Fits the widest usual temperature, so the weather icons line up whatever the temperatures are. */
@Composable
private fun temperatureColumnWidth(): Dp {
    val textMeasurer = rememberTextMeasurer()
    val style = MaterialTheme.typography.displaySmall
    val density = LocalDensity.current
    return remember(textMeasurer, style, density) {
        val widest = listOf("-88°", "108°").maxOf { textMeasurer.measure(it, style, density = density).size.width }
        with(density) { widest.toDp() }
    }
}

@PreviewThemes
@Composable
private fun CityListScreenPreview() {
    fun summary(city: City, condition: WeatherCondition, celsius: Double) = CityWeatherSummary(
        city = city,
        current = CurrentWeather(
            time = LocalDateTime(2026, 11, 8, 12, 0),
            temperature = Temperature(celsius),
            apparentTemperature = Temperature(celsius),
            relativeHumidity = 76,
            windSpeed = WindSpeed(14.0),
            windDirectionDegrees = 230,
            pressureHpa = 1018.0,
            condition = condition,
            isDay = true,
        ),
        today = null,
    )
    val tokyo = City(1, "Tokyo", "Tokyo", "Japan", "JP", 35.7, 139.7, "Asia/Tokyo")
    val newcastle = City(2, "Newcastle", "New South Wales", "Australia", "AU", -32.9, 151.8, "Australia/Sydney")
    val rio = City(3, "Rio de Janeiro", "Rio de Janeiro", "Brazil", "BR", -22.9, -43.2, "America/Sao_Paulo")
    BreezeTheme {
        CityListScreen(
            uiState = CityListUiState.Success(
                cities = listOf(
                    summary(tokyo, WeatherCondition.RAIN, celsius = 9.0),
                    summary(newcastle, WeatherCondition.CLEAR, celsius = 24.0),
                    // Not downloaded yet.
                    CityWeatherSummary(rio, current = null, today = null),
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
            onRemoveCity = {},
            onUndoRemoveCity = {},
            onRemovedCityDismiss = {},
        )
    }
}
