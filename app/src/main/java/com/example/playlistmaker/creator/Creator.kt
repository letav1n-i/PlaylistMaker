package com.example.playlistmaker.creator

import android.content.Context
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.playlistmaker.data.local.appPreferences
import com.example.playlistmaker.data.search.network.RetrofitNetworkClient
import com.example.playlistmaker.data.player.impl.PlayerRepositoryImpl
import com.example.playlistmaker.data.search.impl.SearchHistoryRepositoryImpl
import com.example.playlistmaker.data.settings.impl.SettingsRepositoryImpl
import com.example.playlistmaker.data.search.impl.TracksRepositoryImpl
import com.example.playlistmaker.data.sharing.impl.ExternalNavigatorImpl
import com.example.playlistmaker.data.sharing.impl.SharingResourcesImpl
import com.example.playlistmaker.domain.player.PlayerInteractor
import com.example.playlistmaker.domain.search.SearchHistoryInteractor
import com.example.playlistmaker.domain.settings.SettingsInteractor
import com.example.playlistmaker.domain.search.TracksInteractor
import com.example.playlistmaker.domain.player.impl.PlayerInteractorImpl
import com.example.playlistmaker.domain.search.impl.SearchHistoryInteractorImpl
import com.example.playlistmaker.domain.settings.impl.SettingsInteractorImpl
import com.example.playlistmaker.domain.search.impl.TracksInteractorImpl
import com.example.playlistmaker.domain.search.model.Track
import com.example.playlistmaker.domain.sharing.SharingInteractor
import com.example.playlistmaker.domain.sharing.impl.SharingInteractorImpl
import com.example.playlistmaker.ui.player.view_model.AudioPlayerViewModel
import com.example.playlistmaker.ui.search.view_model.TracksViewModel
import com.example.playlistmaker.ui.settings.view_model.SettingsViewModel
import com.google.gson.Gson

object Creator {
    fun providePlayerInteractor(): PlayerInteractor = PlayerInteractorImpl(
        PlayerRepositoryImpl()
    )

    fun provideSearchHistoryInteractor(context: Context): SearchHistoryInteractor =
        SearchHistoryInteractorImpl(
            SearchHistoryRepositoryImpl(
                appPreferences(context), Gson()
            )
        )

    fun provideSettingsInteractor(context: Context): SettingsInteractor =
        SettingsInteractorImpl(
            SettingsRepositoryImpl(appPreferences(context))
        )

    fun provideTracksInteractor(): TracksInteractor {
        val repository = TracksRepositoryImpl(RetrofitNetworkClient())
        return TracksInteractorImpl(repository)
    }

    private fun provideSharingInteractor(context: Context): SharingInteractor {
        val applicationContext = context.applicationContext
        return SharingInteractorImpl(
            externalNavigator = ExternalNavigatorImpl(applicationContext),
            sharingResources = SharingResourcesImpl(applicationContext)
        )
    }

    fun provideSettingsViewModelFactory(context: Context): ViewModelProvider.Factory =
        viewModelFactory {
            initializer {
                SettingsViewModel(
                    sharingInteractor = provideSharingInteractor(context),
                    settingsInteractor = provideSettingsInteractor(context)
                )
            }
        }

    fun provideAudioPlayerFactory(track: Track): ViewModelProvider.Factory =
        viewModelFactory {
            initializer {
                AudioPlayerViewModel(
                    track = track,
                    playerInteractor = providePlayerInteractor()
                )
            }
        }

    fun providerSearchFactory(context: Context): ViewModelProvider.Factory =
        viewModelFactory {
            initializer {
                TracksViewModel(
                    tracksInteractor = provideTracksInteractor(),
                    searchHistoryInteractor = provideSearchHistoryInteractor(context)
                )
            }
        }
}
