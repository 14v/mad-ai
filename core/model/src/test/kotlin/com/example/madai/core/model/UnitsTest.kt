package com.example.madai.core.model

import kotlin.test.Test
import kotlin.test.assertEquals

class UnitsTest {
    @Test
    fun `celsius converts to fahrenheit`() {
        assertEquals(32.0, Temperature(0.0).valueIn(TemperatureUnit.FAHRENHEIT))
        assertEquals(212.0, Temperature(100.0).valueIn(TemperatureUnit.FAHRENHEIT))
        assertEquals(-40.0, Temperature(-40.0).valueIn(TemperatureUnit.FAHRENHEIT))
    }

    @Test
    fun `wind speed converts between units`() {
        assertEquals(10.0, WindSpeed(36.0).valueIn(WindSpeedUnit.MS), absoluteTolerance = 1e-9)
        assertEquals(62.137, WindSpeed(100.0).valueIn(WindSpeedUnit.MPH), absoluteTolerance = 1e-3)
    }

    @Test
    fun `unknown wmo code maps to UNKNOWN`() {
        assertEquals(WeatherCondition.THUNDERSTORM, WeatherCondition.fromWmoCode(95))
        assertEquals(WeatherCondition.UNKNOWN, WeatherCondition.fromWmoCode(42))
    }
}
