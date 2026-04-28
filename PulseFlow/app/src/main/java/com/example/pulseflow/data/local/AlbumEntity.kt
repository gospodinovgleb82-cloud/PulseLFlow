package com.example.pulseflow.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.pulseflow.data.model.AlbumModel

@Entity(tableName = "albums")
data class AlbumEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val artist: String,
    val genre: String = "",
    val coverUrl: String = "",
    val year: Int = 2024,
    val trackCount: Int = 0
) {
    companion object {
        fun fromModel(model: AlbumModel): AlbumEntity = AlbumEntity(
            name = model.name,
            artist = model.artist,
            genre = model.genre,
            coverUrl = model.coverUrl,
            year = model.year,
            trackCount = model.trackCount
        )
    }
}