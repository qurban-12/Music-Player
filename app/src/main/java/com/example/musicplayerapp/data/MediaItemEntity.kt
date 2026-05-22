package com.example.musicplayerapp.data

import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "media_items")
data class MediaItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val uri: String,
    val title: String,
    val artist: String?,
    val album: String?,
    val durationMs: Long,
    val mimeType: String,
    val isFavorite: Boolean = false,
    val addedAt: Long = System.currentTimeMillis()
) {
    fun toMediaItem(): MediaItem {
        val metadata = MediaMetadata.Builder()
            .setTitle(title)
            .setArtist(artist)
            .setAlbumTitle(album)
            .build()

        return MediaItem.Builder()
            .setUri(uri)
            .setMediaMetadata(metadata)
            .setMimeType(mimeType)
            .build()
    }
}
