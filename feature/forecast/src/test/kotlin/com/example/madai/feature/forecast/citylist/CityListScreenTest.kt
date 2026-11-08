package com.example.madai.feature.forecast.citylist

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.madai.core.designsystem.theme.BreezeTheme
import com.example.madai.core.model.TemperatureUnit
import com.example.madai.core.testing.data.berlin
import com.example.madai.core.testing.data.testForecast
import com.example.madai.core.testing.data.tokyo
import com.example.madai.feature.forecast.R
import kotlin.test.Test
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class CityListScreenTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private fun string(id: Int) = composeTestRule.activity.getString(id)

    private fun success(vararg rows: CityWeatherSummary) = CityListUiState.Success(
        cities = rows.toList(),
        selectedCityId = null,
        temperatureUnit = TemperatureUnit.CELSIUS,
        isRefreshing = false,
        isOffline = false,
    )

    private fun setContent(
        uiState: CityListUiState,
        onCityClick: (Long) -> Unit = {},
        onManageCitiesClick: () -> Unit = {},
        onSettingsClick: () -> Unit = {},
    ) = composeTestRule.setContent {
        BreezeTheme {
            CityListScreen(
                uiState = uiState,
                onCityClick = onCityClick,
                onManageCitiesClick = onManageCitiesClick,
                onSettingsClick = onSettingsClick,
                onRefresh = {},
            )
        }
    }

    @Test
    fun emptyState_offersToAddACity() {
        var addClicks = 0
        setContent(success(), onManageCitiesClick = { addClicks++ })

        composeTestRule.onNodeWithText(string(R.string.feature_forecast_no_cities_title)).assertIsDisplayed()
        // Both the empty-state button and the FAB say "Add city"; the empty-state action is the first.
        composeTestRule.onAllNodesWithText(string(R.string.feature_forecast_add_city))[0].performClick()

        assertEquals(1, addClicks)
    }

    @Test
    fun cities_showCurrentWeather_andOpenOnClick() {
        val opened = mutableListOf<Long>()
        val forecast = testForecast(berlin.id, temperatureCelsius = 3.5)
        setContent(
            success(
                CityWeatherSummary(berlin, forecast.current, forecast.daily.first()),
                // Not downloaded yet: the row still shows, without weather.
                CityWeatherSummary(tokyo, current = null, today = null),
            ),
            onCityClick = { opened += it },
        )

        composeTestRule.onNodeWithText("4°").assertIsDisplayed()
        composeTestRule.onNodeWithText(tokyo.name, substring = true).performClick()
        composeTestRule.onNodeWithText(berlin.name, substring = true).performClick()

        assertEquals(listOf(tokyo.id, berlin.id), opened)
    }

    @Test
    fun topBarActions_openSearchAndSettings() {
        var searchClicks = 0
        var settingsClicks = 0
        setContent(success(), onManageCitiesClick = { searchClicks++ }, onSettingsClick = { settingsClicks++ })

        composeTestRule.onNodeWithContentDescription(string(R.string.feature_forecast_manage_cities)).performClick()
        composeTestRule.onNodeWithContentDescription(string(R.string.feature_forecast_settings)).performClick()

        assertEquals(1, searchClicks)
        assertEquals(1, settingsClicks)
    }
}
