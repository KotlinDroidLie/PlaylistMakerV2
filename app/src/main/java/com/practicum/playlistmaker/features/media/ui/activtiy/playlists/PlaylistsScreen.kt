package com.practicum.playlistmaker.features.media.ui.activtiy.playlists

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.features.media.domain.model.PlaylistModel
import com.practicum.playlistmaker.features.media.ui.viewModel.playlists.PlaylistViewModel
import com.practicum.playlistmaker.features.media.ui.viewModel.playlists.PlaylistsState
import com.practicum.playlistmaker.ui.components.AppCoverImage
import com.practicum.playlistmaker.ui.components.MediaIsEmptyMessage
import com.practicum.playlistmaker.ui.components.clickDebounce
import com.practicum.playlistmaker.ui.theme.AppTheme
import com.practicum.playlistmaker.ui.theme.LocalAppDimens
import com.practicum.playlistmaker.ui.theme.LocalAppTypography
import com.practicum.playlistmaker.ui.theme.ThemePreviews
import org.koin.androidx.compose.koinViewModel

private val LocalOnPlaylistClick = staticCompositionLocalOf<(Int) -> Unit>{ { } }

private val ImageShapePlaylistItemGrid = RoundedCornerShape(8.dp)

private val PlaylistItemGridBackgroundShape = RoundedCornerShape(8.dp)
private val LocalOnCreatePlaylistClick = staticCompositionLocalOf{ { } }
@Composable
fun PlaylistsScreen(
    viewModel: PlaylistViewModel = koinViewModel(),
    onPlaylistClick: (Int) -> Unit,
    onCreatePlaylistClick: () -> Unit
){
    val state by viewModel.state.observeAsState(initial = PlaylistsState.Empty)
    AppTheme {
        CompositionLocalProvider(
            LocalOnPlaylistClick provides onPlaylistClick,
            LocalOnCreatePlaylistClick provides onCreatePlaylistClick
        ) {
            PlaylistsScreenContent(state)
        }
    }
}

@Composable
private fun PlaylistsScreenContent(state: PlaylistsState){
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ButtonCreatePlaylist(
            modifier = Modifier.padding(top = LocalAppDimens.current.paddingLarge),
        )
        when(state){
            is PlaylistsState.Content -> {
                PlaylistGridList(
                    modifier = Modifier
                        .padding(horizontal = LocalAppDimens.current.paddingStandard)
                        .padding(top = LocalAppDimens.current.paddingSmall),
                    playlists = state.playlists
                )
            }
            PlaylistsState.Empty -> {
                MediaIsEmptyMessage(
                    modifier = Modifier.wrapContentSize(align = Alignment.TopCenter).padding(top = LocalAppDimens.current.statusMediaMarginTop),
                    textRes = R.string.no_playlist_has_been_created
                )
            }
        }
    }
}

@Composable
private fun ButtonCreatePlaylist(
    modifier: Modifier = Modifier
){
    val onButtonCreateClick = LocalOnCreatePlaylistClick.current
    Button(
        modifier = modifier,
        onClick = onButtonCreateClick,
        colors = ButtonDefaults.buttonColors(MaterialTheme.colorScheme.primary)
    ){
        Text(
            text = stringResource(R.string.new_playlist),
            style = LocalAppTypography.current.medium14,
            color = MaterialTheme.colorScheme.onPrimary
        )
    }
}

@Composable
private fun PlaylistGridList(
    playlists: List<PlaylistModel>,
    modifier: Modifier = Modifier
){
    LazyVerticalGrid(
        modifier = modifier,
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(vertical = LocalAppDimens.current.paddingSmall),
        horizontalArrangement = Arrangement.spacedBy(LocalAppDimens.current.paddingSmall),
        verticalArrangement = Arrangement.spacedBy(LocalAppDimens.current.paddingSmall)
    ) {
        items(playlists){ model ->
            PlaylistItemGrid(model)
        }
    }
}

@Composable
private fun PlaylistItemGrid(
    model: PlaylistModel
){
    val onPlaylistClick = LocalOnPlaylistClick.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .clip(PlaylistItemGridBackgroundShape)
            .clickDebounce(onItemClick = {onPlaylistClick(model.id)})
    ) {
        AppCoverImage(
            modifier = Modifier
                .size(LocalAppDimens.current.posterPlaylistSize)
                .clip(ImageShapePlaylistItemGrid)
                .padding(bottom = LocalAppDimens.current.paddingSmall)
                .align(Alignment.CenterHorizontally),
            model = model.uri,
            placeholderRes = R.drawable.ic_placeholder_312,
        )
        Text(
            text = model.title,
            color = MaterialTheme.colorScheme.onBackground,
            style = LocalAppTypography.current.regular12,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = pluralStringResource(R.plurals.tracks_count, model.totalTracks, model.totalTracks),
            color = MaterialTheme.colorScheme.onBackground,
            style = LocalAppTypography.current.regular12,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@ThemePreviews
@Composable
private fun PreviewPlaylistsScreenEmpty(){
    AppTheme {
        PlaylistsScreenContent(state = PlaylistsState.Empty)
    }
}

@ThemePreviews
@Composable
private fun PreviewPlaylistScreenContent(){
    AppTheme {
        PlaylistsScreenContent(state = PlaylistsState.Content(previewPlaylists))
    }
}


private val previewPlaylists = listOf(
    PlaylistModel(
        id = 2,
        title = "Очень длинное название плейлиста для проверки переноса или обрезки текста",
        description = "",
        uri = null,
        idsTracks = listOf(201, 202, 203),
        totalTracks = 142
    ),
    PlaylistModel(
        id = 3,
        title = "Новый пустой плейлист",
        description = "",
        uri = null,
        idsTracks = emptyList(),
        totalTracks = 100
    ),
    PlaylistModel(
        id = 4,
        title = "Новый пустой плейлист",
        description = "",
        uri = null,
        idsTracks = emptyList(),
        totalTracks = 0
    )
)