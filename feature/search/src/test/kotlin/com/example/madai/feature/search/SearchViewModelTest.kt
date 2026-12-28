package com.example.madai.feature.search

import com.example.madai.core.domain.AddCityUseCase
import com.example.madai.core.domain.RemoveCityUseCase
import com.example.madai.core.testing.data.newcastle
import com.example.madai.core.testing.data.tokyo
import com.example.madai.core.testing.repository.TestCityRepository
import com.example.madai.core.testing.repository.TestForecastRepository
import com.example.madai.core.testing.repository.TestUserDataRepository
import com.example.madai.core.testing.util.MainDispatcherRule
import com.example.madai.core.testing.util.TestNetworkMonitor
import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val cityRepository = TestCityRepository()
    private val forecastRepository = TestForecastRepository()
    private val userDataRepository = TestUserDataRepository()
    private val networkMonitor = TestNetworkMonitor()
    private lateinit var viewModel: SearchViewModel

    @Before
    fun setUp() {
        viewModel = SearchViewModel(
            cityRepository = cityRepository,
            userDataRepository = userDataRepository,
            networkMonitor = networkMonitor,
            addCity = AddCityUseCase(cityRepository, forecastRepository, userDataRepository),
            removeCity = RemoveCityUseCase(cityRepository, userDataRepository),
        )
    }

    private fun TestScope.collectUiState() =
        backgroundScope.launch(mainDispatcherRule.testDispatcher) { viewModel.uiState.collect() }

    @Test
    fun `short query shows saved cities and never searches`() = runTest {
        collectUiState()
        cityRepository.saveCity(newcastle)
        userDataRepository.setSelectedCityId(newcastle.id)

        viewModel.onQueryChange("b")
        advanceTimeBy(SEARCH_DEBOUNCE_MILLIS * 2)

        val state = viewModel.uiState.value
        assertEquals(SearchResultsUiState.Idle, state.results)
        assertEquals(listOf(SavedCity(newcastle, isSelected = true)), state.savedCities)
    }

    @Test
    fun `query is debounced and results mark saved cities`() = runTest {
        collectUiState()
        cityRepository.saveCity(newcastle)
        cityRepository.searchResults = listOf(newcastle, tokyo)

        viewModel.onQueryChange("Be")
        viewModel.onQueryChange("Ber")
        advanceTimeBy(SEARCH_DEBOUNCE_MILLIS - 1)
        assertEquals(SearchResultsUiState.Idle, viewModel.uiState.value.results)

        advanceTimeBy(2)
        runCurrent()
        assertEquals(
            SearchResultsUiState.Success(
                query = "Ber",
                results = listOf(SearchResult(newcastle, isSaved = true), SearchResult(tokyo, isSaved = false)),
            ),
            viewModel.uiState.value.results,
        )
    }

    @Test
    fun `failure while offline is reported as offline and can be retried`() = runTest {
        collectUiState()
        cityRepository.searchError = IOException()
        networkMonitor.setConnected(false)

        viewModel.onQueryChange("Newcastle")
        advanceTimeBy(SEARCH_DEBOUNCE_MILLIS + 1)
        assertEquals(SearchResultsUiState.Error(isOffline = true), viewModel.uiState.value.results)

        cityRepository.searchError = null
        cityRepository.searchResults = listOf(newcastle)
        viewModel.retry()
        runCurrent()
        assertEquals(
            SearchResultsUiState.Success("Newcastle", listOf(SearchResult(newcastle, isSaved = false))),
            viewModel.uiState.value.results,
        )
    }

    @Test
    fun `adding a city saves, selects it and requests navigation`() = runTest {
        collectUiState()

        viewModel.onResultClick(tokyo)
        runCurrent()

        assertEquals(listOf(tokyo), cityRepository.savedCities.first())
        assertEquals(tokyo.id, userDataRepository.userData.value.selectedCityId)
        assertEquals(tokyo.id, viewModel.uiState.value.openCityId)
        assertNull(viewModel.uiState.value.addingCityId)

        viewModel.onNavigationHandled()
        assertNull(viewModel.uiState.value.openCityId)
    }

    @Test
    fun `navigation still happens when the initial forecast download fails`() = runTest {
        collectUiState()
        forecastRepository.refreshError = IOException()

        viewModel.onResultClick(newcastle)
        runCurrent()

        assertEquals(newcastle.id, viewModel.uiState.value.openCityId)
    }
}
