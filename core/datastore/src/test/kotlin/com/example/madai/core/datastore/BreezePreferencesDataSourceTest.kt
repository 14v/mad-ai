package com.example.madai.core.datastore

import androidx.datastore.core.DataStoreFactory
import app.cash.turbine.test
import com.example.madai.core.model.TemperatureUnit
import com.example.madai.core.model.ThemeConfig
import com.example.madai.core.model.UserData
import com.example.madai.core.model.WindSpeedUnit
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.rules.TemporaryFolder

class BreezePreferencesDataSourceTest {
    @get:Rule
    val tmpFolder: TemporaryFolder = TemporaryFolder.builder().assureDeletion().build()

    private fun TestScope.createDataSource() = BreezePreferencesDataSource(
        DataStoreFactory.create(
            serializer = UserPreferencesSerializer(),
            scope = backgroundScope,
        ) { tmpFolder.newFile("user_preferences_test.json") },
    )

    @Test
    fun `defaults are emitted for a fresh install`() = runTest {
        val dataSource = createDataSource()

        dataSource.userData.test {
            assertEquals(
                UserData(
                    temperatureUnit = TemperatureUnit.CELSIUS,
                    windSpeedUnit = WindSpeedUnit.KMH,
                    themeConfig = ThemeConfig.FOLLOW_SYSTEM,
                    useDynamicColor = true,
                    selectedCityId = null,
                ),
                awaitItem(),
            )
        }
    }

    @Test
    fun `updates are persisted and emitted`() = runTest {
        val dataSource = createDataSource()

        dataSource.userData.test {
            awaitItem()
            dataSource.setTemperatureUnit(TemperatureUnit.FAHRENHEIT)
            assertEquals(TemperatureUnit.FAHRENHEIT, awaitItem().temperatureUnit)
            dataSource.setThemeConfig(ThemeConfig.DARK)
            assertEquals(ThemeConfig.DARK, awaitItem().themeConfig)
            dataSource.setSelectedCityId(42)
            assertEquals(42, awaitItem().selectedCityId)
        }
    }

    @Test
    fun `empty file reads as defaults`() = runTest {
        assertEquals(UserPreferences(), UserPreferencesSerializer().readFrom(ByteArray(0).inputStream()))
    }

    @Test
    fun `unknown keys in stored json are ignored`() = runTest {
        val stored = """{"temperatureUnit":"fahrenheit","someFutureField":1}"""

        val prefs = UserPreferencesSerializer().readFrom(stored.byteInputStream())

        assertEquals(TemperatureUnitPref.FAHRENHEIT, prefs.temperatureUnit)
        assertEquals(WindSpeedUnitPref.KMH, prefs.windSpeedUnit)
    }
}
