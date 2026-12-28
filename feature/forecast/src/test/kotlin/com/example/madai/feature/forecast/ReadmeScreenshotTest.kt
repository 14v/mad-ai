package com.example.madai.feature.forecast

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import com.example.madai.core.designsystem.theme.BreezeTheme
import com.example.madai.core.model.City
import com.example.madai.core.model.Forecast
import com.example.madai.core.model.Temperature
import com.example.madai.core.model.TemperatureUnit
import com.example.madai.core.model.WeatherCondition
import com.example.madai.core.model.WindSpeedUnit
import com.example.madai.core.testing.data.berlin
import com.example.madai.core.testing.data.testForecast
import com.example.madai.feature.forecast.citylist.CityListScreen
import com.example.madai.feature.forecast.citylist.CityListUiState
import com.example.madai.feature.forecast.citylist.CityWeatherSummary
import com.example.madai.feature.forecast.detail.ForecastScreen
import com.example.madai.feature.forecast.detail.ForecastUiState
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import kotlin.test.Test
import kotlin.time.Duration.Companion.minutes
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Takes the screenshots shown in the README. They are written to `src/test/screenshots/readme`;
 * `./gradlew updateReadmeScreenshots` records them and copies them to the root `readme` folder.
 *
 * The compose test rule doesn't run infinite animations, so the sky is the same in every run.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel5)
class ReadmeScreenshotTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    // Made-up places, named after their weather.
    private val sunny = place(1, "City of Shining Sun", WeatherCondition.CLEAR, temperatureCelsius = 24.0)
    private val rainy = place(2, "Rain Village", WeatherCondition.RAIN, temperatureCelsius = 12.0)
    private val starry = place(3, "Starry Town", WeatherCondition.CLEAR, temperatureCelsius = 9.0, isDay = false)
    private val snowy = place(4, "Snowy Hills", WeatherCondition.SNOW, temperatureCelsius = -6.0)
    private val stormy = place(5, "Thunder Harbor", WeatherCondition.THUNDERSTORM, temperatureCelsius = 17.0)
    private val places = listOf(sunny, rainy, starry, snowy, stormy)

    @Test
    fun forecast() {
        composeTestRule.setContent {
            BreezeTheme {
                ForecastScreen(
                    uiState = ForecastUiState.Success(
                        city = sunny.city,
                        forecast = sunny.forecast,
                        temperatureUnit = TemperatureUnit.CELSIUS,
                        windSpeedUnit = WindSpeedUnit.KMH,
                        isRefreshing = false,
                        isOffline = false,
                        showRefreshError = false,
                        now = sunny.forecast.fetchedAt + 5.minutes,
                    ),
                    showBackButton = true,
                    onBackClick = {},
                    onRefresh = {},
                    onRefreshErrorDismiss = {},
                )
            }
        }
        capture("screenshot-main")
    }

    @Test
    fun cityList() {
        composeTestRule.setContent { CityList(places) }
        capture("screenshot-cities")
    }

    @Test
    fun cityList_withRemoveButton() {
        composeTestRule.setContent { CityList(places) }
        composeTestRule.onNodeWithText(rainy.city.name, substring = true).performTouchInput { swipeLeft() }
        composeTestRule.waitForIdle()
        capture("screenshot-remove")
    }

    @Test
    fun cityList_empty() {
        composeTestRule.setContent { CityList(emptyList()) }
        capture("screenshot-cities_after_start")
    }

    @Composable
    private fun CityList(places: List<Place>) {
        BreezeTheme {
            CityListScreen(
                uiState = CityListUiState.Success(
                    cities = places.map { CityWeatherSummary(it.city, it.forecast.current, it.forecast.daily.first()) },
                    selectedCityId = sunny.city.id,
                    temperatureUnit = TemperatureUnit.CELSIUS,
                    isRefreshing = false,
                    isOffline = false,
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

    /** The path is relative to the module's `src/test/screenshots`. */
    private fun capture(name: String) = composeTestRule.onRoot().captureRoboImage("readme/$name.png")

    private class Place(val city: City, val forecast: Forecast)

    private fun place(
        id: Long,
        name: String,
        condition: WeatherCondition,
        temperatureCelsius: Double,
        isDay: Boolean = true,
    ): Place {
        val forecast = testForecast(id, temperatureCelsius)
        return Place(
            // No country, so no flag is shown.
            city = berlin.copy(id = id, name = name, region = null, country = null, countryCode = null),
            forecast = forecast.copy(
                current = forecast.current.copy(condition = condition, isDay = isDay),
                hourly = forecast.hourly.map { it.copy(condition = condition, isDay = isDay) },
                daily = forecast.daily.mapIndexed { index, day ->
                    day.copy(
                        condition = if (index == 0) condition else day.condition,
                        temperatureMax = Temperature(temperatureCelsius + 2 + index % 3),
                        temperatureMin = Temperature(temperatureCelsius - 6 - index % 2),
                    )
                },
            ),
        )
    }
}
