package com.practicum.playlistmaker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.bumptech.glide.integration.compose.placeholder
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.features.media.domain.model.PlaylistModel
import com.practicum.playlistmaker.ui.theme.LocalAppDimens
import com.practicum.playlistmaker.ui.theme.LocalAppTypography


val LocalOnPlaylistClick = staticCompositionLocalOf<(Int) -> Unit>{ { } }

private val ImageShapePlaylistItemGrid = RoundedCornerShape(8.dp)

private val PlaylistItemGridBackgroundShape = RoundedCornerShape(8.dp)

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun PlaylistItemGrid(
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
        GlideImage(
            model = model.uri,
            modifier = Modifier
                .size(LocalAppDimens.current.posterPlaylistSize)
                .clip(ImageShapePlaylistItemGrid)
                .padding(bottom = LocalAppDimens.current.paddingSmall)
                .align(Alignment.CenterHorizontally),
            contentScale = ContentScale.Crop,
            loading = placeholder(R.drawable.ic_placeholder_312),
            failure = placeholder(R.drawable.ic_placeholder_312),
            contentDescription = null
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