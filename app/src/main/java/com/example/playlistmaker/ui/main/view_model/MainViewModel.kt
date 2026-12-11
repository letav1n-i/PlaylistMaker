package com.example.playlistmaker.ui.main.view_model

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import com.example.playlistmaker.ui.common.SingleLiveEvent

class MainViewModel() : ViewModel() {

    private val navigation = SingleLiveEvent<MainDestination>()
    fun observeNavigation(): LiveData<MainDestination> = navigation


    fun onSearchClicked() {
        navigation.value = MainDestination.SEARCH
    }

    fun onMediaLibraryClicked() {
        navigation.value = MainDestination.MEDIA_LIBRARY
    }

    fun onSettingsClicked() {
        navigation.value = MainDestination.SETTINGS
    }

    enum class MainDestination {
        SEARCH,
        MEDIA_LIBRARY,
        SETTINGS
    }
}
