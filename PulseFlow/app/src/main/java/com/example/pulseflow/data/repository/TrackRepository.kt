package com.example.pulseflow.data.repository

import com.example.pulseflow.data.local.TrackDao
import com.example.pulseflow.data.local.TrackEntity
import kotlinx.coroutines.flow.Flow

class TrackRepository(private val trackDao: TrackDao) {

    fun getTopTracks(): Flow<List<TrackEntity>> = trackDao.getTopTracks()

    suspend fun insertTrack(track: TrackEntity) = trackDao.insertTrack(track)

    suspend fun getTrackCount(): Int = trackDao.getTrackCount()
}