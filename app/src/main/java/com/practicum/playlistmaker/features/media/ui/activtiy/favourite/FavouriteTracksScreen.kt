package com.practicum.playlistmaker.features.media.ui.activtiy.favourite

import android.icu.text.SimpleDateFormat
import android.os.SystemClock
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.bumptech.glide.integration.compose.placeholder
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.features.media.ui.viewModel.favourite.FavouriteTracksState
import com.practicum.playlistmaker.features.media.ui.viewModel.favourite.FavouriteTracksViewModel
import com.practicum.playlistmaker.features.search.domain.model.TrackModel
import com.practicum.playlistmaker.ui.theme.AppTheme
import com.practicum.playlistmaker.ui.theme.LocalAppDimens
import com.practicum.playlistmaker.ui.theme.LocalAppTypography
import org.koin.androidx.compose.koinViewModel
import java.util.Date
import java.util.Locale

private val LocalOnTrackClick = staticCompositionLocalOf<(TrackModel) -> Unit>{ { } }

private val ImageShapeSongItem = RoundedCornerShape(4.dp)

private val SongItemBackgroundShape = RoundedCornerShape(8.dp)

private val dateFormat by lazy { SimpleDateFormat("mm:ss", Locale.getDefault()) }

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
                    modifier = Modifier.wrapContentSize(align = Alignment.TopCenter).padding(top = LocalAppDimens.current.statusMediaMarginTop)
                )
            }
        }
    }
}

@Composable
private fun MediaIsEmptyMessage(
    modifier: Modifier = Modifier
){
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(LocalAppDimens.current.paddingStandard)
    ) {
        Image(
            painter = painterResource(R.drawable.ic_search_nothing_120),
            contentDescription = null
        )
        Text(
            text = stringResource(R.string.media_is_empty),
            style = LocalAppTypography.current.medium19,
            color = MaterialTheme.colorScheme.onBackground
        )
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

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
private fun SongItem(
   trackModel: TrackModel
){
    val onTrackClick = LocalOnTrackClick.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(LocalAppDimens.current.heightSongItem)
            .background(MaterialTheme.colorScheme.background)
            .clip(SongItemBackgroundShape)
            .clickDebounce(onItemClick = {onTrackClick(trackModel)}),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GlideImage(
            modifier = Modifier
                .size(LocalAppDimens.current.posterSongSize)
                .clip(ImageShapeSongItem),
            model = trackModel.trackImage,
            contentScale = ContentScale.Crop,
            contentDescription = null,
            loading = placeholder( R.drawable.ic_placeholder_45),
            failure = placeholder( R.drawable.ic_placeholder_45)
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = LocalAppDimens.current.paddingSmall),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = trackModel.trackName,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onBackground,
                style = LocalAppTypography.current.regular16
            )

            Row(
                verticalAlignment = Alignment.CenterVertically
            ){
                Text(
                    modifier = Modifier.weight(1f, fill = false),
                    text = trackModel.artistName,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = LocalAppTypography.current.regular11
                )
                Icon(
                    painter = painterResource(R.drawable.ic_dot_13),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = dateFormat.format(trackModel.trackDuration),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = LocalAppTypography.current.regular11
                )
            }
        }
        Icon(
            modifier = Modifier.padding(start = LocalAppDimens.current.paddingSmall),
            painter = painterResource(R.drawable.ic_arrow_forward_24),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun Modifier.clickDebounce(
    debounceLong: Long = 1000L,
    onItemClick:() -> Unit
): Modifier = composed{
    var lastClickTime by remember { mutableLongStateOf(0L) }

    this.clickable {
        val currentTime = SystemClock.elapsedRealtime()
        if (currentTime - lastClickTime >= debounceLong) {
            lastClickTime = currentTime
            onItemClick()
        }
    }
}


@Preview
@Composable
private fun PreviewFavouriteTracksScreenEmpty(){
    AppTheme {
        FavouriteTracksScreenContent(FavouriteTracksState.Empty)
    }
}

@Preview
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