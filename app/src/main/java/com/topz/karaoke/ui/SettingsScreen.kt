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
        Text(uiText(vm.appLanguage, "Language", "Wika"), color = KColors.Gold, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        Text(
            uiText(vm.appLanguage, "Choose the app language. English is the default; Taglish is optional.", "Piliin ang wika ng app. English ang default; puwedeng piliin ang Taglish."),
            color = KColors.CreamDim,
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val englishSelected = vm.appLanguage == "ENGLISH"
            if (englishSelected) {
                Button(onClick = { vm.chooseAppLanguage("ENGLISH") }, modifier = Modifier.weight(1f)) { Text("English") }
            } else {
                OutlinedButton(onClick = { vm.chooseAppLanguage("ENGLISH") }, modifier = Modifier.weight(1f)) { Text("English") }
            }
            if (!englishSelected) {
                Button(onClick = { vm.chooseAppLanguage("TAGLISH") }, modifier = Modifier.weight(1f)) { Text("Taglish") }
            } else {
                OutlinedButton(onClick = { vm.chooseAppLanguage("TAGLISH") }, modifier = Modifier.weight(1f)) { Text("Taglish") }
            }
        }
        Spacer(Modifier.height(20.dp))
        Text(uiText(vm.appLanguage, "Storage", "Imbakan"), color = KColors.Gold, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        if (vm.hasAccess) {
            Text(uiText(vm.appLanguage, "✅ Storage access granted (including SD card)", "✅ May storage access na (kasama ang SD card)"), color = KColors.Cream)
        } else {
            NoticeCard(
                message = uiText(vm.appLanguage, "Storage access is required to read the SD card.", "Kailangan ng storage access para mabasa ang SD card." ),
                buttonText = uiText(vm.appLanguage, "Grant access", "Bigyan ng access"),
                onClick = onRequestAccess
            )
        }

        Spacer(Modifier.height(20.dp))
        Text(uiText(vm.appLanguage, "Folders", "Mga folder"), color = KColors.Gold, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))

        for (kind in FileKind.values()) {
            val (label, count) = when (kind) {
                FileKind.SONG -> uiText(vm.appLanguage, "Songs (.mid / .kar / .zip)", "Mga kanta (.mid / .kar / .zip)") to uiText(vm.appLanguage, "${vm.songs.size} found", "${vm.songs.size} nahanap")
                FileKind.SOUNDFONT -> uiText(vm.appLanguage, "SoundFont (.sf2)", "SoundFont (.sf2)") to uiText(vm.appLanguage, "${vm.soundFontCount} found", "${vm.soundFontCount} nahanap")
                FileKind.VIDEO -> uiText(vm.appLanguage, "Background video", "Video sa background") to uiText(vm.appLanguage, "${vm.videoCount} found", "${vm.videoCount} nahanap")
            }
            val custom = vm.folders[kind]
            FolderCard(
                label = label,
                path = custom ?: uiText(vm.appLanguage, "Default: OpenKaraoke/${kind.folder} on internal storage and SD card", "Default: OpenKaraoke/${kind.folder} sa internal storage at SD card"),
                count = count,
                isCustom = custom != null,
                language = vm.appLanguage,
                onPick = { picking = kind },
                onReset = { vm.setFolder(kind, null) }
            )
            Spacer(Modifier.height(12.dp))
        }

        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(uiText(vm.appLanguage, "Background video", "Video sa background"), color = KColors.Cream, fontWeight = FontWeight.Bold)
                Text(
                    if (vm.videoFiles.isEmpty()) {
                        uiText(vm.appLanguage, "No videos found in the video folder.", "Walang video na nakita sa video folder.")
                    } else {
                        uiText(vm.appLanguage, "A random video from ${vm.videoFiles.size} found files plays behind the lyrics. Turn it off if audio stutters.", "Random na video mula sa ${vm.videoFiles.size} files ang ipapakita sa likod ng lyrics. I-off kung nauutal ang audio.")
                    },
                    color = KColors.CreamDim,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Switch(checked = vm.videoEnabled, onCheckedChange = { vm.toggleVideo() })
        }
        Spacer(Modifier.height(20.dp))
        Text(
            uiText(vm.appLanguage, "Customization & Personalization", "Pagpapasadya at Personalization"),
            color = KColors.Gold,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleLarge
        )
        Text(
            uiText(
                vm.appLanguage,
                "Customize the karaoke display, lyrics, floating controller, audio, library, and playback. Each option works independently; existing defaults are preserved.",
                "I-customize ang karaoke display, lyrics, floating controller, audio, library, at playback. Hiwalay ang bawat option at mananatili ang kasalukuyang defaults."
            ),
            color = KColors.CreamDim,
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(Modifier.height(12.dp))
        Text(uiText(vm.appLanguage, "Karaoke Mode", "Karaoke Mode"), color = KColors.Gold, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        Text(
            uiText(vm.appLanguage, "Default keeps the current layout. These options only change the appearance of Karaoke Mode.", "Default ang kasalukuyang layout. Itsura lang ng Karaoke Mode ang binabago ng options dito."),
            color = KColors.CreamDim,
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(Modifier.height(8.dp))
        KaraokePreview(vm.karaokeLayout, vm.lyricsPosition, vm.lyricsAlignment, vm.karaokeStyle)
        Spacer(Modifier.height(12.dp))
        ChoiceRow(
            title = uiText(vm.appLanguage, "Lyrics layout", "Layout ng lyrics"),
            options = listOf(
                KaraokeLayout.DEFAULT to uiText(vm.appLanguage, "Default", "Default"),
                KaraokeLayout.TWO_LINE to uiText(vm.appLanguage, "Two-line", "Dalawang linya")
            ),
            selected = vm.karaokeLayout,
            onSelect = { vm.chooseKaraokeLayout(it) }
        )
        Text(
            uiText(vm.appLanguage, "Default: current line with the next line smaller below. Two-line: two lines alternate on screen.", "Default: current line, tapos mas maliit ang next line sa ibaba. Two-line: dalawang linya ang salitan sa screen."),
            color = KColors.CreamDim,
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(Modifier.height(12.dp))
        ChoiceRow(
            title = uiText(vm.appLanguage, "Lyrics position", "Posisyon ng lyrics"),
            options = listOf(
                LyricsPosition.CENTER to uiText(vm.appLanguage, "Center", "Gitna"),
                LyricsPosition.BOTTOM to uiText(vm.appLanguage, "Bottom", "Ibaba")
            ),
            selected = vm.lyricsPosition,
            onSelect = { vm.chooseLyricsPosition(it) }
        )
        Spacer(Modifier.height(12.dp))
        ChoiceRow(
            title = uiText(vm.appLanguage, "Lyrics alignment", "Alignment ng lyrics"),
            options = listOf(
                LyricsAlignment.CENTERED to uiText(vm.appLanguage, "Centered", "Nakasentro"),
                LyricsAlignment.OPPOSING to uiText(vm.appLanguage, "Opposing", "Magkabilang panig")
            ),
            selected = vm.lyricsAlignment,
            onSelect = { vm.chooseLyricsAlignment(it) }
        )
        Text(
            uiText(vm.appLanguage, "Opposing: the first line is on the left and the second line is on the right.", "Opposing: nasa left ang first line at nasa right ang second line."),
            color = KColors.CreamDim,
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(Modifier.height(12.dp))
        Text(uiText(vm.appLanguage, "Pre-song countdown", "Pahinga bago magsimula ang kanta"), color = KColors.Cream, fontWeight = FontWeight.Bold)
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { vm.changeIntroSeconds(-1) }) { Text("−") }
            Text(
                if (vm.introSeconds == 0) uiText(vm.appLanguage, "No countdown", "Walang countdown") else uiText(vm.appLanguage, "${vm.introSeconds} seconds", "${vm.introSeconds} segundo"),
                color = KColors.Gold,
                fontWeight = FontWeight.Bold
            )
            TextButton(onClick = { vm.changeIntroSeconds(1) }) { Text("+") }
        }
        Text(
            uiText(vm.appLanguage, "While waiting, the song title, artist, and number appear in the center. Karaoke Mode only; 0 disables the countdown.", "Habang naghihintay, lalabas sa center ang title, artist, at song number. Karaoke Mode lang ito; 0 para walang countdown."),
            color = KColors.CreamDim,
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(uiText(vm.appLanguage, "Automatic Karaoke Mode", "Automatic Karaoke Mode"), color = KColors.Cream, fontWeight = FontWeight.Bold)
                Text(
                    uiText(vm.appLanguage, "Automatically enter Karaoke Mode when a song starts, including the countdown and title card.", "Automatic na papasok sa Karaoke Mode kapag nag-start ang song, kasama ang countdown at title card."),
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
        Text(uiText(vm.appLanguage, "SoundFont", "SoundFont na gagamitin"), color = KColors.Gold, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        SoundFontRow(
            name = uiText(vm.appLanguage, "Default (GeneralUser GS, included)", "Default (GeneralUser GS, kasama sa app)"),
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
            uiText(vm.appLanguage, "Place your .sf2 file in the SoundFont folder and scan again. Very large SF2 files (100 MB+) may run out of phone memory. The new SoundFont will be used on the next song.", "Ilagay ang .sf2 sa SoundFont folder at mag-scan ulit. Ang malaking SF2 (100 MB+) puwedeng makaubos ng phone memory. Sa next song gagamitin ang bagong SoundFont."),
            color = KColors.CreamDim,
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(Modifier.height(16.dp))

        Button(onClick = { vm.rescan() }, enabled = vm.hasAccess && !vm.scanning) {
            Text(if (vm.scanning) uiText(vm.appLanguage, "Scanning...", "Nag-s-scan...") else uiText(vm.appLanguage, "Scan again", "I-scan ulit"))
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
            onDismiss = { picking = null },
            language = vm.appLanguage
        )
    }
}

@Composable
private fun FolderCard(
    label: String,
    path: String,
    count: String,
    isCustom: Boolean,
    language: String,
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
            OutlinedButton(onClick = onPick) {
                Text(uiText(language, "Choose folder", "Pumili ng folder"))
            }
            if (isCustom) {
                TextButton(onClick = onReset) { Text(uiText(language, "Reset", "I-reset")) }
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
        Text(if (selected) "◉" else "○", color = KColors.Gold)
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
