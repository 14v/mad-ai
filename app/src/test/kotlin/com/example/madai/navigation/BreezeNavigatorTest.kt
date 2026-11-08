package com.example.madai.navigation

import androidx.navigation3.runtime.NavKey
import com.example.madai.feature.forecast.CityListNavKey
import com.example.madai.feature.forecast.ForecastNavKey
import com.example.madai.feature.search.SearchNavKey
import com.example.madai.feature.settings.SettingsNavKey
import kotlin.test.Test
import kotlin.test.assertEquals

class BreezeNavigatorTest {
    private val backStack = mutableListOf<NavKey>(CityListNavKey)
    private val navigator = BreezeNavigator(backStack)

    @Test
    fun `opening a city from search replaces search and the previous forecast`() {
        navigator.openCity(1)
        navigator.openSearch()
        navigator.openCity(2)

        assertEquals(listOf(CityListNavKey, ForecastNavKey(2)), backStack)
    }

    @Test
    fun `search is not pushed twice`() {
        navigator.openSearch()
        navigator.openSearch()

        assertEquals(listOf(CityListNavKey, SearchNavKey), backStack)
    }

    @Test
    fun `settings is not pushed twice and back closes it`() {
        navigator.openCity(1)
        navigator.openSettings()
        navigator.openSettings()
        assertEquals(listOf(CityListNavKey, ForecastNavKey(1), SettingsNavKey), backStack)

        navigator.goBack()
        assertEquals(listOf(CityListNavKey, ForecastNavKey(1)), backStack)
    }

    @Test
    fun `back never removes the root`() {
        navigator.openCity(1)
        navigator.goBack()
        navigator.goBack()

        assertEquals(listOf<NavKey>(CityListNavKey), backStack)
    }

    @Test
    fun `closing a removed city drops only its forecast`() {
        navigator.openCity(1)
        navigator.closeCity(1)

        assertEquals(listOf<NavKey>(CityListNavKey), backStack)
    }
}
