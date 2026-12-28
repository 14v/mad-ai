package com.example.madai.feature.forecast.citylist

import com.example.madai.core.domain.RemoveCityUseCase
import com.example.madai.core.domain.RestoreCityUseCase
import com.example.madai.core.model.Temperature
import com.example.madai.core.testing.data.newcastle
import com.example.madai.core.testing.data.testForecast
import com.example.madai.core.testing.data.tokyo
import com.example.madai.core.testing.repository.TestCityRepository
import com.example.madai.core.testing.repository.TestForecastRepository
import com.example.madai.core.testing.repository.TestUserDataRepository
import com.example.madai.core.testing.util.MainDispatcherRule
import com.example.madai.core.testing.util.TestClock
import com.example.madai.core.testing.util.TestNetworkMonitor
import com.example.madai.core.testing.util.TestSyncManager
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Rule

class CityListViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val cityRepository = TestCityRepository()
    private val forecastRepository = TestForecastRepository()
    private val userDataRepository = TestUserDataRepository()
    private val syncManager = TestSyncManager()

    private fun TestScope.createViewModel(): CityListViewModel {
        val viewModel = CityListViewModel(
            cityRepository = cityRepository,
            forecastRepository = forecastRepository,
            userDataRepository = userDataRepository,
            networkMonitor = TestNetworkMonitor(),
            syncManager = syncManager,
            removeCity = RemoveCityUseCase(cityRepository, userDataRepository),
            restoreCity = RestoreCityUseCase(cityRepository, userDataRepository),
            clock = TestClock(Instant.parse("2026-11-07T17:30:00Z")),
        )
        backgroundScope.launch(mainDispatcherRule.testDispatcher) { viewModel.uiState.collect() }
        return viewModel
    }

    private val CityListViewModel.success get() = assertIs<CityListUiState.Success>(uiState.value)

    @Test
    fun `no saved cities gives an empty list`() = runTest {
        assertTrue(createViewModel().success.cities.isEmpty())
    }

    @Test
    fun `each city row updates as its forecast arrives`() = runTest {
        cityRepository.saveCity(newcastle)
        cityRepository.saveCity(tokyo)
        val viewModel = createViewModel()

        assertEquals(listOf(newcastle, tokyo), viewModel.success.cities.map { it.city })
        assertNull(viewModel.success.cities[1].current)

        forecastRepository.sendForecast(testForecast(tokyo.id, temperatureCelsius = 15.0))

        assertEquals(Temperature(15.0), viewModel.success.cities[1].current?.temperature)
        assertNull(viewModel.success.cities[0].current)
    }

    @Test
    fun `pull to refresh forces a refresh of all cities`() = runTest {
        val viewModel = createViewModel()

        viewModel.refresh()

        assertEquals(1, forecastRepository.refreshAllCalls)
    }

    @Test
    fun `removed city can be restored`() = runTest {
        cityRepository.saveCity(newcastle)
        cityRepository.saveCity(tokyo)
        val viewModel = createViewModel()

        viewModel.onRemoveCity(newcastle.id)
        // A repeated call must not lose the undo offer.
        viewModel.onRemoveCity(newcastle.id)

        assertEquals(listOf(tokyo), viewModel.success.cities.map { it.city })
        assertEquals(newcastle, viewModel.success.removedCity)

        viewModel.onUndoRemoveCity()

        assertEquals(listOf(newcastle, tokyo), viewModel.success.cities.map { it.city })
        assertNull(viewModel.success.removedCity)
    }

    @Test
    fun `undo does nothing once the offer has expired`() = runTest {
        cityRepository.saveCity(newcastle)
        val viewModel = createViewModel()

        viewModel.onRemoveCity(newcastle.id)
        viewModel.onRemovedCityShown()
        viewModel.onUndoRemoveCity()

        assertNull(viewModel.success.removedCity)
        assertTrue(viewModel.success.cities.isEmpty())
    }

    @Test
    fun `background sync shows the refresh indicator`() = runTest {
        val viewModel = createViewModel()

        syncManager.isSyncing.value = true

        assertTrue(viewModel.success.isRefreshing)
    }
}
