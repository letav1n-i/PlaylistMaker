package com.example.playlistmaker.creator

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import com.example.playlistmaker.ui.settings.view_model.SettingsViewModel

class App : Application() {

    private val settingsViewModelStore = ViewModelStore()

    val settingsViewModel: SettingsViewModel by lazy {
        val factory = Creator.provideSettingsViewModelFactory(this)
        ViewModelProvider(settingsViewModelStore, factory)[SettingsViewModel::class.java]
    }

    override fun onCreate() {
        super.onCreate()

        settingsViewModel.observeTheme().value?.let(::switchTheme)
    }

    fun switchTheme(darkThemeEnabled: Boolean) {
        AppCompatDelegate.setDefaultNightMode(
            if (darkThemeEnabled) {
                AppCompatDelegate.MODE_NIGHT_YES
            } else {
                AppCompatDelegate.MODE_NIGHT_NO
            }
        )
    }
}
