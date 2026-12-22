package com.practicum.playlistmaker.features.media.ui.viewModel.playlist_detail

sealed interface PlaylistDetailEvent {
    data class DeleteError(val resMessage: Int): PlaylistDetailEvent
    object DeleteSuccess : PlaylistDetailEvent
    data class ShareError(val message: String): PlaylistDetailEvent
}