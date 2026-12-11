package com.example.playlistmaker.ui.search.view_model

import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.playlistmaker.domain.search.SearchHistoryInteractor
import com.example.playlistmaker.domain.search.TracksInteractor
import com.example.playlistmaker.domain.search.model.SearchResult
import com.example.playlistmaker.domain.search.model.Track
import com.example.playlistmaker.ui.common.SingleLiveEvent

class TracksViewModel(
    private val tracksInteractor: TracksInteractor,
    private val searchHistoryInteractor: SearchHistoryInteractor
) : ViewModel() {

    private val stateLiveData = MutableLiveData(SearchUiState())
    private val openPlayerEvent = SingleLiveEvent<Track>()

    fun observeState(): LiveData<SearchUiState> = stateLiveData

    fun observeOpenPlayer(): LiveData<Track> = openPlayerEvent

    private val handler = Handler(Looper.getMainLooper())
    private var searchGeneration = 0
    private var historyTracks = searchHistoryInteractor.getHistory()
    private var isSearchFocused = false
    private var lastTrackClickTime: Long? = null

    fun restoreQuery(savedQuery: String) {
        if (savedQuery.isNotEmpty() && stateLiveData.value?.query.isNullOrEmpty()) {
            search(savedQuery)
        }
    }

    fun search(query: String) {
        cancelPendingSearch()
        val generation = searchGeneration

        if (query.isBlank()) {
            stateLiveData.value = SearchUiState(query, SearchContent.Empty)
            return
        }

        stateLiveData.value = SearchUiState(query, SearchContent.Loading)

        tracksInteractor.searchTracks(query, object : TracksInteractor.TracksConsumer {
            override fun consume(result: SearchResult) {
                handler.post {

                    if (generation != searchGeneration) return@post
                    val content = when (result) {
                        is SearchResult.Success -> {
                            if (result.tracks.isEmpty()) {
                                SearchContent.Empty
                            } else {
                                SearchContent.Results(result.tracks)
                            }
                        }

                        SearchResult.Error -> SearchContent.Error
                    }

                    stateLiveData.value = SearchUiState(query, content)
                }
            }
        })
    }

    private val searchRunnable = Runnable {
        stateLiveData.value?.let { search(it.query) }
    }

    fun onQueryChanged(query: String) {
        val currentState = stateLiveData.value ?: return
        if (currentState.query == query) return

        cancelPendingSearch()

        val content = when (val previousContent = currentState.content) {
            is SearchContent.Results -> previousContent
            else -> SearchContent.Idle
        }
        stateLiveData.value = currentState.copy(
            query = query,
            content = contentWithHistory(query, content)
        )

        if (query.isNotBlank()) {
            handler.postDelayed(searchRunnable, SEARCH_DEBOUNCE_DELAY)
        }
    }

    fun onSearchFocusChanged(hasFocus: Boolean) {
        isSearchFocused = hasFocus
        updateHistoryVisibility()
    }

    fun onClearHistoryClicked() {
        searchHistoryInteractor.clearHistory()
        historyTracks = emptyList()
        updateHistoryVisibility()
    }

    fun onClearQueryClicked() {
        cancelPendingSearch()
        stateLiveData.value = SearchUiState(
            query = "",
            content = contentWithHistory("", SearchContent.Idle)
        )
    }

    fun onSearchResultClicked(track: Track) {
        if (!canOpenTrack()) return

        historyTracks = searchHistoryInteractor.addTrack(track)
        openPlayerEvent.value = track
    }

    fun onHistoryTrackClicked(track: Track) {
        if (!canOpenTrack()) return

        openPlayerEvent.value = track
    }

    private fun canOpenTrack(): Boolean {
        val now = SystemClock.elapsedRealtime()
        val previousClick = lastTrackClickTime

        if (previousClick != null && now - previousClick < CLICK_DEBOUNCE_DELAY) {
            return false
        }

        lastTrackClickTime = now
        return true
    }

    private fun updateHistoryVisibility() {
        val state = stateLiveData.value ?: return
        val content = contentWithHistory(state.query, state.content)

        if (content != state.content) {
            stateLiveData.value = state.copy(content = content)
        }
    }

    private fun contentWithHistory(query: String, content: SearchContent): SearchContent {
        if (isSearchFocused && query.isEmpty() && historyTracks.isNotEmpty()) {
            return SearchContent.History(historyTracks)
        }

        return if (content is SearchContent.History) SearchContent.Idle else content
    }

    private fun cancelPendingSearch() {
        handler.removeCallbacks(searchRunnable)
        searchGeneration++
        tracksInteractor.cancelSearch()
    }

    override fun onCleared() {
        searchGeneration++
        handler.removeCallbacksAndMessages(null)
        tracksInteractor.release()

        super.onCleared()
    }

    private companion object {
        private const val SEARCH_DEBOUNCE_DELAY = 2000L
        private const val CLICK_DEBOUNCE_DELAY = 1000L
    }

}
