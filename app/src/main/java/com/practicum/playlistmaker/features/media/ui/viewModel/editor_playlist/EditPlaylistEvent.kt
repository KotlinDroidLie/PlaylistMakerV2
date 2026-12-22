package com.practicum.playlistmaker.features.media.ui.viewModel.editor_playlist
sealed interface EditPlaylistEvent{
    data class Success(val title: String): EditPlaylistEvent
    data class Error(val messageRes: Int) : EditPlaylistEvent
    object InProgress : EditPlaylistEvent
}