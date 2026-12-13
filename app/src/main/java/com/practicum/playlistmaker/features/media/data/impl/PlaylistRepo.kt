package com.practicum.playlistmaker.features.media.data.impl

import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.features.media.data.api.IFileStorageClient
import com.practicum.playlistmaker.features.media.data.db.dao.PlaylistDao
import com.practicum.playlistmaker.features.media.data.db.dao.TracksInPlaylistsDao
import com.practicum.playlistmaker.features.media.data.db.entity.PlaylistEntity
import com.practicum.playlistmaker.features.media.data.db.entity.toEntity
import com.practicum.playlistmaker.features.media.data.db.entity.toModel
import com.practicum.playlistmaker.features.media.data.db.entity.toTracksInPlaylistsEntity
import com.practicum.playlistmaker.features.media.data.dto.ResponseStorage
import com.practicum.playlistmaker.features.media.domain.api.IPlaylistRepo
import com.practicum.playlistmaker.features.media.domain.model.DeletePlaylistResult
import com.practicum.playlistmaker.features.media.domain.model.PlaylistModel
import com.practicum.playlistmaker.features.media.domain.model.SaveResult
import com.practicum.playlistmaker.features.search.domain.model.TrackModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class PlaylistRepo(
    private val playlistDao: PlaylistDao,
    private val tracksInPlaylistsDao: TracksInPlaylistsDao,
    private val storageClient: IFileStorageClient
) : IPlaylistRepo {
    override suspend fun deletePosterImage(path: String): DeletePlaylistResult {
        return when(val response = storageClient.deleteFile(path)){
            is ResponseStorage.Error -> {
                DeletePlaylistResult.Error(
                    R.string.placeholder_text_error_delete_storage
                )
            }
            is ResponseStorage.Success -> {
                DeletePlaylistResult.Success
            }
        }
    }

    override suspend fun savePosterImage(sourceUri: String): SaveResult {
        return when(val response = storageClient.saveFile(sourceUri)){
            is ResponseStorage.Error -> {
                SaveResult.Error(
                    errorMessage = R.string.placeholder_text_error_save_storage
                )
            }
            is ResponseStorage.Success -> {
                SaveResult.Success(response.path)
            }
        }
    }

    override suspend fun insertPlaylist(playlist: PlaylistModel): SaveResult {
        return try{
            val entity = playlist.toEntity()
            playlistDao.insertPlaylist(entity)
            SaveResult.Success(playlist.title)
        } catch (e: Exception){
            SaveResult.Error(
                errorMessage =  R.string.placeholder_text_error_save_playlist_database
            )
        }

    }

    override fun getPlaylists(): Flow<List<PlaylistModel>> {
        return playlistDao
            .getPlaylists()
            .map { entities -> entities.map { it.toModel() } }
    }

    override suspend fun insertTrackInPlaylist(
        track: TrackModel,
        playlist: PlaylistModel
    ): SaveResult {
        return try {
            val entityTrack = track.toTracksInPlaylistsEntity()
            tracksInPlaylistsDao.insertTrack(entityTrack)
            val updatedPlaylist = playlist.copy(
                totalTracks = playlist.totalTracks + 1,
                idsTracks = playlist.idsTracks + track.trackId
            )
            val entityPlaylist = updatedPlaylist.toEntity()
            playlistDao.insertPlaylist(entityPlaylist)
            SaveResult.Success(playlist.title)
        } catch (e: Exception){
            SaveResult.Error(
                errorMessage = R.string.placeholder_text_error_add_track_to_playlist_database
            )
        }
    }

    override suspend fun getPlaylistById(playlistId: Int): PlaylistModel {
        val entity = playlistDao.getPlaylistById(playlistId)
        return entity.toModel()
    }

    override fun getTracksByIds(tracksIds: List<Int>): Flow<List<TrackModel>> {
        return tracksInPlaylistsDao
            .getTracksByIds(tracksIds)
            .map { entities -> entities.map { it.toModel() } }
    }

    override suspend fun removeTrackFromPlaylist(trackId: Int, playlistId: Int) {
        val playlist = playlistDao.getPlaylistById(playlistId)
        val updatedTracksIds = playlist.idsTracks.filter { it != trackId }
        playlistDao.updatePlaylist(
            playlist.copy(
                idsTracks = updatedTracksIds,
                totalTracks = updatedTracksIds.size
            )
        )
        val allPlaylists = playlistDao.getPlaylists().first()
        removeUnusedTrack(trackId, allPlaylists)
    }

    override suspend fun deletePlaylist(playlistId: Int): DeletePlaylistResult {
        return try {
            val playlist = playlistDao.getPlaylistById(playlistId)
            playlistDao.deletePlaylistById(playlistId)
            val allPlaylists = playlistDao.getPlaylists().first()
            playlist.idsTracks.forEach{ trackId ->
                removeUnusedTrack(trackId, allPlaylists)
            }
            DeletePlaylistResult.Success
        } catch (e: Exception){
            DeletePlaylistResult.Error(
                R.string.placeholder_text_error_delete_playlist_database
            )
        }
    }

    suspend fun removeUnusedTrack(trackId: Int, allPlaylists: List<PlaylistEntity>) {
        val isUsed = allPlaylists.any{ it.idsTracks.contains(trackId)}
        if(!isUsed){
            tracksInPlaylistsDao.removeTrackById(trackId)
        }
    }
}