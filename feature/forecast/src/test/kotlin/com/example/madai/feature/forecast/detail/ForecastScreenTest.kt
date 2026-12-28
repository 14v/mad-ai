package com.example.madai.feature.forecast.detail

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.madai.core.designsystem.theme.BreezeTheme
import com.example.madai.core.model.Forecast
import com.example.madai.core.model.TemperatureUnit
import com.example.madai.core.model.WindSpeedUnit
import com.example.madai.core.testing.data.newcastle
import com.example.madai.core.testing.data.testForecast
import com.example.madai.feature.forecast.R
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.minutes
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ForecastScreenTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private fun string(id: Int) = composeTestRule.activity.getString(id)

    private val forecast = testForecast(newcastle.id)

    private fun success(forecast: Forecast?, showRefreshError: Boolean = false) = ForecastUiState.Success(
        city = newcastle,
        forecast = forecast,
        temperatureUnit = TemperatureUnit.CELSIUS,
        windSpeedUnit = WindSpeedUnit.KMH,
        isRefreshing = false,
        isOffline = false,
        showRefreshError = showRefreshError,
        now = this.forecast.fetchedAt + 5.minutes,
    )

    private fun setContent(
        uiState: ForecastUiState,
        showBackButton: Boolean = true,
        onBackClick: () -> Unit = {},
        onRefresh: () -> Unit = {},
        onRefreshErrorDismiss: () -> Unit = {},
    ) = composeTestRule.setContent {
        BreezeTheme {
            ForecastScreen(
                uiState = uiState,
                showBackButton = showBackButton,
                onBackClick = onBackClick,
                onRefresh = onRefresh,
                onRefreshErrorDismiss = onRefreshErrorDismiss,
            )
        }
    }

    @Test
    fun forecast_showsCityConditionsAndAge() {
        setContent(success(forecast))

        composeTestRule.onNodeWithText(newcastle.name).assertIsDisplayed()
        composeTestRule.onNodeWithText("4°").assertIsDisplayed()
        // Relative to the state's `now`, not the device clock, so the text is deterministic.
        composeTestRule.onNodeWithText("5 minutes ago", substring = true).assertIsDisplayed()
    }

    @Test
    fun noForecastYet_offersRetry() {
        var refreshes = 0
        setContent(success(forecast = null), onRefresh = { refreshes++ })

        composeTestRule.onNodeWithText(string(R.string.feature_forecast_no_data_title)).assertIsDisplayed()
        composeTestRule.onNodeWithText(string(R.string.feature_forecast_retry)).performClick()

        assertEquals(1, refreshes)
    }

    @Test
    fun backButton_isHidden_nextToTheList() {
        setContent(success(forecast), showBackButton = false)

        composeTestRule.onNodeWithContentDescription(string(R.string.feature_forecast_back)).assertDoesNotExist()
    }

    @Test
    fun backButton_navigatesBack() {
        var backClicks = 0
        setContent(success(forecast), onBackClick = { backClicks++ })

        composeTestRule.onNodeWithContentDescription(string(R.string.feature_forecast_back)).performClick()

        assertEquals(1, backClicks)
    }

    @Test
    fun refreshError_isShownAsSnackbar_thenAcknowledged() {
        var dismissed = 0
        setContent(success(forecast, showRefreshError = true), onRefreshErrorDismiss = { dismissed++ })

        composeTestRule.onNodeWithText(string(R.string.feature_forecast_refresh_failed)).assertIsDisplayed()
        assertEquals(0, dismissed)

        // Past the snackbar's short duration (virtual time).
        composeTestRule.mainClock.advanceTimeBy(10_000)
        composeTestRule.waitForIdle()

        assertEquals(1, dismissed)
    }
}
