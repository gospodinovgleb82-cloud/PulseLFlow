package com.example.pulseflow.domain.usecase

import com.example.pulseflow.data.repository.TrackRepository
import com.example.pulseflow.domain.model.Track
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GetTopTracksUseCase(private val trackRepository: TrackRepository) {

    // operator fun invoke позволяет вызывать класс как функцию: getTopTracksUseCase()
    operator fun invoke(): Flow<List<Track>> {
        return trackRepository.getTopTracks().map { entities ->
            entities.map { entity ->
                Track(
                    id = entity.id,
                    title = entity.title,
                    artist = entity.artist,
                    genre = entity.genre,
                    playCount = entity.playCount,
                    coverUrl = entity.coverUrl,
                    artistImageUrl = entity.artistImageUrl,
                    artistBio = entity.artistBio,
                    albumName = entity.albumName
                )
            }.sortedByDescending { it.playCount } // Бизнес-логика: сортировка топа
        }
    }
}