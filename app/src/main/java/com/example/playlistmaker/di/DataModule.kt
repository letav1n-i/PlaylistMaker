package com.example.playlistmaker.di

import android.content.SharedPreferences
import android.media.MediaPlayer
import com.example.playlistmaker.data.local.appPreferences
import com.example.playlistmaker.data.search.network.NetworkClient
import com.example.playlistmaker.data.search.network.RetrofitNetworkClient
import com.example.playlistmaker.data.search.network.TracksApiService
import com.example.playlistmaker.data.sharing.impl.ExternalNavigatorImpl
import com.example.playlistmaker.data.sharing.impl.SharingResourcesImpl
import com.example.playlistmaker.domain.sharing.ExternalNavigator
import com.example.playlistmaker.domain.sharing.SharingResources
import com.google.gson.Gson
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

private const val TRACK_BASE_URL = "https://itunes.apple.com"

val dataModule = module {
    single<SharedPreferences> {
        appPreferences(androidContext())
    }

    single<ExternalNavigator> {
        ExternalNavigatorImpl(androidContext())
    }

    single<SharingResources> {
        SharingResourcesImpl(androidContext())
    }

    single<TracksApiService> {
        Retrofit.Builder()
            .baseUrl(TRACK_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TracksApiService::class.java)
    }

    factory { Gson() }

    factory<NetworkClient> {
        RetrofitNetworkClient(get())
    }

    factory {
        MediaPlayer()
    }
}
