package com.example.playlistmaker.ui.main.activity

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.playlistmaker.databinding.ActivityMainBinding
import com.example.playlistmaker.ui.main.view_model.MainViewModel
import com.example.playlistmaker.ui.medialibrary.activity.MediaLibraryActivity
import com.example.playlistmaker.ui.search.activity.SearchActivity
import com.example.playlistmaker.ui.settings.activity.SettingsActivity
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel.observeNavigation().observe(this) { destination ->
            when (destination) {
                MainViewModel.MainDestination.SEARCH -> openSearchScreen()
                MainViewModel.MainDestination.MEDIA_LIBRARY -> openMediaLibraryScreen()
                MainViewModel.MainDestination.SETTINGS -> openSettingsScreen()
            }
        }

        binding.searchBtn.setOnClickListener {
            viewModel.onSearchClicked()
        }

        binding.libraryBtn.setOnClickListener {
            viewModel.onMediaLibraryClicked()
        }

        binding.settingsBtn.setOnClickListener {
            viewModel.onSettingsClicked()
        }
    }

    fun openSearchScreen() {
        val searchIntent = Intent(
            this,
            SearchActivity::class.java
        )

        startActivity(searchIntent)
    }

    fun openMediaLibraryScreen() {
        val mediaLibraryScreen = Intent(
            this,
            MediaLibraryActivity::class.java
        )

        startActivity(mediaLibraryScreen)
    }

    fun openSettingsScreen() {
        val settingsScreen = Intent(
            this,
            SettingsActivity::class.java
        )

        startActivity(settingsScreen)
    }
}
