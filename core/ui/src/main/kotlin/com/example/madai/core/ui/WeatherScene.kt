package com.example.madai.core.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.withInfiniteAnimationFrameMillis
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import com.example.madai.core.model.WeatherCondition
import com.example.madai.core.model.WindSpeed
import kotlin.coroutines.coroutineContext
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.flow.collectLatest

private val SunColor = Color(0xFFFFC61A)
private val SunBrightColor = Color(0xFFFFE066)

/** Pale on purpose: a saturated yellow halo turns green over a blue sky. */
private val SunHaloColor = Color(0xFFFFF3D6)
private const val SUN_RAYS = 12
private val BoltColor = Color(0xFFFFF176)

/**
 * Decorative, animated sky: a shining sun, stars, clouds drifting with the wind, rain, snow and
 * lightning. Draw it over [weatherBackgroundBrush] and behind the content.
 *
 * Animation values are read only while drawing, so frames don't recompose anything. Everything
 * stands still when the user has turned animations off in the system settings.
 */
@Composable
fun WeatherScene(
    condition: WeatherCondition,
    isDay: Boolean,
    windSpeed: WindSpeed,
    windDirectionDegrees: Int,
    modifier: Modifier = Modifier,
) {
    val darkTheme = MaterialTheme.colorScheme.surface.isDark()
    val velocity = cloudVelocity(windSpeed, windDirectionDegrees)
    val clouds = remember(condition) { randomParticles(condition.cloudCount) }
    val stars = remember { randomParticles(count = 40) }
    val drops = remember(condition) {
        randomParticles(
            when (condition.precipitation) {
                Precipitation.NONE -> 0
                Precipitation.DRIZZLE -> 35
                Precipitation.RAIN -> 80
                Precipitation.SNOW -> 50
            },
        )
    }

    // Clouds and the sun's halo reach past the edges; keep them out of neighboring panes and screens.
    Box(modifier.fillMaxSize().clipToBounds()) {
        if (condition.hasClearSky && isDay) {
            val shine = rememberSunShine()
            val statusBars = WindowInsets.statusBars
            Canvas(Modifier.fillMaxSize()) { drawSun(shine.value, darkTheme, topInset = statusBars.getTop(this)) }
        }
        // A clear day has nothing but the sun, so it doesn't need to draw every frame.
        if (condition != WeatherCondition.CLEAR || !isDay) {
            val clock = rememberSceneClock(velocity)
            Canvas(Modifier.fillMaxSize()) {
                if (condition.hasClearSky && !isDay) drawStars(stars, clock.timeMillis, darkTheme)
                drawClouds(clouds, clock.cloudDrift.dp.toPx(), cloudColor(condition, darkTheme))
                when (condition.precipitation) {
                    Precipitation.NONE -> Unit
                    Precipitation.SNOW -> drawSnow(drops, clock.timeMillis, darkTheme)
                    else -> drawRain(drops, clock.timeMillis, slant = velocity / 200f, darkTheme)
                }
                if (condition == WeatherCondition.THUNDERSTORM) drawLightning(lightningIntensity(clock.timeMillis))
            }
        }
    }
}

/** 0 at rest; every [SUN_CYCLE_MILLIS] it swells to 1 and back within [SUN_SHINE_MILLIS]. */
@Composable
private fun rememberSunShine(): State<Float> = rememberInfiniteTransition(label = "sun").animateFloat(
    initialValue = 0f,
    targetValue = 0f,
    animationSpec = infiniteRepeatable(
        keyframes {
            durationMillis = SUN_CYCLE_MILLIS
            0f at SUN_CYCLE_MILLIS - SUN_SHINE_MILLIS using FastOutSlowInEasing
            1f at SUN_CYCLE_MILLIS - SUN_SHINE_MILLIS / 2 using FastOutSlowInEasing
        },
    ),
    label = "shine",
)

@Stable
private class SceneClock {
    var timeMillis by mutableLongStateOf(0L)

    /** In dp. Accumulated rather than derived from time, so clouds don't jump when the wind changes. */
    var cloudDrift by mutableFloatStateOf(0f)
}

@Composable
private fun rememberSceneClock(cloudVelocity: Float): SceneClock {
    val clock = remember { SceneClock() }
    val currentVelocity by rememberUpdatedState(cloudVelocity)
    LaunchedEffect(clock) {
        val motionScale = coroutineContext[MotionDurationScale]
        // Observed, because the user can turn animations on or off while the screen is open.
        snapshotFlow { motionScale?.scaleFactor != 0f }.collectLatest { animationsEnabled ->
            if (!animationsEnabled) return@collectLatest
            var last = withInfiniteAnimationFrameMillis { it }
            while (true) {
                withInfiniteAnimationFrameMillis { now ->
                    // Capped so nothing leaps after the app returns from the background.
                    val elapsed = (now - last).coerceAtMost(100)
                    last = now
                    clock.timeMillis += elapsed
                    clock.cloudDrift += currentVelocity * elapsed / 1_000f
                }
            }
        }
    }
    return clock
}

/** Position as a fraction of the available space; [size] varies scale and speed. */
private class Particle(val x: Float, val y: Float, val size: Float)

/** Seeded, so a scene looks the same every time and screenshots are stable. */
private fun randomParticles(count: Int): List<Particle> {
    val random = Random(seed = 7)
    return List(count) { index ->
        // Spread evenly across the width, with some jitter.
        Particle((index + random.nextFloat()) / count, random.nextFloat(), random.nextFloat())
    }
}

private fun cloudColor(condition: WeatherCondition, darkTheme: Boolean): Color = when {
    darkTheme -> Color.White.copy(alpha = 0.10f)
    condition.precipitation == Precipitation.NONE -> Color.White.copy(alpha = 0.55f)
    else -> Color.White.copy(alpha = 0.35f)
}

private fun DrawScope.drawSun(shine: Float, darkTheme: Boolean, topInset: Int) {
    val discRadius = 24.dp.toPx()
    val rayStart = discRadius + 6.dp.toPx()
    val rayEnd = rayStart + 8.dp.toPx()
    // Clear of the screen edge and the status bar, and small enough not to reach the city name.
    val center = Offset(
        x = size.width - 24.dp.toPx() - rayEnd,
        y = topInset + 12.dp.toPx() + rayEnd,
    )
    val radius = 200.dp.toPx()
    val alpha = (if (darkTheme) 0.3f else 0.55f) + 0.4f * shine
    drawCircle(
        brush = Brush.radialGradient(
            0f to SunHaloColor.copy(alpha = alpha),
            1f to SunHaloColor.copy(alpha = 0f),
            center = center,
            radius = radius,
        ),
        radius = radius,
        center = center,
    )
    // Only the brightness changes; the disc and rays keep their size.
    val color = lerp(SunColor, SunBrightColor, shine)
    drawCircle(color, radius = discRadius, center = center)
    repeat(SUN_RAYS) { index ->
        rotate(degrees = index * 360f / SUN_RAYS, pivot = center) {
            drawLine(
                color = color,
                start = center + Offset(rayStart, 0f),
                end = center + Offset(rayEnd, 0f),
                strokeWidth = 4.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
    }
}

private fun DrawScope.drawStars(stars: List<Particle>, timeMillis: Long, darkTheme: Boolean) {
    val maxAlpha = if (darkTheme) 0.75f else 0.95f
    stars.forEach { star ->
        val sparkle = starSparkle(timeMillis, seed = star.y)
        val fadedAlpha = maxAlpha * (0.15f + 0.85f * starFade(timeMillis, seed = star.y))
        val center = Offset(star.x * size.width, star.y * size.height * 0.45f)
        val radius = (0.8f + star.size * 1.2f).dp.toPx() * (1f + 0.2f * sparkle)
        drawCircle(Color.White, radius, center, alpha = fadedAlpha + (1f - fadedAlpha) * sparkle)
        if (sparkle > 0f) {
            // A four-point flare.
            val flare = (3f + star.size * 4f).dp.toPx() * sparkle
            val stroke = 1.dp.toPx()
            drawLine(
                color = Color.White,
                start = center - Offset(flare, 0f),
                end = center + Offset(flare, 0f),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
                alpha = 0.7f * sparkle,
            )
            drawLine(
                color = Color.White,
                start = center - Offset(0f, flare),
                end = center + Offset(0f, flare),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
                alpha = 0.7f * sparkle,
            )
        }
    }
}

/** One cloud, 100 x 50 units. A single outline, so translucent parts don't overlap visibly. */
private val CloudPath: Path by lazy {
    fun circle(x: Float, y: Float, radius: Float) = Path().apply { addOval(Rect(Offset(x, y), radius)) }
    val base = Path().apply { addRoundRect(RoundRect(0f, 26f, 100f, 50f, 12f, 12f)) }
    listOf(circle(32f, 26f, 18f), circle(58f, 22f, 22f), circle(80f, 32f, 14f))
        .fold(base) { cloud, puff -> Path.combine(PathOperation.Union, cloud, puff) }
}

private fun DrawScope.drawClouds(clouds: List<Particle>, drift: Float, color: Color) {
    clouds.forEach { cloud ->
        val scale = (1.1f + cloud.size * 1.1f).dp.toPx()
        val width = 100f * scale
        // Larger clouds look closer, so they move faster. They leave on one side and return on the other.
        val x = (cloud.x * (size.width + width) + drift * (0.7f + 0.6f * cloud.size)).mod(size.width + width) - width
        val y = 24.dp.toPx() + cloud.y * size.height * 0.28f
        withTransform({
            translate(x, y)
            scale(scale, scale, pivot = Offset.Zero)
        }) {
            drawPath(CloudPath, color)
        }
    }
}

private fun DrawScope.drawRain(drops: List<Particle>, timeMillis: Long, slant: Float, darkTheme: Boolean) {
    val color = if (darkTheme) Color(0xFF81D4FA) else Color(0xFF1976D2)
    drops.forEach { drop ->
        val length = (10f + drop.size * 10f).dp.toPx()
        val speed = (380f + drop.size * 220f).dp.toPx()
        val travel = size.height + length
        val y = (drop.y * travel + timeMillis / 1_000f * speed).mod(travel) - length
        val x = (drop.x * size.width + y * slant).mod(size.width)
        drawLine(
            color = color,
            start = Offset(x, y),
            end = Offset(x + length * slant, y + length),
            strokeWidth = 1.5.dp.toPx(),
            cap = StrokeCap.Round,
            alpha = 0.25f + 0.25f * drop.size,
        )
    }
}

private fun DrawScope.drawSnow(flakes: List<Particle>, timeMillis: Long, darkTheme: Boolean) {
    val seconds = timeMillis / 1_000f
    flakes.forEach { flake ->
        val y = (flake.y * size.height + seconds * (25f + flake.size * 35f).dp.toPx()).mod(size.height)
        val sway = sin(seconds + flake.y * 2 * PI.toFloat()) * 10.dp.toPx()
        drawCircle(
            color = Color.White,
            radius = (1.5f + flake.size * 2f).dp.toPx(),
            center = Offset(flake.x * size.width + sway, y),
            alpha = if (darkTheme) 0.6f else 0.95f,
        )
    }
}

private fun DrawScope.drawLightning(intensity: Float) {
    if (intensity == 0f) return
    drawRect(Color.White, alpha = 0.3f * intensity)
    val unit = 1.dp.toPx()
    val bolt = Path().apply {
        moveTo(18f, 0f)
        lineTo(0f, 52f)
        lineTo(16f, 52f)
        lineTo(6f, 100f)
        lineTo(38f, 38f)
        lineTo(21f, 38f)
        lineTo(34f, 0f)
        close()
    }
    withTransform({
        translate(size.width * 0.78f, 60 * unit)
        scale(unit * 1.4f, unit * 1.4f, pivot = Offset.Zero)
    }) {
        drawPath(bolt, BoltColor, alpha = intensity)
    }
}
