package com.practicum.playlistmaker.features.search.ui.view_model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.features.media.domain.api.IFavouriteInteractor
import com.practicum.playlistmaker.features.search.domain.model.TrackModel
import com.practicum.playlistmaker.features.search.domain.api.usecase.IHistoryUseCase
import com.practicum.playlistmaker.features.search.domain.api.usecase.ISearchTracksUseCase
import com.practicum.playlistmaker.features.search.domain.api.usecase.SearchResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class SearchViewModel(
    private val historyUseCase: IHistoryUseCase,
    private val searchTracksUseCase: ISearchTracksUseCase,
    private val favouriteInteractor: IFavouriteInteractor
) : ViewModel() {
    private val _query = MutableStateFlow<String>("")
    val query: StateFlow<String> = _query
    private val _isFocus = MutableStateFlow<Boolean>(false)
    private val isFocus: StateFlow<Boolean> = _isFocus
    private val historyTracks = MutableStateFlow<List<TrackModel>>(emptyList())
    private val _state = MutableStateFlow<SearchState>(SearchState.Default)
    val state: StateFlow<SearchState> = _state

    init {
        observeSearchQuery()
        refreshHistory()
        observeFavouriteChanges()
        observeHistoryState()
    }
    private var lastSearchText: String = ""
    private var lastErrorSearch: String? = null
    private var searchJob: Job? = null
    fun saveToHistory(track: TrackModel) {
        historyUseCase.saveToHistory(track)
        refreshHistory()
    }
    fun clearHistory() {
        historyUseCase.clearHistory()
        refreshHistory()
    }
    fun onFocusChanged(newFocus: Boolean){
        _isFocus.value = newFocus
    }
    fun onQueryChanged(newQuery: String){
        _query.value = newQuery
    }
    fun clearQuery(){
        _query.value = ""
    }
    private fun observeSearchQuery(){
        viewModelScope.launch {
            query.collect { query ->
                searchDebounce(query)
            }
        }
    }
    private fun observeHistoryState() {
        viewModelScope.launch {
            combine(isFocus, query, historyTracks) { hasFocus, currentQuery, history ->
                Triple(hasFocus, currentQuery, history)
            }.collect { (hasFocus, currentQuery, history) ->
                if (currentQuery.isEmpty()) {
                    searchJob?.cancel()
                    if (hasFocus && history.isNotEmpty()) {
                        renderState(SearchState.HistoryResult(history))
                    } else {
                        renderState(SearchState.Default)
                    }
                }
            }
        }
    }

    private fun observeFavouriteChanges() {
        viewModelScope.launch {
            favouriteInteractor.getTracks().collect { favouriteTracks ->
                val currentState = _state.value
                if (currentState is SearchState.SearchResult) {
                    val tracksFavouriteIds = favouriteTracks.map { track ->
                        track.trackId
                    }
                    applyFavouriteStatus(tracksFavouriteIds, currentState)
                }
            }
        }
    }

    private fun applyFavouriteStatus(favouriteIds: List<Int>, currentState: SearchState.SearchResult) {
        val updatedTracks = currentState.tracks.map { track ->
            track.copy(isFavourite = track.trackId in favouriteIds)
        }
        val state = SearchState.SearchResult(updatedTracks)
        renderState(state)
    }

    private suspend fun executeSearch(searchText: String) {
        renderState(SearchState.Loading)
        searchTracksUseCase.searchTracks(searchText).collect { result: SearchResult ->
            processResult(result, searchText)
        }
    }

    private fun processResult(result: SearchResult, searchText: String){
        when(result){
            is SearchResult.Success -> {
                if(result.tracks.isNullOrEmpty()){
                    renderState(SearchState.Empty(R.string.nothing_found))
                } else{
                    renderState(SearchState.SearchResult(result.tracks))
                }
                lastErrorSearch = null
            }
            is SearchResult.Error -> {
                renderState(SearchState.Error(R.string.connection_problems))
                lastErrorSearch = searchText
            }
        }
    }

    private fun searchDebounce(text: String) {
        if (lastSearchText == text) {
            return
        }
        lastSearchText = text
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(SEARCH_DELAY.milliseconds)
            if (lastSearchText.isNotEmpty()) {
                executeSearch(lastSearchText)
            }
        }
    }

    fun retryErrorSearch() {
        val lastError = lastErrorSearch
        if (lastError != null) {
            lastSearchText = lastError
            searchJob?.cancel()
            searchJob = viewModelScope.launch {
                if (lastSearchText.isNotEmpty()) {
                    executeSearch(lastSearchText)
                }
            }
        }
    }

    private fun renderState(state: SearchState) {
        _state.value = state
    }

    private fun refreshHistory(){
        viewModelScope.launch {
            val history = historyUseCase.getHistory()
            renderHistoryTracks(history)
        }
    }

    private fun renderHistoryTracks(history: List<TrackModel>){
        historyTracks.value = history
    }

    companion object {
        private const val SEARCH_DELAY = 2000L
    }
}