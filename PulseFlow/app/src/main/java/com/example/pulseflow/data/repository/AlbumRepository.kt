package com.example.pulseflow.data.repository

import com.example.pulseflow.data.local.AlbumDao
import com.example.pulseflow.data.local.AlbumEntity
import kotlinx.coroutines.flow.Flow

class AlbumRepository(private val albumDao: AlbumDao) {

    fun getAllAlbums(): Flow<List<AlbumEntity>> = albumDao.getAllAlbums()

    fun getAlbumsByArtist(artist: String): Flow<List<AlbumEntity>> =
        albumDao.getAlbumsByArtist(artist)

    suspend fun getAlbumByName(name: String): AlbumEntity? = albumDao.getAlbumByName(name)

    suspend fun insertAlbum(album: AlbumEntity) = albumDao.insertAlbum(album)

    suspend fun getAlbumCount(): Int = albumDao.getAlbumCount()
}