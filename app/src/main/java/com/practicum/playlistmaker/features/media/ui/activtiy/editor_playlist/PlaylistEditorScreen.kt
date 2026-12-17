package com.practicum.playlistmaker.features.media.ui.activtiy.editor_playlist

import android.content.res.Resources
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalResources
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.features.media.ui.viewModel.editor_playlist.EditPlaylistEvent
import com.practicum.playlistmaker.features.media.ui.viewModel.editor_playlist.create_playlist.CreatePlaylistViewModel
import com.practicum.playlistmaker.features.media.ui.viewModel.editor_playlist.edit_playlist.EditPlaylistViewModel
import com.practicum.playlistmaker.ui.theme.AppTheme
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun PlaylistEditorScreen(
    playlistId: Int?,
    viewModel: CreatePlaylistViewModel = if (playlistId == null){
        koinViewModel<CreatePlaylistViewModel>()
    } else {
        koinViewModel<EditPlaylistViewModel> { parametersOf(playlistId) }
    },
    onBackClick: () -> Unit
){
    val isEditMode = playlistId != null
    val playlist by viewModel.playlist.collectAsStateWithLifecycle()
    val pickMedia = rememberLauncherForActivityResult (ActivityResultContracts.PickVisualMedia()){ uri ->
            uri?.let {
                viewModel.onUriChanged(it)
            }
        }
    var enableInput by remember { mutableStateOf(true) }
    val disableInput = {
        enableInput = false
    }
    val onCoverImageClick = {
        if(enableInput) pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }
    val snackBarHostState = remember { SnackbarHostState() }
    var showConfirmDialog by remember { mutableStateOf(false) }
    val onShowConfirmDialog = {
        showConfirmDialog = true
    }
    val onHideConfirmDialog = {
        showConfirmDialog = false
    }
    val onHandleBackClick = {
        if(!isEditMode && playlist.isButtonEnable){
            onShowConfirmDialog()
        } else{
            onBackClick()
        }
    }
    BackHandler(
        enabled = true,
        onBack = onHandleBackClick
    )
    val lifecycleOwner = LocalLifecycleOwner.current
    val resource = LocalResources.current
    LaunchedEffect(viewModel.event, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED){
            viewModel.event.collect { event ->
                handleEvent(
                    event = event,
                    snackBarHostState = snackBarHostState,
                    resource = resource,
                    onBackClick = onBackClick,
                    disableInput = disableInput
                )
            }
        }
    }
    AppTheme {
        PlaylistEditorContent(
            playlist = playlist,
            snackBarHostState = snackBarHostState,
            onTitleChange = viewModel::onTitleChanged,
            onDescriptionChange = viewModel::onDescriptionChanged,
            titleRes = if (isEditMode) R.string.edit_playlist_fragment_title else R.string.new_playlist,
            buttonRes = if (isEditMode) R.string.edit_playlist_fragment_save_button else R.string.create,
            onBackClick = onBackClick,
            onHandleBackClick = onHandleBackClick,
            onButtonConfirmClick = if (viewModel is EditPlaylistViewModel) viewModel::updatePlaylist else viewModel::createPlaylist,
            onCoverImageClick = onCoverImageClick,
            onHideConfirmDialog = onHideConfirmDialog,
            showConfirmDialog = showConfirmDialog,
            confirmDialogTitleRes = R.string.create_playlist_confirm_dialog_title,
            confirmDialogTextRes = R.string.create_playlist_confirm_dialog_message,
            enableInput = enableInput
        )
    }
}


private suspend fun handleEvent(
    event: EditPlaylistEvent,
    snackBarHostState: SnackbarHostState,
    resource: Resources,
    onBackClick: () -> Unit,
    disableInput: () -> Unit
){
    when(event){
        is EditPlaylistEvent.Error -> {
            val message = resource.getString(event.messageRes)
            onBackClick()
            snackBarHostState.showSnackbar(message = message)
        }
        EditPlaylistEvent.InProgress -> {
            disableInput()
        }
        is EditPlaylistEvent.Success -> {
            val message = resource.getString(R.string.create_playlist_notification, event.title)
            onBackClick()
            snackBarHostState.showSnackbar(message = message)
        }
    }
}