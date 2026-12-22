package com.practicum.playlistmaker.features.media.ui.activtiy.editor_playlist

import android.net.Uri
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults.colors
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.material3.AlertDialog
import androidx.compose.ui.draw.clip
import androidx.core.net.toUri
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.features.media.ui.viewModel.editor_playlist.PlaylistEditorUiModel
import com.practicum.playlistmaker.features.media.ui.viewModel.editor_playlist.toValidPath
import com.practicum.playlistmaker.ui.components.AppBar
import com.practicum.playlistmaker.ui.components.AppCoverImage
import com.practicum.playlistmaker.ui.components.NavigationIcon
import com.practicum.playlistmaker.ui.components.clickDebounce
import com.practicum.playlistmaker.ui.theme.LocalAppDimens
import com.practicum.playlistmaker.ui.theme.LocalAppTypography
import com.practicum.playlistmaker.ui.theme.YpGray
import java.io.File

@Composable
fun PlaylistEditorContent(
    playlist: PlaylistEditorUiModel,
    snackBarHostState: SnackbarHostState,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    titleRes: Int,
    buttonRes: Int,
    onBackClick: () -> Unit,
    onHandleBackClick: () -> Unit,
    onButtonConfirmClick: () -> Unit,
    onCoverImageClick: () -> Unit,
    onHideConfirmDialog: () -> Unit,
    showConfirmDialog: Boolean,
    confirmDialogTitleRes: Int,
    confirmDialogTextRes: Int,
    enableInput: Boolean
){
    Scaffold(
        topBar = {
            AppBar(
                stringRes = titleRes,
                navigationIcon = {
                    NavigationIcon(
                        onBackClick = onHandleBackClick
                    )
                }
            )
        },
        snackbarHost = { SnackbarHost(snackBarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(innerPadding)
                .padding(horizontal = LocalAppDimens.current.paddingStandard)
                .padding(top = LocalAppDimens.current.paddingLarge),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AppCoverImage(
                modifier = Modifier
                    .padding(horizontal = LocalAppDimens.current.paddingSmall)
                    .size(LocalAppDimens.current.imagePosterSize)
                    .clip(MaterialTheme.shapes.medium)
                    .clickDebounce(onItemClick = onCoverImageClick),
                model = playlist.coverImagePath.toValidPath()?.let { path ->
                    prepareGlideModel(path.toUri())
                },
                placeholderRes = R.drawable.placeholder_poster_playlist
            )
            Spacer(modifier = Modifier.height(LocalAppDimens.current.paddingXLarge))
            PlaylistInputField(
                value = playlist.title,
                onValueChange = onTitleChange,
                modifier = Modifier.fillMaxWidth(),
                hintRes = R.string.title,
                enableInput = enableInput
            )
            Spacer(modifier = Modifier.height(LocalAppDimens.current.paddingStandard))
            PlaylistInputField(
                value = playlist.description,
                onValueChange = onDescriptionChange,
                modifier = Modifier.fillMaxWidth(),
                hintRes = R.string.description,
                enableInput = enableInput
            )
            Spacer(modifier = Modifier.height(80.dp))
            Button(
                modifier = Modifier.fillMaxWidth(),
                enabled = playlist.isButtonEnable && enableInput,
                onClick = onButtonConfirmClick,
                colors = ButtonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary,
                    disabledContainerColor = YpGray,
                    disabledContentColor = MaterialTheme.colorScheme.onSecondary
                )
            ) {
                Text(
                    text = stringResource(buttonRes),
                    style = LocalAppTypography.current.medium16
                )
            }
            Spacer(modifier = Modifier.height(LocalAppDimens.current.paddingLarge))
        }
        if(showConfirmDialog){
            ConfirmDialog(
                onBackClick = onBackClick,
                onHideConfirmDialog = onHideConfirmDialog,
                titleRes = confirmDialogTitleRes,
                textRes = confirmDialogTextRes
            )
        }
    }
}

@Composable
private fun PlaylistInputField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    hintRes: Int,
    enableInput: Boolean
){
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        singleLine = true,
        colors = colors(
            unfocusedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant,
            focusedBorderColor = MaterialTheme.colorScheme.secondary,
            cursorColor = MaterialTheme.colorScheme.secondary
        ),
        label = { Text(text = stringResource(hintRes)) },
        enabled = enableInput,
        shape = MaterialTheme.shapes.medium
    )
}

@Composable
private fun ConfirmDialog(
    onBackClick: () -> Unit,
    onHideConfirmDialog: () -> Unit,
    titleRes: Int,
    textRes: Int
){
    AlertDialog(
        title = {
            Text(
                text = stringResource(titleRes)
            )
        },
        text = {
            Text(
                text = stringResource(textRes)
            )
        },
        onDismissRequest = onHideConfirmDialog,
        dismissButton = {
            Button(
                onClick = onHideConfirmDialog
            ) {
                Text(text = stringResource(R.string.create_playlist_confirm_dialog_neutral_message))
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onHideConfirmDialog()
                    onBackClick()
                }

            ) {
                Text(text = stringResource(R.string.create_playlist_confirm_dialog_positive_message))
            }
        }
    )
}

private fun prepareGlideModel(uri: Uri): Any{
    val isLocalFile = uri.scheme == "file" || uri.scheme == null
    val modelToLoad = if (isLocalFile && uri.path != null) {
        File(uri.path!!)
    } else {
        uri
    }
    return modelToLoad
}