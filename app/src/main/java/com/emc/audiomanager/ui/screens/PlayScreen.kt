package com.emc.audiomanager.ui.screens

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.emc.audiomanager.ui.audio.MiniPlayer
import com.emc.audiomanager.utils.DeviceAudio
import com.emc.audiomanager.utils.loadAllAudios
import com.emc.audiomanager.viewmodel.AudioPlayerViewModel

@Composable
fun PlayScreenWithPermission() {
    AudioPermissionRequest {
        PlayScreen()
    }
}

@Composable
fun PlayScreen() {
    val context = LocalContext.current
    val viewModel: AudioPlayerViewModel = viewModel(
        factory = ViewModelProvider.AndroidViewModelFactory(context.applicationContext as Application)
    )
    val allAudios = remember { loadAllAudios(context) }

    var expandFullPlayer by remember { mutableStateOf(false) }

    LaunchedEffect(allAudios) {
        if (allAudios.isNotEmpty() && viewModel.queue.isEmpty()) {
            viewModel.play(allAudios.first(), allAudios)
            viewModel.player.pause()
        }
    }

    Scaffold(
        bottomBar = {
            if (!expandFullPlayer && viewModel.queue.isNotEmpty()) {
                MiniPlayer(viewModel) { expandFullPlayer = true }
            }
        },
        containerColor = Color(0xFF121212)
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (expandFullPlayer) {
                FullPlayerScreen(viewModel) { expandFullPlayer = false }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Your Audio Library",
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(24.dp))

                    val folders = allAudios.groupBy { it.folder }
                    folders.forEach { (folderName, audios) ->
                        Text(
                            text = folderName,
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                        audios.forEach { audio ->
                            AudioItem(audio, audios, viewModel)
                        }
                        Spacer(Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}


@Composable
fun AudioItem(audio: DeviceAudio, list: List<DeviceAudio>, viewModel: AudioPlayerViewModel) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable {
                if (viewModel.queue.getOrNull(viewModel.currentIndex)?.id == audio.id) {
                    viewModel.togglePlayPause()
                } else {
                    viewModel.play(audio, list)
                }
            },
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E2F)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(audio.title, color = Color.White, fontWeight = FontWeight.Bold)
                    Text(audio.artist, color = Color.Gray, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun AudioPermissionRequest(content: @Composable () -> Unit) {
    val context = LocalContext.current
    var hasPermission by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted -> hasPermission = granted }

    LaunchedEffect(Unit) {
        val permission = if (Build.VERSION.SDK_INT >= 33)
            Manifest.permission.READ_MEDIA_AUDIO
        else
            Manifest.permission.READ_EXTERNAL_STORAGE

        val granted = ContextCompat.checkSelfPermission(
            context,
            permission
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) hasPermission = true else launcher.launch(permission)
    }

    if (hasPermission) {
        content()
    } else {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("Permission required to access audios", color = Color.White)
        }
    }
}
