package com.example.playlistmaker.data.search.impl

import com.example.playlistmaker.data.search.network.NetworkClient
import com.example.playlistmaker.data.search.dto.TrackSearchRequest
import com.example.playlistmaker.data.search.dto.TrackSearchResponse
import com.example.playlistmaker.data.search.mapper.toDomain
import com.example.playlistmaker.domain.search.TracksRepository
import com.example.playlistmaker.domain.search.model.SearchResult

class TracksRepositoryImpl(
    private val networkClient: NetworkClient
) : TracksRepository {

    override fun cancelSearch() = networkClient.cancelRequests()

    override fun searchTracks(query: String): SearchResult {
        val response = networkClient.doRequest(TrackSearchRequest(query))

        if (response.resultCode != 200 || response !is TrackSearchResponse) {
            return SearchResult.Error
        }

        val tracks = response.results.orEmpty().filterNotNull().map { it.toDomain() }

        return SearchResult.Success(tracks)
    }
}
