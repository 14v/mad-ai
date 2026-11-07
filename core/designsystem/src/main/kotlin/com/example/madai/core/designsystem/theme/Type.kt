package com.example.madai.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val Default = Typography()

/** M3 type scale; the display styles are lighter so large temperature numbers look airy. */
internal val BreezeTypography = Typography(
    displayLarge = Default.displayLarge.copy(fontWeight = FontWeight.Light, fontSize = 96.sp, lineHeight = 104.sp),
    displayMedium = Default.displayMedium.copy(fontWeight = FontWeight.Light),
    displaySmall = Default.displaySmall.copy(fontWeight = FontWeight.Normal),
    titleLarge = Default.titleLarge.copy(fontWeight = FontWeight.Medium),
)
