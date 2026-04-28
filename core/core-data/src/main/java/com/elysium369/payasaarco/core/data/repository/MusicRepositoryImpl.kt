package com.elysium369.payasaarco.core.data.repository

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import com.elysium369.payasaarco.core.database.dao.PlaylistDao
import com.elysium369.payasaarco.core.database.dao.SongDao
import com.elysium369.payasaarco.core.database.entity.PlaylistEntity
import com.elysium369.payasaarco.core.database.entity.PlaylistSongCrossRef
import com.elysium369.payasaarco.core.database.entity.SongEntity
import com.elysium369.payasaarco.core.domain.model.Album
import com.elysium369.payasaarco.core.domain.model.Artist
import com.elysium369.payasaarco.core.domain.model.Playlist
import com.elysium369.payasaarco.core.domain.model.Song
import com.elysium369.payasaarco.core.domain.repository.MusicRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MusicRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val songDao: SongDao,
    private val playlistDao: PlaylistDao
) : MusicRepository {

    override fun getAllSongs(): Flow<List<Song>> = songDao.getAllSongs().map { entities ->
        entities.map { it.toDomain() }
    }

    override fun getSongById(id: Long): Flow<Song?> = songDao.getSongById(id).map { it?.toDomain() }

    override fun getFavoriteSongs(): Flow<List<Song>> = songDao.getFavoriteSongs().map { entities ->
        entities.map { it.toDomain() }
    }

    override fun searchSongs(query: String): Flow<List<Song>> = songDao.searchSongs(query).map { entities ->
        entities.map { it.toDomain() }
    }

    override suspend fun updateSong(song: Song) = withContext(Dispatchers.IO) {
        songDao.updateSong(song.toEntity())
    }

    override suspend fun toggleFavorite(songId: Long) = withContext(Dispatchers.IO) {
        songDao.toggleFavorite(songId)
    }

    override suspend fun syncLibrary() = withContext(Dispatchers.IO) {
        val songList = mutableListOf<SongEntity>()
        val contentResolver = context.contentResolver
        val uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DATA,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.ARTIST_ID,
            MediaStore.Audio.Media.TRACK,
            MediaStore.Audio.Media.YEAR,
            MediaStore.Audio.Media.SIZE,
            MediaStore.Audio.Media.DATE_ADDED,
            MediaStore.Audio.Media.DATE_MODIFIED
        )

        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
        
        contentResolver.query(uri, projection, selection, null, null)?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val durCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val dataCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
            val albIdCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
            val artIdCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST_ID)
            val trackCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TRACK)
            val yearCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.YEAR)
            val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE)
            val addedCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED)
            val modCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_MODIFIED)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idCol)
                val songUri = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, id)
                
                songList.add(
                    SongEntity(
                        id = id,
                        title = cursor.getString(titleCol) ?: "Unknown",
                        artist = cursor.getString(artistCol) ?: "Unknown",
                        album = cursor.getString(albumCol) ?: "Unknown",
                        albumArtist = "Unknown",
                        duration = cursor.getLong(durCol),
                        path = cursor.getString(dataCol) ?: "",
                        uri = songUri.toString(),
                        albumId = cursor.getLong(albIdCol),
                        artistId = cursor.getLong(artIdCol),
                        track = cursor.getInt(trackCol),
                        disc = 1,
                        year = cursor.getInt(yearCol),
                        genre = "Unknown",
                        bitrate = 0,
                        sampleRate = 0,
                        channels = 2,
                        codec = "Unknown",
                        lyricsEmbedded = null,
                        size = cursor.getLong(sizeCol),
                        dateAdded = cursor.getLong(addedCol),
                        dateModified = cursor.getLong(modCol)
                    )
                )
            }
        }
        songDao.insertSongs(songList)
    }

    override fun getAlbums(): Flow<List<Album>> = getAllSongs().map { songs ->
        songs.groupBy { it.album }.map { (name, albumSongs) ->
            Album(
                name = name,
                artist = albumSongs.first().artist,
                songs = albumSongs,
                albumArtUri = albumSongs.first().uri // Simplified
            )
        }
    }

    override fun getArtists(): Flow<List<Artist>> = getAllSongs().map { songs ->
        songs.groupBy { it.artist }.map { (name, artistSongs) ->
            Artist(
                name = name,
                songs = artistSongs,
                albumCount = artistSongs.distinctBy { it.album }.size
            )
        }
    }

    override fun getSongsByAlbum(albumName: String): Flow<List<Song>> = getAllSongs().map { songs ->
        songs.filter { it.album == albumName }
    }

    override fun getSongsByArtist(artistName: String): Flow<List<Song>> = getAllSongs().map { songs ->
        songs.filter { it.artist == artistName }
    }

    override fun getPlaylists(): Flow<List<Playlist>> = playlistDao.getPlaylistsWithSongs().map { list ->
        list.map { item ->
            Playlist(
                id = item.playlist.id,
                name = item.playlist.name,
                songs = item.songs.map { it.toDomain() }
            )
        }
    }

    override suspend fun createPlaylist(name: String) = withContext(Dispatchers.IO) {
        playlistDao.insertPlaylist(PlaylistEntity(name = name))
    }

    override suspend fun deletePlaylist(playlistId: Long) = withContext(Dispatchers.IO) {
        playlistDao.deletePlaylist(playlistId)
    }

    override suspend fun addSongToPlaylist(songId: Long, playlistId: Long) = withContext(Dispatchers.IO) {
        playlistDao.addSongToPlaylist(PlaylistSongCrossRef(playlistId, songId))
    }

    override suspend fun removeSongFromPlaylist(songId: Long, playlistId: Long) = withContext(Dispatchers.IO) {
        playlistDao.removeSongFromPlaylist(PlaylistSongCrossRef(playlistId, songId))
    }

    private fun SongEntity.toDomain() = Song(
        id = id,
        title = title,
        artist = artist,
        album = album,
        duration = duration,
        path = path,
        uri = uri,
        albumId = albumId,
        artistId = artistId,
        trackNumber = track,
        discNumber = disc,
        year = year,
        genre = genre,
        bitrate = bitrate,
        sampleRate = sampleRate,
        isFavorite = isFavorite,
        playCount = playCount,
        lastPlayed = lastPlayed
    )

    private fun Song.toEntity() = SongEntity(
        id = id,
        title = title,
        artist = artist,
        album = album,
        albumArtist = artist,
        duration = duration,
        path = path,
        uri = uri,
        albumId = albumId,
        artistId = artistId,
        track = trackNumber,
        disc = discNumber,
        year = year,
        genre = genre,
        bitrate = bitrate,
        sampleRate = sampleRate,
        channels = 2,
        codec = "Unknown",
        lyricsEmbedded = null,
        size = 0,
        dateAdded = 0,
        dateModified = 0,
        isFavorite = isFavorite,
        playCount = playCount,
        lastPlayed = lastPlayed
    )
}
