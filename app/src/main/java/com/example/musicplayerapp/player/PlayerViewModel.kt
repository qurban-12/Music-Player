package com.example.musicplayerapp.player

import android.app.Application
import android.content.ComponentName
import android.content.ContentResolver
import android.database.Cursor
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.musicplayerapp.data.AppDatabase
import com.example.musicplayerapp.data.MediaItemEntity
import com.example.musicplayerapp.data.MediaRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

class PlayerViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = MediaRepository(
        AppDatabase.getInstance(application).mediaItemDao()
    )

    val playlist: StateFlow<List<MediaItemEntity>> = repository.playlist
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val favorites: StateFlow<List<MediaItemEntity>> = repository.favorites
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying

    private val _currentTitle = MutableStateFlow<String?>(null)
    val currentTitle: StateFlow<String?> = _currentTitle

    private val _currentUri = MutableStateFlow<String?>(null)
    val currentUri: StateFlow<String?> = _currentUri

    private val _currentMimeType = MutableStateFlow<String?>(null)
    val currentMimeType: StateFlow<String?> = _currentMimeType

    private val _currentArtist = MutableStateFlow<String?>(null)
    val currentArtist: StateFlow<String?> = _currentArtist

    private val _currentAlbum = MutableStateFlow<String?>(null)
    val currentAlbum: StateFlow<String?> = _currentAlbum

    private val _positionMs = MutableStateFlow(0L)
    val positionMs: StateFlow<Long> = _positionMs

    private val _durationMs = MutableStateFlow(0L)
    val durationMs: StateFlow<Long> = _durationMs

    private val _currentIndex = MutableStateFlow(-1)
    val currentIndex: StateFlow<Int> = _currentIndex

    private var controller: MediaController? = null
    private var pendingPlayIndex: Int? = null
    private var pendingMediaItems: List<MediaItem>? = null
    private var progressJob: Job? = null

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _isPlaying.value = isPlaying
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            updateCurrentMedia()
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            if (playbackState == Player.STATE_IDLE || playbackState == Player.STATE_ENDED) {
                _isPlaying.value = false
            }
            updateCurrentMedia()
        }
    }

    init {
        connectController()
        startProgressUpdates()
    }

    private fun connectController() {
        val context = getApplication<Application>()
        val token = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        val controllerFuture = MediaController.Builder(context, token).buildAsync()

        controllerFuture.addListener({
            controller = controllerFuture.get()
            controller?.addListener(playerListener)
            updateCurrentMedia()

            val pendingItems = pendingMediaItems
            val pendingIndex = pendingPlayIndex
            if (pendingItems != null && pendingIndex != null) {
                pendingMediaItems = null
                pendingPlayIndex = null
                playItems(pendingItems, pendingIndex)
            } else if (pendingIndex != null) {
                pendingPlayIndex = null
                playFromIndex(pendingIndex)
            }
        }, ContextCompat.getMainExecutor(context))
    }

    fun addMedia(uris: List<Uri>, resolver: ContentResolver) {
        viewModelScope.launch(Dispatchers.IO) {
            val items = uris.mapNotNull { uri ->
                val metadata = extractMetadata(resolver, uri)
                val title = metadata.title
                    ?: queryDisplayName(resolver, uri)
                    ?: uri.lastPathSegment
                    ?: "Unknown"
                val mime = resolver.getType(uri) ?: "application/octet-stream"
                MediaItemEntity(
                    uri = uri.toString(),
                    title = title,
                    artist = metadata.artist,
                    album = metadata.album,
                    durationMs = metadata.durationMs,
                    mimeType = mime
                )
            }
            if (items.isNotEmpty()) {
                repository.insertAll(items)
                val updated = repository.playlist.first()
                if (updated.isNotEmpty()) {
                    playItems(updated.map { it.toMediaItem() }, 0)
                }
            }
        }
    }

    fun playFromIndex(index: Int) {
        val currentPlaylist = playlist.value
        if (currentPlaylist.isEmpty() || index !in currentPlaylist.indices) return

        val mediaItems = currentPlaylist.map { it.toMediaItem() }
        playItems(mediaItems, index)
    }

    private fun playItems(items: List<MediaItem>, index: Int) {
        val mediaController = controller
        if (mediaController == null) {
            pendingMediaItems = items
            pendingPlayIndex = index
            return
        }

        mediaController.setMediaItems(items, index, 0L)
        mediaController.prepare()
        mediaController.play()
        _currentIndex.value = index
    }

    fun togglePlayPause() {
        val mediaController = controller ?: return
        if (mediaController.isPlaying) {
            mediaController.pause()
        } else {
            mediaController.play()
        }
    }

    fun seekTo(position: Long) {
        controller?.seekTo(position.coerceAtLeast(0L))
    }

    fun skipNext() {
        controller?.seekToNextMediaItem()
    }

    fun skipPrevious() {
        controller?.seekToPreviousMediaItem()
    }

    fun stopPlayback() {
        controller?.stop()
        _isPlaying.value = false
    }

    fun deleteItem(item: MediaItemEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.delete(item)
        }
    }

    fun toggleFavorite(item: MediaItemEntity, isFavorite: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateFavorite(item.id, isFavorite)
        }
    }

    private fun updateCurrentMedia() {
        val mediaController = controller ?: return
        val mediaItem = mediaController.currentMediaItem
        _currentTitle.value = mediaItem?.mediaMetadata?.title?.toString()
        _currentArtist.value = mediaItem?.mediaMetadata?.artist?.toString()
        _currentAlbum.value = mediaItem?.mediaMetadata?.albumTitle?.toString()
        _currentUri.value = mediaItem?.localConfiguration?.uri?.toString()
        _currentMimeType.value = mediaItem?.localConfiguration?.mimeType
        _currentIndex.value = mediaController.currentMediaItemIndex
        val duration = mediaController.duration
        _durationMs.value = if (duration > 0) duration else 0L
    }

    private fun startProgressUpdates() {
        progressJob?.cancel()
        progressJob = viewModelScope.launch {
            while (isActive) {
                val mediaController = controller
                if (mediaController != null) {
                    _positionMs.value = mediaController.currentPosition
                    val duration = mediaController.duration
                    _durationMs.value = if (duration > 0) duration else 0L
                }
                delay(500)
            }
        }
    }

    private fun queryDisplayName(resolver: ContentResolver, uri: Uri): String? {
        var cursor: Cursor? = null
        return try {
            cursor = resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            if (cursor != null && cursor.moveToFirst()) {
                val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index != -1) cursor.getString(index) else null
            } else {
                null
            }
        } finally {
            cursor?.close()
        }
    }

    private fun extractMetadata(resolver: ContentResolver, uri: Uri): MediaMetadataInfo {
        val retriever = MediaMetadataRetriever()
        return try {
            resolver.openFileDescriptor(uri, "r")?.use { pfd ->
                retriever.setDataSource(pfd.fileDescriptor)
            }
            MediaMetadataInfo(
                title = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE),
                artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST),
                album = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM),
                durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                    ?.toLongOrNull() ?: 0L
            )
        } catch (ex: Exception) {
            MediaMetadataInfo(null, null, null, 0L)
        } finally {
            retriever.release()
        }
    }

    override fun onCleared() {
        progressJob?.cancel()
        controller?.removeListener(playerListener)
        controller?.release()
        super.onCleared()
    }
}

private data class MediaMetadataInfo(
    val title: String?,
    val artist: String?,
    val album: String?,
    val durationMs: Long
)

class PlayerViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PlayerViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PlayerViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
