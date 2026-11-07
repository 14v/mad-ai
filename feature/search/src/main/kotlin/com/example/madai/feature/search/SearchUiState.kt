package com.example.madai.feature.search

import com.example.madai.core.model.City

data class SavedCity(val city: City, val isSelected: Boolean)

data class SearchResult(val city: City, val isSaved: Boolean)

/** Results of the current query. `Idle` = query too short, the saved cities list is shown instead. */
sealed interface SearchResultsUiState {
    data object Idle : SearchResultsUiState
    data object Loading : SearchResultsUiState
    data class Success(val query: String, val results: List<SearchResult>) : SearchResultsUiState
    data class Error(val isOffline: Boolean) : SearchResultsUiState
}

data class SearchUiState(
    val savedCities: List<SavedCity> = emptyList(),
    val results: SearchResultsUiState = SearchResultsUiState.Idle,
    /** City currently being added (shows a progress indicator on its row). */
    val addingCityId: Long? = null,
    /**
     * Navigation request modelled as state rather than a one-off event, so it can't be lost
     * during configuration changes. The UI calls [SearchViewModel.onNavigationHandled] after acting on it.
     */
    val openCityId: Long? = null,
)
