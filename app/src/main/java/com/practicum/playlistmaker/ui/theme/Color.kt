package com.practicum.playlistmaker.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

val YpBlack = Color(0xFF1A1B22)
val YpWhite = Color(0xFFFFFFFF)
val YpBlue = Color(0xFF3772E7)
val YpGray = Color(0xFFAEAFB4)
val YpLightGray = Color(0xFFE6E8EB)


@Immutable
data class AppColor(
    val background: Color,
    val onBackground: Color,
    val primaryButtonBackground: Color,
    val primaryButtonText: Color,
    val secondaryText: Color,
    val iconTint: Color,
    val searchBarBackground: Color,
    val searchBarText: Color,
    val searchBarHintAndIcon: Color,
    val accentBlue: Color,
    val divider: Color
)


val LightColorScheme = lightColorScheme(
    primary = YpBlack,
    onPrimary = YpWhite,
    secondary = YpBlue,
    onSecondary = YpWhite,
    background = YpWhite,
    onBackground = YpBlack,
    surface = YpWhite,
    onSurface = YpBlack,
    surfaceVariant = YpLightGray,
    onSurfaceVariant = YpGray,
    outline = YpGray
)


val DarkColorScheme = darkColorScheme(
    primary = YpWhite,
    onPrimary = YpBlack,
    secondary = YpBlue,
    onSecondary = YpWhite,
    background = YpBlack,
    onBackground = YpWhite,
    surface = YpBlack,
    onSurface = YpWhite,
    surfaceVariant = YpWhite,
    onSurfaceVariant = YpWhite,
    outline = YpWhite
)



