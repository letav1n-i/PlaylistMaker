package com.example.playlistmaker.data.search.network

import com.example.playlistmaker.data.search.dto.TrackSearchResponse
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Query

interface TracksApiService {

    @GET("search")
    fun search(
        @Query("entity") entity: String = "song",
        @Query("term") term: String
    ): Call<TrackSearchResponse>
}
