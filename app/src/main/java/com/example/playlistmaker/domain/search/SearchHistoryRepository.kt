package com.example.playlistmaker.domain.search

import com.example.playlistmaker.domain.search.model.Track

interface SearchHistoryRepository {
    fun getHistory(): List<Track>
    fun saveHistory(tracks: List<Track>)
}
