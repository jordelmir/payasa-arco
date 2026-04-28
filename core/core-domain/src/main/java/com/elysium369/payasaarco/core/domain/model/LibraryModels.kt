package com.elysium369.payasaarco.core.domain.model

data class Album(
    val name: String,
    val artist: String,
    val songs: List<Song> = emptyList(),
    val albumArtUri: String? = null
)

data class Artist(
    val name: String,
    val songs: List<Song> = emptyList(),
    val albumCount: Int = 0
)

data class Playlist(
    val id: Long = 0,
    val name: String,
    val songs: List<Song> = emptyList()
)
