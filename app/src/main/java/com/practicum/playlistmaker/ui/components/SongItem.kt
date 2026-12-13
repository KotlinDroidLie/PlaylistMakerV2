package com.practicum.playlistmaker.ui.components

import android.R.attr.onClick
import android.os.SystemClock
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.features.search.domain.model.TrackModel
import com.practicum.playlistmaker.ui.theme.LocalAppDimens
import com.practicum.playlistmaker.ui.theme.LocalAppTypography
import java.util.Locale
val LocalOnTrackClick = staticCompositionLocalOf<(TrackModel) -> Unit>{ { } }
val LocalOnTrackLongClick = staticCompositionLocalOf<(TrackModel) -> Unit?> { { null } }
@Composable
fun SongItem(
    trackModel: TrackModel
){
    val onTrackClick = LocalOnTrackClick.current
    val onTrackLongClick = LocalOnTrackLongClick.current
    val formattedDuration = remember(trackModel.trackDuration) {
        val totalSeconds = trackModel.trackDuration / 1000
        String.format(Locale.getDefault(), "%02d:%02d", totalSeconds / 60, totalSeconds % 60)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(LocalAppDimens.current.heightItem)
            .clip(MaterialTheme.shapes.medium)
            .clickDebounce(
                onItemClick = {onTrackClick(trackModel)},
                onLongClick = {onTrackLongClick(trackModel)}
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppCoverImage(
            modifier = Modifier
                .size(LocalAppDimens.current.posterSongSize)
                .clip(MaterialTheme.shapes.small),
            model = trackModel.trackImage,
            placeholderRes = R.drawable.ic_placeholder_45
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
                    text = formattedDuration,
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

@Composable
fun Modifier.clickDebounce(
    debounceLong: Long = 1000L,
    onItemClick:() -> Unit,
    onLongClick: (() -> Unit)? = null
): Modifier{
    var lastClickTime by remember { mutableLongStateOf(0L) }
    return this.combinedClickable(
        onLongClick = onLongClick,
        onClick = {
            val currentTime = SystemClock.elapsedRealtime()
            if (currentTime - lastClickTime >= debounceLong) {
                lastClickTime = currentTime
                onItemClick()
            }
        }
    )
}