package com.emc.audiomanager.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.emc.audiomanager.R
import com.emc.audiomanager.viewmodel.AudioPlayerViewModel

@Composable
fun FullPlayerScreen(viewModel: AudioPlayerViewModel, onClose: () -> Unit) {
    val audio = viewModel.queue.getOrNull(viewModel.currentIndex) ?: return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .background(Color(0xFF121212))
    ) {

        IconButton(onClick = onClose) {
            Icon(painterResource(R.drawable.down), null, tint = Color.White)
        }

        Spacer(Modifier.height(24.dp))
        Text(audio.title, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text(audio.artist, color = Color.Gray)

        Spacer(Modifier.height(32.dp))

        androidx.compose.material3.Slider(
            value = viewModel.currentPosition.toFloat(),
            onValueChange = { viewModel.player.seekTo(it.toLong()) },
            valueRange = 0f..viewModel.duration.toFloat(),
            colors = androidx.compose.material3.SliderDefaults.colors(
                thumbColor = Color(0xFF00FFAA),
                activeTrackColor = Color(0xFF00FFAA),
                inactiveTrackColor = Color.Gray
            )
        )

        Spacer(Modifier.height(32.dp))

        Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = { viewModel.toggleShuffle() }) {
                Icon(
                    painterResource(R.drawable.shuffle),
                    null,
                    tint = if (viewModel.shuffleEnabled) Color.Green else Color.Gray
                )
            }

            IconButton(onClick = { viewModel.previous() }) {
                Icon(painterResource(R.drawable.previous), null, tint = Color.White)
            }

            IconButton(onClick = { viewModel.togglePlayPause() }) {
                Icon(
                    painterResource(if (viewModel.isPlaying) R.drawable.pause_audio else R.drawable.play_audio),
                    null,
                    tint = Color(0xFF00FFAA)
                )
            }

            IconButton(onClick = { viewModel.next() }) {
                Icon(painterResource(R.drawable.next), null, tint = Color.White)
            }
        }
    }
}
