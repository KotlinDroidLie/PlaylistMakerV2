package com.practicum.playlistmaker.features.media.ui.activtiy.playlist_detail

import android.content.res.Resources
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.BottomSheetScaffoldState
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberStandardBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.features.media.ui.viewModel.playlist_detail.PlaylistDetailEvent
import com.practicum.playlistmaker.features.media.ui.viewModel.playlist_detail.PlaylistDetailViewModel
import com.practicum.playlistmaker.features.media.ui.viewModel.playlist_detail.PlaylistUiModel
import com.practicum.playlistmaker.features.search.domain.model.TrackModel
import com.practicum.playlistmaker.ui.components.AppBar
import com.practicum.playlistmaker.ui.components.AppCoverImage
import com.practicum.playlistmaker.ui.components.NavigationIcon
import com.practicum.playlistmaker.ui.components.TracksList
import com.practicum.playlistmaker.ui.components.previewTrackShort
import com.practicum.playlistmaker.ui.theme.AppTheme
import com.practicum.playlistmaker.ui.theme.LocalAppDimens
import com.practicum.playlistmaker.ui.theme.LocalAppTypography
import com.practicum.playlistmaker.ui.theme.ThemePreviews
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistDetailScreen(
    playlistId: Int,
    playlistViewModel: PlaylistDetailViewModel = koinViewModel {
        parametersOf(playlistId)
    },
    onBackClick: () -> Unit,
    onEditClick: () -> Unit,
    onTrackClick: (TrackModel) -> Unit
){
    val playlistUiModel by playlistViewModel.playlist.observeAsState(initial = PlaylistUiModel.default())
    val tracks by playlistViewModel.tracks.observeAsState(initial = emptyList())
    val scaffoldSheetState = rememberStandardBottomSheetState(
        initialValue = SheetValue.PartiallyExpanded,
        skipHiddenState = false,
    )
    val snackbarHostState = remember {SnackbarHostState()}
    val scaffoldState = rememberBottomSheetScaffoldState(
        bottomSheetState = scaffoldSheetState
    )
    var showBottomSheetMenu by remember{ mutableStateOf(false) }
    val onShowBottomSheetMenuChanged ={
        showBottomSheetMenu = true
    }
    val onHideBottomSheetMenu  = {
        showBottomSheetMenu = false
    }
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )
    var showDeletePlaylistDialog by remember { mutableStateOf(false) }
    val onShowDeletePlaylistDialog = {
        showDeletePlaylistDialog = true
    }
    val onHideDeletePlaylistDialog = {
        showDeletePlaylistDialog = false
    }
    var trackIdToDelete: Int? by remember { mutableStateOf(null) }
    val onShowDeleteTrackDialog = { track: TrackModel ->
        trackIdToDelete = track.trackId
    }
    val onHideDeleteTrackDialog  = {
        trackIdToDelete = null
    }
    val resource = LocalResources.current
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(playlistViewModel.event, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED){
            playlistViewModel.event.collect { event ->
                handleEvent(
                    event = event,
                    resource = resource,
                    snackbarHostState = snackbarHostState,
                    onBackClick = onBackClick
                )
            }
        }
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver{ _, event ->
            when(event){
                Lifecycle.Event.ON_RESUME -> {
                    playlistViewModel.loadPlaylist()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
    PlaylistDetailContent(
        playlistUiModel = playlistUiModel,
        tracks = tracks,
        onBackClick = onBackClick,
        scaffoldSheetState = scaffoldState,
        onShareClick = playlistViewModel::sharePlaylist,
        onShowBottomSheetMenu = onShowBottomSheetMenuChanged,
        showBottomSheetMenu = showBottomSheetMenu,
        onHideBottomSheetMenu = onHideBottomSheetMenu,
        snackBarHostState = snackbarHostState,
        onEditClick = onEditClick,
        onShowDeletePlaylistDialog = onShowDeletePlaylistDialog,
        sheetState = sheetState,
        showDeletePlaylistDialog = showDeletePlaylistDialog,
        onDeletePlaylistClick = playlistViewModel::deletePlaylist,
        onHideDeletePlaylistDialog = onHideDeletePlaylistDialog,
        onHideDeleteTrackDialog = onHideDeleteTrackDialog,
        trackIdToDelete = trackIdToDelete,
        onDeleteTrackClick = playlistViewModel::removeTrack,
        onTrackClick = onTrackClick,
        onLongTrackClick = onShowDeleteTrackDialog,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistDetailContent(
    playlistUiModel: PlaylistUiModel,
    tracks: List<TrackModel>,
    onBackClick: () -> Unit,
    scaffoldSheetState: BottomSheetScaffoldState,
    onShareClick: () -> Unit,
    onShowBottomSheetMenu: () -> Unit,
    showBottomSheetMenu: Boolean,
    onHideBottomSheetMenu: () -> Unit,
    snackBarHostState: SnackbarHostState,
    onEditClick: () -> Unit,
    onShowDeletePlaylistDialog: () -> Unit,
    sheetState: SheetState,
    showDeletePlaylistDialog: Boolean,
    onDeletePlaylistClick: () -> Unit,
    onHideDeletePlaylistDialog: () -> Unit,
    onHideDeleteTrackDialog: () -> Unit,
    trackIdToDelete: Int?,
    onDeleteTrackClick: (Int) -> Unit,
    onTrackClick: (TrackModel) -> Unit,
    onLongTrackClick: (TrackModel) -> Unit
    ){
    val currentColors = MaterialTheme.colorScheme
    val invertedColorScheme = currentColors.copy(
        onBackground = currentColors.background,
        onSurfaceVariant = currentColors.surface
    )
    Box {
        BottomSheetScaffold(
            sheetDragHandle = null,
            scaffoldState = scaffoldSheetState,
            sheetPeekHeight = LocalAppDimens.current.bottomSheetHeight,
            sheetShape = MaterialTheme.shapes.medium,
            topBar = {
                AppBar {
                    NavigationIcon(
                        onBackClick = onBackClick
                    )
                }
            },
            containerColor = MaterialTheme.colorScheme.background,
            sheetContainerColor = MaterialTheme.colorScheme.primary,
            sheetContent = {
                MaterialTheme(invertedColorScheme) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(LocalAppDimens.current.bottomSheetHeight),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        BottomSheetDefaults.DragHandle(
                            color = MaterialTheme.colorScheme.outline
                        )
                        PlaylistDetailSheetContent(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            models = tracks,
                            onClick = onTrackClick,
                            onLongClick = onLongTrackClick
                        )
                    }
                }
            },
            sheetSwipeEnabled = false,
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .padding(horizontal = LocalAppDimens.current.paddingStandard)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                AppCoverImage(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(horizontal = LocalAppDimens.current.paddingSmall)
                        .size(LocalAppDimens.current.imagePosterSize)
                        .clip(MaterialTheme.shapes.medium),
                    model = playlistUiModel.uri,
                    placeholderRes = R.drawable.ic_placeholder_312
                )
                Spacer(modifier = Modifier.height(LocalAppDimens.current.paddingXLarge))
                Text(
                    modifier = Modifier.fillMaxWidth(),
                    text = playlistUiModel.title,
                    style = LocalAppTypography.current.bold24,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Start,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                playlistUiModel.description?.let {
                    Spacer(modifier = Modifier.height(LocalAppDimens.current.paddingMedium))
                    Text(
                        modifier = Modifier.fillMaxWidth(),
                        text = playlistUiModel.description,
                        style = LocalAppTypography.current.bold24,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Start,
                    )
                }
                Spacer(modifier = Modifier.height(LocalAppDimens.current.paddingMedium))
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ){
                    Text(
                        modifier = Modifier.weight(1f, fill = false),
                        text = pluralStringResource(R.plurals.minutes, playlistUiModel.totalDuration, playlistUiModel.totalDuration),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onBackground,
                        style = LocalAppTypography.current.regular18
                    )
                    Icon(
                        painter = painterResource(R.drawable.ic_dot_13),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = pluralStringResource(R.plurals.tracks_count, playlistUiModel.totalTracks, playlistUiModel.totalTracks),
                        color = MaterialTheme.colorScheme.onBackground,
                        style = LocalAppTypography.current.regular18
                    )
                }
                Spacer(modifier = Modifier.height(LocalAppDimens.current.paddingStandard))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(LocalAppDimens.current.paddingStandard)
                ){
                    IconButton(
                        modifier = Modifier.size(LocalAppDimens.current.iconSize),
                        onClick = onShareClick
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_share_24),
                            contentDescription = null
                        )
                    }
                    IconButton(
                        modifier = Modifier.size(LocalAppDimens.current.iconSize),
                        onClick = { onShowBottomSheetMenu() }
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_more_24),
                            contentDescription = null
                        )
                    }
                }
                Spacer(modifier = Modifier.height(LocalAppDimens.current.paddingLarge))
            }
            if(showBottomSheetMenu){
                PlaylistDetailBottomSheetContent(
                    onHideBottomSheetMenu = onHideBottomSheetMenu,
                    snackbarHostState = snackBarHostState,
                    onShareClick = onShareClick,
                    onShowDeletePlaylistDialog = onShowDeletePlaylistDialog,
                    onEditClick = onEditClick,
                    sheetState = sheetState,
                    playlistUiModel = playlistUiModel,
                )
            }
            if(showDeletePlaylistDialog){
                DeletePlaylistDialog(
                    onDeletePlaylistClick = onDeletePlaylistClick,
                    onHideDeleteDialog = onHideDeletePlaylistDialog,
                )
            }
            trackIdToDelete?.let {
                DeleteTrackDialog(
                    trackIdToDelete = it,
                    onDeleteTrackClick = onDeleteTrackClick,
                    onHideDeleteTrackDialog = onHideDeleteTrackDialog
                )
            }
        }
        SnackbarHost(
            modifier = Modifier.align(Alignment.BottomCenter),
            hostState = snackBarHostState
        )
    }
}

@Composable
private fun PlaylistDetailSheetContent(
    modifier: Modifier = Modifier,
    models: List<TrackModel>,
    onClick: (TrackModel) -> Unit,
    onLongClick: (TrackModel) -> Unit
){
    TracksList(
        modifier = modifier.padding(horizontal = LocalAppDimens.current.paddingMedium),
        models = models,
        onTrackClick = onClick,
        onLongTrackClick = onLongClick
    )
}
@Composable
private fun DeletePlaylistDialog(
    onDeletePlaylistClick: () -> Unit,
    onHideDeleteDialog: () -> Unit
){
    AlertDialog(
        title = {
            Text(
                text = stringResource(R.string.delete_playlist)
            )
        },
        text = {
            Text(
                text = stringResource(R.string.playlist_detail_confirm_delete_dialog_title)
            )
        },
        onDismissRequest = onHideDeleteDialog,
        dismissButton = {
            Button(
                onClick = onHideDeleteDialog
            ) {
                Text(text = stringResource(R.string.playlist_detail_confirm_dialog_negative_button))
            }
        },
        confirmButton = {
            Button(
                onClick = onDeletePlaylistClick

            ) {
                Text(text = stringResource(R.string.playlist_detail_confirm_dialog_positive_button))
            }
        }
    )
}
@Composable
private fun DeleteTrackDialog(
    trackIdToDelete: Int,
    onDeleteTrackClick: (Int) -> Unit,
    onHideDeleteTrackDialog: () -> Unit
){
    AlertDialog(
        title = {
            Text(
                text = stringResource(R.string.playlist_detail_confirm_dialog_title)
            )
        },
        text = {
            Text(
                text = stringResource(R.string.playlist_detail_confirm_dialog_text)
            )
        },
        onDismissRequest = onHideDeleteTrackDialog,
        dismissButton = {
            Button(
                onClick = onHideDeleteTrackDialog
            ) {
                Text(text = stringResource(R.string.playlist_detail_confirm_dialog_negative_button))
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onDeleteTrackClick(trackIdToDelete)
                    onHideDeleteTrackDialog()
                }

            ) {
                Text(text = stringResource(R.string.playlist_detail_confirm_dialog_positive_button))
            }
        }
    )
}

private suspend fun handleEvent(
    event: PlaylistDetailEvent,
    resource: Resources,
    snackbarHostState: SnackbarHostState,
    onBackClick: () -> Unit
){
    when(event){
        is PlaylistDetailEvent.DeleteError ->{
            val message = resource.getString(event.resMessage)
            snackbarHostState.showSnackbar(message = message)
        }
        is PlaylistDetailEvent.ShareError -> {
            val message = event.message
            snackbarHostState.showSnackbar(message = message)
        }

        PlaylistDetailEvent.DeleteSuccess -> {
            onBackClick()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@ThemePreviews
@Composable
fun PreviewPlaylistDetailContent(){
     val previewPlaylistLong = PlaylistUiModel(
        id = 2,
        title = "Очень длинное название плейлиста для проверки переноса или обрезки текста в интерфейсе",
        description = "Подробное длинное описание плейлиста для проверки верстки",
        uri = null,
        totalTracks = 142,
        totalDuration = 530
    )

    AppTheme{
        PlaylistDetailContent(
            playlistUiModel = previewPlaylistLong,
            tracks = listOf(previewTrackShort, previewTrackShort),
            onBackClick = {},
            scaffoldSheetState = rememberBottomSheetScaffoldState(),
            onShareClick = { },
            onShowBottomSheetMenu = { },
            showBottomSheetMenu = true,
            onHideBottomSheetMenu = { },
            snackBarHostState = SnackbarHostState(),
            onEditClick = {},
            onDeletePlaylistClick = {},
            sheetState = rememberModalBottomSheetState(),
            onShowDeletePlaylistDialog = { },
            showDeletePlaylistDialog = false,
            onHideDeletePlaylistDialog = {},
            onHideDeleteTrackDialog = { },
            trackIdToDelete = null,
            onDeleteTrackClick = { },
            onTrackClick = { },
            onLongTrackClick = {}
        )
    }
}