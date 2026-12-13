package com.practicum.playlistmaker.features.sharing.domain.api

sealed interface SharePlaylistResult {
    data class Success(val message : String): SharePlaylistResult
    data class Empty(val message: String): SharePlaylistResult
}