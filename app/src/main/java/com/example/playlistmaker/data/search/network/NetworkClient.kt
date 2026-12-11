package com.example.playlistmaker.data.search.network

import com.example.playlistmaker.data.search.dto.Response
import com.example.playlistmaker.data.search.dto.TrackSearchRequest

interface NetworkClient {
    fun doRequest(request: TrackSearchRequest): Response
    fun cancelRequests()
}
