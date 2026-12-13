package com.example.playlistmaker.domain.search.model

sealed interface SearchResult {
    data class Success(val tracks: List<Track>) : SearchResult
    data object Error : SearchResult
}
