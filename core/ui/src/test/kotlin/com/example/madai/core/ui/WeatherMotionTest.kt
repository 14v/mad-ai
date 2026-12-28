package com.example.madai.core.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.example.madai.core.model.WeatherCondition
import com.example.madai.core.model.WindSpeed
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class WeatherMotionTest {
    @Test
    fun clouds_moveFasterInStrongerWind_upToALimit() {
        val west = 270
        assertTrue(cloudVelocity(WindSpeed(0.0), west) > 0f)
        assertTrue(cloudVelocity(WindSpeed(40.0), west) > cloudVelocity(WindSpeed(10.0), west))
        assertEquals(cloudVelocity(WindSpeed(100.0), west), cloudVelocity(WindSpeed(200.0), west))
    }

    @Test
    fun clouds_moveWithTheWind() {
        assertTrue(cloudVelocity(WindSpeed(20.0), directionDegrees = 270) > 0f)
        assertTrue(cloudVelocity(WindSpeed(20.0), directionDegrees = 90) < 0f)
    }

    @Test
    fun lightning_flashesAtMostTwicePerSecond() {
        val lit = (0L until 12_000L).map { lightningIntensity(it) > 0f }
        val starts = lit.indices.filter { lit[it] && !lit.getOrElse(it - 1) { false } }

        assertEquals(6, starts.size)
        starts.forEach { start -> assertTrue(starts.count { it in start until start + 1_000 } <= 2) }
    }

    @Test
    fun stars_sparkleRarely_andOnlyAFewAtOnce() {
        val seeds = List(40) { it / 40f }
        for (seed in seeds) {
            val brightness = (0L until 40_000L step 10).map { starSparkle(it, seed) }
            assertTrue(brightness.max() > 0.99f, "Star $seed never sparkles")
            assertTrue(brightness.count { it > 0f } < brightness.size / 5, "Star $seed sparkles too often")
        }
        for (time in 0L until 60_000L step 50) {
            assertTrue(seeds.count { starSparkle(time, it) > 0f } <= seeds.size / 4, "Too many stars at $time ms")
        }
    }

    @Test
    fun stars_fadeInAndOutSmoothly() {
        for (seed in listOf(0f, 0.3f, 0.9f)) {
            val brightness = (0L until 10_000L step 16).map { starFade(it, seed) }
            assertTrue(brightness.min() < 0.01f && brightness.max() > 0.99f)
            brightness.zipWithNext { a, b -> assertTrue(abs(a - b) < 0.02f) }
        }
    }

    @Test
    fun text_isLegibleOnEverySky() {
        for (condition in WeatherCondition.entries) {
            for (isDay in listOf(true, false)) {
                // onSurface of the brand light and dark color schemes.
                assertLegible(Color(0xFF191C20), condition.skyColor(isDay, darkTheme = false), condition)
                assertLegible(Color(0xFFE1E2E8), condition.skyColor(isDay, darkTheme = true), condition)
            }
        }
    }

    private fun assertLegible(text: Color, sky: Color, condition: WeatherCondition) {
        val (dark, light) = listOf(text.luminance(), sky.luminance()).sorted()
        val contrast = (light + 0.05f) / (dark + 0.05f)
        assertTrue(contrast >= 4.5f, "$condition: contrast is $contrast")
    }
}
