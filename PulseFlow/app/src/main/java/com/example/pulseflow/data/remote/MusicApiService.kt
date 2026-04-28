package com.example.pulseflow.data.remote

import com.example.pulseflow.data.model.TrackModel
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

object MusicApiService {

    private val client = OkHttpClient()

    fun searchTracks(artist: String, limit: Int = 10): List<TrackModel> {
        return try {
            val query = artist.replace(" ", "+")
            val url = "https://itunes.apple.com/search?term=$query&media=music&entity=song&limit=$limit"
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "PulseFlow/1.0")
                .build()
            val response = client.newCall(request).execute()
            val body = response.body?.string() ?: return emptyList()
            val json = JSONObject(body)
            val results = json.getJSONArray("results")
            val tracks = mutableListOf<TrackModel>()
            
            for (i in 0 until results.length()) {
                val item = results.getJSONObject(i)
                tracks.add(
                    TrackModel(
                        title = item.optString("trackName", "Unknown Track"),
                        artist = item.optString("artistName", artist),
                        genre = item.optString("primaryGenreName", "Hip-Hop"),
                        playCount = (100..5000).random(),
                        albumName = item.optString("collectionName", "Single"),
                        coverUrl = item.optString("artworkUrl100", "")
                            .replace("100x100bb", "1000x1000bb"), // High res
                        audioUrl = item.optString("previewUrl", ""), // REAL PREVIEW WITH VOCALS
                        duration = formatMillis(item.optLong("trackTimeMillis", 0))
                    )
                )
            }
            tracks
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun formatMillis(ms: Long): String {
        val totalSecs = ms / 1000
        val mins = totalSecs / 60
        val secs = totalSecs % 60
        return "$mins:${secs.toString().padStart(2, '0')}"
    }

    fun getArtistImage(artist: String): String {
        return try {
            val query = artist.replace(" ", "+")
            val url = "https://itunes.apple.com/search?term=$query&media=music&entity=musicArtist&limit=1"
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "PulseFlow/1.0")
                .build()
            val response = client.newCall(request).execute()
            val body = response.body?.string() ?: return ""
            val json = JSONObject(body)
            val results = json.getJSONArray("results")
            if (results.length() > 0) {
                // iTunes doesn't return artist images easily, 
                // we'll try to find a track by this artist and use its artwork as a placeholder
                searchTracks(artist, 1).firstOrNull()?.coverUrl ?: ""
            } else ""
        } catch (e: Exception) {
            ""
        }
    }
}
