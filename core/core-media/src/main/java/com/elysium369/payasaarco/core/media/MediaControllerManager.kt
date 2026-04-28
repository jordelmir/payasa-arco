package com.elysium369.payasaarco.core.media

import android.content.ComponentName
import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.elysium369.payasaarco.core.domain.MusicController
import com.elysium369.payasaarco.core.domain.model.Song
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MediaControllerManager @Inject constructor(
    @ApplicationContext private val context: Context
) : MusicController, Player.Listener {

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private val controller: MediaController?
        get() = if (controllerFuture?.isDone == true) controllerFuture?.get() else null

    private val _currentSong = MutableStateFlow<Song?>(null)
    override val currentSong: StateFlow<Song?> = _currentSong.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    override val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _currentPosition = MutableStateFlow(0L)
    override val currentPosition: StateFlow<Long> = _currentPosition.asStateFlow()

    private val _duration = MutableStateFlow(0L)
    override val duration: StateFlow<Long> = _duration.asStateFlow()

    private val _queue = MutableStateFlow<List<Song>>(emptyList())
    override val queue: StateFlow<List<Song>> = _queue.asStateFlow()

    private val _shuffleModeEnabled = MutableStateFlow(false)
    override val shuffleModeEnabled: StateFlow<Boolean> = _shuffleModeEnabled.asStateFlow()

    private val _repeatMode = MutableStateFlow(Player.REPEAT_MODE_OFF)
    override val repeatMode: StateFlow<Int> = _repeatMode.asStateFlow()

    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var positionUpdateJob: Job? = null

    init {
        initializeController()
    }

    private fun initializeController() {
        val sessionToken = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        controllerFuture = MediaController.Builder(context, sessionToken).buildAsync()
        controllerFuture?.addListener({
            controller?.let {
                it.addListener(this)
                updateState()
            }
        }, MoreExecutors.directExecutor())
    }

    private fun updateState() {
        controller?.let {
            _isPlaying.value = it.isPlaying
            _duration.value = it.duration.coerceAtLeast(0L)
            _currentPosition.value = it.currentPosition.coerceAtLeast(0L)
            _shuffleModeEnabled.value = it.shuffleModeEnabled
            _repeatMode.value = it.repeatMode
            
            val currentMediaItem = it.currentMediaItem
            if (currentMediaItem != null) {
                _currentSong.value = mapMediaItemToSong(currentMediaItem)
            } else {
                _currentSong.value = null
            }

            if (it.isPlaying) {
                startPositionUpdates()
            } else {
                stopPositionUpdates()
            }
        }
    }

    private fun startPositionUpdates() {
        positionUpdateJob?.cancel()
        positionUpdateJob = scope.launch {
            while (isActive) {
                _currentPosition.value = controller?.currentPosition?.coerceAtLeast(0L) ?: 0L
                delay(1000)
            }
        }
    }

    private fun stopPositionUpdates() {
        positionUpdateJob?.cancel()
    }

    override fun onEvents(player: Player, events: Player.Events) {
        if (events.containsAny(
                Player.EVENT_PLAYBACK_STATE_CHANGED,
                Player.EVENT_PLAY_WHEN_READY_CHANGED,
                Player.EVENT_MEDIA_ITEM_TRANSITION,
                Player.EVENT_IS_PLAYING_CHANGED,
                Player.EVENT_SHUFFLE_MODE_ENABLED_CHANGED,
                Player.EVENT_REPEAT_MODE_CHANGED
            )
        ) {
            updateState()
        }
    }

    override fun toggleShuffle() {
        controller?.let {
            it.shuffleModeEnabled = !it.shuffleModeEnabled
        }
    }

    override fun toggleRepeatMode() {
        controller?.let {
            val nextMode = when (it.repeatMode) {
                Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
                Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
                Player.REPEAT_MODE_ONE -> Player.REPEAT_MODE_OFF
                else -> Player.REPEAT_MODE_OFF
            }
            it.repeatMode = nextMode
        }
    }

    override fun play(songs: List<Song>, startIndex: Int) {
        _queue.value = songs
        val mediaItems = songs.map { song ->
            MediaItem.Builder()
                .setMediaId(song.id.toString())
                .setUri(song.uri)
                .setMediaMetadata(
                    androidx.media3.common.MediaMetadata.Builder()
                        .setTitle(song.title)
                        .setArtist(song.artist)
                        .setAlbumTitle(song.album)
                        .build()
                )
                .build()
        }
        controller?.let {
            it.setMediaItems(mediaItems, startIndex, 0L)
            it.prepare()
            it.play()
        }
    }

    override fun resume() {
        controller?.play()
    }

    override fun pause() {
        controller?.pause()
    }

    override fun skipToNext() {
        controller?.seekToNext()
    }

    override fun skipToPrevious() {
        controller?.seekToPrevious()
    }

    override fun seekTo(position: Long) {
        controller?.seekTo(position)
    }

    override fun setQueue(songs: List<Song>) {
        _queue.value = songs
        // Update controller queue if needed
    }

    private fun mapMediaItemToSong(mediaItem: MediaItem): Song {
        val metadata = mediaItem.mediaMetadata
        return Song(
            id = mediaItem.mediaId.toLongOrNull() ?: -1L,
            title = metadata.title?.toString() ?: "Unknown",
            artist = metadata.artist?.toString() ?: "Unknown",
            album = metadata.albumTitle?.toString() ?: "Unknown",
            duration = _duration.value,
            path = "",
            uri = mediaItem.localConfiguration?.uri.toString(),
            albumId = 0,
            artistId = 0,
            trackNumber = 0,
            discNumber = 1,
            year = 0,
            genre = "Unknown",
            bitrate = 0,
            sampleRate = 0
        )
    }

    fun release() {
        scope.cancel()
        controllerFuture?.let {
            MediaController.releaseFuture(it)
        }
    }
}
