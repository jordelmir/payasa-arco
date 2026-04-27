package com.elysium369.payasaarco.core.data.repository

import android.content.ContentResolver
import android.content.Context
import android.provider.MediaStore
import com.elysium369.payasaarco.core.domain.model.Song
import com.elysium369.payasaarco.core.domain.repository.MusicRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MusicRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : MusicRepository {

    private val _songs = MutableStateFlow<List<Song>>(emptyList())
    override fun getAllSongs(): Flow<List<Song>> = _songs.asStateFlow()

    override fun getSongById(id: Long): Flow<Song?> = MutableStateFlow(_songs.value.find { it.id == id })

    override fun searchSongs(query: String): Flow<List<Song>> = MutableStateFlow(
        _songs.value.filter { it.title.contains(query, ignoreCase = true) || it.artist.contains(query, ignoreCase = true) }
    )

    override suspend fun updateSong(song: Song) {
        // Update logic
    }

    override suspend fun syncLibrary() {
        val songList = mutableListOf<Song>()
        val contentResolver: ContentResolver = context.contentResolver
        val uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
        val sortOrder = "${MediaStore.Audio.Media.TITLE} ASC"
        
        val cursor = contentResolver.query(
            uri,
            null,
            selection,
            null,
            sortOrder
        )

        cursor?.use {
            val idColumn = it.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleColumn = it.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistColumn = it.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumColumn = it.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val durationColumn = it.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val dataColumn = it.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
            val albumIdColumn = it.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
            val artistIdColumn = it.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST_ID)
            val trackColumn = it.getColumnIndexOrThrow(MediaStore.Audio.Media.TRACK)
            val yearColumn = it.getColumnIndexOrThrow(MediaStore.Audio.Media.YEAR)

            while (it.moveToNext()) {
                val id = it.getLong(idColumn)
                val title = it.getString(titleColumn) ?: "Unknown"
                val artist = it.getString(artistColumn) ?: "Unknown"
                val album = it.getString(albumColumn) ?: "Unknown"
                val duration = it.getLong(durationColumn)
                val path = it.getString(dataColumn)
                val albumId = it.getLong(albumIdColumn)
                val artistId = it.getLong(artistIdColumn)
                val track = it.getInt(trackColumn)
                val year = it.getInt(yearColumn)

                songList.add(
                    Song(
                        id = id,
                        title = title,
                        artist = artist,
                        album = album,
                        duration = duration,
                        path = path,
                        uri = uri.toString() + "/" + id,
                        albumId = albumId,
                        artistId = artistId,
                        trackNumber = track,
                        discNumber = 1, // Default
                        year = year,
                        genre = "Unknown",
                        bitrate = 0,
                        sampleRate = 0
                    )
                )
            }
        }
        _songs.value = songList
    }
}
