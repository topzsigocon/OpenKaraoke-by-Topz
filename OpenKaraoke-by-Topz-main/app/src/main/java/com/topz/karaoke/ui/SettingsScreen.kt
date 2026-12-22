package com.topz.karaoke.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.topz.karaoke.storage.FileKind
import com.topz.karaoke.midi.Lyrics
import com.topz.karaoke.midi.LyricWord
import com.topz.karaoke.midi.LyricLine
import com.topz.karaoke.data.LyricsPosition
import com.topz.karaoke.data.LyricsAlignment
import com.topz.karaoke.data.KaraokeLayout
import androidx.compose.ui.graphics.Brush

@Composable
fun SettingsScreen(vm: KaraokeViewModel, onRequestAccess: () -> Unit) {
    var picking by remember { mutableStateOf<FileKind?>(null) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Storage", color = KColors.Gold, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        if (vm.hasAccess) {
            Row(verticalAlignment = Alignment.CenterVertically) { AppIcon("check", tint = KColors.Gold); Text(" Storage access granted (including SD card)", color = KColors.Cream) }
        } else {
            NoticeCard(
                message = "Storage access is needed to read the SD card.",
                buttonText = "Grant access",
                onClick = onRequestAccess
            )
        }

        Spacer(Modifier.height(20.dp))
        Text("Folders", color = KColors.Gold, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))

        for (kind in FileKind.values()) {
            val (label, count) = when (kind) {
                FileKind.SONG -> "Songs (.mid / .kar / .zip)" to "${vm.songs.size} found"
                FileKind.SOUNDFONT -> "SoundFont (.sf2)" to "${vm.soundFontCount} found"
            }
            val custom = vm.folders[kind]
            FolderCard(
                label = label,
                path = custom ?: "Default: OpenKaraoke/${kind.folder} on internal storage and SD card",
                count = count,
                isCustom = custom != null,
                onPick = { picking = kind },
                onReset = { vm.setFolder(kind, null) }
            )
            Spacer(Modifier.height(12.dp))
        }

        Spacer(Modifier.height(8.dp))
        Text("Karaoke Mode", color = KColors.Gold, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        Text(
            "Default is the standard layout. These options only change how Karaoke Mode looks.",
            color = KColors.CreamDim,
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(Modifier.height(8.dp))
        KaraokePreview(vm.karaokeLayout, vm.lyricsPosition, vm.lyricsAlignment, vm.karaokeStyle)
        Spacer(Modifier.height(12.dp))
        ChoiceRow(
            title = "Lyrics layout",
            options = listOf(KaraokeLayout.DEFAULT to "Default", KaraokeLayout.TWO_LINE to "Two-line"),
            selected = vm.karaokeLayout,
            onSelect = { vm.chooseKaraokeLayout(it) }
        )
        Text(
            "Default: current line, with the next one smaller below. " +
                "Two-line: two lines stay visible and alternate.",
            color = KColors.CreamDim,
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(Modifier.height(12.dp))
        ChoiceRow(
            title = "Lyrics position",
            options = listOf(LyricsPosition.CENTER to "Center", LyricsPosition.BOTTOM to "Bottom"),
            selected = vm.lyricsPosition,
            onSelect = { vm.chooseLyricsPosition(it) }
        )
        Spacer(Modifier.height(12.dp))
        ChoiceRow(
            title = "Lyrics alignment",
            options = listOf(LyricsAlignment.CENTERED to "Centered", LyricsAlignment.OPPOSING to "Opposing"),
            selected = vm.lyricsAlignment,
            onSelect = { vm.chooseLyricsAlignment(it) }
        )
        Text(
            "Opposing: first line on the left, second on the right.",
            color = KColors.CreamDim,
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(Modifier.height(12.dp))
        Text("Delay before song starts", color = KColors.Cream, fontWeight = FontWeight.Bold)
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { vm.changeIntroSeconds(-1) }) { Text("−") }
            Text(
                if (vm.introSeconds == 0) "No delay" else "${vm.introSeconds} seconds",
                color = KColors.Gold,
                fontWeight = FontWeight.Bold
            )
            TextButton(onClick = { vm.changeIntroSeconds(1) }) { Text("+") }
        }
        Text(
            "While waiting, the title, artist and song number show in the center. " +
                "Karaoke Mode only; 0 means no delay.",
            color = KColors.CreamDim,
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Auto Karaoke Mode", color = KColors.Cream, fontWeight = FontWeight.Bold)
                Text(
                    "Enters Karaoke Mode automatically when a song starts, including the delay and title.",
                    color = KColors.CreamDim,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Switch(checked = vm.autoKaraoke, onCheckedChange = { vm.toggleAutoKaraoke() })
        }
        Spacer(Modifier.height(20.dp))

        ExtraSettings(vm)
        MoreSettings(vm)

        MicPanel(vm)
        Spacer(Modifier.height(16.dp))
        Spacer(Modifier.height(8.dp))
        Text("Active SoundFont", color = KColors.Gold, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        SoundFontRow(
            name = "Default (GeneralUser GS, included)",
            selected = vm.activeSoundFont == null,
            onClick = { vm.selectSoundFont(null) }
        )
        for (font in vm.soundFontFiles) {
            SoundFontRow(
                name = font.name,
                selected = vm.activeSoundFont == font.path,
                onClick = { vm.selectSoundFont(font.path) }
            )
        }
        Text(
            "Put your .sf2 in the SoundFont folder and rescan. Very large SF2 files " +
                "(100 MB and up) may run the phone out of memory. Applies to the next song played.",
            color = KColors.CreamDim,
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(Modifier.height(16.dp))

        Button(onClick = { vm.rescan() }, enabled = vm.hasAccess && !vm.scanning) {
            Text(if (vm.scanning) "Scanning..." else "Rescan")
        }
        Spacer(Modifier.height(96.dp))
    }

    val kind = picking
    if (kind != null) {
        FolderPickerDialog(
            roots = vm.volumeRoots(),
            startPath = vm.folders[kind],
            onPick = { path ->
                vm.setFolder(kind, path)
                picking = null
            },
            onDismiss = { picking = null }
        )
    }
}

@Composable
private fun FolderCard(
    label: String,
    path: String,
    count: String,
    isCustom: Boolean,
    onPick: () -> Unit,
    onReset: () -> Unit
) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(KColors.NavySurface)
            .padding(16.dp)
    ) {
        Text(label, color = KColors.Cream, fontWeight = FontWeight.Bold)
        Text(path, color = KColors.CreamDim, style = MaterialTheme.typography.bodySmall)
        Text(count, color = KColors.Gold, style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(8.dp))
        Row {
            OutlinedButton(onClick = onPick) { Text("Choose folder") }
            if (isCustom) {
                TextButton(onClick = onReset) { Text("Reset") }
            }
        }
    }
}

@Composable
internal fun SoundFontRow(name: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 8.dp)
    ) {
        AppIcon(if (selected) "radio_on" else "radio_off", tint = KColors.Gold)
        Text("  $name", color = if (selected) KColors.Cream else KColors.CreamDim)
    }
}

@Composable
internal fun <T> ChoiceRow(title: String, options: List<Pair<T, String>>, selected: T, onSelect: (T) -> Unit) {
    Text(title, color = KColors.Cream, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(4.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        for ((value, label) in options) {
            val isSelected = value == selected
            Box(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isSelected) KColors.Gold else KColors.NavyLight)
                    .clickable { onSelect(value) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    label,
                    color = if (isSelected) KColors.Navy else KColors.Cream,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
    Spacer(Modifier.height(4.dp))
}

/** Maliit na preview ng napiling ayos, gamit ang sample na lyrics. */
@Composable
private fun KaraokePreview(
    layout: KaraokeLayout,
    position: LyricsPosition,
    alignment: LyricsAlignment,
    style: KaraokeStyle
) {
    val sample = remember {
        Lyrics(
            lines = listOf(
                LyricLine(listOf(LyricWord(0, "Sample "), LyricWord(500, "lyrics "), LyricWord(1000, "line one"))),
                LyricLine(listOf(LyricWord(2000, "Next line "), LyricWord(2500, "preview"))),
                LyricLine(listOf(LyricWord(4000, "Third line")))
            ),
            info = emptyList(),
            source = Lyrics.Source.LYRIC_EVENTS,
            durationMs = 6000
        )
    }
    Box(
        Modifier
            .fillMaxWidth()
            .height(150.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.verticalGradient(listOf(KColors.Navy, KColors.NavyLight)))
            .padding(12.dp),
        contentAlignment = if (position == LyricsPosition.BOTTOM) Alignment.BottomCenter else Alignment.Center
    ) {
        KaraokeLyrics(sample, 700L, layout, alignment, fontScale = 0.45f, style = style)
    }
}
