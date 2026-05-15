package com.kavyakanaja.viewmodel

import android.app.Application
import android.media.MediaPlayer
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AudioViewModel(application: Application) : AndroidViewModel(application) {
    private var player: MediaPlayer? = null
    private var currentAsset: String? = null
    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    fun toggle(assetPath: String?) {
        if (assetPath.isNullOrBlank()) return
        if (_isPlaying.value) {
            stop()
        } else {
            play(assetPath)
        }
    }

    fun stop() {
        player?.pause()
        _isPlaying.value = false
    }

    private fun play(assetPath: String) {
        runCatching {
            if (player == null || currentAsset != assetPath) {
                player?.release()
                val descriptor = getApplication<Application>().assets.openFd(assetPath)
                player = MediaPlayer().apply {
                    setDataSource(descriptor.fileDescriptor, descriptor.startOffset, descriptor.length)
                    setOnCompletionListener { _isPlaying.value = false }
                    prepare()
                }
                currentAsset = assetPath
            }
            player?.start()
            _isPlaying.value = true
        }.onFailure {
            _isPlaying.value = false
        }
    }

    private fun pause() {
        player?.pause()
        _isPlaying.value = false
    }

    override fun onCleared() {
        player?.release()
        player = null
        currentAsset = null
        super.onCleared()
    }
}
