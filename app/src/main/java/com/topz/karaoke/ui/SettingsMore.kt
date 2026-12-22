package com.topz.karaoke.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.topz.karaoke.data.LyricsOutline
import com.topz.karaoke.data.OrientationLock
import com.topz.karaoke.data.RepeatMode
import com.topz.karaoke.data.SongSort

/** Mga dagdag na setting: itsura, tunog, queue, keypad at bubble, library, at backup. */
@Composable
fun MoreSettings(vm: KaraokeViewModel) {
    MoreTitle("Karaoke Mode (more)")
    ChoiceRow(
        title = "Text shadow/outline",
        options = listOf(
            LyricsOutline.NONE to "None",
            LyricsOutline.THIN to "Thin",
            LyricsOutline.MEDIUM to "Medium",
            LyricsOutline.THICK to "Thick"
        ),
        selected = vm.lyricsOutline,
        onSelect = { vm.chooseLyricsOutline(it) }
    )
    Spacer(Modifier.height(8.dp))
    MoreSwitch("Show QUEUE indicator", null, vm.showQueueIndicator) { vm.toggleShowQueueIndicator() }
    MoreSwitch("Show small title at the top", null, vm.showTopTitle) { vm.toggleShowTopTitle() }
    MoreSwitch("Include number in the top title", null, vm.topTitleNumber) { vm.toggleTopTitleNumber() }
    MoreSwitch(
        "Countdown dots",
        "Shows ● ● ● at the bottom of the screen during the wait before a song starts (the title card stays in place). Requires a delay longer than 0 seconds.",
        vm.countdownDots
    ) { vm.toggleCountdownDots() }
    Spacer(Modifier.height(8.dp))
    ChoiceRow(
        title = "Karaoke Mode orientation",
        options = listOf(
            OrientationLock.AUTO to "Auto",
            OrientationLock.LANDSCAPE to "Landscape",
            OrientationLock.PORTRAIT to "Portrait"
        ),
        selected = vm.orientationLock,
        onSelect = { vm.chooseOrientationLock(it) }
    )
    Spacer(Modifier.height(16.dp))

    MoreTitle("Sound")
    Text("Volume (gain): ${"%.1f".format(vm.masterGainDb)} dB", color = KColors.Cream, fontWeight = FontWeight.Bold)
    Slider(
        value = vm.masterGainDb,
        onValueChange = { vm.changeMasterGain(it) },
        valueRange = -16f..4f,
        colors = SliderDefaults.colors(
            thumbColor = KColors.Gold,
            activeTrackColor = KColors.Gold,
            inactiveTrackColor = KColors.NavyLight
        )
    )
    MoreHint("Default is -4.0 dB. Raise it if too quiet; lower it if the sound breaks up (clipping).")
    Spacer(Modifier.height(16.dp))

    MoreTitle("Queue and playback")
    ChoiceRow(
        title = "Repeat",
        options = listOf(
            RepeatMode.OFF to "None",
            RepeatMode.ONE to "One song",
            RepeatMode.QUEUE to "Whole queue"
        ),
        selected = vm.repeatMode,
        onSelect = { vm.chooseRepeatMode(it) }
    )
    Spacer(Modifier.height(8.dp))
    MoreSwitch(
        "Party mode",
        "When the queue is empty, plays a random favorite (★).",
        vm.autoPlayFavorites
    ) { vm.toggleAutoPlayFavorites() }
    Spacer(Modifier.height(16.dp))

    MoreTitle("Keypad at bubble")
    ChoiceRow(
        title = "Auto-add to queue after",
        options = listOf(0 to "Off", 4 to "4 digit", 5 to "5 digit", 6 to "6 digit"),
        selected = vm.keypadAutoDigits,
        onSelect = { vm.chooseKeypadAutoDigits(it) }
    )
    Spacer(Modifier.height(8.dp))
    MoreSwitch("Vibrate on keypad press", null, vm.keypadHaptics) { vm.toggleKeypadHaptics() }
    Spacer(Modifier.height(8.dp))
    ChoiceRow(
        title = "Auto-fade bubble when idle",
        options = listOf(0 to "Off", 5 to "5 s", 10 to "10 s", 20 to "20 s"),
        selected = vm.bubbleFadeSeconds,
        onSelect = { vm.chooseBubbleFadeSeconds(it) }
    )
    MoreHint("The closed bubble fades but can still be tapped.")
    Spacer(Modifier.height(16.dp))

    MoreTitle("Library")
    ChoiceRow(
        title = "Sort by",
        options = listOf(
            SongSort.NUMBER to "Number",
            SongSort.TITLE to "Title",
            SongSort.ARTIST to "Artist"
        ),
        selected = vm.songSort,
        onSelect = { vm.chooseSongSort(it) }
    )
    Spacer(Modifier.height(8.dp))
    MoreSwitch("Number with leading zeros (00006)", "Turn off to show just 6.", vm.padNumbers) {
        vm.togglePadNumbers()
    }
    Spacer(Modifier.height(16.dp))

    MoreTitle("Backup and restore")
    MoreHint(
        "Saves settings, favorites, history and queue to OpenKaraoke/openkaraoke-backup.zip " +
            "(internal storage). Useful if you reinstall the app."
    )
    Spacer(Modifier.height(8.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = { vm.backupNow() }) { Text("Back up now") }
        OutlinedButton(onClick = { vm.restoreBackup() }) { Text("Restore") }
    }
    val message = vm.backupMessage
    if (message != null) {
        Spacer(Modifier.height(6.dp))
        MoreHint(message)
    }
    Spacer(Modifier.height(20.dp))
}

@Composable
private fun MoreTitle(text: String) {
    Text(text, color = KColors.Gold, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
}

@Composable
private fun MoreHint(text: String) {
    Text(text, color = KColors.CreamDim, style = MaterialTheme.typography.bodySmall)
}

@Composable
private fun MoreSwitch(title: String, description: String?, checked: Boolean, onToggle: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, color = KColors.Cream, fontWeight = FontWeight.Bold)
            if (description != null) MoreHint(description)
        }
        Switch(checked = checked, onCheckedChange = { onToggle() })
    }
}
