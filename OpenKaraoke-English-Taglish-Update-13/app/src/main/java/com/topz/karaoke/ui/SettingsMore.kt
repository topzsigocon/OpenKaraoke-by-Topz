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
    MoreTitle(uiText(vm.appLanguage, "Karaoke Mode (More)", "Karaoke Mode (dagdag)"))
    ChoiceRow(
        title = uiText(vm.appLanguage, "Text shadow/outline", "Anino/outline ng letra"),
        options = listOf(
            LyricsOutline.NONE to uiText(vm.appLanguage, "None", "Wala"),
            LyricsOutline.THIN to uiText(vm.appLanguage, "Thin", "Manipis"),
            LyricsOutline.MEDIUM to uiText(vm.appLanguage, "Medium", "Katamtaman"),
            LyricsOutline.THICK to uiText(vm.appLanguage, "Thick", "Makapal")
        ),
        selected = vm.lyricsOutline,
        onSelect = { vm.chooseLyricsOutline(it) }
    )
    Spacer(Modifier.height(8.dp))
    MoreSwitch(uiText(vm.appLanguage, "Show QUEUE indicator", "Ipakita ang QUEUE indicator"), null, vm.showQueueIndicator) { vm.toggleShowQueueIndicator() }
    MoreSwitch(uiText(vm.appLanguage, "Show small title at the top", "Ipakita ang maliit na title sa itaas"), null, vm.showTopTitle) { vm.toggleShowTopTitle() }
    MoreSwitch(uiText(vm.appLanguage, "Include song number in top title", "Isama ang song number sa title sa itaas"), null, vm.topTitleNumber) { vm.toggleTopTitleNumber() }
    MoreSwitch(
        uiText(vm.appLanguage, "Countdown dots", "Countdown dots"),
        uiText(vm.appLanguage, "Shows ● ● ● near the bottom while waiting for a song to start. Requires a countdown longer than 0 seconds.", "Lalabas ang ● ● ● sa lower screen habang naghihintay mag-start ang song. Kailangan ng countdown na higit sa 0 seconds."),
        vm.countdownDots
    ) { vm.toggleCountdownDots() }
    Spacer(Modifier.height(8.dp))
    ChoiceRow(
        title = uiText(vm.appLanguage, "Karaoke Mode orientation", "Orientation sa Karaoke Mode"),
        options = listOf(
            OrientationLock.AUTO to uiText(vm.appLanguage, "Auto", "Awtomatiko"),
            OrientationLock.LANDSCAPE to uiText(vm.appLanguage, "Landscape", "Pahalang"),
            OrientationLock.PORTRAIT to uiText(vm.appLanguage, "Portrait", "Patayo")
        ),
        selected = vm.orientationLock,
        onSelect = { vm.chooseOrientationLock(it) }
    )
    Spacer(Modifier.height(16.dp))

    MoreTitle(uiText(vm.appLanguage, "Audio", "Tunog"))
    Text(uiText(vm.appLanguage, "Output gain: ${"%.1f".format(vm.masterGainDb)} dB", "Lakas ng tunog (gain): ${"%.1f".format(vm.masterGainDb)} dB"), color = KColors.Cream, fontWeight = FontWeight.Bold)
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
    MoreHint(uiText(vm.appLanguage, "Default is -4.0 dB. Increase if too quiet; decrease if the audio clips or distorts.", "Default ay -4.0 dB. Taasan kung mahina; babaan kung nagdi-distort o napuputol ang audio."))
    Spacer(Modifier.height(16.dp))

    MoreTitle(uiText(vm.appLanguage, "Queue and playback", "Queue at playback"))
    ChoiceRow(
        title = uiText(vm.appLanguage, "Repeat", "Repeat"),
        options = listOf(
            RepeatMode.OFF to uiText(vm.appLanguage, "Off", "Naka-off"),
            RepeatMode.ONE to uiText(vm.appLanguage, "One song", "Isang kanta"),
            RepeatMode.QUEUE to uiText(vm.appLanguage, "Entire queue", "Buong queue")
        ),
        selected = vm.repeatMode,
        onSelect = { vm.chooseRepeatMode(it) }
    )
    Spacer(Modifier.height(8.dp))
    MoreSwitch(
        uiText(vm.appLanguage, "Party mode", "Party mode"),
        uiText(vm.appLanguage, "If the queue is empty, a random favorite (★) will play.", "Kapag walang laman ang queue, random favorite (★) ang tutugtog."),
        vm.autoPlayFavorites
    ) { vm.toggleAutoPlayFavorites() }
    Spacer(Modifier.height(16.dp))

    MoreTitle(uiText(vm.appLanguage, "Keypad and bubble", "Keypad at bubble"))
    ChoiceRow(
        title = uiText(vm.appLanguage, "Auto-add to queue after", "Auto-add sa queue pagkatapos ng"),
        options = listOf(0 to uiText(vm.appLanguage, "Off", "Naka-off"), 4 to "4 digit", 5 to "5 digit", 6 to "6 digit"),
        selected = vm.keypadAutoDigits,
        onSelect = { vm.chooseKeypadAutoDigits(it) }
    )
    Spacer(Modifier.height(8.dp))
    MoreSwitch(uiText(vm.appLanguage, "Keypad vibration", "Vibration sa keypad"), null, vm.keypadHaptics) { vm.toggleKeypadHaptics() }
    Spacer(Modifier.height(8.dp))
    ChoiceRow(
        title = uiText(vm.appLanguage, "Fade bubble when idle", "I-fade ang bubble kapag idle"),
        options = listOf(0 to uiText(vm.appLanguage, "Off", "Naka-off"), 5 to "5 s", 10 to "10 s", 20 to "20 s"),
        selected = vm.bubbleFadeSeconds,
        onSelect = { vm.chooseBubbleFadeSeconds(it) }
    )
    MoreHint(uiText(vm.appLanguage, "The collapsed bubble becomes translucent but remains tappable.", "Magiging translucent ang closed bubble pero puwede pa ring i-tap."))
    Spacer(Modifier.height(16.dp))

    MoreTitle(uiText(vm.appLanguage, "Library", "Library"))
    ChoiceRow(
        title = uiText(vm.appLanguage, "Sort by", "Pag-uuri"),
        options = listOf(
            SongSort.NUMBER to uiText(vm.appLanguage, "Number", "Numero"),
            SongSort.TITLE to uiText(vm.appLanguage, "Title", "Pamagat"),
            SongSort.ARTIST to "Artist"
        ),
        selected = vm.songSort,
        onSelect = { vm.chooseSongSort(it) }
    )
    Spacer(Modifier.height(8.dp))
    MoreSwitch(uiText(vm.appLanguage, "Pad numbers with leading zeros (00006)", "Lagyan ng leading zero ang number (00006)"), uiText(vm.appLanguage, "Turn off to show 6 only.", "I-off para 6 lang ang ipakita."), vm.padNumbers) {
        vm.togglePadNumbers()
    }
    Spacer(Modifier.height(16.dp))

    MoreTitle(uiText(vm.appLanguage, "Backup and restore", "Backup at restore"))
    MoreHint(
        uiText(vm.appLanguage, "Back up settings, favorites, history, and queue. ZIP is the existing full backup; TXT is a portable text backup of the same saved entries and settings.", "I-backup ang settings, favorites, history, at queue. Ang ZIP ang dating full backup; ang TXT ay portable text backup ng parehong entries at settings.")
    )
    Spacer(Modifier.height(8.dp))
    Text(uiText(vm.appLanguage, "ZIP backup", "ZIP backup"), color = KColors.Cream, fontWeight = FontWeight.Bold)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = { vm.backupNow() }) { Text(uiText(vm.appLanguage, "Back up ZIP", "I-backup bilang ZIP")) }
        OutlinedButton(onClick = { vm.restoreBackup() }) { Text(uiText(vm.appLanguage, "Restore ZIP", "I-restore ang ZIP")) }
    }
    Spacer(Modifier.height(8.dp))
    Text(uiText(vm.appLanguage, "TXT entries backup", "TXT backup ng entries"), color = KColors.Cream, fontWeight = FontWeight.Bold)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = { vm.backupNowTxt() }) { Text(uiText(vm.appLanguage, "Export TXT", "I-export ang TXT")) }
        OutlinedButton(onClick = { vm.restoreBackupTxt() }) { Text(uiText(vm.appLanguage, "Import TXT", "I-import ang TXT")) }
    }
    MoreHint(uiText(vm.appLanguage, "TXT file location: OpenKaraoke/openkaraoke-entries-backup.txt", "Lokasyon ng TXT file: OpenKaraoke/openkaraoke-entries-backup.txt"))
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
