package com.elysium369.payasaarco.core.domain.repository

import com.elysium369.payasaarco.core.domain.model.Album
import com.elysium369.payasaarco.core.domain.model.Artist
import com.elysium369.payasaarco.core.domain.model.Playlist
import com.elysium369.payasaarco.core.domain.model.Song
import kotlinx.coroutines.flow.Flow

interface MusicRepository {
    fun getAllSongs(): Flow<List<Song>>
    fun getSongById(id: Long): Flow<Song?>
    fun searchSongs(query: String): Flow<List<Song>>
    suspend fun updateSong(song: Song)
    suspend fun syncLibrary()

    // Favorites
    fun getFavoriteSongs(): Flow<List<Song>>
    suspend fun toggleFavorite(songId: Long)

    // Albums & Artists
    fun getAlbums(): Flow<List<Album>>
    fun getArtists(): Flow<List<Artist>>
    fun getSongsByAlbum(albumName: String): Flow<List<Song>>
    fun getSongsByArtist(artistName: String): Flow<List<Song>>

    // Playlists
    fun getPlaylists(): Flow<List<Playlist>>
    suspend fun createPlaylist(name: String)
    suspend fun deletePlaylist(playlistId: Long)
    suspend fun addSongToPlaylist(songId: Long, playlistId: Long)
    suspend fun removeSongFromPlaylist(songId: Long, playlistId: Long)
}
