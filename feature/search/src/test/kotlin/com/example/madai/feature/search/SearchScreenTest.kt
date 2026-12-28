package com.example.madai.feature.search

import androidx.activity.ComponentActivity
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.madai.core.designsystem.theme.BreezeTheme
import com.example.madai.core.model.City
import com.example.madai.core.testing.data.newcastle
import com.example.madai.core.testing.data.tokyo
import kotlin.test.Test
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Compose UI tests running on the JVM via Robolectric — no emulator required. */
@RunWith(RobolectricTestRunner::class)
class SearchScreenTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private fun string(id: Int, vararg args: Any) = composeTestRule.activity.getString(id, *args)

    private fun setContent(
        uiState: SearchUiState,
        onResultClick: (City) -> Unit = {},
        onRemoveCity: (City) -> Unit = {},
        onRetry: () -> Unit = {},
    ) = composeTestRule.setContent {
        BreezeTheme {
            SearchScreen(
                uiState = uiState,
                queryState = rememberTextFieldState(),
                onBackClick = null,
                onResultClick = onResultClick,
                onSavedCityClick = {},
                onRemoveCity = onRemoveCity,
                onRetry = onRetry,
            )
        }
    }

    @Test
    fun emptyState_isShown_whenNoCitiesSaved() {
        setContent(SearchUiState())

        composeTestRule.onNodeWithText(string(R.string.feature_search_empty_title)).assertIsDisplayed()
    }

    @Test
    fun savedCities_canBeRemoved() {
        val removed = mutableListOf<City>()
        setContent(
            SearchUiState(savedCities = listOf(SavedCity(newcastle, true), SavedCity(tokyo, false))),
            onRemoveCity = { removed += it },
        )

        composeTestRule.onNodeWithText(tokyo.name).assertIsDisplayed()
        composeTestRule
            .onNodeWithContentDescription(string(R.string.feature_search_remove_city, tokyo.name))
            .performClick()

        assertEquals(listOf(tokyo), removed)
    }

    @Test
    fun searchResult_click_addsCity() {
        val added = mutableListOf<City>()
        setContent(
            SearchUiState(
                results = SearchResultsUiState.Success("ber", listOf(SearchResult(newcastle, isSaved = false))),
            ),
            onResultClick = { added += it },
        )

        composeTestRule.onNodeWithText(newcastle.name).performClick()

        assertEquals(listOf(newcastle), added)
    }

    @Test
    fun offlineError_offersRetry() {
        var retries = 0
        setContent(
            SearchUiState(results = SearchResultsUiState.Error(isOffline = true)),
            onRetry = { retries++ },
        )

        composeTestRule.onNodeWithText(string(R.string.feature_search_offline_title)).assertIsDisplayed()
        composeTestRule.onNodeWithText(string(R.string.feature_search_retry)).performClick()

        assertEquals(1, retries)
    }
}
