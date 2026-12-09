package com.practicum.playlistmaker.features.player.ui.view_model

import com.practicum.playlistmaker.features.media.domain.model.PlaylistModel

data class BottomSheetContent(
    val playlists: List<PlaylistModel> = emptyList()
)