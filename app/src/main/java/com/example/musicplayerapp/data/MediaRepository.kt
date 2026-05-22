package com.example.musicplayerapp.data

import kotlinx.coroutines.flow.Flow

class MediaRepository(private val dao: MediaItemDao) {
    val playlist: Flow<List<MediaItemEntity>> = dao.getAll()
    val favorites: Flow<List<MediaItemEntity>> = dao.getFavorites()

    suspend fun insertAll(items: List<MediaItemEntity>) {
        dao.insertAll(items)
    }

    suspend fun delete(item: MediaItemEntity) {
        dao.delete(item)
    }

    suspend fun updateFavorite(id: Long, isFavorite: Boolean) {
        dao.updateFavorite(id, isFavorite)
    }
}
