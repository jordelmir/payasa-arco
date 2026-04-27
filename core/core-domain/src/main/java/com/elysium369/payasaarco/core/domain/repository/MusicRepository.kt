package com.elysium369.payasaarco.core.domain.repository

import com.elysium369.payasaarco.core.domain.model.Song
import kotlinx.coroutines.flow.Flow

interface MusicRepository {
    fun getAllSongs(): Flow<List<Song>>
    fun getSongById(id: Long): Flow<Song?>
    fun searchSongs(query: String): Flow<List<Song>>
    suspend fun updateSong(song: Song)
    suspend fun syncLibrary()
}
