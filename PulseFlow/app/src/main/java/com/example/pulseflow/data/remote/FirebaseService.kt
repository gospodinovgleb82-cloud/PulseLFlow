package com.example.pulseflow.data.remote

import com.example.pulseflow.data.model.ArtistModel
import com.example.pulseflow.data.model.TrackModel
import com.google.firebase.database.ktx.database
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await

object FirebaseService {

    private val database = Firebase.database
    private val tracksRef = database.getReference("tracks")
    private val artistsRef = database.getReference("artists")

    suspend fun getTracks(): List<TrackModel> {
        return try {
            val snapshot = tracksRef.get().await()
            val tracks = mutableListOf<TrackModel>()
            snapshot.children.forEach { child ->
                val track = child.getValue(TrackModel::class.java)
                track?.let { tracks.add(it) }
            }
            tracks
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getArtists(): List<ArtistModel> {
        return try {
            val snapshot = artistsRef.get().await()
            val artists = mutableListOf<ArtistModel>()
            snapshot.children.forEach { child ->
                val artist = child.getValue(ArtistModel::class.java)
                artist?.let { artists.add(it) }
            }
            artists
        } catch (e: Exception) {
            emptyList()
        }
    }
}