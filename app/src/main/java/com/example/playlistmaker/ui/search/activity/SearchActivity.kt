package com.example.playlistmaker.ui.search.activity

import android.content.Intent
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isGone
import androidx.core.view.isVisible
import androidx.core.widget.doOnTextChanged
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.ConcatAdapter
import com.example.playlistmaker.creator.Creator
import com.example.playlistmaker.databinding.ActivitySearchBinding
import com.example.playlistmaker.domain.search.model.Track
import com.example.playlistmaker.ui.common.StateViewTools
import com.example.playlistmaker.ui.common.navigation.toParcelable
import com.example.playlistmaker.ui.player.activity.AudioPlayerActivity
import com.example.playlistmaker.ui.player.activity.TRACK_EXTRA_KEY
import com.example.playlistmaker.ui.search.adapter.SearchHistoryButtonAdapter
import com.example.playlistmaker.ui.search.adapter.TrackAdapter
import com.example.playlistmaker.ui.search.view_model.SearchContent
import com.example.playlistmaker.ui.search.view_model.SearchUiState
import com.example.playlistmaker.ui.search.view_model.TracksViewModel

class SearchActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySearchBinding
    private lateinit var viewModel: TracksViewModel
    private val adapter = TrackAdapter()
    private val searchAdapter = TrackAdapter()
    private var renderedContent: SearchContent? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySearchBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val factory = Creator.providerSearchFactory(applicationContext)
        viewModel = ViewModelProvider(this, factory)[TracksViewModel::class.java]

        binding.tracksList.adapter = adapter
        binding.searchHistoryList.adapter = ConcatAdapter(
            searchAdapter,
            SearchHistoryButtonAdapter { viewModel.onClearHistoryClicked() }
        )

        adapter.onItemClick = viewModel::onSearchResultClicked
        searchAdapter.onItemClick = viewModel::onHistoryTrackClicked

        binding.searchEditText.doOnTextChanged { text, _, _, _ ->
            viewModel.onQueryChanged(text?.toString().orEmpty())
        }

        binding.searchEditText.setOnFocusChangeListener { _, hasFocus ->
            viewModel.onSearchFocusChanged(hasFocus)
        }

        binding.clearBtn.setOnClickListener {
            viewModel.onClearQueryClicked()
            StateViewTools.hideKeyboard(this)
        }

        binding.searchEditText.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                StateViewTools.hideKeyboard(this)
                submitSearch()
                true
            } else {
                false
            }
        }

        binding.refreshSearchButton.setOnClickListener { submitSearch() }
        binding.backBtnToolbar.setOnClickListener { openMainScreen() }

        viewModel.observeState().observe(this) { state -> render(state) }
        viewModel.observeOpenPlayer().observe(this) { track -> openAudioPlayerScreen(track) }
        viewModel.onSearchFocusChanged(binding.searchEditText.hasFocus())

        viewModel.restoreQuery(savedInstanceState?.getString(SEARCH_INPUT_TAG).orEmpty())
    }

    private fun submitSearch() {
        val query = binding.searchEditText.text.toString()
        if (query.isBlank()) {
            binding.searchEditText.clearFocus()
        }
        viewModel.search(query)
    }

    private fun render(state: SearchUiState) {
        if (binding.searchEditText.text.toString() != state.query) {
            binding.searchEditText.setText(state.query)
            binding.searchEditText.setSelection(state.query.length)
        }
        binding.clearBtn.visibility = StateViewTools.changeVisibility(state.query)

        val content = state.content
        if (renderedContent == content) return
        renderedContent = content

        when (content) {
            SearchContent.Idle -> showIdle()
            SearchContent.Loading -> showLoading()
            is SearchContent.Results -> showResults(content.tracks)
            SearchContent.Empty -> showEmpty()
            SearchContent.Error -> showError()
            is SearchContent.History -> showHistory(content.tracks)
        }
    }

    private fun showIdle() {
        binding.apply {
            searchProgressBar.isGone = true
            tracksList.isGone = true
            searchHistory.isGone = true
            emptyResultPlaceholder.isGone = true
            errorPlaceholder.isGone = true
        }
    }

    private fun showLoading() {
        binding.apply {
            searchProgressBar.isVisible = true
            tracksList.isGone = true
            searchHistory.isGone = true
            emptyResultPlaceholder.isGone = true
            errorPlaceholder.isGone = true
        }
    }

    private fun showResults(tracks: List<Track>) {
        binding.apply {
            searchProgressBar.isGone = true
            tracksList.isVisible = true
            searchHistory.isGone = true
            emptyResultPlaceholder.isGone = true
            errorPlaceholder.isGone = true
        }

        adapter.tracks = ArrayList(tracks)
        adapter.notifyDataSetChanged()
        binding.tracksList.scrollToPosition(0)
    }

    private fun showEmpty() {
        binding.apply {
            searchProgressBar.isGone = true
            tracksList.isGone = true
            searchHistory.isGone = true
            emptyResultPlaceholder.isVisible = true
            errorPlaceholder.isGone = true
        }
    }

    private fun showError() {
        binding.apply {
            searchProgressBar.isGone = true
            tracksList.isGone = true
            searchHistory.isGone = true
            emptyResultPlaceholder.isGone = true
            errorPlaceholder.isVisible = true
        }
    }

    private fun showHistory(tracks: List<Track>) {
        binding.apply {
            searchProgressBar.isGone = true
            tracksList.isGone = true
            searchHistory.isVisible = true
            emptyResultPlaceholder.isGone = true
            errorPlaceholder.isGone = true
        }

        searchAdapter.tracks = ArrayList(tracks)
        searchAdapter.notifyDataSetChanged()
    }

    private fun openMainScreen() {
        finish()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(SEARCH_INPUT_TAG, viewModel.observeState().value?.query.orEmpty())
    }

    private fun openAudioPlayerScreen(track: Track) {
        val audioPlayerScreen = Intent(
            this,
            AudioPlayerActivity::class.java
        )
        audioPlayerScreen.putExtra(TRACK_EXTRA_KEY, track.toParcelable())

        startActivity(audioPlayerScreen)
    }

    private companion object {
        private const val SEARCH_INPUT_TAG = "SEARCH_INPUT"
    }
}
