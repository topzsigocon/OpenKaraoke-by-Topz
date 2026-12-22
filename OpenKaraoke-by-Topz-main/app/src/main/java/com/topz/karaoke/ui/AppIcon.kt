package com.topz.karaoke.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Consistent Material icon set for OpenKaraoke.
 * All app pictograms use vector artwork instead of platform-dependent emoji glyphs.
 */
private fun iconFor(name: String): ImageVector = when (name) {
    "library" -> Icons.Filled.LibraryMusic
    "queue" -> Icons.Filled.QueueMusic
    "settings" -> Icons.Filled.Settings
    "karaoke" -> Icons.Filled.Tv
    "play" -> Icons.Filled.PlayArrow
    "pause" -> Icons.Filled.Pause
    "next" -> Icons.Filled.SkipNext
    "stop" -> Icons.Filled.Stop
    "mic" -> Icons.Filled.Mic
    "mic_off" -> Icons.Filled.MicOff
    "history" -> Icons.Filled.History
    "favorite" -> Icons.Filled.Star
    "favorite_border" -> Icons.Filled.StarBorder
    "shuffle" -> Icons.Filled.Shuffle
    "folder" -> Icons.Filled.Folder
    "storage" -> Icons.Filled.Smartphone
    "sd" -> Icons.Filled.SdStorage
    "up" -> Icons.Filled.ArrowUpward
    "back" -> Icons.Filled.ArrowBack
    "radio_on" -> Icons.Filled.RadioButtonChecked
    "radio_off" -> Icons.Filled.RadioButtonUnchecked
    "backspace" -> Icons.Filled.Backspace
    "close" -> Icons.Filled.Close
    "check" -> Icons.Filled.CheckCircle
    "menu" -> Icons.Filled.Menu
    "add" -> Icons.Filled.Add
    "remove" -> Icons.Filled.Remove
    "search" -> Icons.Filled.Search
    "volume_off" -> Icons.Filled.VolumeOff
    else -> Icons.Filled.MusicNote
}

@Composable
fun AppIcon(
    name: String,
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified,
    contentDescription: String? = null
) {
    Icon(
        imageVector = iconFor(name),
        contentDescription = contentDescription,
        modifier = modifier,
        tint = tint
    )
}
