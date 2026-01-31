package com.emc.audiomanager.ui.screens

import android.content.ContentValues
import android.content.Context
import android.provider.MediaStore
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.emc.audiomanager.R
import com.emc.audiomanager.ui.theme.BlueDark
import com.emc.audiomanager.ui.theme.PrimaryColor
import com.emc.audiomanager.ui.theme.SecondaryColor
import com.emc.audiomanager.utils.DeviceAudio
import com.emc.audiomanager.utils.formatTime
import com.emc.audiomanager.utils.loadAllAudios
import kotlinx.coroutines.delay

@Composable
fun AudioFeedScreen(context: Context) {
    val audios =
        remember { mutableStateListOf<DeviceAudio>().apply { addAll(loadAllAudios(context)) } }

    val player = remember { ExoPlayer.Builder(context).build() }
    var currentAudioIndex by remember { mutableIntStateOf(-1) }
    var isPlaying by remember { mutableStateOf(false) }
    var shuffleEnabled by remember { mutableStateOf(false) }
    val shuffledIndices = remember { mutableStateListOf<Int>() }

    var currentPosition by remember { mutableLongStateOf(0L) }
    var duration by remember { mutableLongStateOf(0L) }
    var showFullPlayer by remember { mutableStateOf(false) }

    LaunchedEffect(currentAudioIndex, isPlaying) {
        while (isPlaying && currentAudioIndex >= 0) {
            currentPosition = player.currentPosition
            duration = player.duration.coerceAtLeast(0)
            delay(500)
        }
    }

    LaunchedEffect(player) {
        player.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                if (state == ExoPlayer.STATE_ENDED && currentAudioIndex >= 0) {
                    if (shuffleEnabled) {
                        val nextIndex = (audios.indices).random()
                        currentAudioIndex = nextIndex
                    } else {
                        currentAudioIndex = (currentAudioIndex + 1).coerceAtMost(audios.lastIndex)
                    }
                    player.setMediaItem(MediaItem.fromUri(audios[currentAudioIndex].uri))
                    player.prepare()
                    player.play()
                }
            }
        })
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Audios/Musics", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))

        audios.forEachIndexed { index, audio ->
            val isCurrent = currentAudioIndex == index
            AudioCard(
                context = context,
                audio = audio,
                isCurrent = isCurrent,
                onClick = {
                    currentAudioIndex = index
                    player.setMediaItem(MediaItem.fromUri(audio.uri))
                    player.prepare()
                    player.play()
                    isPlaying = true
                    showFullPlayer = true
                },
                currentPosition = if (isCurrent) currentPosition else 0L,
                duration = if (isCurrent) duration else 0L,
                onSeek = { pos -> if (isCurrent) player.seekTo(pos) },
                onAudioDeleted = {
                    audios.remove(audio)
                },
                onAudioEdited = { newTitle ->
                    renameAudio(context, audio, newTitle)
                    val idx = audios.indexOfFirst { it.id == audio.id }
                    if (idx >= 0) audios[idx] = audios[idx].copy(title = newTitle)
                }
            )
            Spacer(Modifier.height(12.dp))
        }
    }

    if (showFullPlayer && currentAudioIndex >= 0) {
        FullPlayer(
            audio = audios[currentAudioIndex],
            isPlaying = isPlaying,
            onClose = { showFullPlayer = false },
            onPlayPause = {
                if (player.isPlaying) player.pause() else player.play()
                isPlaying = player.isPlaying
            },
            onNext = {
                if (shuffleEnabled) {
                    if (shuffledIndices.isEmpty()) {
                        shuffledIndices.addAll(audios.indices.shuffled())
                    }
                    val nextShuffledIndex = shuffledIndices.removeAt(0)
                    currentAudioIndex = nextShuffledIndex
                } else {
                    currentAudioIndex = (currentAudioIndex + 1).coerceAtMost(audios.lastIndex)
                }
                player.setMediaItem(MediaItem.fromUri(audios[currentAudioIndex].uri))
                player.prepare()
                player.play()
                isPlaying = true
            },
            onPrevious = {
                currentAudioIndex = if (shuffleEnabled) {
                    (0 until audios.size).random()
                } else {
                    (currentAudioIndex - 1).coerceAtLeast(0)
                }
                player.setMediaItem(MediaItem.fromUri(audios[currentAudioIndex].uri))
                player.prepare()
                player.play()
                isPlaying = true
            },
            currentPosition = currentPosition,
            duration = duration,
            onSeek = { pos -> player.seekTo(pos) },
            shuffleEnabled = shuffleEnabled,
            onShuffleToggle = {
                shuffleEnabled = !shuffleEnabled
                if (shuffleEnabled) {
                    shuffledIndices.clear()
                    shuffledIndices.addAll(
                        audios.indices.shuffled().filter { it != currentAudioIndex })
                }
            }
        )
    }
}


@Composable
fun AudioCard(
    context: Context,
    audio: DeviceAudio,
    isCurrent: Boolean,
    onClick: () -> Unit,
    currentPosition: Long,
    duration: Long,
    onSeek: (Long) -> Unit,
    onAudioDeleted: () -> Unit,
    onAudioEdited: (String) -> Unit
) {
    var showEditDialog by remember { mutableStateOf(false) }
    var newTitle by remember { mutableStateOf(audio.title) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = if (isCurrent) Color(0xFF1E1E2F) else Color(0xFF222232)
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Icon(
                painterResource(R.drawable.music_full),
                contentDescription = "Music",
                modifier = Modifier
                    .graphicsLayer(alpha = 0.99f)
                    .drawWithCache {
                        onDrawWithContent {
                            drawContent()
                            drawRect(
                                brush = Brush.linearGradient(
                                    listOf(
                                        BlueDark, PrimaryColor,
                                        SecondaryColor
                                    )
                                ),
                                blendMode = BlendMode.SrcAtop
                            )
                        }
                    }
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 16.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.title),
                    modifier = Modifier.size(28.dp),
                    contentDescription = null,
                    tint = Color.White
                )
                Text(
                    text = audio.title,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    maxLines = 1
                )
            }

            Spacer(Modifier.height(4.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    painterResource(R.drawable.artist),
                    modifier = Modifier.size(28.dp),
                    contentDescription = null,
                    tint = Color.White
                )
                Text(audio.artist, color = Color.Gray, fontSize = 14.sp, maxLines = 1)
            }

            if (isCurrent) {
                Spacer(Modifier.height(8.dp))
                Slider(
                    value = currentPosition.toFloat(),
                    onValueChange = { onSeek(it.toLong()) },
                    valueRange = 0f..duration.toFloat(),
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFF00FFAA),
                        activeTrackColor = Color(0xFF00FFAA),
                        inactiveTrackColor = Color.Gray
                    )
                )
            }

            Row(
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(top = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Icon(
                    painterResource(R.drawable.play),
                    contentDescription = "Play",
                    modifier = Modifier
                        .size(24.dp)
                        .clickable { onClick() },
                    tint = Color.White
                )

                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit",
                    tint = Color.White,
                    modifier = Modifier.clickable { showEditDialog = true }
                )

                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = Color.Red,
                    modifier = Modifier.clickable {
                        deleteAudio(context, audio)
                        onAudioDeleted()
                    }
                )
            }
        }
    }

    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Edit Audio Title") },
            text = {
                TextField(
                    value = newTitle,
                    onValueChange = { newTitle = it },
                    placeholder = { Text("Enter new title") }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onAudioEdited(newTitle)
                    showEditDialog = false
                }) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("Cancel") }
            }
        )
    }
}

fun deleteAudio(context: Context, audio: DeviceAudio) {
    try {
        val rowsDeleted = context.contentResolver.delete(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            "${MediaStore.Audio.Media._ID}=?",
            arrayOf(audio.id.toString())
        )
        if (rowsDeleted > 0) {
            Log.d("AudioCard", "Deleted ${audio.title}")
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

fun renameAudio(context: Context, audio: DeviceAudio, newTitle: String) {
    try {
        val values = ContentValues().apply {
            put(MediaStore.Audio.Media.TITLE, newTitle)
            put(MediaStore.Audio.Media.DISPLAY_NAME, "$newTitle.mp3")
        }
        val rowsUpdated = context.contentResolver.update(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            values,
            "${MediaStore.Audio.Media._ID}=?",
            arrayOf(audio.id.toString())
        )
        if (rowsUpdated > 0) {
            Log.d("AudioCard", "Renamed ${audio.title} -> $newTitle")
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

@Composable
fun FullPlayer(
    audio: DeviceAudio,
    isPlaying: Boolean,
    onClose: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    currentPosition: Long,
    duration: Long,
    onSeek: (Long) -> Unit,
    shuffleEnabled: Boolean,
    onShuffleToggle: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(onClick = onClose) {
            Icon(painterResource(R.drawable.down), null, tint = Color.White)
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(24.dp))
            Text(audio.title, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Text(audio.artist, color = Color.Gray, fontSize = 16.sp)
            Spacer(Modifier.height(32.dp))
            Slider(
                value = currentPosition.toFloat(),
                onValueChange = { onSeek(it.toLong()) },
                valueRange = 0f..duration.toFloat(),
                colors = SliderDefaults.colors(
                    thumbColor = Color(0xFF00FFAA),
                    activeTrackColor = Color(0xFF00FFAA),
                    inactiveTrackColor = Color.Gray
                )
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(formatTime(currentPosition), color = Color.White, fontSize = 12.sp)
                Text(formatTime(duration), color = Color.White, fontSize = 12.sp)
            }
            Spacer(Modifier.height(32.dp))
            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(onClick = onPrevious) {
                    Icon(painterResource(R.drawable.previous), null, tint = Color.White)
                }
                IconButton(onClick = onPlayPause) {
                    Icon(
                        painterResource(if (isPlaying) R.drawable.pause_audio else R.drawable.play_audio),
                        null,
                        tint = Color(0xFF00FFAA)
                    )
                }
                IconButton(onClick = onNext) {
                    Icon(painterResource(R.drawable.next), null, tint = Color.White)
                }
            }
            Spacer(Modifier.height(16.dp))
            IconButton(onClick = onShuffleToggle) {
                Icon(
                    painterResource(R.drawable.shuffle),
                    null,
                    tint = if (shuffleEnabled) Color.Green else Color.Gray
                )
            }
        }
    }
}
