package com.radium.calista.network

data class SearchResponse(
    val tracks: Tracks
)

data class Tracks(
    val items: List<Track>
)

data class Track(
    val id: String,
    val name: String,
    val uri: String,
    val artists: List<Artist>
)

data class Artist(
    val name: String
)
