package com.practicum.playlistmaker.features.search.ui.activtiy

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.features.search.domain.model.TrackModel
import com.practicum.playlistmaker.features.search.ui.view_model.SearchState
import com.practicum.playlistmaker.features.search.ui.view_model.SearchViewModel
import com.practicum.playlistmaker.ui.components.AppBar
import com.practicum.playlistmaker.ui.components.LocalOnTrackClick
import com.practicum.playlistmaker.ui.components.MediaIsEmptyMessage
import com.practicum.playlistmaker.ui.components.TracksList
import com.practicum.playlistmaker.ui.components.previewTrackLong
import com.practicum.playlistmaker.ui.components.previewTrackShort
import com.practicum.playlistmaker.ui.theme.AppTheme
import com.practicum.playlistmaker.ui.theme.LocalAppDimens
import com.practicum.playlistmaker.ui.theme.LocalAppTypography
import com.practicum.playlistmaker.ui.theme.ThemePreviews
import com.practicum.playlistmaker.ui.theme.YpBlack
import org.koin.androidx.compose.koinViewModel
@Composable
fun SearchScreen(
    viewModel: SearchViewModel = koinViewModel(),
    onTrackClick: (TrackModel) -> Unit
){
    val state by viewModel.state.collectAsStateWithLifecycle(initialValue = SearchState.Default)
    val query = viewModel.query.collectAsStateWithLifecycle(initialValue = "")
    val handleTrackClick: (TrackModel) -> Unit = remember(viewModel,onTrackClick) {
        { track ->
            viewModel.saveToHistory(track)
            onTrackClick(track)
        }
    }
    AppTheme {
        CompositionLocalProvider(LocalOnTrackClick provides handleTrackClick) {
            SearchScreenContent(
                state = state,
                queryProvider = { query.value },
                onFocusChange = viewModel::onFocusChanged,
                onQueryChanged = viewModel::onQueryChanged,
                onClearQueryClick = viewModel::clearQuery,
                onErrorClick = viewModel::retryErrorSearch,
                onHistoryClearClick = viewModel::clearHistory,
                onHistoryTrackClick = onTrackClick
            )
        }
    }
}

@Composable
private fun SearchScreenContent(
    state: SearchState,
    queryProvider: () -> String,
    onQueryChanged: (String) -> Unit,
    onFocusChange: (Boolean) -> Unit,
    onClearQueryClick: () -> Unit,
    onErrorClick: () -> Unit,
    onHistoryClearClick: () -> Unit,
    onHistoryTrackClick: (TrackModel) -> Unit
){
    Scaffold(
        topBar = { AppBar(R.string.text_search) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)

        ) {
            SearchTextField(
                modifier = Modifier.padding(horizontal = LocalAppDimens.current.paddingStandard, vertical = LocalAppDimens.current.paddingSmall),
                queryProvider = queryProvider,
                onQueryChanged = onQueryChanged,
                onClearClick = onClearQueryClick,
                onFocusChange = onFocusChange
            )
            when(state){
                is SearchState.Empty -> {
                    MediaIsEmptyMessage(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(LocalAppDimens.current.statusSearchMarginTop),
                        textRes = state.emptyMessage
                    )
                }
                is SearchState.Error -> {
                    SearchErrorMessage(
                        modifier = Modifier
                            .fillMaxSize()
                            .align(Alignment.CenterHorizontally)
                            .padding(top = LocalAppDimens.current.statusSearchMarginTop),
                        textRes = state.errorMessage,
                        onClick = onErrorClick
                    )
                }
                is SearchState.HistoryResult ->{
                    CompositionLocalProvider(LocalOnTrackClick provides onHistoryTrackClick) {
                        SearchHistory(
                            modifier = Modifier.padding(top = LocalAppDimens.current.paddingXLarge),
                            models = state.tracks,
                            onHistoryClearClick = onHistoryClearClick
                        )
                    }
                }
                SearchState.Loading -> {
                    LoadingIndicator(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(top = LocalAppDimens.current.paddingLoadingIndicator)
                    )
                }
                is SearchState.SearchResult ->{
                    TracksList(
                        modifier = Modifier.padding(horizontal = LocalAppDimens.current.paddingMedium),
                        models = state.tracks
                    )
                }
                SearchState.Default -> Unit
            }
        }
    }
}
@Composable
private fun SearchHistory(
    modifier: Modifier = Modifier,
    models: List<TrackModel>,
    onHistoryClearClick: () -> Unit,
){
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        Text(
            text = stringResource(R.string.looked_for),
            style = LocalAppTypography.current.medium19,
            color = MaterialTheme.colorScheme.onBackground
        )
        TracksList(
            modifier = Modifier
                .weight(1f, fill = false)
                .padding(horizontal = LocalAppDimens.current.paddingStandard)
                .padding(top = LocalAppDimens.current.paddingSmall),
            models = models
        )
        Button(
            modifier = Modifier.padding(vertical = LocalAppDimens.current.paddingLarge),
            onClick = onHistoryClearClick,
        ) {
            Text(
                text = stringResource(R.string.clear_history),
                style = LocalAppTypography.current.medium14,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}
@Composable
private fun SearchErrorMessage(
    modifier: Modifier = Modifier,
    textRes: Int,
    onClick: () -> Unit
){
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(R.drawable.ic_search_connection_problems_120),
            contentDescription = null
        )
        Text(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = LocalAppDimens.current.paddingStandard),
            text = stringResource(textRes),
            textAlign = TextAlign.Center,
            style = LocalAppTypography.current.medium19,
            color = MaterialTheme.colorScheme.onBackground
        )
        Button(
            modifier = Modifier.padding(top = LocalAppDimens.current.paddingLarge),
            onClick = onClick,
        ) {
            Text(
                text = stringResource(R.string.refresh),
                style = LocalAppTypography.current.medium14,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}
@Composable
private fun LoadingIndicator(modifier: Modifier = Modifier){
    CircularProgressIndicator(
        modifier = modifier,
        color = MaterialTheme.colorScheme.secondary
    )
}
@Composable
private fun SearchTextField(
    modifier: Modifier = Modifier,
    queryProvider: () -> String,
    onQueryChanged: (String) -> Unit,
    onFocusChange: (Boolean) -> Unit,
    onClearClick: () -> Unit
){
    val focusManager = LocalFocusManager.current
    TextField(
        modifier = modifier
            .fillMaxWidth()
            .onFocusChanged { focusState ->
                onFocusChange(focusState.isFocused)
            },
        value = queryProvider(),
        onValueChange = onQueryChanged,
        singleLine = true,
        shape = MaterialTheme.shapes.medium,
        placeholder = { SearchTextHint() },
        leadingIcon = { SearchLeadingIcon() },
        trailingIcon = {
            if(queryProvider().isNotEmpty()){
                SearchClearIcon(
                    onClick = onClearClick,
                ){
                    focusManager.clearFocus()
                }
            }
        },
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            focusedTextColor = YpBlack,
            unfocusedTextColor = YpBlack,
            cursorColor = MaterialTheme.colorScheme.secondary
        )
    )
}

@Composable
private fun SearchClearIcon(
    onClick: () -> Unit,
    focusAction: () -> Unit = {}
){
    IconButton(
        onClick = {
            onClick()
            focusAction()
        }
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_clear_40x36),
            tint = MaterialTheme.colorScheme.outline,
            contentDescription = null
        )
    }
}

@Composable
private fun SearchLeadingIcon(){
    Icon(
        painter = painterResource(R.drawable.ic_search_16),
        tint = MaterialTheme.colorScheme.outline,
        contentDescription = null,
    )
}
@Composable
private fun SearchTextHint(){
    Text(
        text = stringResource(R.string.text_search),
        style = LocalAppTypography.current.regular16,
        color = MaterialTheme.colorScheme.outline
    )
}


@ThemePreviews
@Composable
private fun PreviewSearchDefault() {
    AppTheme {
        SearchScreenContent(
            state = SearchState.Default,
            queryProvider = {""},
            onQueryChanged = {},
            onFocusChange = {},
            onClearQueryClick = {},
            onErrorClick = {},
            onHistoryClearClick = {},
            onHistoryTrackClick = {}
        )
    }
}

@ThemePreviews
@Composable
private fun PreviewSearchLoading() {
    AppTheme {
        SearchScreenContent(
            state = SearchState.Loading,
            queryProvider = {"Nirvana"},
            onQueryChanged = {},
            onFocusChange = {},
            onClearQueryClick = {},
            onErrorClick = {},
            onHistoryClearClick = {},
            onHistoryTrackClick = {}
        )
    }
}

@ThemePreviews
@Composable
private fun PreviewSearchResult() {
    AppTheme {
        SearchScreenContent(
            state = SearchState.SearchResult(listOf(previewTrackLong, previewTrackShort)),
            queryProvider = {"Nirvana"},
            onQueryChanged = {},
            onFocusChange = {},
            onClearQueryClick = {},
            onErrorClick = {},
            onHistoryClearClick = {},
            onHistoryTrackClick = {}
        )
    }
}

@ThemePreviews
@Composable
private fun PreviewSearchHistory() {
    AppTheme {
        SearchScreenContent(
            state = SearchState.HistoryResult(listOf(previewTrackLong, previewTrackShort)),
            queryProvider = {""},
            onQueryChanged = {},
            onFocusChange = {},
            onClearQueryClick = {},
            onErrorClick = {},
            onHistoryClearClick = {},
            onHistoryTrackClick = {}
        )
    }
}

@ThemePreviews
@Composable
private fun PreviewSearchEmpty() {
    AppTheme {
        SearchScreenContent(
            state = SearchState.Empty(R.string.nothing_found),
            queryProvider = {"Abcdefg"},
            onQueryChanged = {},
            onFocusChange = {},
            onClearQueryClick = {},
            onErrorClick = {},
            onHistoryClearClick = {},
            onHistoryTrackClick = {}
        )
    }
}

@ThemePreviews
@Composable
private fun PreviewSearchError() {
    AppTheme {
        SearchScreenContent(
            state = SearchState.Error(R.string.connection_problems),
            queryProvider = {"Nirvana"},
            onQueryChanged = {},
            onFocusChange = {},
            onClearQueryClick = {},
            onErrorClick = {},
            onHistoryClearClick = {},
            onHistoryTrackClick = {}
        )
    }
}