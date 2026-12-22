package com.example.playlistmaker.ui.medialibrary.view_model

import androidx.annotation.StringRes
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.playlistmaker.R

data class MediaLibraryUiState(
    @StringRes val messageResId: Int
)

class MediaLibraryViewModel : ViewModel() {
    val state: LiveData<MediaLibraryUiState> =
        MutableLiveData(MediaLibraryUiState(messageResId = R.string.media_library))
}
