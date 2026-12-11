package com.example.playlistmaker.data.search.mapper

import com.example.playlistmaker.data.search.dto.TrackDto
import com.example.playlistmaker.domain.search.model.Track

fun TrackDto.toDomain(): Track = Track(
    trackId,
    trackName,
    artistName,
    trackTime,
    artworkUrl100,
    collectionName,
    releaseDate,
    primaryGenreName,
    country,
    previewUrl
)

fun Track.toDto(): TrackDto = TrackDto(
    trackId,
    trackName,
    artistName,
    trackTime,
    artworkUrl100,
    collectionName,
    releaseDate,
    primaryGenreName,
    country,
    previewUrl
)
