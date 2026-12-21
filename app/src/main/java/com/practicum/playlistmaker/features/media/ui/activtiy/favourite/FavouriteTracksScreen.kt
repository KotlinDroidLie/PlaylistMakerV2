package com.practicum.playlistmaker.features.media.ui.activtiy.favourite

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.features.media.ui.viewModel.favourite.FavouriteTracksState
import com.practicum.playlistmaker.features.media.ui.viewModel.favourite.FavouriteTracksViewModel
import com.practicum.playlistmaker.features.search.domain.model.TrackModel
import com.practicum.playlistmaker.ui.components.MediaIsEmptyMessage
import com.practicum.playlistmaker.ui.components.TracksList
import com.practicum.playlistmaker.ui.components.previewTrackLong
import com.practicum.playlistmaker.ui.components.previewTrackShort
import com.practicum.playlistmaker.ui.theme.AppTheme
import com.practicum.playlistmaker.ui.theme.LocalAppDimens
import com.practicum.playlistmaker.ui.theme.ThemePreviews
import org.koin.androidx.compose.koinViewModel

@Composable
fun FavouriteTracksScreen(
    viewModel: FavouriteTracksViewModel = koinViewModel(),
    onTrackClick: (TrackModel) -> Unit
) {
    val state by viewModel.state.observeAsState(initial = FavouriteTracksState.Empty)
    FavouriteTracksScreenContent(
        state = state,
        onTrackClick = onTrackClick
    )
}

@Composable
private fun FavouriteTracksScreenContent(
    state: FavouriteTracksState,
    onTrackClick: (TrackModel) -> Unit
){
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        when(state){
            is FavouriteTracksState.Content -> {
                TracksList(
                    modifier = Modifier.padding(horizontal = LocalAppDimens.current.paddingMedium),
                    models = state.favouriteTracks,
                    onTrackClick = onTrackClick
                )
            }
            FavouriteTracksState.Empty -> {
                MediaIsEmptyMessage(
                    modifier = Modifier
                        .wrapContentSize(align = Alignment.TopCenter)
                        .padding(top = LocalAppDimens.current.statusMediaMarginTop),
                    textRes = R.string.media_is_empty
                )
            }
        }
    }
}

@ThemePreviews
@Composable
private fun PreviewFavouriteTracksScreenEmpty(){
    AppTheme {
        FavouriteTracksScreenContent(
            state = FavouriteTracksState.Empty,
            onTrackClick = {  }
        )
    }
}

@ThemePreviews
@Composable
private fun PreviewFavouriteTracksScreenContent(){
    AppTheme {
        FavouriteTracksScreenContent(
            FavouriteTracksState.Content(
                favouriteTracks = listOf(
                    previewTrackLong,
                    previewTrackShort
                )
            ),
            onTrackClick = {  }
        )
    }
}