package com.example.playlistmaker.ui.player.activity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.IntentCompat
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.playlistmaker.R
import com.example.playlistmaker.creator.Creator
import com.example.playlistmaker.databinding.ActivityAudioPlayerBinding
import com.example.playlistmaker.domain.player.model.PlayerState
import com.example.playlistmaker.domain.search.model.Track
import com.example.playlistmaker.ui.common.StateViewTools
import com.example.playlistmaker.ui.common.navigation.TrackParcelable
import com.example.playlistmaker.ui.player.view_model.AudioPlayerViewModel
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

const val TRACK_EXTRA_KEY = "track"

class AudioPlayerActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAudioPlayerBinding
    private var viewModel: AudioPlayerViewModel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAudioPlayerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val track = getTrack()
        if (track == null) {
            finish()
            return
        }

        val factory = Creator.provideAudioPlayerFactory(track)
        val playerViewModel = ViewModelProvider(this, factory)[AudioPlayerViewModel::class.java]
        viewModel = playerViewModel

        binding.playBtn.isEnabled = false

        playerViewModel.observeTrack().observe(this) { selectedTrack ->
            setTrack(selectedTrack)
        }

        playerViewModel.observePlayback().observe(this) { state ->
            renderPlayback(state)
        }

        binding.playBtn.setOnClickListener {
            playerViewModel.onPlayClicked()
        }

        binding.backBtnToolbar.setOnClickListener {
            closeScreen()
        }
    }

    private fun renderPlayback(state: AudioPlayerViewModel.PlaybackUiState) {
        binding.playBtn.isEnabled = when (state.playerState) {
            PlayerState.PREPARED, PlayerState.PLAYING, PlayerState.PAUSED -> true
            else -> false
        }

        val icon = if (state.playerState == PlayerState.PLAYING) {
            R.drawable.ic_pause_100
        } else {
            R.drawable.ic_play_100
        }
        binding.playBtn.setImageResource(icon)

        binding.trackTime.text = if (state.positionMillis == 0) {
            getString(R.string.start_progress_track)
        } else {
            SimpleDateFormat("mm:ss", Locale.getDefault()).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }.format(state.positionMillis)
        }
    }

    private fun getTrack(): Track? {
        return IntentCompat.getParcelableExtra(intent, TRACK_EXTRA_KEY, TrackParcelable::class.java)
            ?.toDomain()
    }

    private fun setTrack(track: Track) {
        Glide.with(binding.trackCover.context)
            .load(track.getCoverArtwork())
            .placeholder(R.drawable.ic_empty_placeholder_237)
            .error(R.drawable.ic_empty_placeholder_237)
            .transform(
                CenterCrop(),
                RoundedCorners(StateViewTools.dpToPx(8f, binding.trackCover.context))
            )
            .into(binding.trackCover)

        binding.trackName.text = track.trackName
        binding.trackArtist.text = track.artistName
        binding.durationTrack.text = track.formatTime()

        binding.albumGroup.isVisible = !track.collectionName.isNullOrEmpty()
        binding.albumTrack.text = track.collectionName

        binding.releaseYearGroup.isVisible = !track.getReleaseYear().isNullOrEmpty()
        binding.releaseYearTrack.text = track.getReleaseYear()

        binding.genreGroup.isVisible = !track.primaryGenreName.isNullOrEmpty()
        binding.genreTrack.text = track.primaryGenreName

        binding.countryGroup.isVisible = !track.country.isNullOrEmpty()
        binding.countryTrack.text = track.country
    }

    private fun closeScreen() {
        finish()
    }

    override fun onPause() {
        super.onPause()
        viewModel?.onScreenPaused()
    }

}
