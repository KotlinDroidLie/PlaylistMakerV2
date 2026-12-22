package com.practicum.playlistmaker.features.player.ui.activity

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.features.media.domain.model.PlaylistModel
import com.practicum.playlistmaker.features.player.ui.view_model.BottomSheetContent
import com.practicum.playlistmaker.ui.components.AppCoverImage
import com.practicum.playlistmaker.ui.components.clickDebounce
import com.practicum.playlistmaker.ui.theme.AppTheme
import com.practicum.playlistmaker.ui.theme.LocalAppDimens
import com.practicum.playlistmaker.ui.theme.LocalAppTypography
import com.practicum.playlistmaker.ui.theme.ThemePreviews

val LocalOnPlaylistClick = staticCompositionLocalOf<(PlaylistModel) -> Unit>{ { } }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioPlayerBottomSheetContent(
    onHideBottomSheet: () -> Unit,
    bottomSheetContent: BottomSheetContent,
    sheetState: SheetState,
    onAddNewPlaylistClick: () -> Unit,
    snackBarHostState: SnackbarHostState
){
    ModalBottomSheet(
        onDismissRequest = onHideBottomSheet,
        sheetState = sheetState,
        shape = MaterialTheme.shapes.medium,
        containerColor = MaterialTheme.colorScheme.background,
    ) {
        Box{
            BottomSheetBody(
                modifier = Modifier.fillMaxWidth().fillMaxHeight(0.6f),
                playlists = bottomSheetContent.playlists,
                onAddNewPlaylistClick = onAddNewPlaylistClick,
            )
            SnackbarHost(
                modifier = Modifier.align(Alignment.BottomCenter),
                hostState = snackBarHostState
            )
        }
    }
}

@Composable
private fun BottomSheetBody(
    modifier: Modifier = Modifier,
    playlists: List<PlaylistModel>,
    onAddNewPlaylistClick: () -> Unit,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(LocalAppDimens.current.paddingMedium))
        Text(
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            text = stringResource(R.string.add_to_playlist),
            color = MaterialTheme.colorScheme.onBackground,
            style = LocalAppTypography.current.medium19
        )
        Spacer(modifier = Modifier.height(LocalAppDimens.current.paddingStandard))
        Button(
            onClick = onAddNewPlaylistClick
        ) {
            Text(
                text = stringResource(R.string.new_playlist),
                style = LocalAppTypography.current.medium14,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
        Spacer(modifier = Modifier.height(LocalAppDimens.current.paddingLarge))
        PlaylistList(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = LocalAppDimens.current.paddingMedium),
            models = playlists,
        )
    }
}


@Composable
private fun PlaylistList(
    modifier: Modifier = Modifier,
    models: List<PlaylistModel>,
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(top = LocalAppDimens.current.paddingSmall)
    ) {
        items(items = models, key = {playlist -> playlist.id}){ playlist ->
            PlaylistItem(playlist)
        }
    }
}


@Composable
private fun PlaylistItem(
    playlistModel: PlaylistModel
){
    val onPlaylistClick = LocalOnPlaylistClick.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(LocalAppDimens.current.heightItem)
            .clip(MaterialTheme.shapes.medium)
            .clickDebounce(onItemClick = {onPlaylistClick(playlistModel)}),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppCoverImage(
            modifier = Modifier
                .size(LocalAppDimens.current.posterSongSize)
                .clip(MaterialTheme.shapes.small),
            model = playlistModel.uri,
            placeholderRes = R.drawable.ic_placeholder_45
        )
        Column(
            modifier = Modifier.padding(horizontal = LocalAppDimens.current.paddingSmall),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = playlistModel.title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onBackground,
                style = LocalAppTypography.current.regular16
            )
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = pluralStringResource(R.plurals.tracks_count, playlistModel.totalTracks, playlistModel.totalTracks),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = LocalAppTypography.current.regular11
            )
        }
    }
}


@ThemePreviews
@Composable
private fun PreviewAudioPlayerBottomSheet() {
    val mockPlaylists = listOf(
        PlaylistModel(
            id = 1,
            title = "Лучшие треки 2026",
            description = "",
            uri = "",
            idsTracks = emptyList(),
            totalTracks = 15
        ),
        PlaylistModel(
            id = 2,
            title = "Очень длинное название плейлиста для проверки обрезки текста",
            description = "",
            uri = "",
            idsTracks = emptyList(),
            totalTracks = 1
        )
    )

    AppTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            BottomSheetBody(
                playlists = mockPlaylists,
                onAddNewPlaylistClick = {},
            )
        }
    }
}
