package com.practicum.playlistmaker.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.practicum.playlistmaker.features.search.domain.model.TrackModel
import com.practicum.playlistmaker.ui.theme.LocalAppDimens
import java.util.Date

@Composable
fun TracksList(
    modifier: Modifier = Modifier,
    models: List<TrackModel>,
    onTrackClick: (TrackModel) -> Unit,
    onLongTrackClick: ((TrackModel) -> Unit)? = null
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(top = LocalAppDimens.current.paddingStandard)
    ) {
        items(items = models, key = {track -> track.trackId }){ track ->
            SongItem(
                trackModel = track,
                onClick = onTrackClick,
                onLongClick = onLongTrackClick
            )
        }
    }
}

val previewTrackShort = TrackModel(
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

val previewTrackLong = TrackModel(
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