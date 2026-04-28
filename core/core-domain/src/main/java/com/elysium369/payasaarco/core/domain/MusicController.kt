package com.elysium369.payasaarco.core.domain

import com.elysium369.payasaarco.core.domain.model.Song
import kotlinx.coroutines.flow.StateFlow

interface MusicController {
    val currentSong: StateFlow<Song?>
    val isPlaying: StateFlow<Boolean>
    val currentPosition: StateFlow<Long>
    val duration: StateFlow<Long>
    val queue: StateFlow<List<Song>>
    val shuffleModeEnabled: StateFlow<Boolean>
    val repeatMode: StateFlow<Int> // 0: OFF, 1: ONE, 2: ALL (Player.REPEAT_MODE_*)

    fun play(songs: List<Song>, startIndex: Int = 0)
    fun resume()
    fun pause()
    fun skipToNext()
    fun skipToPrevious()
    fun seekTo(position: Long)
    fun setQueue(songs: List<Song>)
    fun toggleShuffle()
    fun toggleRepeatMode()
}
