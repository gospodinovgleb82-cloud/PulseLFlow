package com.example.pulseflow.player

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer

class PlayerManager(context: Context) {

    val player: ExoPlayer = ExoPlayer.Builder(context).build()

    fun playTrack(url: String) {
        if (url.isEmpty()) return
        val mediaItem = MediaItem.fromUri(url)
        player.setMediaItem(mediaItem)
        player.prepare()
        player.play()
    }

    // Keep this for compatibility if needed, but prefer playTrack
    fun playTrackByIndex(index: Int) {
        // This is now deprecated in favor of direct URL playing
    }

    fun playPause() {
        if (player.isPlaying) player.pause() else player.play()
    }

    fun seekTo(progress: Float) {
        val duration = player.duration
        if (duration > 0) {
            player.seekTo((duration * progress).toLong())
        }
    }

    fun getProgress(): Float {
        val duration = player.duration
        return if (duration > 0) player.currentPosition.toFloat() / duration else 0f
    }

    fun getDuration(): Long = player.duration

    fun getCurrentPosition(): Long = player.currentPosition

    fun release() {
        player.release()
    }
}
