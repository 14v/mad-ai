package com.example.madai.core.ui

import com.example.madai.core.model.WeatherCondition
import com.example.madai.core.model.WindSpeed
import kotlin.math.PI
import kotlin.math.pow
import kotlin.math.sin

internal const val SUN_CYCLE_MILLIS = 8_000
internal const val SUN_SHINE_MILLIS = 6_000

private const val STAR_MIN_CYCLE_MILLIS = 20_000
private const val STAR_CYCLE_SPREAD_MILLIS = 20_000
private const val STAR_SPARKLE_MILLIS = 1_800f
private const val STAR_MIN_FADE_MILLIS = 4_000f
private const val STAR_FADE_SPREAD_MILLIS = 4_000f

private const val LIGHTNING_CYCLE_MILLIS = 4_000L
private const val LIGHTNING_START_MILLIS = 2_500L
private const val LIGHTNING_FLASH_MILLIS = 120L
private const val LIGHTNING_GAP_MILLIS = 100L

internal enum class Precipitation { NONE, DRIZZLE, RAIN, SNOW }

internal val WeatherCondition.precipitation: Precipitation
    get() = when (this) {
        WeatherCondition.DRIZZLE, WeatherCondition.FREEZING_DRIZZLE -> Precipitation.DRIZZLE

        WeatherCondition.RAIN, WeatherCondition.FREEZING_RAIN,
        WeatherCondition.RAIN_SHOWERS, WeatherCondition.THUNDERSTORM,
        -> Precipitation.RAIN

        WeatherCondition.SNOW, WeatherCondition.SNOW_SHOWERS -> Precipitation.SNOW

        else -> Precipitation.NONE
    }

internal val WeatherCondition.cloudCount: Int
    get() = when (this) {
        WeatherCondition.CLEAR, WeatherCondition.UNKNOWN -> 0
        WeatherCondition.MAINLY_CLEAR -> 2
        WeatherCondition.PARTLY_CLOUDY -> 3
        else -> 5
    }

/** Whether the sun or the moon and stars are visible. */
internal val WeatherCondition.hasClearSky: Boolean
    get() = this == WeatherCondition.CLEAR ||
        this == WeatherCondition.MAINLY_CLEAR ||
        this == WeatherCondition.PARTLY_CLOUDY

/**
 * Horizontal cloud velocity in dp per second; negative moves left. Clouds always drift a little,
 * and a storm is capped so the background never distracts from the forecast.
 *
 * @param directionDegrees where the wind comes from: a west wind (270) moves clouds to the right.
 */
internal fun cloudVelocity(wind: WindSpeed, directionDegrees: Int): Float {
    val speed = (4 + wind.kmh * 0.8).coerceIn(4.0, 60.0).toFloat()
    val blowsLeft = sin(directionDegrees * PI / 180) > 0
    return if (blowsLeft) -speed else speed
}

/**
 * Glint of a star from 0 (at rest) to 1. Rare: each star glints once in 20 to 40 seconds, in its own
 * rhythm, so only a few of them do at any moment.
 *
 * @param seed from 0 to 1, different for every star.
 */
internal fun starSparkle(timeMillis: Long, seed: Float): Float {
    val cycle = STAR_MIN_CYCLE_MILLIS + (seed * STAR_CYCLE_SPREAD_MILLIS).toLong()
    // Any large factor works: it only scatters the starting points.
    val time = (timeMillis + (seed * 97_000).toLong()) % cycle
    if (time >= STAR_SPARKLE_MILLIS) return 0f
    // Squared, so the glint swells and fades softly instead of popping.
    return sin(time / STAR_SPARKLE_MILLIS * PI).pow(2).toFloat()
}

/** Slow, continuous fading of a star between 0 and 1; see [starSparkle] for [seed]. */
internal fun starFade(timeMillis: Long, seed: Float): Float {
    val period = STAR_MIN_FADE_MILLIS + seed * STAR_FADE_SPREAD_MILLIS
    // As above, the factor only scatters the starting points.
    val turns = timeMillis % (period * 1_000).toLong() / period + seed * 97
    return (0.5 + 0.5 * sin(turns * 2 * PI)).toFloat()
}

/** Lightning brightness from 0 to 1: a double flash every four seconds, well below 3 flashes per second. */
internal fun lightningIntensity(timeMillis: Long): Float {
    val time = timeMillis % LIGHTNING_CYCLE_MILLIS - LIGHTNING_START_MILLIS
    val second = LIGHTNING_FLASH_MILLIS + LIGHTNING_GAP_MILLIS
    return maxOf(flash(time), flash(time - second))
}

private fun flash(time: Long): Float =
    if (time in 0 until LIGHTNING_FLASH_MILLIS) 1f - time.toFloat() / LIGHTNING_FLASH_MILLIS else 0f
