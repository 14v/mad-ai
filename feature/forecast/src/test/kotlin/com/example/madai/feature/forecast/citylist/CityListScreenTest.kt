package com.example.madai.feature.forecast.citylist

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import com.example.madai.core.designsystem.theme.BreezeTheme
import com.example.madai.core.model.TemperatureUnit
import com.example.madai.core.testing.data.newcastle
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

    private fun string(id: Int, vararg args: Any) = composeTestRule.activity.getString(id, *args)

    private fun removeLabel(cityName: String) = string(R.string.feature_forecast_remove_city, cityName)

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
        onRemoveCity: (Long) -> Unit = {},
    ) = composeTestRule.setContent {
        BreezeTheme {
            CityListScreen(
                uiState = uiState,
                onCityClick = onCityClick,
                onManageCitiesClick = onManageCitiesClick,
                onSettingsClick = onSettingsClick,
                onRefresh = {},
                onRemoveCity = onRemoveCity,
                onUndoRemoveCity = {},
                onRemovedCityDismiss = {},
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
        val forecast = testForecast(newcastle.id, temperatureCelsius = 3.5)
        setContent(
            success(
                CityWeatherSummary(newcastle, forecast.current, forecast.daily.first()),
                // Not downloaded yet: the row still shows, without weather.
                CityWeatherSummary(tokyo, current = null, today = null),
            ),
            onCityClick = { opened += it },
        )

        composeTestRule.onNodeWithText("4°").assertIsDisplayed()
        composeTestRule.onNodeWithText(tokyo.name, substring = true).performClick()
        composeTestRule.onNodeWithText(newcastle.name, substring = true).performClick()

        assertEquals(listOf(tokyo.id, newcastle.id), opened)
    }

    @Test
    fun swipedCity_isRemovedWithButton_andUndoBringsItBack() {
        val rows = listOf(CityWeatherSummary(newcastle, null, null), CityWeatherSummary(tokyo, null, null))
        var uiState by mutableStateOf(success(*rows.toTypedArray()))
        val removed = mutableListOf<Long>()
        composeTestRule.setContent {
            BreezeTheme {
                CityListScreen(
                    uiState = uiState,
                    onCityClick = {},
                    onManageCitiesClick = {},
                    onSettingsClick = {},
                    onRefresh = {},
                    onRemoveCity = { id ->
                        removed += id
                        uiState = uiState.copy(cities = rows.filter { it.city.id != id }, removedCity = newcastle)
                    },
                    onUndoRemoveCity = { uiState = uiState.copy(cities = rows, removedCity = null) },
                    onRemovedCityDismiss = {},
                )
            }
        }

        composeTestRule.onNodeWithText(newcastle.name, substring = true).performTouchInput { swipeLeft() }
        composeTestRule.waitForIdle()
        // Swiping alone only reveals the button.
        assertEquals(emptyList(), removed)
        composeTestRule.onNodeWithContentDescription(removeLabel(newcastle.name)).performClick()
        composeTestRule.onNodeWithText(
            string(R.string.feature_forecast_city_removed, newcastle.name),
        ).assertIsDisplayed()
        composeTestRule.onNodeWithText(string(R.string.feature_forecast_undo)).performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText(newcastle.name, substring = true).assertIsDisplayed()
        // The restored row comes back closed.
        composeTestRule.onNodeWithContentDescription(removeLabel(newcastle.name)).assertDoesNotExist()
        assertEquals(listOf(newcastle.id), removed)
    }

    @Test
    fun swipingAnotherCity_hidesThePreviousRemoveButton() {
        setContent(success(CityWeatherSummary(newcastle, null, null), CityWeatherSummary(tokyo, null, null)))

        composeTestRule.onNodeWithText(newcastle.name, substring = true).performTouchInput { swipeLeft() }
        composeTestRule.onNodeWithContentDescription(removeLabel(newcastle.name)).assertIsDisplayed()
        composeTestRule.onNodeWithText(tokyo.name, substring = true).performTouchInput { swipeLeft() }

        composeTestRule.onNodeWithContentDescription(removeLabel(tokyo.name)).assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription(removeLabel(newcastle.name)).assertDoesNotExist()
    }

    @Test
    fun tappingASwipedCity_hidesTheRemoveButton_withoutOpeningIt() {
        val opened = mutableListOf<Long>()
        setContent(success(CityWeatherSummary(newcastle, null, null)), onCityClick = { opened += it })

        composeTestRule.onNodeWithText(newcastle.name, substring = true).performTouchInput { swipeLeft() }
        composeTestRule.onNodeWithContentDescription(removeLabel(newcastle.name)).assertIsDisplayed()
        composeTestRule.onNodeWithText(newcastle.name, substring = true).performClick()

        composeTestRule.onNodeWithContentDescription(removeLabel(newcastle.name)).assertDoesNotExist()
        assertEquals(emptyList(), opened)
    }

    @Test
    fun city_canBeRemovedWithAccessibilityAction() {
        val removed = mutableListOf<Long>()
        setContent(success(CityWeatherSummary(newcastle, null, null)), onRemoveCity = { removed += it })

        val actions = composeTestRule.onNodeWithText(newcastle.name, substring = true)
            .fetchSemanticsNode().config.getOrNull(SemanticsActions.CustomActions).orEmpty()
        val label = removeLabel(newcastle.name)
        composeTestRule.runOnIdle { actions.single { it.label == label }.action() }

        assertEquals(listOf(newcastle.id), removed)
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
