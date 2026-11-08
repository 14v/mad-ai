package com.example.madai.navigation

import androidx.navigation3.runtime.NavKey
import com.example.madai.feature.forecast.ForecastNavKey
import com.example.madai.feature.search.SearchNavKey
import com.example.madai.feature.settings.SettingsNavKey

/**
 * All back stack mutations in one place. With Navigation 3 the back stack is plain state
 * (a snapshot list), so navigation logic is ordinary, unit-testable list manipulation.
 */
class BreezeNavigator(private val backStack: MutableList<NavKey>) {

    /** Shows [cityId]'s forecast on top of the city list, replacing any other open forecast. */
    fun openCity(cityId: Long) {
        backStack.removeAll { it is ForecastNavKey || it == SearchNavKey }
        backStack.add(ForecastNavKey(cityId))
    }

    fun openSearch() {
        if (backStack.lastOrNull() != SearchNavKey) backStack.add(SearchNavKey)
    }

    fun openSettings() {
        if (backStack.lastOrNull() != SettingsNavKey) backStack.add(SettingsNavKey)
    }

    /** Pops one entry; the root entry is never removed (the system then finishes the activity). */
    fun goBack() {
        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
    }

    /** Closes a forecast whose city no longer exists. */
    fun closeCity(cityId: Long) {
        backStack.remove(ForecastNavKey(cityId))
    }
}
