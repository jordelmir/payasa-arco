package com.elysium369.payasaarco.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "songs")
data class SongEntity(
    @PrimaryKey val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val albumArtist: String,
    val duration: Long,
    val path: String,
    val uri: String,
    val albumId: Long,
    val artistId: Long,
    val size: Long,
    val dateAdded: Long,
    val dateModified: Long,
    val year: Int,
    val track: Int,
    val disc: Int,
    val genre: String,
    val bitrate: Int,
    val sampleRate: Int,
    val channels: Int,
    val codec: String,
    val lyricsEmbedded: String?,
    val rating: Int = 0,
    val playCount: Int = 0,
    val lastPlayed: Long = 0,
    val bookmarkPosition: Long = 0,
    val isFavorite: Boolean = false,
    val isHidden: Boolean = false,
    val customArtPath: String? = null
)
