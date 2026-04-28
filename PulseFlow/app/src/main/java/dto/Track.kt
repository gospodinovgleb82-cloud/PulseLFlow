package com.example.pulseflow.domain.model

data class Track(
    val id: Int,
    val title: String,
    val artist: String,
    val genre: String,
    val playCount: Int,
    val coverUrl: String,
    val artistImageUrl: String,
    val artistBio: String,
    val albumName: String
)