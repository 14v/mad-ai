package com.example.madai.core.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.example.madai.core.model.WeatherCondition

/**
 * A subtle top-to-bottom gradient tinted by the current weather. It blends the accent into the
 * theme's surface color, so it works in light, dark and dynamic color schemes and keeps text legible.
 */
@Composable
fun weatherBackgroundBrush(condition: WeatherCondition?, isDay: Boolean): Brush {
    val surface = MaterialTheme.colorScheme.surface
    val accent = condition?.accentColor(isDay) ?: MaterialTheme.colorScheme.primary
    val top by animateColorAsState(
        targetValue = lerp(surface, accent, fraction = 0.35f),
        animationSpec = tween(durationMillis = 600),
        label = "weatherBackground",
    )
    return Brush.verticalGradient(listOf(top, surface))
}

private fun WeatherCondition.accentColor(isDay: Boolean): Color = when (this) {
    WeatherCondition.CLEAR -> if (isDay) Color(0xFF4FA3F7) else Color(0xFF283593)

    WeatherCondition.MAINLY_CLEAR, WeatherCondition.PARTLY_CLOUDY ->
        if (isDay) Color(0xFF7DB4E6) else Color(0xFF37474F)

    WeatherCondition.OVERCAST, WeatherCondition.FOG -> Color(0xFF90A4AE)

    WeatherCondition.DRIZZLE, WeatherCondition.RAIN, WeatherCondition.RAIN_SHOWERS -> Color(0xFF546E7A)

    WeatherCondition.FREEZING_DRIZZLE, WeatherCondition.FREEZING_RAIN,
    WeatherCondition.SNOW, WeatherCondition.SNOW_SHOWERS,
    -> Color(0xFF81D4FA)

    WeatherCondition.THUNDERSTORM -> Color(0xFF5E35B1)

    WeatherCondition.UNKNOWN -> Color(0xFF90A4AE)
}
