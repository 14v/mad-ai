package com.example.madai.feature.settings

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.madai.core.designsystem.theme.BreezeTheme
import com.example.madai.core.model.TemperatureUnit
import com.example.madai.core.model.ThemeConfig
import com.example.madai.core.model.WindSpeedUnit
import kotlin.test.Test
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SettingsScreenTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private fun string(id: Int) = composeTestRule.activity.getString(id)

    private val settings = SettingsUiState.Success(
        temperatureUnit = TemperatureUnit.CELSIUS,
        windSpeedUnit = WindSpeedUnit.KMH,
        themeConfig = ThemeConfig.FOLLOW_SYSTEM,
        useDynamicColor = false,
    )

    private fun setContent(
        showAsDialog: Boolean = false,
        supportsDynamicColor: Boolean = true,
        onTemperatureUnitChange: (TemperatureUnit) -> Unit = {},
        onDynamicColorChange: (Boolean) -> Unit = {},
        onDismiss: () -> Unit = {},
    ) = composeTestRule.setContent {
        BreezeTheme {
            SettingsScreen(
                uiState = settings,
                showAsDialog = showAsDialog,
                appVersion = "1.2.3",
                supportsDynamicColor = supportsDynamicColor,
                onTemperatureUnitChange = onTemperatureUnitChange,
                onWindSpeedUnitChange = {},
                onThemeConfigChange = {},
                onDynamicColorChange = onDynamicColorChange,
                onDismiss = onDismiss,
            )
        }
    }

    @Test
    fun currentChoices_areSelected() {
        setContent()

        composeTestRule.onNodeWithText(string(R.string.feature_settings_celsius)).assertIsSelected()
        composeTestRule.onNodeWithText(string(R.string.feature_settings_kmh)).assertIsSelected()
        composeTestRule.onNodeWithText(string(R.string.feature_settings_theme_system)).assertIsSelected()
        composeTestRule.onNodeWithText("1.2.3").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun selectingUnit_reportsIt() {
        val selected = mutableListOf<TemperatureUnit>()
        setContent(onTemperatureUnitChange = { selected += it })

        composeTestRule.onNodeWithText(string(R.string.feature_settings_fahrenheit)).performClick()

        assertEquals(listOf(TemperatureUnit.FAHRENHEIT), selected)
    }

    @Test
    fun dynamicColorRow_togglesAsOneSwitch() {
        val toggled = mutableListOf<Boolean>()
        setContent(onDynamicColorChange = { toggled += it })

        composeTestRule.onNodeWithText(string(R.string.feature_settings_dynamic_color))
            .performScrollTo()
            .assertIsOff()
            .performClick()

        assertEquals(listOf(true), toggled)
    }

    @Test
    fun dynamicColor_isHidden_whenUnsupported() {
        setContent(supportsDynamicColor = false)

        composeTestRule.onNodeWithText(string(R.string.feature_settings_dynamic_color)).assertDoesNotExist()
    }

    @Test
    fun fullScreen_dismissesWithBack() {
        var dismissed = false
        setContent(onDismiss = { dismissed = true })

        composeTestRule.onNodeWithContentDescription(string(R.string.feature_settings_back)).performClick()

        assertEquals(true, dismissed)
    }

    @Test
    fun dialog_dismissesWithDone() {
        var dismissed = false
        setContent(showAsDialog = true, onDismiss = { dismissed = true })

        composeTestRule.onNodeWithContentDescription(string(R.string.feature_settings_back)).assertDoesNotExist()
        composeTestRule.onNodeWithText(string(R.string.feature_settings_done)).performClick()

        assertEquals(true, dismissed)
    }
}
