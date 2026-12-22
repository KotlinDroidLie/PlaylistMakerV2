package com.practicum.playlistmaker.features.media.ui.viewModel.editor_playlist.edit_playlist

import androidx.lifecycle.viewModelScope
import com.practicum.playlistmaker.features.media.domain.api.ICreatePlaylistUseCase
import com.practicum.playlistmaker.features.media.domain.api.IGetPlaylistByIdUseCase
import com.practicum.playlistmaker.features.media.domain.api.IUpdatePlaylistUseCase
import com.practicum.playlistmaker.features.media.ui.viewModel.editor_playlist.EditPlaylistEvent
import com.practicum.playlistmaker.features.media.ui.viewModel.editor_playlist.create_playlist.CreatePlaylistViewModel
import com.practicum.playlistmaker.features.media.ui.viewModel.editor_playlist.toCreateUiModel
import com.practicum.playlistmaker.features.media.ui.viewModel.editor_playlist.toValidPath
import kotlinx.coroutines.launch

class EditPlaylistViewModel(
    private val getPlaylistByIdUseCase: IGetPlaylistByIdUseCase,
    createPlaylistUseCase: ICreatePlaylistUseCase,
    private val updatePlaylistUseCase: IUpdatePlaylistUseCase,
    private val playlistId: Int
): CreatePlaylistViewModel(createPlaylistUseCase) {
    init {
        loadContent()
    }
    private fun loadContent() {
        viewModelScope.launch {
            val playlist = getPlaylistByIdUseCase(playlistId)
            _playlist.value  = playlist.toCreateUiModel()
        }
    }

    fun updatePlaylist() {
        viewModelScope.launch {
            val playlist = playlist.value

            val validUriString = playlist.coverImagePath.toValidPath()

            val originalPlaylist = getPlaylistByIdUseCase(playlistId)

            val updatedPlaylist = originalPlaylist.copy(
                title = playlist.title,
                description = playlist.description.ifBlank { null },
                uri = validUriString
            )

            when(originalPlaylist == updatedPlaylist){
                true -> {
                    val event = EditPlaylistEvent.Success(originalPlaylist.title)
                    renderEvent(event)
                }
                false -> {
                    val coverChanged = playlist.coverImagePath != originalPlaylist.uri

                    val oldSourceUri = if(coverChanged) originalPlaylist.uri else null

                    renderEvent(EditPlaylistEvent.InProgress)
                    val result = updatePlaylistUseCase(
                        updatedPlaylist,
                        oldSourceUri
                    )
                    processResult(result)
                }
            }
        }
    }
}