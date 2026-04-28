package com.elysium369.payasaarco

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elysium369.payasaarco.core.domain.MusicController
import com.elysium369.payasaarco.core.domain.model.Playlist
import com.elysium369.payasaarco.core.domain.model.Song
import com.elysium369.payasaarco.core.domain.model.Album
import com.elysium369.payasaarco.core.domain.model.Artist
import com.elysium369.payasaarco.core.domain.model.Event
import com.elysium369.payasaarco.core.domain.model.EventStatus
import com.elysium369.payasaarco.core.domain.repository.EventRepository
import com.elysium369.payasaarco.core.domain.repository.MusicRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val musicRepository: MusicRepository,
    private val eventRepository: EventRepository,
    private val musicController: MusicController
) : ViewModel() {

    val events = eventRepository.getAllEvents()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addEvent(event: Event) {
        viewModelScope.launch {
            eventRepository.insertEvent(event)
        }
    }

    fun updateEvent(event: Event) {
        viewModelScope.launch {
            eventRepository.updateEvent(event)
        }
    }

    fun deleteEvent(event: Event) {
        viewModelScope.launch {
            eventRepository.deleteEvent(event)
        }
    }

    fun updateEventStatus(id: Long, status: EventStatus) {
        viewModelScope.launch {
            eventRepository.updateEventStatus(id, status)
        }
    }

    val songs = musicRepository.getAllSongs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val albums = musicRepository.getAlbums()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val artists = musicRepository.getArtists()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val playlists = musicRepository.getPlaylists()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteSongs = musicRepository.getFavoriteSongs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentSong = musicController.currentSong
    val isPlaying = musicController.isPlaying
    val currentPosition = musicController.currentPosition
    val duration = musicController.duration
    val shuffleModeEnabled = musicController.shuffleModeEnabled
    val repeatMode = musicController.repeatMode
    val queue = musicController.queue

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing = _isSyncing.asStateFlow()

    private val _syncError = MutableStateFlow<String?>(null)
    val syncError = _syncError.asStateFlow()

    fun syncLibrary() {
        viewModelScope.launch {
            _isSyncing.value = true
            _syncError.value = null
            runCatching {
                musicRepository.syncLibrary()
            }.onFailure { error ->
                _syncError.value = error.message ?: "No se pudo leer tu biblioteca."
            }
            _isSyncing.value = false
        }
    }

    fun playSong(song: Song, playlist: List<Song> = songs.value) {
        val index = playlist.indexOf(song)
        if (index >= 0) {
            musicController.play(playlist, index)
        }
    }

    fun togglePlay() {
        if (isPlaying.value) {
            musicController.pause()
        } else {
            musicController.resume()
        }
    }

    fun next() = musicController.skipToNext()
    fun previous() = musicController.skipToPrevious()
    fun seekTo(position: Long) = musicController.seekTo(position)
    fun toggleShuffle() = musicController.toggleShuffle()
    fun toggleRepeatMode() = musicController.toggleRepeatMode()

    fun openEqualizer(context: Context) {
        val intent = android.content.Intent(android.media.audiofx.AudioEffect.ACTION_DISPLAY_AUDIO_EFFECT_CONTROL_PANEL)
        intent.putExtra(android.media.audiofx.AudioEffect.EXTRA_PACKAGE_NAME, context.packageName)
        intent.putExtra(android.media.audiofx.AudioEffect.EXTRA_AUDIO_SESSION, 0)
        intent.flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK
        if (intent.resolveActivity(context.packageManager) != null) {
            context.startActivity(intent)
        }
    }
    
    fun toggleFavorite(song: Song) {
        viewModelScope.launch {
            musicRepository.toggleFavorite(song.id)
        }
    }

    fun createPlaylist(name: String) {
        viewModelScope.launch {
            musicRepository.createPlaylist(name)
        }
    }

    fun addSongToPlaylist(song: Song, playlist: Playlist) {
        viewModelScope.launch {
            musicRepository.addSongToPlaylist(song.id, playlist.id)
        }
    }
}
