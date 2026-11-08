package com.example.madai.feature.settings

import com.example.madai.core.model.TemperatureUnit
import com.example.madai.core.model.ThemeConfig
import com.example.madai.core.model.WindSpeedUnit
import com.example.madai.core.testing.repository.TestUserDataRepository
import com.example.madai.core.testing.util.MainDispatcherRule
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule

class SettingsViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val userDataRepository = TestUserDataRepository()
    private lateinit var viewModel: SettingsViewModel

    @Before
    fun setUp() {
        viewModel = SettingsViewModel(userDataRepository)
    }

    @Test
    fun `state is Loading until subscribed`() {
        assertEquals(SettingsUiState.Loading, viewModel.uiState.value)
    }

    @Test
    fun `state reflects stored settings`() = runTest {
        backgroundScope.launch(mainDispatcherRule.testDispatcher) { viewModel.uiState.collect() }

        assertEquals(
            SettingsUiState.Success(
                temperatureUnit = TemperatureUnit.CELSIUS,
                windSpeedUnit = WindSpeedUnit.KMH,
                themeConfig = ThemeConfig.FOLLOW_SYSTEM,
                useDynamicColor = true,
            ),
            viewModel.uiState.value,
        )
    }

    @Test
    fun `changes are persisted and reflected in the state`() = runTest {
        backgroundScope.launch(mainDispatcherRule.testDispatcher) { viewModel.uiState.collect() }

        viewModel.setTemperatureUnit(TemperatureUnit.FAHRENHEIT)
        viewModel.setWindSpeedUnit(WindSpeedUnit.MPH)
        viewModel.setThemeConfig(ThemeConfig.DARK)
        viewModel.setDynamicColor(false)

        val stored = userDataRepository.userData.value
        assertEquals(TemperatureUnit.FAHRENHEIT, stored.temperatureUnit)
        assertEquals(WindSpeedUnit.MPH, stored.windSpeedUnit)
        assertEquals(ThemeConfig.DARK, stored.themeConfig)
        assertEquals(false, stored.useDynamicColor)
        assertEquals(
            SettingsUiState.Success(TemperatureUnit.FAHRENHEIT, WindSpeedUnit.MPH, ThemeConfig.DARK, false),
            viewModel.uiState.value,
        )
    }
}
