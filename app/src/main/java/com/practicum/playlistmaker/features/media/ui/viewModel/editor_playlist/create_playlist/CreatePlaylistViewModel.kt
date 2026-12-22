package com.practicum.playlistmaker.features.media.ui.viewModel.editor_playlist.create_playlist

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.practicum.playlistmaker.features.media.domain.api.ICreatePlaylistUseCase
import com.practicum.playlistmaker.features.media.domain.model.SaveResult
import com.practicum.playlistmaker.features.media.ui.viewModel.editor_playlist.EditPlaylistEvent
import com.practicum.playlistmaker.features.media.ui.viewModel.editor_playlist.PlaylistEditorUiModel
import com.practicum.playlistmaker.features.media.ui.viewModel.editor_playlist.toDomain
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

open class CreatePlaylistViewModel(
    private val createPlaylistUseCase: ICreatePlaylistUseCase
): ViewModel() {
    private val _event = Channel<EditPlaylistEvent>()
    val event = _event.receiveAsFlow()
    protected val _playlist = MutableStateFlow<PlaylistEditorUiModel>(PlaylistEditorUiModel())
    val playlist: StateFlow<PlaylistEditorUiModel> = _playlist

    fun createPlaylist(){
        val currentPlaylist = playlist.value
        viewModelScope.launch {
            val domain = currentPlaylist.toDomain()
            renderEvent(EditPlaylistEvent.InProgress)
            val result = createPlaylistUseCase(domain)
            processResult(result)
        }
    }

    fun onTitleChanged(title: String){
        _playlist.update { playlist ->
            playlist.copy(
                title = title,
                isButtonEnable = title.isNotBlank()
            )
        }
    }

    fun onDescriptionChanged(description: String){
        _playlist.update { playlist ->
            playlist.copy(
                description = description
            )
        }
    }

    fun onUriChanged(uri: Uri){
        _playlist.update { playlist ->
           playlist.copy(
               coverImagePath = uri.toString()
           )
       }
    }

    protected fun renderEvent(event: EditPlaylistEvent){
        _event.trySend(event)
    }

    protected fun processResult(result: SaveResult){
        when(result){
            is SaveResult.Error -> {
                renderEvent(EditPlaylistEvent.Error(result.errorMessage))
            }
            is SaveResult.Success -> {
                renderEvent(EditPlaylistEvent.Success(result.data))
            }
        }
    }
}