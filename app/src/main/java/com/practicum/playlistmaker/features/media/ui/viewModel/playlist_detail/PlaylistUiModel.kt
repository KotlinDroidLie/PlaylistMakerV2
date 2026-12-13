package com.practicum.playlistmaker.features.media.ui.viewModel.playlist_detail

data class PlaylistUiModel(
    val id: Int,
    val title: String,
    val description: String?,
    val uri: String?,
    val totalTracks: Int,
    val totalDuration: Int
){
    companion object Factory{
        fun default(): PlaylistUiModel{
            return PlaylistUiModel(
                id = -1,
                title ="",
                description = null,
                uri = null,
                totalTracks = 0,
                totalDuration = 0
            )
        }
    }
}
