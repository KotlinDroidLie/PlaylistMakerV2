package com.practicum.playlistmaker.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.core.os.BundleCompat
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.practicum.playlistmaker.features.media.ui.activtiy.MediaScreen
import com.practicum.playlistmaker.features.media.ui.activtiy.editor_playlist.create_playlist.CreatePlaylistScreen
import com.practicum.playlistmaker.features.media.ui.activtiy.editor_playlist.edit_playlist.EditPlaylistScreen
import com.practicum.playlistmaker.features.media.ui.activtiy.playlist_detail.PlaylistDetailScreen
import com.practicum.playlistmaker.features.player.ui.activity.AudioPlayerScreen
import com.practicum.playlistmaker.features.search.domain.model.TrackModel
import com.practicum.playlistmaker.features.search.ui.activtiy.SearchScreen
import com.practicum.playlistmaker.features.settings.ui.activity.SettingsScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String,
    modifier: Modifier = Modifier
){
    NavHost(
        modifier = modifier,
        navController = navController,
        startDestination = startDestination
    ){
        composable(
            route = Routes.AudioPlayer.route,
            arguments = listOf(
                navArgument(Routes.AudioPlayer.ARG_TRACK){
                    type = TrackNavType
                }
            )
        ) { backStackEntry ->
            val track = backStackEntry.arguments?.let { bundle ->
                BundleCompat.getParcelable(bundle,Routes.AudioPlayer.ARG_TRACK, TrackModel::class.java)
            }
            if(track == null){
                LaunchedEffect(Unit) {
                    navController.navigateUp()
                }
                return@composable
            }
            AudioPlayerScreen(
                track = track,
                onBackClick = {
                    navController.navigateUp()
                },
                onAddNewPlaylist = {
                    navController.navigate(Routes.CreatePlaylist.route)
                }
            )
        }
        composable(
            route = Routes.PlaylistDetail.route,
            arguments = listOf(
                navArgument(Routes.PlaylistDetail.ARG_PLAYLIST_ID){
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->
            val playlistId = backStackEntry.arguments?.getInt(Routes.PlaylistDetail.ARG_PLAYLIST_ID) ?: return@composable
            PlaylistDetailScreen(
                playlistId = playlistId,
                onBackClick = {
                    navController.navigateUp()
                },
                onEditClick = {
                    navController.navigate(Routes.EditPlaylist.createArgs(playlistId))
                },
                onTrackClick = { trackModel ->
                    navController.navigate(Routes.AudioPlayer.createArgs(trackModel))
                }
            )
        }
        composable(
            route = Routes.CreatePlaylist.route
        ) {
            CreatePlaylistScreen(
                onBackClick = {
                    navController.navigateUp()
                }
            )
        }
        composable(
            route = Routes.EditPlaylist.route,
            arguments = listOf(
                navArgument(Routes.EditPlaylist.ARG_PLAYLIST_ID){
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->
            val playlistId = backStackEntry.arguments?.getInt(Routes.EditPlaylist.ARG_PLAYLIST_ID) ?: return@composable
            EditPlaylistScreen(
                playlistId = playlistId,
                onBackClick = {
                    navController.navigateUp()
                }
            )
        }
        composable(
            route = BottomNavItem.Search.route
        ){
            SearchScreen(
                onTrackClick = { trackModel ->
                    navController.navigate(Routes.AudioPlayer.createArgs(trackModel))
                }
            )
        }
        composable(
            route = BottomNavItem.Media.route
        ){
            MediaScreen(
                onTrackClick = { trackModel ->
                    navController.navigate(Routes.AudioPlayer.createArgs(trackModel))
                },
                onPlaylistClick = { playlistId ->
                    navController.navigate(Routes.PlaylistDetail.createArgs(playlistId))
                },
                onCreatePlaylistClick = {
                    navController.navigate(Routes.CreatePlaylist.route)
                }
            )
        }
        composable(
            route = BottomNavItem.Settings.route
        ) {
            SettingsScreen()
        }
    }
}