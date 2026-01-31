package com.emc.audiomanager.utils

import android.net.Uri

data class DeviceAudio(
    val id: Long,
    val title: String,
    val artist: String,
    val uri: Uri,
    val duration: Long,
    val folder: String
)

