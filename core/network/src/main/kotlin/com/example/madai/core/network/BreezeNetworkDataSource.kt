package com.example.madai.core.network

import com.example.madai.core.network.model.NetworkCity
import com.example.madai.core.network.model.NetworkForecast

/** Remote API abstraction. The data layer depends on this interface, never on Ktor directly. */
interface BreezeNetworkDataSource {
    suspend fun searchCities(query: String, count: Int = 20, language: String = "en"): List<NetworkCity>

    suspend fun getForecast(latitude: Double, longitude: Double): NetworkForecast
}
