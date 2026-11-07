package com.example.madai.feature.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.madai.core.common.result.suspendRunCatching
import com.example.madai.core.data.repository.CityRepository
import com.example.madai.core.data.repository.UserDataRepository
import com.example.madai.core.data.util.NetworkMonitor
import com.example.madai.core.domain.AddCityUseCase
import com.example.madai.core.domain.RemoveCityUseCase
import com.example.madai.core.model.City
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber

internal const val SEARCH_DEBOUNCE_MILLIS = 300L
private const val MIN_QUERY_LENGTH = 2

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val cityRepository: CityRepository,
    private val userDataRepository: UserDataRepository,
    private val networkMonitor: NetworkMonitor,
    private val addCity: AddCityUseCase,
    private val removeCity: RemoveCityUseCase,
) : ViewModel() {

    private val query = MutableStateFlow("")

    /** Bumped by [retry] to re-run the current query. */
    private val retryCount = MutableStateFlow(0)
    private val addingCityId = MutableStateFlow<Long?>(null)
    private val openCityId = MutableStateFlow<Long?>(null)

    private val savedCities: Flow<List<SavedCity>> = combine(
        cityRepository.savedCities,
        userDataRepository.userData.map { it.selectedCityId }.distinctUntilChanged(),
    ) { cities, selectedId ->
        cities.map { SavedCity(it, isSelected = it.id == selectedId) }
    }

    private val searchResults: Flow<SearchResultsUiState> = query
        .map(String::trim)
        // Clearing the field should be instant; typing is debounced to avoid a request per keystroke.
        .debounce { if (it.length < MIN_QUERY_LENGTH) 0 else SEARCH_DEBOUNCE_MILLIS }
        .distinctUntilChanged()
        .combine(retryCount) { query, _ -> query }
        // flatMapLatest cancels the in-flight request when the query changes.
        .flatMapLatest { query ->
            if (query.length < MIN_QUERY_LENGTH) flowOf(SearchResultsUiState.Idle) else search(query)
        }

    val uiState: StateFlow<SearchUiState> = combine(
        savedCities,
        searchResults,
        addingCityId,
        openCityId,
    ) { saved, results, adding, open ->
        val savedIds = saved.mapTo(HashSet()) { it.city.id }
        SearchUiState(
            savedCities = saved,
            results = results.markSaved(savedIds),
            addingCityId = adding,
            openCityId = open,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000),
        initialValue = SearchUiState(),
    )

    fun onQueryChange(newQuery: String) {
        query.value = newQuery
    }

    fun retry() = retryCount.update { it + 1 }

    fun onResultClick(city: City) {
        if (addingCityId.value != null) return
        viewModelScope.launch {
            addingCityId.value = city.id
            addCity(city).onFailure { Timber.w(it, "Initial forecast download failed for %s", city.name) }
            addingCityId.value = null
            openCityId.value = city.id
        }
    }

    fun onSavedCityClick(city: City) {
        viewModelScope.launch {
            userDataRepository.setSelectedCityId(city.id)
            openCityId.value = city.id
        }
    }

    fun onRemoveCity(city: City) {
        viewModelScope.launch { removeCity(city.id) }
    }

    fun onNavigationHandled() {
        openCityId.value = null
    }

    private fun search(query: String): Flow<SearchResultsUiState> = flow {
        emit(SearchResultsUiState.Loading)
        suspendRunCatching { cityRepository.searchCities(query) }
            .onSuccess { cities ->
                emit(SearchResultsUiState.Success(query, cities.map { SearchResult(it, isSaved = false) }))
            }
            .onFailure { error ->
                Timber.w(error, "City search failed")
                emit(SearchResultsUiState.Error(isOffline = !networkMonitor.isOnline.first()))
            }
    }

    private fun SearchResultsUiState.markSaved(savedIds: Set<Long>) = when (this) {
        is SearchResultsUiState.Success -> copy(results = results.map { it.copy(isSaved = it.city.id in savedIds) })
        else -> this
    }
}
