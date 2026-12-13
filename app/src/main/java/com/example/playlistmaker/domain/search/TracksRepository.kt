package com.example.playlistmaker.domain.search

import com.example.playlistmaker.domain.search.model.SearchResult

interface TracksRepository {
    fun searchTracks(query: String): SearchResult
    fun cancelSearch()
}
