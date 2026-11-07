package com.example.madai.core.data.repository

import app.cash.turbine.test
import com.example.madai.core.data.testdoubles.TestBreezeNetworkDataSource
import com.example.madai.core.data.testdoubles.TestCityDao
import com.example.madai.core.data.testdoubles.TestClock
import com.example.madai.core.network.model.NetworkCity
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.test.runTest

class OfflineFirstCityRepositoryTest {
    private val cityDao = TestCityDao()
    private val network = TestBreezeNetworkDataSource().apply {
        cities = listOf(
            NetworkCity(id = 1, name = "Berlin", latitude = 52.5, longitude = 13.4, admin1 = "Berlin", timezone = null),
            NetworkCity(id = 2, name = "Bern", latitude = 46.9, longitude = 7.4, timezone = "Europe/Zurich"),
        )
    }
    private val clock = TestClock()
    private val repository = OfflineFirstCityRepository(cityDao, network, clock)

    @Test
    fun `too short queries don't hit the network`() = runTest {
        assertTrue(repository.searchCities(" b ").isEmpty())
        assertEquals(0, network.searchCalls)
    }

    @Test
    fun `search maps network results to domain model`() = runTest {
        val berlin = repository.searchCities("Berl").single()

        assertEquals("Berlin", berlin.name)
        assertEquals("Berlin", berlin.region)
        assertEquals("UTC", berlin.timeZone)
    }

    @Test
    fun `saved cities are emitted in insertion order`() = runTest {
        val (berlin, bern) = repository.searchCities("Ber")

        repository.savedCities.test {
            assertEquals(emptyList(), awaitItem())
            repository.saveCity(bern)
            assertEquals(listOf(bern), awaitItem())
            clock.advanceBy(1.seconds)
            repository.saveCity(berlin)
            assertEquals(listOf(bern, berlin), awaitItem())
            repository.removeCity(bern.id)
            assertEquals(listOf(berlin), awaitItem())
        }
    }
}
