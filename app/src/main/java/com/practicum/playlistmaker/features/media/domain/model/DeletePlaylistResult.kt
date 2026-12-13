package com.practicum.playlistmaker.features.media.domain.model

sealed interface DeletePlaylistResult {
    object Success : DeletePlaylistResult
    data class Error(val errorMessage: Int) : DeletePlaylistResult
}