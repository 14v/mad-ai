package com.example.madai.feature.forecast.detail

import android.text.format.DateFormat
import android.text.format.DateUtils
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.toJavaLocalDate
import kotlinx.datetime.toJavaLocalDateTime

/** Respects the device's 12/24-hour setting and locale. */
@Composable
@ReadOnlyComposable
internal fun formatHour(time: LocalDateTime): String {
    val is24Hour = DateFormat.is24HourFormat(LocalContext.current)
    val locale = LocalConfiguration.current.locales[0]
    val pattern = if (is24Hour) "HH:mm" else "h a"
    return DateTimeFormatter.ofPattern(pattern, locale).format(time.toJavaLocalDateTime())
}

@Composable
@ReadOnlyComposable
internal fun formatShortDayOfWeek(date: LocalDate): String =
    date.toJavaLocalDate().dayOfWeek.getDisplayName(TextStyle.SHORT, LocalConfiguration.current.locales[0])

/** "5 minutes ago", localized by the platform. */
internal fun formatRelativeTime(instant: Instant, nowMillis: Long = System.currentTimeMillis()): String =
    DateUtils.getRelativeTimeSpanString(
        instant.toEpochMilliseconds(),
        nowMillis,
        DateUtils.MINUTE_IN_MILLIS,
    ).toString()
