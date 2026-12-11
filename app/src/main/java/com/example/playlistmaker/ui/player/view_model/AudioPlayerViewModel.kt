package com.example.playlistmaker.ui.player.view_model

import android.os.Handler
import android.os.Looper
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.playlistmaker.domain.player.PlayerInteractor
import com.example.playlistmaker.domain.player.model.PlayerState
import com.example.playlistmaker.domain.search.model.Track

class AudioPlayerViewModel(
    track: Track,
    private val playerInteractor: PlayerInteractor
) : ViewModel() {

    private val trackLiveData = MutableLiveData(track)
    private val playbackLiveData = MutableLiveData(
        PlaybackUiState(
            playerState = playerInteractor.state,
            positionMillis = 0
        )
    )

    fun observeTrack(): LiveData<Track> = trackLiveData

    fun observePlayback(): LiveData<PlaybackUiState> = playbackLiveData


    private val handler = Handler(Looper.getMainLooper())

    private val progressUpdater = object : Runnable {
        override fun run() {
            if (playerInteractor.state != PlayerState.PLAYING) return

            playbackLiveData.value = PlaybackUiState(
                playerState = PlayerState.PLAYING,
                positionMillis = playerInteractor.getCurrentPosition()
            )

            handler.postDelayed(this, PROGRESS_UPDATE_DELAY_MILLIS)
        }
    }

    fun onPlayClicked() {
        when (playerInteractor.state) {
            PlayerState.PLAYING -> pausePlayback()
            PlayerState.PREPARED, PlayerState.PAUSED -> {
                playerInteractor.play()
                handler.removeCallbacks(progressUpdater)
                progressUpdater.run()
            }
            else -> Unit
        }
    }

    fun onScreenPaused() {
        pausePlayback()
    }

    private fun pausePlayback() {
        if (playerInteractor.state != PlayerState.PLAYING) return

        playerInteractor.pause()
        handler.removeCallbacks(progressUpdater)

        playbackLiveData.value = PlaybackUiState(
            playerState = PlayerState.PAUSED,
            positionMillis = playbackLiveData.value?.positionMillis ?: 0
        )
    }


    init {
        val previewUrl = track.previewUrl
        if (!previewUrl.isNullOrBlank()) {
            playbackLiveData.value = PlaybackUiState(
                playerState = PlayerState.PREPARING,
                positionMillis = 0
            )

            playerInteractor.prepare(previewUrl) { state ->
                handler.removeCallbacks(progressUpdater)

                val positionMillis = if (state == PlayerState.PREPARED) {
                    0
                } else {
                    playbackLiveData.value?.positionMillis ?: 0
                }

                playbackLiveData.value = PlaybackUiState(
                    playerState = state,
                    positionMillis = positionMillis
                )
            }
        }
    }

    override fun onCleared() {
        handler.removeCallbacks(progressUpdater)
        playerInteractor.release()
        super.onCleared()
    }

    data class PlaybackUiState(
        val playerState: PlayerState,
        val positionMillis: Int
    )

    private companion object {
        const val PROGRESS_UPDATE_DELAY_MILLIS = 200L
    }
}
