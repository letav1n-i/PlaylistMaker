package com.example.playlistmaker.di

import android.os.Handler
import android.os.Looper
import com.example.playlistmaker.domain.search.model.Track
import com.example.playlistmaker.ui.main.view_model.MainViewModel
import com.example.playlistmaker.ui.medialibrary.view_model.MediaLibraryViewModel
import com.example.playlistmaker.ui.player.view_model.AudioPlayerViewModel
import com.example.playlistmaker.ui.search.view_model.TracksViewModel
import com.example.playlistmaker.ui.settings.view_model.SettingsViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val viewModelModel = module {
    viewModel {
        MainViewModel()
    }

    viewModel {
        MediaLibraryViewModel()
    }

    viewModel {
        SettingsViewModel(
            sharingInteractor = get(),
            settingsInteractor = get()
        )
    }

    factory {
        Handler(Looper.getMainLooper())
    }

    viewModel {
        TracksViewModel(
            tracksInteractor = get(),
            searchHistoryInteractor = get(),
            handler = get()
        )
    }
    viewModel { (track: Track) ->
        AudioPlayerViewModel(
            track = track,
            playerInteractor = get(),
            handler = get()
        )
    }
}
