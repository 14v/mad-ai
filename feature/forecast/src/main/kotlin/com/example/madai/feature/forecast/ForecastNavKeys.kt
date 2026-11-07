package com.example.madai.feature.forecast

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/** Saved cities with their current conditions. The "list" pane in the list-detail layout. */
@Serializable
data object CityListNavKey : NavKey

/** Full forecast for one city. The "detail" pane in the list-detail layout. */
@Serializable
data class ForecastNavKey(val cityId: Long) : NavKey
