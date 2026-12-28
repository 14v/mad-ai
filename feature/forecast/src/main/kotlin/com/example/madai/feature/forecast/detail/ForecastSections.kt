package com.example.madai.feature.forecast.detail

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.madai.core.designsystem.icon.BreezeIcons
import com.example.madai.core.model.City
import com.example.madai.core.model.CurrentWeather
import com.example.madai.core.model.DailyWeather
import com.example.madai.core.model.HourlyWeather
import com.example.madai.core.model.TemperatureUnit
import com.example.madai.core.model.WindSpeedUnit
import com.example.madai.core.ui.AnimatedWeatherIcon
import com.example.madai.core.ui.format
import com.example.madai.core.ui.iconRes
import com.example.madai.core.ui.labelRes
import com.example.madai.feature.forecast.R
import kotlin.math.roundToInt
import kotlin.time.Instant

@Composable
internal fun CurrentConditions(
    city: City,
    current: CurrentWeather,
    today: DailyWeather?,
    fetchedAt: Instant,
    now: Instant,
    unit: TemperatureUnit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = city.name,
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.semantics { heading() },
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            AnimatedWeatherIcon(
                condition = current.condition,
                isDay = current.isDay,
                windSpeed = current.windSpeed,
                modifier = Modifier.size(72.dp),
            )
            Text(text = current.temperature.format(unit), style = MaterialTheme.typography.displayLarge)
        }
        Text(text = stringResource(current.condition.labelRes()), style = MaterialTheme.typography.titleLarge)
        Text(
            text = listOfNotNull(
                stringResource(R.string.feature_forecast_feels_like, current.apparentTemperature.format(unit)),
                today?.let {
                    stringResource(
                        R.string.feature_forecast_high_low,
                        it.temperatureMax.format(unit),
                        it.temperatureMin.format(unit),
                    )
                },
            ).joinToString("  ·  "),
            style = MaterialTheme.typography.bodyLarge,
        )
        Text(
            text = stringResource(R.string.feature_forecast_updated, formatRelativeTime(fetchedAt, now)),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

@Composable
internal fun SectionCard(title: String, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.85f),
        ),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 8.dp)
                .semantics { heading() },
        )
        content()
    }
}

@Composable
internal fun HourlyForecast(hours: List<HourlyWeather>, unit: TemperatureUnit, modifier: Modifier = Modifier) {
    SectionCard(stringResource(R.string.feature_forecast_hourly_title), modifier) {
        LazyRow(
            contentPadding = PaddingValues(start = 8.dp, end = 8.dp, bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            itemsIndexed(hours, key = { _, hour -> hour.time.toString() }) { index, hour ->
                HourItem(hour, unit, isNow = index == 0)
            }
        }
    }
}

@Composable
private fun HourItem(hour: HourlyWeather, unit: TemperatureUnit, isNow: Boolean) {
    val time = if (isNow) stringResource(R.string.feature_forecast_now) else formatHour(hour.time)
    val condition = stringResource(hour.condition.labelRes())
    val temperature = hour.temperature.format(unit)
    Column(
        modifier = Modifier
            .width(64.dp)
            // Read as one sentence by TalkBack instead of four separate nodes.
            .clearAndSetSemantics { contentDescription = "$time, $condition, $temperature" },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(time, style = MaterialTheme.typography.labelMedium)
        Icon(
            painter = painterResource(hour.condition.iconRes(hour.isDay)),
            contentDescription = null,
            modifier = Modifier.size(28.dp),
            tint = Color.Unspecified,
        )
        Text(temperature, style = MaterialTheme.typography.titleMedium)
        Text(
            text = hour.precipitationProbability?.takeIf { it > 0 }?.let { "$it%" } ?: "",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

@Composable
internal fun DailyForecast(days: List<DailyWeather>, unit: TemperatureUnit, modifier: Modifier = Modifier) {
    // A shared scale across all days makes the range bars comparable at a glance.
    val weekMin = days.minOf { it.temperatureMin.celsius }
    val weekMax = days.maxOf { it.temperatureMax.celsius }
    SectionCard(stringResource(R.string.feature_forecast_daily_title, days.size), modifier) {
        Column(Modifier.padding(bottom = 8.dp)) {
            days.forEachIndexed { index, day ->
                if (index > 0) HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                DayRow(day, unit, isToday = index == 0, weekMin = weekMin, weekMax = weekMax)
            }
        }
    }
}

@Composable
private fun DayRow(day: DailyWeather, unit: TemperatureUnit, isToday: Boolean, weekMin: Double, weekMax: Double) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = if (isToday) stringResource(R.string.feature_forecast_today) else formatShortDayOfWeek(day.date),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.width(56.dp),
        )
        Icon(
            painterResource(day.condition.iconRes()),
            contentDescription = stringResource(day.condition.labelRes()),
            modifier = Modifier.size(24.dp),
            tint = Color.Unspecified,
        )
        Text(
            text = day.precipitationProbabilityMax?.takeIf { it > 0 }?.let { "$it%" } ?: "",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.width(36.dp),
        )
        Text(
            day.temperatureMin.format(unit),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.End,
            modifier = Modifier.width(40.dp),
        )
        TemperatureRangeBar(
            min = day.temperatureMin.celsius,
            max = day.temperatureMax.celsius,
            scaleMin = weekMin,
            scaleMax = weekMax,
            modifier = Modifier.weight(1f),
        )
        Text(
            day.temperatureMax.format(unit),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.width(40.dp),
        )
    }
}

@Composable
private fun TemperatureRangeBar(
    min: Double,
    max: Double,
    scaleMin: Double,
    scaleMax: Double,
    modifier: Modifier = Modifier,
) {
    val track = MaterialTheme.colorScheme.surfaceVariant
    val gradient = listOf(MaterialTheme.colorScheme.tertiary, MaterialTheme.colorScheme.primary)
    Canvas(modifier.height(6.dp)) {
        val span = (scaleMax - scaleMin).takeIf { it > 0 } ?: 1.0
        val start = ((min - scaleMin) / span).toFloat() * size.width
        val end = ((max - scaleMin) / span).toFloat() * size.width
        val radius = CornerRadius(size.height / 2)
        drawRoundRect(color = track, cornerRadius = radius)
        drawRoundRect(
            brush = Brush.horizontalGradient(gradient, startX = start, endX = end),
            topLeft = Offset(start, 0f),
            size = Size((end - start).coerceAtLeast(size.height), size.height),
            cornerRadius = radius,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun WeatherDetails(
    current: CurrentWeather,
    today: DailyWeather?,
    temperatureUnit: TemperatureUnit,
    windSpeedUnit: WindSpeedUnit,
    modifier: Modifier = Modifier,
) {
    SectionCard(stringResource(R.string.feature_forecast_details_title), modifier) {
        // Wraps into 2 columns on phones and more on wide panes.
        FlowRow(
            modifier = Modifier.padding(start = 8.dp, end = 8.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val tile = Modifier
                .widthIn(min = 140.dp)
                .weight(1f)
            DetailTile(
                BreezeIcons.Thermostat,
                stringResource(R.string.feature_forecast_detail_feels_like),
                current.apparentTemperature.format(temperatureUnit),
                tile,
            )
            DetailTile(
                BreezeIcons.Humidity,
                stringResource(R.string.feature_forecast_detail_humidity),
                "${current.relativeHumidity}%",
                tile,
            )
            DetailTile(
                icon = BreezeIcons.WindDirection,
                label = stringResource(R.string.feature_forecast_detail_wind),
                value = current.windSpeed.format(windSpeedUnit),
                modifier = tile,
                // Meteorological direction is where the wind comes FROM; the arrow shows where it blows.
                iconRotation = (current.windDirectionDegrees + 180) % 360f,
                iconDescription = pluralStringResource(
                    R.plurals.feature_forecast_wind_from,
                    current.windDirectionDegrees,
                    current.windDirectionDegrees,
                ),
            )
            DetailTile(
                BreezeIcons.Pressure,
                stringResource(R.string.feature_forecast_detail_pressure),
                stringResource(R.string.feature_forecast_pressure_value, current.pressureHpa.roundToInt()),
                tile,
            )
            today?.uvIndexMax?.let { uv ->
                DetailTile(
                    BreezeIcons.UvIndex,
                    stringResource(R.string.feature_forecast_detail_uv),
                    uv.roundToInt().toString(),
                    tile,
                )
            }
            val sunrise = today?.sunrise
            val sunset = today?.sunset
            if (sunrise != null && sunset != null) {
                DetailTile(
                    BreezeIcons.Sunrise,
                    stringResource(R.string.feature_forecast_detail_sun),
                    "${formatHour(sunrise)} / ${formatHour(sunset)}",
                    tile,
                )
            }
        }
    }
}

@Composable
private fun DetailTile(
    @DrawableRes icon: Int,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    iconRotation: Float = 0f,
    iconDescription: String? = null,
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(
                    painterResource(icon),
                    contentDescription = iconDescription,
                    modifier = Modifier
                        .size(18.dp)
                        .rotate(iconRotation),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(value, style = MaterialTheme.typography.titleLarge)
        }
    }
}
