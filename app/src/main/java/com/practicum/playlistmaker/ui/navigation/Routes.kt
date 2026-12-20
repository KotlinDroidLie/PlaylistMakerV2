package com.practicum.playlistmaker.ui.navigation

import android.net.Uri
import com.google.gson.Gson
import com.practicum.playlistmaker.features.search.domain.model.TrackModel
import org.koin.java.KoinJavaComponent.inject

sealed class Routes(val route: String){
    data object AudioPlayer: Routes("audioPlayer/{track}") {
        private val gson: Gson by inject(clazz = Gson::class.java)
        fun createArgs(track: TrackModel): String {
            val encodeJson = Uri.encode(gson.toJson(track))
            return "audioPlayer/$encodeJson"
        }
        const val ARG_TRACK = "track"
    }
    data object PlaylistDetail: Routes("playlistDetail/{playlistId}"){
        fun createArgs(playlistId: Int) = "playlistDetail/$playlistId"
        const val ARG_PLAYLIST_ID = "playlistId"
    }
    data object CreatePlaylist: Routes("createPlaylist")
    data object EditPlaylist: Routes("editPlaylist/{playlistId}"){
        fun createArgs(playlistId: Int) = "editPlaylist/$playlistId"
        const val ARG_PLAYLIST_ID = "playlistId"
    }
}