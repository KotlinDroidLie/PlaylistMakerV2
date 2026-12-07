package com.practicum.playlistmaker.features.media.ui.activtiy.favourite

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.features.media.ui.viewModel.favourite.FavouriteTracksState
import com.practicum.playlistmaker.features.media.ui.viewModel.favourite.FavouriteTracksViewModel
import com.practicum.playlistmaker.features.search.domain.model.TrackModel
import com.practicum.playlistmaker.ui.components.LocalOnTrackClick
import com.practicum.playlistmaker.ui.components.MediaIsEmptyMessage
import com.practicum.playlistmaker.ui.components.SongItem
import com.practicum.playlistmaker.ui.theme.AppTheme
import com.practicum.playlistmaker.ui.theme.LocalAppDimens
import com.practicum.playlistmaker.ui.theme.ThemePreviews
import org.koin.androidx.compose.koinViewModel
import java.util.Date

@Composable
fun FavouriteTracksScreen(
    viewModel: FavouriteTracksViewModel = koinViewModel(),
    onTrackClick: (TrackModel) -> Unit
) {
    val state by viewModel.state.observeAsState(initial = FavouriteTracksState.Empty)
    AppTheme {
        CompositionLocalProvider(LocalOnTrackClick provides onTrackClick) {
            FavouriteTracksScreenContent(state)
        }
    }
}

@Composable
private fun FavouriteTracksScreenContent(
    state: FavouriteTracksState,
){
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        when(state){
            is FavouriteTracksState.Content -> {
                FavoriteTracksList(
                    modifier = Modifier.padding(horizontal = LocalAppDimens.current.paddingMedium),
                    favouriteTracks = state.favouriteTracks
                )
            }
            FavouriteTracksState.Empty -> {
                MediaIsEmptyMessage(
                    modifier = Modifier.wrapContentSize(align = Alignment.TopCenter).padding(top = LocalAppDimens.current.statusMediaMarginTop),
                    textRes = R.string.media_is_empty
                )
            }
        }
    }
}

@Composable
private fun FavoriteTracksList(
    modifier: Modifier = Modifier,
    favouriteTracks: List<TrackModel>,
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(top = LocalAppDimens.current.paddingStandard)
    ) {
        items(favouriteTracks){ track ->
            SongItem(
             trackModel = track
            )
        }
    }
}

@ThemePreviews
@Composable
private fun PreviewFavouriteTracksScreenEmpty(){
    AppTheme {
        FavouriteTracksScreenContent(FavouriteTracksState.Empty)
    }
}

@ThemePreviews
@Composable
private fun PreviewFavouriteTracksScreenContent(){
    AppTheme {
        FavouriteTracksScreenContent(FavouriteTracksState.Content(
            favouriteTracks = listOf(
                previewTrackLong,
                previewTrackShort
            )
        ))
    }
}

private val previewTrackShort = TrackModel(
    trackId = 1,
    trackName = "Группа крови",
    artistName = "Кино",
    albumName = "Группа крови",
    releaseDate = Date(),
    genre = "Rock",
    country = "USSR",
    trackDuration = 60000,
    trackImage = "",
    audioPreviewUrl = "",
    isFavourite = true
)

private val previewTrackLong = TrackModel(
    trackId = 2,
    trackName = "Bohemian Rhapsody (Remastered 2011 / Deluxe Edition)",
    artistName = "Queen & Very Long Musical Band Name For Ellipsis Check",
    albumName = "A Night at the Opera",
    releaseDate = Date(),
    genre = "Rock",
    country = "UK",
    trackDuration = 10000,
    trackImage = "",
    audioPreviewUrl = "",
    isFavourite = true
)