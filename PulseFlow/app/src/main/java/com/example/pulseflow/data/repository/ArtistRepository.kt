package com.example.pulseflow.data.repository

import com.example.pulseflow.data.local.ArtistDao
import com.example.pulseflow.data.local.ArtistEntity
import kotlinx.coroutines.flow.Flow

class ArtistRepository(private val artistDao: ArtistDao) {

    fun getAllArtists(): Flow<List<ArtistEntity>> = artistDao.getAllArtists()

    suspend fun getArtistByName(name: String): ArtistEntity? = artistDao.getArtistByName(name)

    suspend fun insertArtist(artist: ArtistEntity) = artistDao.insertArtist(artist)

    suspend fun getArtistCount(): Int = artistDao.getArtistCount()
}