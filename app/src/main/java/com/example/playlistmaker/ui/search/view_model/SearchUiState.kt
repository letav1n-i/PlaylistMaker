package com.example.playlistmaker.ui.search.view_model

import com.example.playlistmaker.domain.search.model.Track

data class SearchUiState(
    val query: String = "",
    val content: SearchContent = SearchContent.Idle
)

sealed interface SearchContent {
    data object Idle : SearchContent
    data object Loading : SearchContent
    data object Empty : SearchContent
    data object Error : SearchContent
    data class Results(val tracks: List<Track>) : SearchContent
    data class History(val tracks: List<Track>) : SearchContent
}