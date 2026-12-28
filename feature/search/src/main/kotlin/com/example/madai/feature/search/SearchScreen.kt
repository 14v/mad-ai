package com.example.madai.feature.search

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.madai.core.designsystem.component.BreezeLoadingWheel
import com.example.madai.core.designsystem.component.BreezeMessage
import com.example.madai.core.designsystem.component.PreviewThemes
import com.example.madai.core.designsystem.icon.BreezeIcons
import com.example.madai.core.designsystem.theme.BreezeTheme
import com.example.madai.core.model.City
import com.example.madai.core.ui.CityItem

/** Stateful entry point: wires the [SearchViewModel] to the stateless [SearchScreen]. */
@Composable
fun SearchRoute(
    onOpenCity: (cityId: Long) -> Unit,
    modifier: Modifier = Modifier,
    onBackClick: (() -> Unit)? = null,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val queryState = rememberTextFieldState()
    val currentOnOpenCity by rememberUpdatedState(onOpenCity)

    // The text field owns its state (cursor, selection, IME); the ViewModel only observes the text.
    LaunchedEffect(queryState) {
        snapshotFlow { queryState.text.toString() }.collect(viewModel::onQueryChange)
    }
    LaunchedEffect(uiState.openCityId) {
        uiState.openCityId?.let { cityId ->
            currentOnOpenCity(cityId)
            viewModel.onNavigationHandled()
        }
    }

    SearchScreen(
        uiState = uiState,
        queryState = queryState,
        onBackClick = onBackClick,
        onResultClick = viewModel::onResultClick,
        onSavedCityClick = viewModel::onSavedCityClick,
        onRemoveCity = viewModel::onRemoveCity,
        onRetry = viewModel::retry,
        modifier = modifier,
    )
}

@Composable
internal fun SearchScreen(
    uiState: SearchUiState,
    queryState: TextFieldState,
    onBackClick: (() -> Unit)?,
    onResultClick: (City) -> Unit,
    onSavedCityClick: (City) -> Unit,
    onRemoveCity: (City) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            SearchTopBar(
                queryState = queryState,
                onBackClick = onBackClick,
                // Focus the field right away when there is nothing else to do on this screen.
                autoFocus = uiState.savedCities.isEmpty(),
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .testTag(SearchTestTags.LIST),
            contentPadding = innerPadding,
        ) {
            when (val results = uiState.results) {
                SearchResultsUiState.Idle -> savedCities(uiState.savedCities, onSavedCityClick, onRemoveCity)

                SearchResultsUiState.Loading -> item {
                    BreezeLoadingWheel(
                        contentDescription = stringResource(R.string.feature_search_loading),
                        modifier = Modifier.padding(top = 48.dp),
                    )
                }

                is SearchResultsUiState.Success -> searchResults(results, uiState.addingCityId, onResultClick)

                is SearchResultsUiState.Error -> item { SearchError(results, onRetry) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchTopBar(queryState: TextFieldState, onBackClick: (() -> Unit)?, autoFocus: Boolean) {
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(autoFocus) {
        if (autoFocus) focusRequester.requestFocus()
    }

    TopAppBar(
        navigationIcon = {
            if (onBackClick != null) {
                IconButton(onClick = onBackClick) {
                    Icon(painterResource(BreezeIcons.ArrowBack), stringResource(R.string.feature_search_back))
                }
            }
        },
        title = {
            TextField(
                state = queryState,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 8.dp)
                    .focusRequester(focusRequester)
                    .testTag(SearchTestTags.QUERY),
                placeholder = { Text(stringResource(R.string.feature_search_hint)) },
                leadingIcon = { Icon(painterResource(BreezeIcons.Search), contentDescription = null) },
                trailingIcon = {
                    AnimatedVisibility(visible = queryState.text.isNotEmpty(), enter = fadeIn(), exit = fadeOut()) {
                        IconButton(onClick = { queryState.clearText() }) {
                            Icon(painterResource(BreezeIcons.Close), stringResource(R.string.feature_search_clear))
                        }
                    }
                },
                lineLimits = TextFieldLineLimits.SingleLine,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                onKeyboardAction = { keyboard?.hide() },
                shape = MaterialTheme.shapes.extraLarge,
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    unfocusedIndicatorColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                ),
            )
        },
    )
}

private fun LazyListScope.savedCities(cities: List<SavedCity>, onClick: (City) -> Unit, onRemove: (City) -> Unit) {
    if (cities.isEmpty()) {
        item {
            BreezeMessage(
                icon = BreezeIcons.LocationCity,
                title = stringResource(R.string.feature_search_empty_title),
                body = stringResource(R.string.feature_search_empty_body),
            )
        }
        return
    }
    item {
        Text(
            text = stringResource(R.string.feature_search_saved_cities),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )
    }
    items(cities, key = { it.city.id }) { saved ->
        CityItem(
            city = saved.city,
            selected = saved.isSelected,
            onClick = { onClick(saved.city) },
            modifier = Modifier.animateItem(),
            trailingContent = {
                IconButton(onClick = { onRemove(saved.city) }) {
                    Icon(
                        painterResource(BreezeIcons.Delete),
                        stringResource(R.string.feature_search_remove_city, saved.city.name),
                    )
                }
            },
        )
    }
}

private fun LazyListScope.searchResults(
    state: SearchResultsUiState.Success,
    addingCityId: Long?,
    onClick: (City) -> Unit,
) {
    if (state.results.isEmpty()) {
        item {
            BreezeMessage(
                icon = BreezeIcons.Search,
                title = stringResource(R.string.feature_search_no_results_title, state.query),
                body = stringResource(R.string.feature_search_no_results_body),
            )
        }
        return
    }
    items(state.results, key = { it.city.id }) { result ->
        CityItem(
            city = result.city,
            onClick = { onClick(result.city) },
            modifier = Modifier.animateItem(),
            trailingContent = {
                Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                    when {
                        result.city.id == addingCityId -> CircularProgressIndicator(Modifier.size(24.dp))

                        result.isSaved -> Icon(
                            painterResource(BreezeIcons.Check),
                            stringResource(R.string.feature_search_saved),
                            tint = MaterialTheme.colorScheme.primary,
                        )

                        else -> Icon(
                            painterResource(BreezeIcons.Add),
                            stringResource(R.string.feature_search_add_city, result.city.name),
                        )
                    }
                }
            },
        )
    }
}

@Composable
private fun SearchError(state: SearchResultsUiState.Error, onRetry: () -> Unit) {
    BreezeMessage(
        icon = BreezeIcons.CloudOff,
        title = stringResource(
            if (state.isOffline) R.string.feature_search_offline_title else R.string.feature_search_error_title,
        ),
        body = stringResource(
            if (state.isOffline) R.string.feature_search_offline_body else R.string.feature_search_error_body,
        ),
        actionLabel = stringResource(R.string.feature_search_retry),
        onAction = onRetry,
    )
}

internal object SearchTestTags {
    const val LIST = "search:list"
    const val QUERY = "search:query"
}

private val previewCities = listOf(
    City(1850147, "Tokyo", "Tokyo", "Japan", "JP", 35.69, 139.69, "Asia/Tokyo"),
    City(2155472, "Newcastle", "New South Wales", "Australia", "AU", -32.93, 151.78, "Australia/Sydney"),
    City(3451190, "Rio de Janeiro", "Rio de Janeiro", "Brazil", "BR", -22.91, -43.18, "America/Sao_Paulo"),
)

internal class SearchUiStatePreviewProvider : PreviewParameterProvider<SearchUiState> {
    override val values = sequenceOf(
        SearchUiState(),
        SearchUiState(savedCities = previewCities.mapIndexed { i, city -> SavedCity(city, isSelected = i == 0) }),
        SearchUiState(
            results = SearchResultsUiState.Success(
                query = "Tok",
                results = previewCities.mapIndexed { i, city -> SearchResult(city, isSaved = i == 0) },
            ),
            addingCityId = previewCities[1].id,
        ),
        SearchUiState(results = SearchResultsUiState.Success(query = "Qwxz", results = emptyList())),
        SearchUiState(results = SearchResultsUiState.Error(isOffline = true)),
    )
}

@PreviewThemes
@Composable
private fun SearchScreenPreview(@PreviewParameter(SearchUiStatePreviewProvider::class) uiState: SearchUiState) {
    BreezeTheme {
        SearchScreen(
            uiState = uiState,
            queryState = rememberTextFieldState(),
            onBackClick = {},
            onResultClick = {},
            onSavedCityClick = {},
            onRemoveCity = {},
            onRetry = {},
        )
    }
}
