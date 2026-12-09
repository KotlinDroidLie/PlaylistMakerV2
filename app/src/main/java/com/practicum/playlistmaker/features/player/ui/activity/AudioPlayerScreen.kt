package com.practicum.playlistmaker.features.player.ui.activity

import android.content.res.Resources
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetState
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.features.media.domain.model.PlaylistModel
import com.practicum.playlistmaker.features.player.services.MusicService
import com.practicum.playlistmaker.features.player.ui.view_model.BottomSheetContent
import com.practicum.playlistmaker.features.player.ui.view_model.BottomSheetEventState
import com.practicum.playlistmaker.features.player.ui.view_model.PlayerState
import com.practicum.playlistmaker.features.player.ui.view_model.PlayerUiModel
import com.practicum.playlistmaker.features.player.ui.view_model.PlayerViewModel
import com.practicum.playlistmaker.features.player.ui.view_model.PlaylistBottomSheetViewModel
import com.practicum.playlistmaker.features.search.domain.model.TrackModel
import com.practicum.playlistmaker.ui.components.AppBar
import com.practicum.playlistmaker.ui.components.NavigationIcon
import com.practicum.playlistmaker.ui.components.AppCoverImage
import com.practicum.playlistmaker.ui.theme.AppTheme
import com.practicum.playlistmaker.ui.theme.LocalAppDimens
import com.practicum.playlistmaker.ui.theme.LocalAppTypography
import com.practicum.playlistmaker.ui.theme.ThemePreviews
import com.practicum.playlistmaker.ui.theme.YpGray
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioPlayerScreen(
    track: TrackModel,
    viewModel: PlayerViewModel = koinViewModel{
        parametersOf(track)
    },
    bottomSheetViewModel: PlaylistBottomSheetViewModel = koinViewModel{
        parametersOf(track)
    },
    onBackClick: () -> Unit,
    onAddNewPlaylist: () -> Unit,
){
    val trackState by viewModel.trackState.observeAsState()
    val playbackState  =  viewModel.playbackState.observeAsState(initial = PlayerState.Default(MusicService.DEFAULT_PROGRESS))
    val bottomSheetEventState by bottomSheetViewModel.eventState.collectAsStateWithLifecycle()
    val bottomSheetContent by bottomSheetViewModel.content.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )
    var showBottomSheet by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val resources  = LocalResources.current
    val onHideBottomSheet = {
        showBottomSheet = false
    }
    val onShowBottomSheet = {
        showBottomSheet = true
    }
    val onAddNewPlaylistClick = {
        onHideBottomSheet()
        onAddNewPlaylist()
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver{ owner, event ->
            when(event){
                Lifecycle.Event.ON_STOP -> {
                    viewModel.showForegroundNotification()
                }
                Lifecycle.Event.ON_START -> {
                    viewModel.hideForegroundNotification()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
    LaunchedEffect(bottomSheetEventState) {
        handleBottomSheetEvent(
            event = bottomSheetEventState,
            resource = resources,
            snackbarHostState = snackbarHostState,
            sheetState = sheetState,
            onConsumeEvent = bottomSheetViewModel::consumeEvent,
            onHideBottomSheet = onHideBottomSheet
        )
    }
    AppTheme {
        CompositionLocalProvider(LocalOnPlaylistClick provides bottomSheetViewModel::addTrackToPlaylist){
            trackState?.let { trackState ->
                AudioPlayerContent(
                    trackState = trackState,
                    playbackStateProvider = { playbackState.value },
                    onAddInPlaylistClick = onAddNewPlaylistClick,
                    onPlayerControlClick = viewModel::playerControl,
                    onAddToFavourite = viewModel::onFavoriteClicked,
                    bottomSheetContent = bottomSheetContent,
                    bottomSheetState = sheetState,
                    onHideBottomSheet = onHideBottomSheet,
                    onBackClick = onBackClick,
                    showBottomSheet = showBottomSheet,
                    onShowBottomSheet = onShowBottomSheet,
                    snackbarHostState = snackbarHostState
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AudioPlayerContent(
    trackState: PlayerUiModel,
    playbackStateProvider: () -> PlayerState,
    onAddInPlaylistClick: () -> Unit,
    onPlayerControlClick: () -> Unit,
    onAddToFavourite: () -> Unit,
    bottomSheetContent: BottomSheetContent,
    bottomSheetState: SheetState,
    onHideBottomSheet: () -> Unit,
    onBackClick: () -> Unit,
    showBottomSheet: Boolean,
    onShowBottomSheet: () -> Unit,
    snackbarHostState: SnackbarHostState
){
    Scaffold(
        topBar = {
            AppBar{
                NavigationIcon(onBackClick = onBackClick)
            }
        },
        snackbarHost = {
            if(!showBottomSheet){
                SnackbarHost(snackbarHostState)
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ){
            Spacer(Modifier.height(LocalAppDimens.current.paddingLarge))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = LocalAppDimens.current.paddingLarge),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AppCoverImage(
                    modifier = Modifier
                        .size(LocalAppDimens.current.imagePosterSize)
                        .clip(MaterialTheme.shapes.medium)
                    ,
                    model = trackState.trackImage,
                    placeholderRes = R.drawable.ic_placeholder_312,
                )
                Spacer(Modifier.height(LocalAppDimens.current.paddingLarge))
                Text(
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Start,
                    text = trackState.trackName,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1,
                    style = LocalAppTypography.current.medium22,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(LocalAppDimens.current.paddingMedium))
                Text(
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Start,
                    text = trackState.artistName,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1,
                    style = LocalAppTypography.current.medium14,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(LocalAppDimens.current.paddingLarge))
                PlayerControlsRow(
                    modifier = Modifier.fillMaxWidth(),
                    playbackStateProvider = playbackStateProvider,
                    showBottomSheet = onShowBottomSheet,
                    onPlayerControlClick = onPlayerControlClick,
                    onAddToFavourite = onAddToFavourite,
                    isFavourite = trackState.isFavourite
                )
                Spacer(Modifier.height(LocalAppDimens.current.paddingXSmall))
                TimerText(playbackStateProvider)
            }
            Spacer(Modifier.height(LocalAppDimens.current.paddingXLarge))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = LocalAppDimens.current.paddingStandard),
                verticalArrangement = Arrangement.spacedBy(LocalAppDimens.current.paddingStandard)
            ) {
                TrackDetailRow(
                    labelRes = R.string.duration,
                    value = trackState.trackDuration
                )
                trackState.albumName?.let { albumName ->
                    TrackDetailRow(
                        labelRes = R.string.album,
                        value = albumName
                    )
                }
                trackState.releaseDate?.let { releaseDate ->
                    TrackDetailRow(
                        labelRes = R.string.year,
                        value = releaseDate
                    )
                }
                TrackDetailRow(
                    labelRes = R.string.genre,
                    value = trackState.genre
                )
                TrackDetailRow(
                    labelRes = R.string.country,
                    value = trackState.country
                )
            }
            Spacer(Modifier.height(LocalAppDimens.current.paddingLarge))
        }
        if(showBottomSheet){
            AudioPlayerBottomSheetContent(
                onHideBottomSheet = onHideBottomSheet,
                bottomSheetContent = bottomSheetContent,
                sheetState = bottomSheetState,
                onAddNewPlaylistClick = onAddInPlaylistClick,
                snackBarHostState = snackbarHostState
            )
        }
    }
}

@Composable
fun TimerText(
    playbackStateProvider: () -> PlayerState
){
    Text(
        text = playbackStateProvider().progress,
        textAlign = TextAlign.Center,
        style = LocalAppTypography.current.medium14,
        color = MaterialTheme.colorScheme.onBackground
    )
}

@Composable
private fun PlayerControlsRow(
    modifier: Modifier = Modifier,
    playbackStateProvider: () -> PlayerState,
    showBottomSheet: () -> Unit,
    onPlayerControlClick: () -> Unit,
    onAddToFavourite: () -> Unit,
    isFavourite: Boolean
){
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ){
        ButtonActionTrack(
            modifier = Modifier.size(LocalAppDimens.current.audioPlayerActionSize),
            onClick = showBottomSheet,
            iconRes = R.drawable.ic_button_add_to_playlist_51
        )

        ButtonPlayerControl(
            modifier = Modifier.size(LocalAppDimens.current.playbackButtonSize),
            stateProvider = playbackStateProvider,
            onPlayerControlClick = onPlayerControlClick
        )

        ButtonActionTrack(
            modifier = Modifier.size(LocalAppDimens.current.audioPlayerActionSize),
            onClick = onAddToFavourite,
            isActive = isFavourite,
            iconRes =  R.drawable.ic_favourite_button_enable_51,
            inactiveIconRes = R.drawable.ic_button_add_to_favorite_51
        )
    }
}

@Composable
private fun ButtonActionTrack(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    iconRes: Int,
    isActive: Boolean = true,
    inactiveIconRes: Int = iconRes,
    isEnable: Boolean = true
){
    IconButton(
        modifier = modifier,
        onClick = onClick,
        enabled = isEnable
    ) {
        Icon(
            painter = painterResource(
                id = if(isActive) iconRes
                else inactiveIconRes
            ),
            contentDescription = null,
            tint = if(!isEnable) Color.LightGray else Color.Unspecified
        )
    }
}

@Composable
private fun ButtonPlayerControl(
    stateProvider: () -> PlayerState,
    onPlayerControlClick: () -> Unit,
    modifier: Modifier = Modifier
){
    val iconRes = when(stateProvider()){
        is PlayerState.Default,is PlayerState.Paused,is PlayerState.Prepared -> R.drawable.ic_button_play_music_100
        is PlayerState.Playing -> R.drawable.ic_button_pause_music_100
    }
    ButtonActionTrack(
        modifier = modifier,
        onClick = onPlayerControlClick,
        isEnable = stateProvider().buttonIsEnable,
        iconRes = iconRes
    )
}
@Composable
private fun TrackDetailRow(
    labelRes: Int,
    value: String
){
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ){
        Text(
            text = stringResource(labelRes),
            style = LocalAppTypography.current.regular13,
            color = YpGray
        )
        Spacer(modifier = Modifier.width(LocalAppDimens.current.paddingStandard))
        Text(
            modifier = Modifier.weight(1f),
            text = value,
            style = LocalAppTypography.current.regular13,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.End,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
private suspend fun handleBottomSheetEvent(
    event: BottomSheetEventState,
    resource: Resources,
    snackbarHostState: SnackbarHostState,
    sheetState: SheetState,
    onHideBottomSheet: () -> Unit,
    onConsumeEvent: () -> Unit,
){

    val message =  when(event){
        is BottomSheetEventState.AlreadyExists ->{
            resource.getString(R.string.track_is_already_in_playlist, event.title)
        }
        BottomSheetEventState.Default -> return
        is BottomSheetEventState.Error ->{
            resource.getString(event.resMessage)
        }
        is BottomSheetEventState.SuccessAdded -> {
            sheetState.hide()
            onHideBottomSheet()
            resource.getString(R.string.added_track_in_playlist_notification, event.title)
        }
    }
    snackbarHostState.showSnackbar(message = message)
    onConsumeEvent()
}

@OptIn(ExperimentalMaterial3Api::class)
@ThemePreviews
@Composable
private fun PreviewAudioPlayerContent() {
    val mockTrack = PlayerUiModel(
        trackName = "Yesterday (Remastered 2009)",
        artistName = "The Beatles",
        albumName = "Help!",
        releaseDate = "1965",
        genre = "Rock",
        country = "Великобритания",
        trackDuration = "05:35",
        trackImage = "",
        audioPreviewUrl = "",
        isFavourite = false,
        id = 1
    )

    AppTheme {
        AudioPlayerContent(
            trackState = mockTrack,
            playbackStateProvider = {PlayerState.Default(MusicService.DEFAULT_PROGRESS)},
            onAddInPlaylistClick = {},
            onPlayerControlClick = {},
            onAddToFavourite = {},
            bottomSheetContent = BottomSheetContent(emptyList()),
            bottomSheetState = rememberModalBottomSheetState(),
            onHideBottomSheet = {},
            onBackClick = {},
            showBottomSheet = false,
            onShowBottomSheet = {},
            snackbarHostState = remember { SnackbarHostState() }
        )
    }
}