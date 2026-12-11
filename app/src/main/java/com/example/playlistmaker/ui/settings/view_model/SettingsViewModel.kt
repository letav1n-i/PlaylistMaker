package com.example.playlistmaker.ui.settings.view_model

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.playlistmaker.domain.settings.SettingsInteractor
import com.example.playlistmaker.domain.sharing.SharingInteractor

class SettingsViewModel(
    private val sharingInteractor: SharingInteractor,
    private val settingsInteractor: SettingsInteractor
) : ViewModel() {
    private val themeLiveData = MutableLiveData(
        settingsInteractor.isDarkThemeEnabled()
    )

    fun observeTheme() : LiveData<Boolean> = themeLiveData

    fun onThemeChanged(checked: Boolean) {
        if (themeLiveData.value == checked) return

        settingsInteractor.setDarkThemeEnabled(checked)
        themeLiveData.value = checked
    }

    fun onShareAppClicked() {
        sharingInteractor.shareApp()
    }

    fun onWriteSupportClicked() {
        sharingInteractor.openSupport()
    }

    fun onOpenUserAgreementClicked() {
        sharingInteractor.openTerms()
    }
}
