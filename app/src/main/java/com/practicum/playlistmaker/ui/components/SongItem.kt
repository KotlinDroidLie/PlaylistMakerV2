package com.practicum.playlistmaker.ui.components

import android.icu.text.SimpleDateFormat
import android.os.SystemClock
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.bumptech.glide.integration.compose.placeholder
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.features.search.domain.model.TrackModel
import com.practicum.playlistmaker.ui.theme.LocalAppDimens
import com.practicum.playlistmaker.ui.theme.LocalAppTypography
import java.util.Locale

val LocalOnTrackClick = staticCompositionLocalOf<(TrackModel) -> Unit>{ { } }

private val ImageShapeSongItem = RoundedCornerShape(4.dp)

private val SongItemBackgroundShape = RoundedCornerShape(8.dp)

private val dateFormat by lazy { SimpleDateFormat("mm:ss", Locale.getDefault()) }

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun SongItem(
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

fun Modifier.clickDebounce(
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