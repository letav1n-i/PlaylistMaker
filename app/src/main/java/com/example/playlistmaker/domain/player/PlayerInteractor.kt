package com.example.playlistmaker.domain.player

import com.example.playlistmaker.domain.player.model.PlayerState

interface PlayerInteractor {
    val state: PlayerState
    fun prepare(url: String, onStateChanged: (PlayerState) -> Unit)
    fun play()
    fun pause()
    fun getCurrentPosition(): Int
    fun release()
}
