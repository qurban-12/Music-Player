package com.example.musicplayerapp.ui

import android.Manifest
import android.app.Application
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.musicplayerapp.data.MediaItemEntity
import com.example.musicplayerapp.player.PlayerViewModel
import com.example.musicplayerapp.player.PlayerViewModelFactory

private val CardSurface = Color(0xFFFFE6EE)
private val PinkBg = Color(0xFFB8326A)
private val BlackSurface = Color(0xFF000000)
private val WhiteOnBlack = Color(0xFFFFFFFF)

@Composable
fun MainScreen() {
    val context = LocalContext.current
    val application = context.applicationContext as Application
    val viewModel: PlayerViewModel = viewModel(factory = PlayerViewModelFactory(application))

    val playlist by viewModel.playlist.collectAsState()
    val favorites by viewModel.favorites.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val currentTitle by viewModel.currentTitle.collectAsState()
    val currentUri by viewModel.currentUri.collectAsState()
    val currentMimeType by viewModel.currentMimeType.collectAsState()
    val currentArtist by viewModel.currentArtist.collectAsState()
    val currentAlbum by viewModel.currentAlbum.collectAsState()
    val positionMs by viewModel.positionMs.collectAsState()
    val durationMs by viewModel.durationMs.collectAsState()
    val currentIndex by viewModel.currentIndex.collectAsState()
    val currentItem = playlist.getOrNull(currentIndex)

    val pickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            uris.forEach { uri -> takePersistableReadPermission(context, uri) }
            viewModel.addMedia(uris, context.contentResolver)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        pickerLauncher.launch(arrayOf("audio/*", "video/*"))
    }

    val gradient = Brush.linearGradient(
        listOf(PinkBg, Color(0xFF9F2A5C))
    )


    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradient)
    ) {
        var showPlaylist by remember { mutableStateOf(false) }
        var shuffleOn by rememberSaveable { mutableStateOf(false) }
        var isFavorite by rememberSaveable { mutableStateOf(false) }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${context.getString(com.example.musicplayerapp.R.string.now_playing)}",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White
                )
                IconButton(onClick = { showPlaylist = !showPlaylist }) {
                    Icon(
                        imageVector = if (showPlaylist) Icons.Default.Close else Icons.Default.Menu,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                ArtworkCard()
            }

            NowPlayingDetails(
                title = currentTitle ?: "Nothing playing",
                artist = currentArtist,
                album = currentAlbum,
                isPlaying = isPlaying,
                positionMs = positionMs,
                durationMs = durationMs,
                onSeek = viewModel::seekTo,
                shuffleOn = shuffleOn,
                onShuffleToggle = { shuffleOn = !shuffleOn },
                isFavorite = currentItem?.isFavorite ?: isFavorite,
                onFavoriteToggle = {
                    currentItem?.let { item ->
                        viewModel.toggleFavorite(item, !item.isFavorite)
                    }
                },
                onPrevious = viewModel::skipPrevious,
                onTogglePlayPause = viewModel::togglePlayPause,
                onNext = viewModel::skipNext,
                onStop = viewModel::stopPlayback,
                        onOpenExternally = {
                            if (!currentUri.isNullOrBlank()) {
                                shareMedia(context, currentUri, currentMimeType)
                            }
                        }
            )

        }

        if (currentTitle != null) {
            MiniPlayerRow(
                title = currentTitle ?: "",
                artist = currentArtist,
                isPlaying = isPlaying,
                onPrevious = viewModel::skipPrevious,
                onTogglePlayPause = viewModel::togglePlayPause,
                onNext = viewModel::skipNext,
                onOpenExternally = {
                    if (!currentUri.isNullOrBlank()) {
                        shareMedia(context, currentUri, currentMimeType)
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
            )
        }

        if (showPlaylist) {
            PlaylistDrawer(
                playlist = playlist,
                favorites = favorites,
                currentIndex = currentIndex,
                onAddMedia = {
                    val missing = missingPermissions(context)
                    if (missing.isNotEmpty()) {
                        permissionLauncher.launch(missing.toTypedArray())
                    } else {
                        pickerLauncher.launch(arrayOf("audio/*", "video/*"))
                    }
                },
                onPlay = { viewModel.playFromIndex(it) },
                onDelete = viewModel::deleteItem,
                onToggleFavorite = viewModel::toggleFavorite,
                onClose = { showPlaylist = false }
            )
        }
    }
}

@Composable
private fun ArtworkCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFC24A7A)),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.MusicNote,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier
                        .size(140.dp)
                )
            }
        }
    }
}

@Composable
private fun NowPlayingDetails(
    title: String,
    artist: String?,
    album: String?,
    isPlaying: Boolean,
    positionMs: Long,
    durationMs: Long,
    onSeek: (Long) -> Unit,
    shuffleOn: Boolean,
    onShuffleToggle: () -> Unit,
    isFavorite: Boolean,
    onFavoriteToggle: () -> Unit,
    onPrevious: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onStop: () -> Unit,
    onOpenExternally: () -> Unit
) {
    var sliderValue by remember { mutableStateOf(0f) }
    var isSeeking by remember { mutableStateOf(false) }
    val safeDuration = if (durationMs > 0) durationMs else 1L
    val progress = (positionMs.toFloat() / safeDuration).coerceIn(0f, 1f)

    if (!isSeeking) {
        sliderValue = progress
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val meta = listOfNotNull(artist, album).joinToString(" • ")
            if (meta.isNotBlank()) {
                Text(
                    text = meta,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFF7E4EC)
                )
            }
        }
        IconButton(onClick = onFavoriteToggle) {
            Icon(
                imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = null,
                tint = if (isFavorite) Color.White else Color(0xFFF7E4EC)
            )
        }
    }

    Slider(
        value = sliderValue,
        onValueChange = {
            isSeeking = true
            sliderValue = it
        },
        onValueChangeFinished = {
            onSeek((sliderValue * durationMs).toLong())
            isSeeking = false
        },
        colors = SliderDefaults.colors(
            thumbColor = Color.White,
            activeTrackColor = Color.White,
            inactiveTrackColor = Color(0x55FFFFFF)
        )
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = formatDuration(positionMs),
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFFF7E4EC)
        )
        Text(
            text = formatDuration(durationMs),
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFFF7E4EC)
        )
    }

    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onShuffleToggle) {
            Icon(
                imageVector = Icons.Default.Shuffle,
                contentDescription = null,
                tint = if (shuffleOn) Color.White else Color(0xFFF7E4EC)
            )
        }
        IconButton(onClick = onPrevious) {
            Icon(
                imageVector = Icons.Default.SkipPrevious,
                contentDescription = null,
                tint = Color.White
            )
        }
        IconButton(onClick = onTogglePlayPause) {
            Icon(
                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = null,
                tint = Color.White
            )
        }
        IconButton(onClick = onNext) {
            Icon(
                imageVector = Icons.Default.SkipNext,
                contentDescription = null,
                tint = Color.White
            )
        }
        IconButton(onClick = onStop) {
            Icon(
                imageVector = Icons.Default.Stop,
                contentDescription = null,
                tint = Color.White
            )
        }
        IconButton(onClick = onOpenExternally) {
            Icon(
                imageVector = Icons.Default.Share,
                contentDescription = null,
                tint = Color.White
            )
        }
    }
}

@Composable
private fun MiniPlayerRow(
    title: String,
    artist: String?,
    isPlaying: Boolean,
    onPrevious: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onOpenExternally: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                    color = Color.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!artist.isNullOrBlank()) {
                    Text(
                        text = artist,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF3D3D3D),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onPrevious) {
                    Icon(imageVector = Icons.Default.SkipPrevious, contentDescription = null)
                }
                IconButton(onClick = onTogglePlayPause) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = null
                    )
                }
                IconButton(onClick = onNext) {
                    Icon(imageVector = Icons.Default.SkipNext, contentDescription = null)
                }
                IconButton(onClick = onOpenExternally) {
                    Icon(imageVector = Icons.Default.Share, contentDescription = null)
                }
            }
        }
    }
}

@Composable
private fun PlaylistRow(
    item: MediaItemEntity,
    isCurrent: Boolean,
    onPlay: () -> Unit,
    onDelete: () -> Unit,
    onToggleFavorite: (MediaItemEntity, Boolean) -> Unit
) {
    val borderColor = if (isCurrent) WhiteOnBlack.copy(alpha = 0.35f) else Color.Transparent

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(width = 0.5.dp, color = borderColor, shape = MaterialTheme.shapes.medium),
        colors = CardDefaults.cardColors(containerColor = BlackSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.bodyLarge,
                color = WhiteOnBlack,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val meta = listOfNotNull(item.artist, item.album).joinToString(" • ")
            if (meta.isNotBlank()) {
                Text(
                    text = meta,
                    style = MaterialTheme.typography.bodyMedium,
                    color = WhiteOnBlack
                )
            }
            Text(
                text = "${formatDuration(item.durationMs)} • ${item.mimeType}",
                style = MaterialTheme.typography.bodyMedium,
                color = WhiteOnBlack
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onPlay) {
                    Text(text = "Play", color = WhiteOnBlack)
                }
                IconButton(onClick = { onToggleFavorite(item, !item.isFavorite) }) {
                    Icon(
                        imageVector = if (item.isFavorite) {
                            Icons.Filled.Favorite
                        } else {
                            Icons.Outlined.FavoriteBorder
                        },
                        contentDescription = null,
                        tint = WhiteOnBlack
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = null,
                        tint = WhiteOnBlack
                    )
                }
            }
        }
    }
}

@Composable
private fun PlaylistDrawer(
    playlist: List<MediaItemEntity>,
    favorites: List<MediaItemEntity>,
    currentIndex: Int,
    onAddMedia: () -> Unit,
    onPlay: (Int) -> Unit,
    onDelete: (MediaItemEntity) -> Unit,
    onToggleFavorite: (MediaItemEntity, Boolean) -> Unit,
    onClose: () -> Unit
) {
    var selectedTab by rememberSaveable { mutableStateOf(0) }
    val tabs = listOf("All", "Favorites")
    val visibleList = if (selectedTab == 1) favorites else playlist

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xAA000000))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BlackSurface)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Playlist",
                    style = MaterialTheme.typography.titleMedium,
                    color = WhiteOnBlack
                )
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = null,
                        tint = WhiteOnBlack
                    )
                }
            }

            Button(
                onClick = onAddMedia,
                colors = ButtonDefaults.buttonColors(
                    containerColor = WhiteOnBlack,
                    contentColor = BlackSurface
                )
            ) {
                Text(text = "Add Media")
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tabs.forEachIndexed { index, label ->
                    val selected = index == selectedTab
                    Button(
                        onClick = { selectedTab = index },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selected) WhiteOnBlack else Color(0xFF222222),
                            contentColor = if (selected) BlackSurface else WhiteOnBlack
                        )
                    ) {
                        Text(text = label)
                    }
                }
            }

            if (visibleList.isEmpty()) {
                Text(
                    text = if (selectedTab == 1) {
                        "No favorite songs yet. Tap the heart to add some."
                    } else {
                        "Your playlist is empty. Add audio or video files."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = WhiteOnBlack
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(visibleList) { index, item ->
                        val actualIndex = if (selectedTab == 1) {
                            playlist.indexOfFirst { it.id == item.id }
                        } else {
                            index
                        }
                        PlaylistRow(
                            item = item,
                            isCurrent = actualIndex == currentIndex,
                            onPlay = { if (actualIndex >= 0) onPlay(actualIndex) },
                            onDelete = { onDelete(item) },
                            onToggleFavorite = onToggleFavorite
                        )
                    }
                }
            }
        }
    }
}

private fun formatDuration(durationMs: Long): String {
    if (durationMs <= 0) return "0:00"
    val totalSeconds = durationMs / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%d:%02d".format(minutes, seconds)
}

private fun missingPermissions(context: Context): List<String> {
    val permissions = mutableListOf<String>()
    if (Build.VERSION.SDK_INT >= 33) {
        permissions += Manifest.permission.READ_MEDIA_AUDIO
        permissions += Manifest.permission.READ_MEDIA_VIDEO
        permissions += Manifest.permission.POST_NOTIFICATIONS
    } else {
        permissions += Manifest.permission.READ_EXTERNAL_STORAGE
    }

    return permissions.filter {
        ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED
    }
}

private fun takePersistableReadPermission(context: Context, uri: Uri) {
    val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
    try {
        context.contentResolver.takePersistableUriPermission(uri, flags)
    } catch (ex: SecurityException) {
        // Ignore if the permission cannot be persisted.
    }
}

private fun shareMedia(context: Context, uriString: String?, mimeType: String?) {
    val uri = uriString?.let { Uri.parse(it) } ?: return
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = mimeType ?: "*/*"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    val chooser = Intent.createChooser(intent, "Share media")
    try {
        context.startActivity(chooser)
    } catch (ex: ActivityNotFoundException) {
        // No share targets available.
    }
}
