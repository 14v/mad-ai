package com.example.madai.core.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import com.example.madai.core.model.WeatherCondition

/**
 * A bright top-to-bottom gradient in the colors of the current weather, fading into the theme's
 * surface color. Light and dark themes use different sky colors so text stays legible on both.
 */
@Composable
fun weatherBackgroundBrush(condition: WeatherCondition?, isDay: Boolean): Brush {
    val surface = MaterialTheme.colorScheme.surface
    val sky by animateColorAsState(
        targetValue = condition?.skyColor(isDay, darkTheme = surface.isDark())
            ?: lerp(surface, MaterialTheme.colorScheme.primary, fraction = 0.35f),
        animationSpec = tween(durationMillis = 600),
        label = "weatherBackground",
    )
    return Brush.verticalGradient(listOf(sky, surface))
}

/** Follows the theme in use, which can differ from the system's dark mode setting. */
internal fun Color.isDark(): Boolean = luminance() < 0.5f

internal fun WeatherCondition.skyColor(isDay: Boolean, darkTheme: Boolean): Color = when (this) {
    WeatherCondition.CLEAR -> when {
        isDay -> if (darkTheme) Color(0xFF01649E) else Color(0xFF5CC8FF)
        else -> if (darkTheme) Color(0xFF283593) else Color(0xFF9FA8F0)
    }

    WeatherCondition.MAINLY_CLEAR, WeatherCondition.PARTLY_CLOUDY -> when {
        isDay -> if (darkTheme) Color(0xFF1F6A9A) else Color(0xFF82CFFA)
        else -> if (darkTheme) Color(0xFF303F7A) else Color(0xFFABB4E8)
    }

    WeatherCondition.OVERCAST, WeatherCondition.FOG, WeatherCondition.UNKNOWN ->
        if (darkTheme) Color(0xFF455A68) else Color(0xFFB3C5D3)

    WeatherCondition.DRIZZLE, WeatherCondition.RAIN, WeatherCondition.RAIN_SHOWERS ->
        if (darkTheme) Color(0xFF01579B) else Color(0xFF6DB9EE)

    WeatherCondition.FREEZING_DRIZZLE, WeatherCondition.FREEZING_RAIN,
    WeatherCondition.SNOW, WeatherCondition.SNOW_SHOWERS,
    -> if (darkTheme) Color(0xFF00688B) else Color(0xFFA5E3F7)

    WeatherCondition.THUNDERSTORM -> if (darkTheme) Color(0xFF4527A0) else Color(0xFFB39DDB)
}
