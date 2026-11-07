package com.example.madai.feature.forecast.detail

import com.example.madai.core.model.TemperatureUnit
import com.example.madai.core.testing.data.berlin
import com.example.madai.core.testing.data.testForecast
import com.example.madai.core.testing.repository.TestCityRepository
import com.example.madai.core.testing.repository.TestForecastRepository
import com.example.madai.core.testing.repository.TestUserDataRepository
import com.example.madai.core.testing.util.MainDispatcherRule
import com.example.madai.core.testing.util.TestClock
import com.example.madai.core.testing.util.TestNetworkMonitor
import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import org.junit.Rule

class ForecastViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val cityRepository = TestCityRepository()
    private val forecastRepository = TestForecastRepository()
    private val userDataRepository = TestUserDataRepository()
    private val networkMonitor = TestNetworkMonitor()

    // 2026-11-08 20:30 in Berlin (UTC+1): one day after the cached test forecast was made.
    private val clock = TestClock(Instant.parse("2026-11-08T19:30:00Z"))

    private fun TestScope.createViewModel(): ForecastViewModel {
        val viewModel = ForecastViewModel(
            cityId = berlin.id,
            cityRepository = cityRepository,
            forecastRepository = forecastRepository,
            userDataRepository = userDataRepository,
            networkMonitor = networkMonitor,
            clock = clock,
        )
        backgroundScope.launch(mainDispatcherRule.testDispatcher) { viewModel.uiState.collect() }
        return viewModel
    }

    @Test
    fun `opening a city selects it and refreshes if stale`() = runTest {
        cityRepository.saveCity(berlin)

        createViewModel()

        assertEquals(berlin.id, userDataRepository.userData.value.selectedCityId)
        assertEquals(listOf(berlin.id), forecastRepository.refreshedCityIds)
    }

    @Test
    fun `past days and hours of a cached forecast are dropped`() = runTest {
        cityRepository.saveCity(berlin)
        forecastRepository.sendForecast(testForecast(berlin.id)) // hours 18-23 on Nov 7, days Nov 7-13

        val state = assertIs<ForecastUiState.Success>(createViewModel().uiState.value)

        assertEquals(LocalDate(2026, 11, 8), state.forecast!!.daily.first().date)
        assertTrue(state.forecast.hourly.isEmpty())
        assertEquals(TemperatureUnit.CELSIUS, state.temperatureUnit)
    }

    @Test
    fun `failed refresh raises a one-shot error flag`() = runTest {
        cityRepository.saveCity(berlin)
        forecastRepository.refreshError = IOException()

        val viewModel = createViewModel()
        assertTrue(assertIs<ForecastUiState.Success>(viewModel.uiState.value).showRefreshError)

        viewModel.onRefreshErrorShown()
        assertFalse(assertIs<ForecastUiState.Success>(viewModel.uiState.value).showRefreshError)
    }

    @Test
    fun `removing the city reports CityNotFound`() = runTest {
        cityRepository.saveCity(berlin)
        val viewModel = createViewModel()

        cityRepository.removeCity(berlin.id)

        assertEquals(ForecastUiState.CityNotFound, viewModel.uiState.value)
    }

    @Test
    fun `offline state is reflected`() = runTest {
        cityRepository.saveCity(berlin)
        networkMonitor.setConnected(false)

        assertTrue(assertIs<ForecastUiState.Success>(createViewModel().uiState.value).isOffline)
    }
}
