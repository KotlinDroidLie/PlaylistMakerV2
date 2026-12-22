package com.practicum.playlistmaker.features.media.domain.api

import com.practicum.playlistmaker.features.media.domain.model.DeletePlaylistResult

interface IDeletePlaylistUseCase {
    suspend operator fun invoke(playlistId: Int): DeletePlaylistResult
}