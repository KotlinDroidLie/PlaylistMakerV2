package com.practicum.playlistmaker.features.media.ui.activtiy.editor_playlist.edit_playlist

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.practicum.playlistmaker.features.media.ui.activtiy.editor_playlist.PlaylistEditorHandler
import com.practicum.playlistmaker.features.media.ui.viewModel.editor_playlist.create_playlist.CreatePlaylistViewModel
import com.practicum.playlistmaker.features.media.ui.viewModel.editor_playlist.edit_playlist.EditPlaylistViewModel
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun EditPlaylistScreen(
    playlistId: Int,
    viewModel: EditPlaylistViewModel = koinViewModel<EditPlaylistViewModel> {  parametersOf(playlistId) },
    onBackClick: () -> Unit
){
    PlaylistEditorHandler(
        isEditMode = true,
        viewModel = viewModel,
        onBackClick = onBackClick,
        onButtonConfirmClick = viewModel::updatePlaylist
    )
}