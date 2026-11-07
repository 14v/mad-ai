package com.example.madai.core.database.dao

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import app.cash.turbine.test
import com.example.madai.core.database.BreezeDatabase
import com.example.madai.core.database.model.CityEntity
import com.example.madai.core.database.model.CurrentWeatherEntity
import com.example.madai.core.database.model.DailyForecastEntity
import com.example.madai.core.database.model.HourlyForecastEntity
import com.example.madai.core.database.model.asExternalModel
import com.example.madai.core.model.WeatherCondition
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Instant
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import org.junit.After
import org.junit.Before
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ForecastDaoTest {
    private lateinit var db: BreezeDatabase
    private lateinit var cityDao: CityDao
    private lateinit var forecastDao: ForecastDao

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext<Context>(),
            BreezeDatabase::class.java,
        ).allowMainThreadQueries().build()
        cityDao = db.cityDao()
        forecastDao = db.forecastDao()
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun `forecast is returned with hourly and daily rows sorted`() = runTest {
        cityDao.insertOrIgnoreCity(testCity(1))
        forecastDao.replaceForecast(
            current = testCurrent(1),
            hourly = listOf(testHourly(1, hour = 14), testHourly(1, hour = 12), testHourly(1, hour = 13)),
            daily = listOf(testDaily(1, day = 9), testDaily(1, day = 8)),
        )

        val forecast = forecastDao.observeForecast(1).first()!!.asExternalModel()

        assertEquals(listOf(12, 13, 14), forecast.hourly.map { it.time.hour })
        assertEquals(listOf(8, 9), forecast.daily.map { it.date.day })
        assertEquals(WeatherCondition.OVERCAST, forecast.current.condition)
    }

    @Test
    fun `replaceForecast drops stale rows`() = runTest {
        cityDao.insertOrIgnoreCity(testCity(1))
        forecastDao.replaceForecast(testCurrent(1), listOf(testHourly(1, 10), testHourly(1, 11)), emptyList())
        forecastDao.replaceForecast(testCurrent(1), listOf(testHourly(1, 12)), emptyList())

        val hourly = forecastDao.observeForecast(1).first()!!.hourly

        assertEquals(listOf(12), hourly.map { it.time.hour })
    }

    @Test
    fun `re-inserting a saved city keeps the original row`() = runTest {
        cityDao.insertOrIgnoreCity(testCity(1))
        cityDao.insertOrIgnoreCity(testCity(1).copy(name = "Renamed", addedAt = Instant.fromEpochMilliseconds(99)))

        val city = cityDao.getCity(1)!!

        assertEquals("City 1", city.name)
        assertEquals(Instant.fromEpochMilliseconds(1), city.addedAt)
    }

    @Test
    fun `getFetchedAt returns null when nothing is cached`() = runTest {
        cityDao.insertOrIgnoreCity(testCity(1))
        assertNull(forecastDao.getFetchedAt(1))
        forecastDao.replaceForecast(testCurrent(1), emptyList(), emptyList())
        assertEquals(Instant.fromEpochMilliseconds(0), forecastDao.getFetchedAt(1))
    }

    @Test
    fun `deleting a city cascades to its forecast`() = runTest {
        cityDao.insertOrIgnoreCity(testCity(1))
        cityDao.insertOrIgnoreCity(testCity(2))
        forecastDao.replaceForecast(testCurrent(1), listOf(testHourly(1, 10)), listOf(testDaily(1, 8)))
        forecastDao.replaceForecast(testCurrent(2), listOf(testHourly(2, 10)), listOf(testDaily(2, 8)))

        forecastDao.observeForecast(1).test {
            assertEquals(1, awaitItem()!!.hourly.size)
            cityDao.deleteCity(1)
            assertNull(awaitItem())
        }
        assertEquals(1, forecastDao.observeForecast(2).first()!!.daily.size)
    }
}

private fun testCity(id: Long) = CityEntity(
    id = id,
    name = "City $id",
    region = null,
    country = "Country",
    countryCode = "CC",
    latitude = 0.0,
    longitude = 0.0,
    timeZone = "UTC",
    addedAt = Instant.fromEpochMilliseconds(id),
)

private fun testCurrent(cityId: Long) = CurrentWeatherEntity(
    cityId = cityId,
    time = LocalDateTime(2026, 11, 7, 12, 0),
    temperatureCelsius = 3.5,
    apparentTemperatureCelsius = 0.5,
    relativeHumidity = 86,
    windSpeedKmh = 7.9,
    windDirection = 141,
    pressureHpa = 1027.1,
    weatherCode = 3,
    isDay = true,
    fetchedAt = Instant.fromEpochMilliseconds(0),
)

private fun testHourly(cityId: Long, hour: Int) = HourlyForecastEntity(
    cityId = cityId,
    time = LocalDateTime(2026, 11, 7, hour, 0),
    temperatureCelsius = 3.0,
    weatherCode = 0,
    precipitationProbability = null,
    isDay = true,
)

private fun testDaily(cityId: Long, day: Int) = DailyForecastEntity(
    cityId = cityId,
    date = LocalDate(2026, 11, day),
    weatherCode = 61,
    temperatureMaxCelsius = 6.0,
    temperatureMinCelsius = 1.0,
    sunrise = null,
    sunset = null,
    precipitationProbabilityMax = 40,
    uvIndexMax = 1.2,
)
