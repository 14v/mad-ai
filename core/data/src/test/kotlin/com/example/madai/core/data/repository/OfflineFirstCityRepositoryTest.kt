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
            NetworkCity(
                id = 1,
                name = "Newcastle",
                latitude = -32.9,
                longitude = 151.8,
                admin1 = "New South Wales",
                timezone = null,
            ),
            NetworkCity(
                id = 2,
                name = "Rio de Janeiro",
                latitude = -22.9,
                longitude = -43.2,
                timezone = "America/Sao_Paulo",
            ),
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
        val newcastle = repository.searchCities("Newc").single()

        assertEquals("Newcastle", newcastle.name)
        assertEquals("New South Wales", newcastle.region)
        assertEquals("UTC", newcastle.timeZone)
    }

    @Test
    fun `saved cities are emitted in insertion order`() = runTest {
        val (newcastle, rio) = repository.searchCities("ne")

        repository.savedCities.test {
            assertEquals(emptyList(), awaitItem())
            repository.saveCity(rio)
            assertEquals(listOf(rio), awaitItem())
            clock.advanceBy(1.seconds)
            repository.saveCity(newcastle)
            assertEquals(listOf(rio, newcastle), awaitItem())
            repository.removeCity(rio.id)
            assertEquals(listOf(newcastle), awaitItem())
        }
    }

    @Test
    fun `restoring a city brings back its position and cached forecast`() = runTest {
        val (newcastle, rio) = repository.searchCities("ne")
        repository.saveCity(newcastle)
        clock.advanceBy(1.seconds)
        repository.saveCity(rio)
        val weather = testCurrentWeather(newcastle.id)
        forecastDao.replaceForecast(weather, emptyList(), emptyList())

        val removed = assertNotNull(repository.removeCity(newcastle.id))
        // The fake DAO has no foreign keys; overwrite the row so that only a restore can bring it back.
        forecastDao.upsertCurrent(weather.copy(temperatureCelsius = -99.0))
        clock.advanceBy(1.seconds)
        repository.restoreCity(removed)

        assertEquals(newcastle, removed.city)
        assertEquals(listOf(newcastle, rio), repository.savedCities.first())
        assertEquals(weather, forecastDao.observeForecast(newcastle.id).first()?.current)
    }

    @Test
    fun `restoring keeps the newer forecast of a city that was saved again`() = runTest {
        val newcastle = repository.searchCities("ne").first()
        repository.saveCity(newcastle)
        forecastDao.replaceForecast(testCurrentWeather(newcastle.id), emptyList(), emptyList())
        val removed = assertNotNull(repository.removeCity(newcastle.id))

        repository.saveCity(newcastle)
        val newer = testCurrentWeather(newcastle.id).copy(temperatureCelsius = 20.0)
        forecastDao.replaceForecast(newer, emptyList(), emptyList())
        repository.restoreCity(removed)

        assertEquals(newer, forecastDao.observeForecast(newcastle.id).first()?.current)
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
