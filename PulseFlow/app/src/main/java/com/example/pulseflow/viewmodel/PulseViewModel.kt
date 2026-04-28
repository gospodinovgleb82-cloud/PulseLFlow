package com.example.pulseflow.viewmodel

import android.app.Application
import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.pulseflow.data.local.AlbumEntity
import com.example.pulseflow.data.local.ArtistEntity
import com.example.pulseflow.data.local.TrackEntity
import com.example.pulseflow.data.remote.MusicApiService
import com.example.pulseflow.data.repository.AlbumRepository
import com.example.pulseflow.data.repository.ArtistRepository
import com.example.pulseflow.data.repository.TrackRepository
import com.example.pulseflow.player.PlayerManager
import com.example.pulseflow.util.JsonDataLoader
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.pulseflow.data.remote.FirebaseService
import kotlinx.coroutines.Dispatchers
import java.io.File
import java.io.FileOutputStream

class PulseViewModel(
    application: Application,
    private val trackRepository: TrackRepository,
    private val artistRepository: ArtistRepository,
    private val albumRepository: AlbumRepository
) : AndroidViewModel(application) {

    val playerManager = PlayerManager(application)

    val topTracks: StateFlow<List<TrackEntity>> = trackRepository.getTopTracks()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val artists: StateFlow<List<ArtistEntity>> = artistRepository.getAllArtists()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val albums: StateFlow<List<AlbumEntity>> = albumRepository.getAllAlbums()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val currentTrack = MutableStateFlow<TrackEntity?>(null)
    val isPlaying = MutableStateFlow(false)
    val progress = MutableStateFlow(0f)
    val currentDuration = MutableStateFlow("0:00")
    val totalDuration = MutableStateFlow("0:00")
    val selectedArtist = MutableStateFlow<ArtistEntity?>(null)
    val selectedAlbum = MutableStateFlow<AlbumEntity?>(null)
    val isLoading = MutableStateFlow(false)

    init {
        startProgressTracking()
    }

    private fun startProgressTracking() {
        viewModelScope.launch {
            while (true) {
                delay(500)
                if (isPlaying.value) {
                    progress.value = playerManager.getProgress()
                    val currentSec = (playerManager.getCurrentPosition() / 1000).toInt()
                    val totalSec = (playerManager.getDuration() / 1000).toInt()
                    currentDuration.value = formatTime(currentSec)
                    if (totalSec > 0) totalDuration.value = formatTime(totalSec)
                }
            }
        }
    }

    fun playTrack(track: TrackEntity) {
        currentTrack.value = track
        progress.value = 0f
        currentDuration.value = "0:00"
        playerManager.playTrack(track.audioUrl)
        isPlaying.value = true
    }

    fun togglePlayPause() {
        playerManager.playPause()
        isPlaying.value = !isPlaying.value
    }

    fun seekTo(newProgress: Float) {
        progress.value = newProgress
        playerManager.seekTo(newProgress)
    }

    fun nextTrack() {
        val tracks = topTracks.value
        val currentIndex = tracks.indexOfFirst { it.id == currentTrack.value?.id }
        if (currentIndex < tracks.size - 1) playTrack(tracks[currentIndex + 1])
    }

    fun previousTrack() {
        val tracks = topTracks.value
        val currentIndex = tracks.indexOfFirst { it.id == currentTrack.value?.id }
        if (currentIndex > 0) playTrack(tracks[currentIndex - 1])
    }

    fun selectArtist(artistName: String) {
        viewModelScope.launch {
            selectedArtist.value = artistRepository.getArtistByName(artistName)
        }
    }

    fun selectAlbum(albumName: String) {
        viewModelScope.launch {
            selectedAlbum.value = albumRepository.getAlbumByName(albumName)
        }
    }

    fun uploadUserTrack(
        context: Context,
        title: String,
        artist: String,
        albumName: String,
        genre: String,
        audioUri: Uri,
        imageUri: Uri?
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Копируем аудио файл во внутреннее хранилище
                val audioFile = File(context.filesDir, "audio_${System.currentTimeMillis()}.mp3")
                context.contentResolver.openInputStream(audioUri)?.use { input ->
                    FileOutputStream(audioFile).use { output -> input.copyTo(output) }
                }

                // Копируем изображение во внутреннее хранилище
                var coverPath = ""
                imageUri?.let { uri ->
                    val imageFile = File(context.filesDir, "cover_${System.currentTimeMillis()}.jpg")
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        FileOutputStream(imageFile).use { output -> input.copyTo(output) }
                    }
                    coverPath = imageFile.absolutePath
                }

                // Сохраняем в базу данных
                val newTrack = TrackEntity(
                    title = title,
                    artist = artist,
                    genre = genre,
                    albumName = albumName,
                    coverUrl = coverPath,
                    audioUrl = audioFile.absolutePath,
                    playCount = 0
                )
                trackRepository.insertTrack(newTrack)

                // Если есть альбом, обновляем/создаем его
                if (albumName.isNotEmpty()) {
                    albumRepository.insertAlbum(
                        AlbumEntity(
                            name = albumName,
                            artist = artist,
                            genre = genre,
                            coverUrl = coverPath,
                            year = 2024,
                            trackCount = 1
                        )
                    )
                }
            } catch (e: Exception) {
                Log.e("PulseViewModel", "Error uploading track", e)
            }
        }
    }

    fun loadDefaultData() {
        viewModelScope.launch {
            try {
                isLoading.value = true
                val trackCount = trackRepository.getTrackCount()
                if (trackCount > 0) {
                    isLoading.value = false
                    return@launch
                }

                val targetArtists = listOf("Big Baby Tape", "Platina", "Yeat", "Travis Scott", "Drake", "The Weeknd")
                
                withContext(Dispatchers.IO) {
                    targetArtists.forEach { artistName ->
                        val realTracks = MusicApiService.searchTracks(artistName, 15)
                        
                        artistRepository.insertArtist(
                            ArtistEntity(
                                name = artistName,
                                genre = realTracks.firstOrNull()?.genre ?: "Hip-Hop",
                                imageUrl = realTracks.firstOrNull()?.coverUrl ?: ""
                            )
                        )

                        realTracks.forEach { model ->
                            trackRepository.insertTrack(TrackEntity.fromModel(model))
                        }

                        realTracks.groupBy { it.albumName }.forEach { (albumTitle, tracks) ->
                            albumRepository.insertAlbum(
                                AlbumEntity(
                                    name = albumTitle,
                                    artist = artistName,
                                    genre = tracks.first().genre,
                                    coverUrl = tracks.first().coverUrl,
                                    year = 2024,
                                    trackCount = tracks.size
                                )
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("PulseViewModel", "Error loading music", e)
            } finally {
                isLoading.value = false
            }
        }
    }
}


fun formatTime(seconds: Int): String {
    val minutes = seconds / 60
    val secs = seconds % 60
    return "$minutes:${secs.toString().padStart(2, '0')}"
}

class PulseViewModelFactory(
    private val application: Application,
    private val trackRepository: TrackRepository,
    private val artistRepository: ArtistRepository,
    private val albumRepository: AlbumRepository
) : ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PulseViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PulseViewModel(application, trackRepository, artistRepository, albumRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
