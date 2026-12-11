package com.example.playlistmaker.ui.settings.activity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.playlistmaker.creator.App
import com.example.playlistmaker.databinding.ActivitySettingsBinding

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val app = application as App
        val viewModel = app.settingsViewModel

        binding.themeSwitcher.setOnCheckedChangeListener { _, checked ->
            viewModel.onThemeChanged(checked)
        }

        viewModel.observeTheme().observe(this) { isDarkThemeEnabled ->
            if (binding.themeSwitcher.isChecked != isDarkThemeEnabled) {
                binding.themeSwitcher.isChecked = isDarkThemeEnabled
            }

            app.switchTheme(isDarkThemeEnabled)
        }

        binding.backBtnToolbar.setOnClickListener {
            openMainScreen()
        }

        binding.shareAppTextView.setOnClickListener { viewModel.onShareAppClicked() }
        binding.writeSupportTextView.setOnClickListener { viewModel.onWriteSupportClicked() }
        binding.userAgreementTextView.setOnClickListener { viewModel.onOpenUserAgreementClicked() }
    }

    private fun openMainScreen() {
        finish()
    }
}
