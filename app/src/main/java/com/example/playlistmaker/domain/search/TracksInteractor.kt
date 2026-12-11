package com.example.playlistmaker.domain.search

import com.example.playlistmaker.domain.search.model.SearchResult

interface TracksInteractor {
    fun searchTracks(query: String, consumer: TracksConsumer)
    fun cancelSearch()
    fun release()

    interface TracksConsumer {
        fun consume(result: SearchResult)
    }
}
