package com.emc.audiomanager.ui.audio

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.emc.audiomanager.R
import com.emc.audiomanager.ui.theme.BlueDark
import com.emc.audiomanager.ui.theme.PrimaryColor
import com.emc.audiomanager.ui.theme.SecondaryColor
import com.emc.audiomanager.viewmodel.AudioPlayerViewModel

@Composable
fun MiniPlayer(viewModel: AudioPlayerViewModel, onExpand: () -> Unit) {
    val audio = viewModel.queue.getOrNull(viewModel.currentIndex)
    if (audio == null) return

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(145.dp)
            .clickable { onExpand() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SecondaryColor),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.padding(bottom = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.music),
                            contentDescription = "Music",
                            tint = Color.White,
                            modifier = Modifier
                                .size(24.dp)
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


                        Text(
                            text = "Currently playing...",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = audio.title,
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(audio.artist, color = Color.White, fontSize = 12.sp)

                    Spacer(Modifier.height(4.dp))
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { viewModel.previous() }) {
                        Icon(painterResource(R.drawable.previous), null, tint = Color.White)
                    }

                    IconButton(onClick = { viewModel.togglePlayPause() }) {
                        Icon(
                            painter = painterResource(if (viewModel.isPlaying) R.drawable.pause_audio else R.drawable.play_audio),
                            contentDescription = null,
                            tint = Color(0xFF00FFAA)
                        )
                    }

                    IconButton(onClick = { viewModel.next() }) {
                        Icon(painterResource(R.drawable.next), null, tint = Color.White)
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
            ) {
                Text(
                    formatMillis(viewModel.currentPosition),
                    color = Color.White,
                    fontSize = 13.sp
                )

                Text(formatMillis(viewModel.duration), color = Color.White, fontSize = 13.sp)
            }
        }
    }
}

fun formatMillis(millis: Long): String {
    val totalSeconds = millis / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%d:%02d".format(minutes, seconds)
}
