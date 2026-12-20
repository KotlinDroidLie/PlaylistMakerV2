package com.practicum.playlistmaker.ui.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.practicum.playlistmaker.R

sealed class BottomNavItem(
    val route: String,
    @param:StringRes val labelRes: Int,
    @param:DrawableRes val iconRes: Int
){
    companion object{
        val items = listOf(
            Search,
            Media,
            Settings
        )
    }
    data object Search: BottomNavItem(
        route = "search",
        labelRes = R.string.text_search,
        iconRes = R.drawable.ic_search_menu_24
    )
    data object Media: BottomNavItem(
        route = "media",
        labelRes = R.string.text_media,
        iconRes = R.drawable.ic_media_menu_24
    )
    data object Settings: BottomNavItem(
        route = "settings",
        labelRes = R.string.text_settings,
        iconRes = R.drawable.ic_settings_menu_24
    )
}