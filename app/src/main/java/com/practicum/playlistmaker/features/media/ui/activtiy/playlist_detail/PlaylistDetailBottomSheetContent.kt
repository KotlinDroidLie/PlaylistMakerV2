package com.practicum.playlistmaker.features.media.ui.activtiy.playlist_detail

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.features.media.ui.viewModel.playlist_detail.PlaylistUiModel
import com.practicum.playlistmaker.ui.components.AppCoverImage
import com.practicum.playlistmaker.ui.theme.AppTheme
import com.practicum.playlistmaker.ui.theme.LocalAppDimens
import com.practicum.playlistmaker.ui.theme.LocalAppTypography
import com.practicum.playlistmaker.ui.theme.ThemePreviews

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistDetailBottomSheetContent(
    onHideBottomSheetMenu: () -> Unit,
    snackbarHostState: SnackbarHostState,
    playlistUiModel: PlaylistUiModel,
    onShareClick: () -> Unit,
    onShowDeletePlaylistDialog: () -> Unit,
    onEditClick: () -> Unit,
    sheetState: SheetState
){
    ModalBottomSheet(
        onDismissRequest = onHideBottomSheetMenu,
        sheetState = sheetState,
        shape = MaterialTheme.shapes.medium,
        containerColor = MaterialTheme.colorScheme.background,
    ) {
        Box{
            BottomSheetBody(
                model = playlistUiModel,
                onShareClick = onShareClick,
                onShowDeleteDialog = onShowDeletePlaylistDialog,
                onEditClick = onEditClick
            )
            SnackbarHost(
                modifier = Modifier.align(Alignment.BottomCenter),
                hostState = snackbarHostState
            )
        }
    }
}

@Composable
private fun BottomSheetBody(
    modifier: Modifier = Modifier,
    model: PlaylistUiModel,
    onShareClick: () -> Unit,
    onShowDeleteDialog: () -> Unit,
    onEditClick: () -> Unit
) {
    Column(
        modifier = modifier,
    ) {
        PlaylistItem(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = LocalAppDimens.current.paddingMedium),
            posterUri = model.uri,
            title = model.title,
            totalTracks = model.totalTracks,
        )
        Spacer(modifier = Modifier.height(LocalAppDimens.current.paddingSmall))
        MenuAction(
            labelRes = R.string.share_playlist,
            onCLick = onShareClick
        )
        MenuAction(
            labelRes = R.string.edit_playlist,
            onCLick = { 
                onEditClick()
            }
        )
        MenuAction(
            labelRes = R.string.delete_playlist,
            onCLick = onShowDeleteDialog
        )

    }
}

@Composable
private fun PlaylistItem(
    modifier: Modifier = Modifier,
    posterUri: String?,
    title: String,
    totalTracks: Int
){
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(LocalAppDimens.current.paddingSmall)
    ){
        AppCoverImage(
            modifier = Modifier
                .size(LocalAppDimens.current.posterSongSize)
                .clip(MaterialTheme.shapes.small),
            model = posterUri,
            placeholderRes = R.drawable.ic_placeholder_45
        )
        Column{
            Text(
                text = title,
                style = LocalAppTypography.current.regular16,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = pluralStringResource(R.plurals.tracks_count, totalTracks, totalTracks),
                style = LocalAppTypography.current.regular11,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MenuAction(
    labelRes: Int,
    onCLick: () -> Unit){
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onCLick)
            .padding(horizontal = LocalAppDimens.current.paddingStandard)
            .heightIn(min = LocalAppDimens.current.heightItem),
        contentAlignment = Alignment.CenterStart
    ){
        Text(
            text = stringResource(labelRes),
            style = LocalAppTypography.current.regular16,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}

@ThemePreviews
@Composable
private fun PreviewPlaylistDetailBottomSheetContent() {
    val mockPlaylist = PlaylistUiModel(
        id = 1,
        title = "Best songs 2023",
        description = "Любимые треки за год",
        uri = null,
        totalTracks = 12,
        totalDuration = 0,
    )

    AppTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            BottomSheetBody(
                model = mockPlaylist,
                onShareClick = {},
                onShowDeleteDialog = {},
                onEditClick = {}
            )
        }
    }
}