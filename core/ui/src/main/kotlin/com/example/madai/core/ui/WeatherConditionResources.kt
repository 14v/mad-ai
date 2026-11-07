package com.example.madai.core.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.example.madai.core.designsystem.icon.BreezeIcons
import com.example.madai.core.model.WeatherCondition
import com.example.madai.core.model.WeatherCondition.CLEAR
import com.example.madai.core.model.WeatherCondition.DRIZZLE
import com.example.madai.core.model.WeatherCondition.FOG
import com.example.madai.core.model.WeatherCondition.FREEZING_DRIZZLE
import com.example.madai.core.model.WeatherCondition.FREEZING_RAIN
import com.example.madai.core.model.WeatherCondition.MAINLY_CLEAR
import com.example.madai.core.model.WeatherCondition.OVERCAST
import com.example.madai.core.model.WeatherCondition.PARTLY_CLOUDY
import com.example.madai.core.model.WeatherCondition.RAIN
import com.example.madai.core.model.WeatherCondition.RAIN_SHOWERS
import com.example.madai.core.model.WeatherCondition.SNOW
import com.example.madai.core.model.WeatherCondition.SNOW_SHOWERS
import com.example.madai.core.model.WeatherCondition.THUNDERSTORM
import com.example.madai.core.model.WeatherCondition.UNKNOWN

@DrawableRes
fun WeatherCondition.iconRes(isDay: Boolean = true): Int = when (this) {
    CLEAR -> if (isDay) BreezeIcons.ClearDay else BreezeIcons.ClearNight
    MAINLY_CLEAR, PARTLY_CLOUDY -> if (isDay) BreezeIcons.PartlyCloudyDay else BreezeIcons.PartlyCloudyNight
    OVERCAST, UNKNOWN -> BreezeIcons.Cloud
    FOG -> BreezeIcons.Fog
    DRIZZLE -> BreezeIcons.Drizzle
    RAIN -> BreezeIcons.Rain
    RAIN_SHOWERS -> BreezeIcons.RainHeavy
    FREEZING_DRIZZLE, FREEZING_RAIN -> BreezeIcons.FreezingRain
    SNOW, SNOW_SHOWERS -> BreezeIcons.Snow
    THUNDERSTORM -> BreezeIcons.Thunderstorm
}

@StringRes
fun WeatherCondition.labelRes(): Int = when (this) {
    CLEAR -> R.string.core_ui_condition_clear
    MAINLY_CLEAR -> R.string.core_ui_condition_mainly_clear
    PARTLY_CLOUDY -> R.string.core_ui_condition_partly_cloudy
    OVERCAST -> R.string.core_ui_condition_overcast
    FOG -> R.string.core_ui_condition_fog
    DRIZZLE -> R.string.core_ui_condition_drizzle
    FREEZING_DRIZZLE -> R.string.core_ui_condition_freezing_drizzle
    RAIN -> R.string.core_ui_condition_rain
    FREEZING_RAIN -> R.string.core_ui_condition_freezing_rain
    SNOW -> R.string.core_ui_condition_snow
    RAIN_SHOWERS -> R.string.core_ui_condition_rain_showers
    SNOW_SHOWERS -> R.string.core_ui_condition_snow_showers
    THUNDERSTORM -> R.string.core_ui_condition_thunderstorm
    UNKNOWN -> R.string.core_ui_condition_unknown
}
