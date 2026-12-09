package com.practicum.playlistmaker.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class AppDimens(
    val paddingXSmall: Dp = 4.dp,
    val paddingSmall: Dp = 8.dp,
    val paddingMedium: Dp = 12.dp,
    val paddingStandard: Dp = 16.dp,
    val paddingVerticalRow: Dp = 18.dp,
    val paddingLarge: Dp = 24.dp,
    val paddingXLarge: Dp = 42.dp,

    val radiusSearchBar: Dp = 8.dp,
    val radiusButton: Dp = 16.dp,
    val radiusPillButton: Dp = 54.dp,

    val iconSize: Dp = 24.dp,
    val iconContainerSize: Dp = 48.dp,
    val posterSongSize: Dp = 45.dp,
    val posterPlaylistSize: Dp = 160.dp,
    val heightSearchBar: Dp = 36.dp,
    val heightItem: Dp = 61.dp,
    val heightInputCreatePlaylist: Dp = 55.dp,
    val bottomSheetHeight: Dp = 256.dp,
    val playbackButtonSize: Dp = 100.dp,
    val audioPlayerActionSize: Dp = 51.dp,
    val imagePosterSize: Dp = 312.dp,

    val statusSearchMarginTop: Dp = 102.dp,
    val statusMediaMarginTop: Dp = 46.dp,
    val paddingLoadingIndicator: Dp = 140.dp
    )

val LocalAppDimens = staticCompositionLocalOf { AppDimens() }