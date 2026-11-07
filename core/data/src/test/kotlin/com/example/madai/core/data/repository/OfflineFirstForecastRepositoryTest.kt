package com.example.madai.core.data.repository

import com.example.madai.core.data.testdoubles.TestBreezeNetworkDataSource
import com.example.madai.core.data.testdoubles.TestCityDao
import com.example.madai.core.data.testdoubles.TestClock
import com.example.madai.core.data.testdoubles.TestForecastDao
import com.example.madai.core.data.testdoubles.testNetworkForecast
import com.example.madai.core.database.model.CityEntity
import com.example.madai.core.model.Temperature
import com.example.madai.core.model.WeatherCondition
import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.minutes
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

class OfflineFirstForecastRepositoryTest {
    private val cityDao = TestCityDao()
    private val forecastDao = TestForecastDao()
    private val network = TestBreezeNetworkDataSource()
    private val clock = TestClock()
    private val repository = OfflineFirstForecastRepository(cityDao, forecastDao, network, clock)

    private suspend fun saveCity(id: Long, latitude: Double = 52.5) {
        cityDao.insertOrIgnoreCity(
            CityEntity(id, "City $id", null, null, null, latitude, 13.4, "Europe/Berlin", clock.now()),
        )
    }

    @Test
    fun `refresh stores the forecast and drops incomplete rows`() = runTest {
        saveCity(1)

        repository.refresh(1)

        val forecast = repository.observeForecast(1).first()!!
        assertEquals(Temperature(3.5), forecast.current.temperature)
        assertEquals(WeatherCondition.OVERCAST, forecast.current.condition)
        assertEquals(clock.now(), forecast.fetchedAt)
        // Second hourly row has a null temperature and must be skipped.
        assertEquals(1, forecast.hourly.size)
        assertEquals(2, forecast.daily.size)
        assertNull(forecast.daily[1].sunrise)
    }

    @Test
    fun `refresh is skipped while cached data is fresh`() = runTest {
        saveCity(1)
        repository.refresh(1)

        clock.advanceBy(FORECAST_MAX_AGE - 1.minutes)
        repository.refresh(1)

        assertEquals(1, network.forecastCalls)
    }

    @Test
    fun `stale or forced refresh hits the network`() = runTest {
        saveCity(1)
        repository.refresh(1)

        repository.refresh(1, force = true)
        clock.advanceBy(FORECAST_MAX_AGE)
        network.forecast = testNetworkForecast(temperature = 10.0)
        repository.refresh(1)

        assertEquals(3, network.forecastCalls)
        assertEquals(Temperature(10.0), repository.observeForecast(1).first()!!.current.temperature)
    }

    @Test
    fun `network failure propagates and keeps the cached forecast`() = runTest {
        saveCity(1, latitude = 1.0)
        repository.refresh(1)
        network.failingLatitudes += 1.0

        assertFailsWith<IOException> { repository.refresh(1, force = true) }

        assertEquals(Temperature(3.5), repository.observeForecast(1).first()!!.current.temperature)
    }

    @Test
    fun `refresh of an unknown city is a no-op`() = runTest {
        repository.refresh(42)

        assertEquals(0, network.forecastCalls)
    }

    @Test
    fun `refreshAll reports partial failure but stores successful cities`() = runTest {
        saveCity(1, latitude = 1.0)
        saveCity(2, latitude = 2.0)
        network.failingLatitudes += 2.0

        assertFalse(repository.refreshAll())

        assertTrue(repository.observeForecast(1).first() != null)
        assertNull(repository.observeForecast(2).first())
    }
}
