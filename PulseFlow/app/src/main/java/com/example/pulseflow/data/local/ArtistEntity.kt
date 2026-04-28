package com.example.pulseflow.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.pulseflow.data.model.ArtistModel

@Entity(tableName = "artists")
data class ArtistEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val imageUrl: String = "",
    val bio: String = "",
    val genre: String = "",
    val monthlyListeners: String = ""
) {
    companion object {
        fun fromModel(model: ArtistModel): ArtistEntity = ArtistEntity(
            name = model.name,
            imageUrl = model.imageUrl,
            bio = model.bio,
            genre = model.genre,
            monthlyListeners = model.monthlyListeners
        )
    }
}