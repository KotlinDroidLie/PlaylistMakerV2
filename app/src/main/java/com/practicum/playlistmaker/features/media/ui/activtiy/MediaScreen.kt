package com.practicum.playlistmaker.features.media.ui.activtiy

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.features.media.ui.activtiy.favourite.FavouriteTracksScreen
import com.practicum.playlistmaker.features.media.ui.activtiy.playlists.PlaylistsScreen
import com.practicum.playlistmaker.features.search.domain.model.TrackModel
import com.practicum.playlistmaker.ui.components.AppBar
import com.practicum.playlistmaker.ui.theme.AppTheme
import com.practicum.playlistmaker.ui.theme.LocalAppTypography
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
fun MediaScreen(
    onTrackClick: (TrackModel) -> Unit,
    onPlaylistClick: (Int) -> Unit,
    onCreatePlaylistClick: () -> Unit
){
    val pagerState = rememberPagerState(pageCount = {2})
    val scope = rememberCoroutineScope()
    val selectedTabIndex = pagerState.currentPage
    val onTabClick: (Int) -> Unit = { page: Int ->
        scope.launch {
            pagerState.animateScrollToPage(page)
        }
    }
    AppTheme {
        MediaScreenContent(
            selectedTabIndex = selectedTabIndex,
            pagerState = pagerState,
            onTrackClick = onTrackClick,
            onPlaylistClick = onPlaylistClick,
            onCreatePlaylistClick = onCreatePlaylistClick,
            onTabClick = onTabClick
        )
    }
}

@Composable
fun MediaScreenContent(
    selectedTabIndex: Int,
    pagerState: PagerState,
    onTrackClick: (TrackModel) -> Unit,
    onPlaylistClick: (Int) -> Unit,
    onCreatePlaylistClick: () -> Unit,
    onTabClick: (Int) -> Unit
){

    Scaffold(
        topBar = { AppBar(R.string.text_media) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            PrimaryTabRow(
                modifier = Modifier.fillMaxWidth(),
                selectedTabIndex = selectedTabIndex,
                divider = { }
            ) {
                Tab(
                    selected = selectedTabIndex == 0,
                    onClick = { onTabClick(0) },
                    text = {
                        Text(
                            text = stringResource(R.string.favourite_tracks),
                            style = LocalAppTypography.current.medium14
                        )
                    }
                )
                Tab(
                    selected = selectedTabIndex == 1,
                    onClick = { onTabClick(1) },
                    text = {
                        Text(
                            text =  stringResource(R.string.playlists),
                            style = LocalAppTypography.current.medium14
                        )
                    }
                )
            }
            HorizontalPager(
                modifier = Modifier.weight(1f),
                state = pagerState
            ) { page ->
                when(page){
                    0 -> {
                        FavouriteTracksScreen(
                            onTrackClick = onTrackClick
                        )
                    }
                    1 -> {
                        PlaylistsScreen(
                            onPlaylistClick = onPlaylistClick,
                            onCreatePlaylistClick = onCreatePlaylistClick
                        )
                    }
                }
            }
        }
    }
}