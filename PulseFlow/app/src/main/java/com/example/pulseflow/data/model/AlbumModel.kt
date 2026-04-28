package com.example.pulseflow.data.model

import com.google.gson.annotations.SerializedName

data class AlbumModel(
    @SerializedName("name") val name: String = "",
    @SerializedName("artist") val artist: String = "",
    @SerializedName("genre") val genre: String = "",
    @SerializedName("coverUrl") val coverUrl: String = "",
    @SerializedName("year") val year: Int = 2024,
    @SerializedName("trackCount") val trackCount: Int = 0
)