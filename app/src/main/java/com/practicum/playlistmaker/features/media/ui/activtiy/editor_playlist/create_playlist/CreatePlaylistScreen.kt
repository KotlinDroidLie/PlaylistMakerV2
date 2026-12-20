package com.practicum.playlistmaker.features.media.ui.activtiy.editor_playlist.create_playlist

import androidx.compose.runtime.Composable
import com.practicum.playlistmaker.features.media.ui.activtiy.editor_playlist.PlaylistEditorHandler
import com.practicum.playlistmaker.features.media.ui.viewModel.editor_playlist.create_playlist.CreatePlaylistViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun CreatePlaylistScreen(
    onBackClick: () -> Unit,
    viewModel: CreatePlaylistViewModel = koinViewModel()
){
    PlaylistEditorHandler(
        isEditMode = false,
        viewModel = viewModel,
        onBackClick = onBackClick,
        onButtonConfirmClick = viewModel::createPlaylist
    )
}
