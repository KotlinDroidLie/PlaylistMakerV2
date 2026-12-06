package com.practicum.playlistmaker.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.practicum.playlistmaker.R

val YsDisplayFamily = FontFamily(
    Font(R.font.ys_display_regular, FontWeight.Normal),
    Font(R.font.ys_display_medium, FontWeight.Medium),
    Font(R.font.ys_display_bold, FontWeight.Bold)
)

@Immutable
data class AppTypography(
    val bold24: TextStyle = TextStyle(
        fontFamily = YsDisplayFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp
    ),
    val medium22: TextStyle = TextStyle(
        fontFamily = YsDisplayFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 22.sp
    ),
    val medium19: TextStyle = TextStyle(
        fontFamily = YsDisplayFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 19.sp
    ),
    val medium16: TextStyle = TextStyle(
        fontFamily = YsDisplayFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp
    ),
    val medium14: TextStyle = TextStyle(
        fontFamily = YsDisplayFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp
    ),
    val regular18: TextStyle = TextStyle(
        fontFamily = YsDisplayFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 18.sp
    ),
    val regular16: TextStyle = TextStyle(
        fontFamily = YsDisplayFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp
    ),
    val regular13: TextStyle = TextStyle(
        fontFamily = YsDisplayFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp
    ),
    val regular12: TextStyle = TextStyle(
        fontFamily = YsDisplayFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp
    ),
    val regular11: TextStyle = TextStyle(
        fontFamily = YsDisplayFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 11.sp
    )
)

val MaterialTypography = Typography(
    headlineMedium = AppTypography().bold24,
    titleLarge = AppTypography().medium22,
    titleMedium = AppTypography().medium19,
    bodyLarge = AppTypography().regular16,
    bodyMedium = AppTypography().regular13,
    bodySmall = AppTypography().regular11,
    labelLarge = AppTypography().medium14,
    labelMedium = AppTypography().regular12
)

val LocalAppTypography = staticCompositionLocalOf { AppTypography() }