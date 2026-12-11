package com.example.playlistmaker.data.local

import android.content.Context
import android.content.SharedPreferences

private const val APP_PREFERENCES = "playlist_maker_preferences"

internal fun appPreferences(context: Context): SharedPreferences =
    context.applicationContext.getSharedPreferences(
        APP_PREFERENCES,
        Context.MODE_PRIVATE
    )