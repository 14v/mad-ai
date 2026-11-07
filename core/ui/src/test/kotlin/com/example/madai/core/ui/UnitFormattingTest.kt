package com.example.madai.core.ui

import com.example.madai.core.model.Temperature
import com.example.madai.core.model.TemperatureUnit
import com.example.madai.core.model.WindSpeed
import com.example.madai.core.model.WindSpeedUnit
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class UnitFormattingTest {
    @Test
    fun `temperature is rounded in the requested unit`() {
        assertEquals("4°", Temperature(3.5).format(TemperatureUnit.CELSIUS))
        assertEquals("-3°", Temperature(-2.6).format(TemperatureUnit.CELSIUS))
        assertEquals("38°", Temperature(3.5).format(TemperatureUnit.FAHRENHEIT))
    }

    @Test
    fun `wind speed includes the unit label`() {
        assertEquals("10 m/s", WindSpeed(36.0).format(WindSpeedUnit.MS))
        assertEquals("8 km/h", WindSpeed(7.9).format(WindSpeedUnit.KMH))
    }

    @Test
    fun `country code becomes a flag emoji`() {
        assertEquals("🇩🇪", countryFlagEmoji("DE"))
        assertEquals("🇯🇵", countryFlagEmoji("jp"))
        assertNull(countryFlagEmoji(null))
        assertNull(countryFlagEmoji("D1"))
    }
}
