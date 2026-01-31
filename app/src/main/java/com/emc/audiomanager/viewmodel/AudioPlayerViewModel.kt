package com.emc.audiomanager.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import com.emc.audiomanager.utils.DeviceAudio
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class AudioPlayerViewModel(application: Application) : AndroidViewModel(application) {

    val player = ExoPlayer.Builder(application).build()

    var queue by mutableStateOf<List<DeviceAudio>>(emptyList())
        private set

    var currentIndex by mutableIntStateOf(-1)
        private set

    var shuffleEnabled by mutableStateOf(false)
        private set

    var currentPosition by mutableLongStateOf(0L)
        private set

    var duration by mutableLongStateOf(0L)
        private set

    var isPlaying: Boolean
        get() = player.isPlaying
        private set(_) {}

    init {
        viewModelScope.launch {
            while (true) {
                if (player.isPlaying) {
                    currentPosition = player.currentPosition
                    duration = player.duration.coerceAtLeast(0)
                }
                delay(500)
            }
        }
    }

    fun play(audio: DeviceAudio, list: List<DeviceAudio>) {
        val newQueue = if (shuffleEnabled) list.shuffled() else list
        queue = newQueue
        currentIndex = newQueue.indexOfFirst { it.id == audio.id }.coerceAtLeast(0)

        player.setMediaItems(newQueue.map { MediaItem.fromUri(it.uri) }, currentIndex, 0)
        player.prepare()
        player.play()
    }

    fun togglePlayPause() {
        if (queue.isEmpty()) return
        if (player.isPlaying) player.pause() else player.play()
    }

    fun next() {
        if (queue.isEmpty()) return
        currentIndex = if (currentIndex < queue.lastIndex) currentIndex + 1 else 0
        player.seekTo(currentIndex, 0)
        player.play()
    }

    fun previous() {
        if (queue.isEmpty()) return
        currentIndex = if (currentIndex > 0) currentIndex - 1 else queue.lastIndex
        player.seekTo(currentIndex, 0)
        player.play()
    }

    fun toggleShuffle() {
        shuffleEnabled = !shuffleEnabled
        queue = if (shuffleEnabled) queue.shuffled() else queue
    }
}