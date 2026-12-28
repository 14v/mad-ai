package com.example.madai.core.data.repository

import app.cash.turbine.test
import com.example.madai.core.data.testdoubles.TestBreezeNetworkDataSource
import com.example.madai.core.data.testdoubles.TestCityDao
import com.example.madai.core.data.testdoubles.TestForecastDao
import com.example.madai.core.database.model.CurrentWeatherEntity
import com.example.madai.core.network.model.NetworkCity
import com.example.madai.core.testing.util.TestClock
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDateTime

class OfflineFirstCityRepositoryTest {
    private val cityDao = TestCityDao()
    private val forecastDao = TestForecastDao()
    private val network = TestBreezeNetworkDataSource().apply {
        cities = listOf(
            NetworkCity(id = 1, name = "Berlin", latitude = 52.5, longitude = 13.4, admin1 = "Berlin", timezone = null),
            NetworkCity(id = 2, name = "Bern", latitude = 46.9, longitude = 7.4, timezone = "Europe/Zurich"),
        )
    }
    private val clock = TestClock()
    private val repository = OfflineFirstCityRepository(cityDao, forecastDao, network, clock)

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

    @Test
    fun `restoring a city brings back its position and cached forecast`() = runTest {
        val (berlin, bern) = repository.searchCities("Ber")
        repository.saveCity(berlin)
        clock.advanceBy(1.seconds)
        repository.saveCity(bern)
        val weather = testCurrentWeather(berlin.id)
        forecastDao.replaceForecast(weather, emptyList(), emptyList())

        val removed = assertNotNull(repository.removeCity(berlin.id))
        // The fake DAO has no foreign keys; overwrite the row so that only a restore can bring it back.
        forecastDao.upsertCurrent(weather.copy(temperatureCelsius = -99.0))
        clock.advanceBy(1.seconds)
        repository.restoreCity(removed)

        assertEquals(berlin, removed.city)
        assertEquals(listOf(berlin, bern), repository.savedCities.first())
        assertEquals(weather, forecastDao.observeForecast(berlin.id).first()?.current)
    }

    @Test
    fun `restoring keeps the newer forecast of a city that was saved again`() = runTest {
        val berlin = repository.searchCities("Ber").first()
        repository.saveCity(berlin)
        forecastDao.replaceForecast(testCurrentWeather(berlin.id), emptyList(), emptyList())
        val removed = assertNotNull(repository.removeCity(berlin.id))

        repository.saveCity(berlin)
        val newer = testCurrentWeather(berlin.id).copy(temperatureCelsius = 20.0)
        forecastDao.replaceForecast(newer, emptyList(), emptyList())
        repository.restoreCity(removed)

        assertEquals(newer, forecastDao.observeForecast(berlin.id).first()?.current)
    }

    @Test
    fun `removing an unknown city returns null`() = runTest {
        assertNull(repository.removeCity(42))
    }

    private fun testCurrentWeather(cityId: Long) = CurrentWeatherEntity(
        cityId = cityId,
        time = LocalDateTime(2026, 11, 7, 12, 0),
        temperatureCelsius = 5.0,
        apparentTemperatureCelsius = 3.0,
        relativeHumidity = 80,
        windSpeedKmh = 10.0,
        windDirection = 180,
        pressureHpa = 1013.0,
        weatherCode = 0,
        isDay = true,
        fetchedAt = clock.now(),
    )
}
