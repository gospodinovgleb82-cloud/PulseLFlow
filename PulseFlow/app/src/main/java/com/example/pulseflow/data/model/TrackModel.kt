package com.example.pulseflow.data.model

import com.google.gson.annotations.SerializedName

data class TrackModel(
    @SerializedName("title") val title: String = "",
    @SerializedName("artist") val artist: String = "",
    @SerializedName("genre") val genre: String = "",
    @SerializedName("playCount") val playCount: Int = 1,
    @SerializedName("albumName") val albumName: String = "",
    @SerializedName("coverUrl") val coverUrl: String = "",
    @SerializedName("artistImageUrl") val artistImageUrl: String = "",
    @SerializedName("artistBio") val artistBio: String = "",
    @SerializedName("duration") val duration: String = "3:00",
    @SerializedName("audioUrl") val audioUrl: String = ""
)

data class ArtistModel(
    @SerializedName("name") val name: String = "",
    @SerializedName("imageUrl") val imageUrl: String = "",
    @SerializedName("bio") val bio: String = "",
    @SerializedName("genre") val genre: String = "",
    @SerializedName("monthlyListeners") val monthlyListeners: String = ""
)

data class DefaultDataModel(
    @SerializedName("tracks") val tracks: List<TrackModel> = emptyList(),
    @SerializedName("artists") val artists: List<ArtistModel> = emptyList()
)
