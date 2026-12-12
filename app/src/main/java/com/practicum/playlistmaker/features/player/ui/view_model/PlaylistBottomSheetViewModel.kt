package com.practicum.playlistmaker.features.player.ui.view_model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.practicum.playlistmaker.features.media.domain.api.IAddTrackToPlaylistUseCase
import com.practicum.playlistmaker.features.media.domain.api.IGetPlaylistsUseCase
import com.practicum.playlistmaker.features.media.domain.model.PlaylistModel
import com.practicum.playlistmaker.features.media.domain.model.SaveResult
import com.practicum.playlistmaker.features.search.domain.model.TrackModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class PlaylistBottomSheetViewModel(
    private val track: TrackModel,
    private val getPlaylistsUseCase: IGetPlaylistsUseCase,
    private val addTrackToPlaylistUseCase: IAddTrackToPlaylistUseCase
) : ViewModel() {

    private val _content = MutableStateFlow<BottomSheetContent>(BottomSheetContent())
    val content: StateFlow<BottomSheetContent> = _content
    private val _eventState = Channel<BottomSheetEventState>()
    val eventState = _eventState.receiveAsFlow()

    init {
        viewModelScope.launch {
            getPlaylistsUseCase().collect { playlistModels ->
                renderContentState(BottomSheetContent(playlistModels))
            }
        }
    }

    private fun renderContentState(content: BottomSheetContent) {
        _content.value = content
    }
    fun addTrackToPlaylist(playlist: PlaylistModel) {
        if (isTrackAlreadyInPlaylist(playlist)) {
            sendEventState(BottomSheetEventState.AlreadyExists(playlist.title))
            return
        }
        viewModelScope.launch {
            val result = addTrackToPlaylistUseCase(playlist, track)
            onAddedResult(result)
        }
    }

    private fun isTrackAlreadyInPlaylist(playlist: PlaylistModel) =
        track.trackId in playlist.idsTracks


    private fun onAddedResult(result: SaveResult) {
        when (result) {
            is SaveResult.Error -> {
                sendEventState(BottomSheetEventState.Error(result.errorMessage))
            }

            is SaveResult.Success -> {
                sendEventState(BottomSheetEventState.SuccessAdded(result.data))
            }
        }
    }

    private fun sendEventState(event: BottomSheetEventState){
        _eventState.trySend(event)
    }
}