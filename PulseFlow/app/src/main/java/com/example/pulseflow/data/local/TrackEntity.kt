package com.example.pulseflow.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.pulseflow.data.model.TrackModel

@Entity(tableName = "history_tracks")
data class TrackEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val artist: String,
    val genre: String,
    val playCount: Int = 1,
    val coverUrl: String = "",
    val artistImageUrl: String = "",
    val artistBio: String = "",
    val albumName: String = "",
    val duration: String = "3:00",
    val audioUrl: String = ""
) {
    companion object {
        fun fromModel(model: TrackModel): TrackEntity = TrackEntity(
            title = model.title,
            artist = model.artist,
            genre = model.genre,
            playCount = model.playCount,
            albumName = model.albumName,
            coverUrl = model.coverUrl,
            artistImageUrl = model.artistImageUrl,
            artistBio = model.artistBio,
            duration = model.duration,
            audioUrl = model.audioUrl
        )
    }
}
