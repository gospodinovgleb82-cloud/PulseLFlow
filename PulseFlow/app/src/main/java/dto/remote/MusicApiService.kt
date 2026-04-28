package dto.remote

import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

object MusicApiService {

    private val client = OkHttpClient()

    fun getTrackCover(artist: String, track: String): String {
        return try {
            val query = "$artist $track".replace(" ", "+")
            val url = "https://itunes.apple.com/search?term=$query&media=music&limit=1"
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "PulseFlow/1.0")
                .build()
            val response = client.newCall(request).execute()
            val body = response.body?.string() ?: return ""
            val json = JSONObject(body)
            val results = json.getJSONArray("results")
            if (results.length() > 0) {
                results.getJSONObject(0)
                    .optString("artworkUrl100", "")
                    .replace("100x100bb", "600x600bb")
            } else ""
        } catch (e: Exception) {
            ""
        }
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
                results.getJSONObject(0)
                    .optString("artworkUrl100", "")
                    .replace("100x100bb", "600x600bb")
            } else ""
        } catch (e: Exception) {
            ""
        }
    }
}