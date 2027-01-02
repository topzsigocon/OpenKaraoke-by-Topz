package com.topz.karaoke.ui

import com.topz.karaoke.data.LyricsStroke
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.ui.unit.Dp
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material3.Icon
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.key
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.topz.karaoke.data.BubbleSide
import com.topz.karaoke.data.BubbleSize
import com.topz.karaoke.data.HighlightColor
import com.topz.karaoke.data.KaraokeLayout
import com.topz.karaoke.data.LyricsAlignment
import com.topz.karaoke.data.LyricsCase
import com.topz.karaoke.data.LyricsFont
import com.topz.karaoke.data.LyricsOutline
import com.topz.karaoke.data.LyricsPosition
import com.topz.karaoke.data.LyricsSize
import com.topz.karaoke.data.LyricsTextColor
import com.topz.karaoke.data.OrientationLock
import com.topz.karaoke.data.PerformanceMode
import com.topz.karaoke.data.RepeatMode
import com.topz.karaoke.data.SongSort
import com.topz.karaoke.midi.LyricLine
import com.topz.karaoke.midi.LyricWord
import com.topz.karaoke.midi.Lyrics
import com.topz.karaoke.storage.FileKind
import kotlin.math.roundToInt

private val ENCODINGS = listOf(
    "AUTO" to "Auto (UTF-8; fallback to Windows-1252)",
    "UTF-8" to "UTF-8",
    "windows-1252" to "Windows-1252 (Western, Tagalog)",
    "windows-874" to "Thai (Windows-874)",
    "Shift_JIS" to "Japanese (Shift_JIS)",
    "GBK" to "Chinese, Simplified (GBK)",
    "Big5" to "Chinese, Traditional (Big5)",
    "EUC-KR" to "Korean (EUC-KR)",
    "windows-1251" to "Cyrillic (Windows-1251)"
)

@Composable
fun SettingsScreen(vm: KaraokeViewModel, onRequestAccess: () -> Unit) {
    var picking by remember { mutableStateOf<FileKind?>(null) }
    var selected by rememberSaveable { mutableStateOf(-1) }

    val categories = listOf(
        uiText(vm.appLanguage, "General", "Pangkalahatan") to uiText(vm.appLanguage, "Language, backup", "Wika, backup"),
        uiText(vm.appLanguage, "Library & Storage", "Library at imbakan") to uiText(vm.appLanguage, "Folders, sorting, encoding", "Folders, pag-uuri, encoding"),
        uiText(vm.appLanguage, "Karaoke Display", "Display ng karaoke") to uiText(vm.appLanguage, "Display behavior, video, countdown", "Display, video, countdown"),
        uiText(vm.appLanguage, "Lyrics Appearance", "Itsura ng lyrics") to uiText(vm.appLanguage, "Size, colors, effects, positioning", "Laki, kulay, effects, puwesto"),
        uiText(vm.appLanguage, "Audio", "Tunog") to uiText(vm.appLanguage, "SoundFont, volume, performance", "SoundFont, lakas, performance"),
        uiText(vm.appLanguage, "Playback", "Playback") to uiText(vm.appLanguage, "Queue, repeat, keypad", "Queue, repeat, keypad"),
        uiText(vm.appLanguage, "Floating Controller & Bubble", "Floating controller at bubble") to uiText(vm.appLanguage, "Bubble, panel, customization", "Bubble, panel, customization")
    )

    @Composable
    fun categoryContent(index: Int) {
        when (index) {
            0 -> GeneralSettings(vm)
            1 -> LibrarySettings(vm) { picking = it }
            2 -> DisplaySettings(vm)
            3 -> LyricsSettings(vm)
            4 -> AudioSettings(vm)
            5 -> PlaybackSettings(vm)
            6 -> ControllerSettings(vm)
        }
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 12.dp)) {
        if (!vm.hasAccess) {
            NoticeCard(
                message = uiText(vm.appLanguage, "Storage access is required to read the SD card.", "Kailangan ng storage access para mabasa ang SD card."),
                buttonText = uiText(vm.appLanguage, "Grant access", "Bigyan ng access"),
                onClick = onRequestAccess
            )
            Spacer(Modifier.height(12.dp))
        }

        BoxWithConstraints(Modifier.fillMaxSize()) {
            val wide = maxWidth >= 560.dp
            if (wide) {
                // Sa sidebar layout, General ang nakapili kapag wala pang pinili.
                val current = selected.coerceAtLeast(0)
                Row(
                    Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        Modifier.width(210.dp)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(18.dp))
                            .background(KColors.NavySurface)
                            .verticalScroll(rememberScrollState())
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categories.forEachIndexed { index, item ->
                            SettingsNavigationItem(
                                title = item.first,
                                icon = SettingsCategoryIcons[index],
                                selected = current == index,
                                onClick = { selected = index }
                            )
                        }
                    }
                    // Hiwalay na scroll position ang bawat kategorya.
                    key(current) {
                        Column(
                            Modifier.weight(1f).fillMaxHeight()
                                .clip(RoundedCornerShape(18.dp))
                                .background(KColors.NavySurface.copy(alpha = 0.42f))
                                .padding(12.dp)
                        ) {
                            // Nakapirmi ang preview habang ini-scroll ang mga option ng lyrics.
                            if (current == 3) {
                                KaraokePreview(vm.karaokeLayout, vm.lyricsPosition, vm.lyricsAlignment, vm.karaokeStyle, 130.dp)
                                Spacer(Modifier.height(10.dp))
                            }
                            Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                                if (current == 3) LyricsSettings(vm, showPreview = false) else categoryContent(current)
                                Spacer(Modifier.height(24.dp))
                            }
                        }
                    }
                }
            } else {
                if (selected < 0) {
                    Column(
                        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            uiText(vm.appLanguage, "Settings", "Mga Setting"),
                            color = KColors.Gold,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleLarge
                        )
                        Hint(uiText(vm.appLanguage, "Choose a category to manage your karaoke experience.", "Pumili ng kategorya para ayusin ang iyong karaoke experience."))
                        categories.forEachIndexed { index, item ->
                            SettingsCategoryCard(item.first, item.second, SettingsCategoryIcons[index]) { selected = index }
                        }
                        Spacer(Modifier.height(96.dp))
                    }
                } else {
                    // Back ng phone: bumalik sa listahan ng kategorya.
                    BackHandler { selected = -1 }
                    Column(
                        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                    ) {
                        TextButton(onClick = { selected = -1 }) {
                            IconText("‹  " + uiText(vm.appLanguage, "All settings", "Lahat ng setting"), color = KColors.Gold)
                        }
                        Text(categories[selected].first, color = KColors.Gold, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                        Hint(categories[selected].second)
                        Spacer(Modifier.height(14.dp))
                        categoryContent(selected)
                        Spacer(Modifier.height(96.dp))
                    }
                }
            }
        }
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
private fun SettingsCategoryCard(title: String, subtitle: String, icon: ImageVector, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(KColors.NavySurface)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            Modifier.clip(RoundedCornerShape(10.dp))
                .background(KColors.Gold.copy(alpha = 0.13f))
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Icon(icon, contentDescription = null, tint = KColors.Gold, modifier = Modifier.size(24.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, color = KColors.Gold, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Hint(subtitle)
        }
    }
}

@Composable
private fun SettingsNavigationItem(title: String, icon: ImageVector, selected: Boolean, onClick: () -> Unit) {
    val color = if (selected) KColors.Gold else KColors.Cream
    Row(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) KColors.Gold.copy(alpha = 0.13f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
        Text(title, color = color, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
    }
}

@Composable
private fun GeneralSettings(vm: KaraokeViewModel) {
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
    Spacer(Modifier.height(16.dp))
    SectionTitle(uiText(vm.appLanguage, "Backup and restore", "Backup at restore"))
    Hint(
        uiText(vm.appLanguage, "Back up settings, favorites, history, and queue. ZIP is the existing full backup; TXT is a portable text backup of the same saved entries and settings.", "I-backup ang settings, favorites, history, at queue. Ang ZIP ang dating full backup; ang TXT ay portable text backup ng parehong entries at settings.")
    )
    Spacer(Modifier.height(8.dp))
    Text(uiText(vm.appLanguage, "ZIP backup", "ZIP backup"), color = KColors.Cream, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = { vm.backupNow() }) { Text(uiText(vm.appLanguage, "Back up ZIP", "I-backup bilang ZIP")) }
        OutlinedButton(onClick = { vm.restoreBackup() }) { Text(uiText(vm.appLanguage, "Restore ZIP", "I-restore ang ZIP")) }
    }
    Spacer(Modifier.height(8.dp))
    Text(uiText(vm.appLanguage, "TXT entries backup", "TXT backup ng entries"), color = KColors.Cream, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = { vm.backupNowTxt() }) { Text(uiText(vm.appLanguage, "Export TXT", "I-export ang TXT")) }
        OutlinedButton(onClick = { vm.restoreBackupTxt() }) { Text(uiText(vm.appLanguage, "Import TXT", "I-import ang TXT")) }
    }
    Hint(uiText(vm.appLanguage, "TXT file location: OpenKaraoke/openkaraoke-entries-backup.txt", "Lokasyon ng TXT file: OpenKaraoke/openkaraoke-entries-backup.txt"))
    val message = vm.backupMessage
    if (message != null) {
        Spacer(Modifier.height(6.dp))
        Hint(message)
    }
    Spacer(Modifier.height(20.dp))
}

@Composable
private fun LibrarySettings(vm: KaraokeViewModel, onPickFolder: (FileKind) -> Unit) {
    SectionTitle(uiText(vm.appLanguage, "Folders", "Mga folder"))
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
                onPick = { onPickFolder(kind) },
                onReset = { vm.setFolder(kind, null) }
            )
            Spacer(Modifier.height(12.dp))
        }

        Button(onClick = { vm.rescan() }, enabled = vm.hasAccess && !vm.scanning) {
            Text(if (vm.scanning) uiText(vm.appLanguage, "Scanning...", "Nag-s-scan...") else uiText(vm.appLanguage, "Scan again", "I-scan ulit"))
        }
    Spacer(Modifier.height(16.dp))
    SectionTitle(uiText(vm.appLanguage, "Song list", "Listahan ng kanta"))
    Spacer(Modifier.height(8.dp))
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

    Text(uiText(vm.appLanguage, "Lyrics encoding", "Encoding ng lyrics"), color = KColors.Cream, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
    var menu by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { menu = true }, modifier = Modifier.fillMaxWidth()) {
            IconText((ENCODINGS.firstOrNull { it.first == vm.lyricsEncoding }?.second ?: vm.lyricsEncoding) + "  ▼")
        }
        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
            for ((code, label) in ENCODINGS) {
                DropdownMenuItem(text = { Text(label) }, onClick = { vm.chooseLyricsEncoding(code); menu = false })
            }
        }
    }
    Hint(
        uiText(vm.appLanguage, "Choose another encoding if lyric characters look incorrect (for example, Thai, Japanese, Chinese, or Korean songs). Applies to the next song you open.", "Pumili ng ibang encoding kung garbled ang lyrics (hal. Thai, Japanese, Chinese, Korean). Sa next song na bubuksan ito mag-a-apply.")
    )
}

@Composable
private fun DisplaySettings(vm: KaraokeViewModel) {
    SectionTitle(uiText(vm.appLanguage, "Video", "Video"))
    Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(uiText(vm.appLanguage, "Background video", "Video sa background"), color = KColors.Cream, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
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
    Text(uiText(vm.appLanguage, "Video dim: ${vm.videoDimPercent}%", "Dilim ng video: ${vm.videoDimPercent}%"), color = KColors.Cream, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
    Slider(
        value = vm.videoDimPercent.toFloat(),
        onValueChange = { vm.changeVideoDim(it.roundToInt()) },
        valueRange = 0f..80f,
        colors = sliderColors()
    )
    Spacer(Modifier.height(16.dp))

    Spacer(Modifier.height(16.dp))
    SectionTitle(uiText(vm.appLanguage, "Screen", "Screen"))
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
            OrientationLock.AUTO to "Auto",
            OrientationLock.LANDSCAPE to "Landscape",
            OrientationLock.PORTRAIT to "Portrait"
        ),
        selected = vm.orientationLock,
        onSelect = { vm.chooseOrientationLock(it) }
    )
    Spacer(Modifier.height(16.dp))

    Spacer(Modifier.height(16.dp))
        Text(uiText(vm.appLanguage, "Pre-song countdown", "Pahinga bago magsimula ang kanta"), color = KColors.Cream, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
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
                Text(uiText(vm.appLanguage, "Automatic Karaoke Mode", "Automatic Karaoke Mode"), color = KColors.Cream, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                Text(
                    uiText(vm.appLanguage, "Automatically enter Karaoke Mode when a song starts, including the countdown and title card.", "Automatic na papasok sa Karaoke Mode kapag nag-start ang song, kasama ang countdown at title card."),
                    color = KColors.CreamDim,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Switch(checked = vm.autoKaraoke, onCheckedChange = { vm.toggleAutoKaraoke() })
        }
    Spacer(Modifier.height(16.dp))
}

@Composable
private fun LyricsSettings(vm: KaraokeViewModel, showPreview: Boolean = true) {
    if (showPreview) {
        KaraokePreview(vm.karaokeLayout, vm.lyricsPosition, vm.lyricsAlignment, vm.karaokeStyle)
        Spacer(Modifier.height(12.dp))
    }
    ChoiceRow(
        title = uiText(vm.appLanguage, "Text size", "Laki ng letra"),
        options = listOf(
            LyricsSize.SMALL to uiText(vm.appLanguage, "Small", "Maliit"),
            LyricsSize.MEDIUM to uiText(vm.appLanguage, "Medium", "Katamtaman"),
            LyricsSize.LARGE to uiText(vm.appLanguage, "Large", "Malaki"),
            LyricsSize.XLARGE to "XL"
        ),
        selected = vm.lyricsSize,
        onSelect = { vm.chooseLyricsSize(it) }
    )
    Spacer(Modifier.height(8.dp))

    ChoiceRow(
        title = uiText(vm.appLanguage, "Font family", "Uri ng font"),
        options = listOf(
            LyricsFont.DEFAULT to "Default",
            LyricsFont.SANS_SERIF to "Poppins",
            LyricsFont.SERIF to "Serif",
            LyricsFont.MONOSPACE to "Mono"
        ),
        selected = vm.lyricsFont,
        onSelect = { vm.chooseLyricsFont(it) }
    )
    Hint(uiText(vm.appLanguage, "Default keeps the original appearance.", "Pinananatili ng Default ang dating itsura."))
    ImportFontRow(vm)
    Spacer(Modifier.height(8.dp))

    Text(uiText(vm.appLanguage, "Letter spacing: ${String.format(java.util.Locale.US, "%.1f", vm.lyricsLetterSpacing)}", "Agwat ng mga letra: ${String.format(java.util.Locale.US, "%.1f", vm.lyricsLetterSpacing)}"), color = KColors.Cream, fontWeight = FontWeight.Bold)
    Slider(value = vm.lyricsLetterSpacing, onValueChange = { vm.changeLyricsLetterSpacing(it) }, valueRange = -1f..4f, steps = 9, colors = sliderColors())
    Text(uiText(vm.appLanguage, "Line spacing: ${vm.lyricsLineSpacing} dp", "Agwat ng mga linya: ${vm.lyricsLineSpacing} dp"), color = KColors.Cream, fontWeight = FontWeight.Bold)
    Slider(value = vm.lyricsLineSpacing.toFloat(), onValueChange = { vm.changeLyricsLineSpacing(it.roundToInt()) }, valueRange = 0f..40f, colors = sliderColors())
    Text(uiText(vm.appLanguage, "Lyrics up / down: ${vm.lyricsVerticalOffset} dp", "Taas / baba ng lyrics: ${vm.lyricsVerticalOffset} dp"), color = KColors.Cream, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
    Slider(value = vm.lyricsVerticalOffset.toFloat(), onValueChange = { vm.changeLyricsVerticalOffset(it.roundToInt()) }, valueRange = -120f..120f, colors = sliderColors())
    Hint(uiText(vm.appLanguage, "Moves both lines together; positive is lower. See it in Karaoke Mode. At the Bottom position it stops at the screen edge.", "Sabay na gumagalaw ang dalawang linya; pababa ang positibo. Makikita sa Karaoke Mode. Sa Bottom, titigil sa gilid ng screen."))
    Hint(uiText(vm.appLanguage, "These spacing controls affect the gap between letters and displayed lyric lines.", "Ina-adjust nito ang pagitan ng mga letra at pagitan ng mga ipinapakitang linya."))
    Spacer(Modifier.height(8.dp))

    ColorChoiceRow(vm.appLanguage, vm.highlightColor) { vm.chooseHighlightColor(it) }
    HexColorField(uiText(vm.appLanguage, "Custom highlight HEX", "Sariling HEX ng highlight"), vm.customHighlightHex, vm.appLanguage, { vm.updateCustomHighlightHex(it) })
    Spacer(Modifier.height(12.dp))
    MoreSwitch(
        uiText(vm.appLanguage, "Smooth effects", "Smooth na effects"),
        uiText(vm.appLanguage, "Words fill as they are sung, the current word glows, and the next line eases in.", "Napupuno ang salita habang kinakanta, umiilaw ang kasalukuyang salita, at dahan-dahang pumapasok ang susunod na linya."),
        vm.smoothLyrics
    ) { vm.toggleSmoothLyrics() }
    Spacer(Modifier.height(8.dp))
    MoreSwitch(
        uiText(vm.appLanguage, "Merge short lines", "Pagsamahin ang maiikling linya"),
        uiText(vm.appLanguage, "Joins short lines in Karaoke Mode so they change less often.", "Pinagdudugtong ang maiikling linya sa Karaoke Mode para hindi madalas magpalit."),
        vm.mergeShortLines
    ) { vm.toggleMergeShortLines() }
    Spacer(Modifier.height(12.dp))
    SectionTitle(uiText(vm.appLanguage, "Current line styling", "Itsura ng kasalukuyang linya"))
    LyricsTextColorRow(vm.appLanguage, "Not-yet-sung color", "Kulay ng hindi pa nakakanta", vm.currentLyricsTextColor) { vm.chooseCurrentLyricsTextColor(it) }
    HexColorField(uiText(vm.appLanguage, "Custom current-line HEX", "Sariling HEX ng kasalukuyang linya"), vm.customCurrentHex, vm.appLanguage, { vm.updateCustomCurrentHex(it) })
    Hint(uiText(vm.appLanguage, "A color that matches the highlight color is shown as white, so word-by-word progress stays visible.", "Puti ang ipapakita kapag kapareho ng highlight color, para kita pa rin ang pag-usad bawat salita."))
    Text(uiText(vm.appLanguage, "Current line size: ${String.format(java.util.Locale.US, "%.0f", vm.currentLyricsScale * 100)}%", "Laki ng kasalukuyang linya: ${String.format(java.util.Locale.US, "%.0f", vm.currentLyricsScale * 100)}%"), color = KColors.Cream, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
    Slider(value = vm.currentLyricsScale, onValueChange = { vm.changeCurrentLyricsScale(it) }, valueRange = 0.6f..1.6f, colors = sliderColors())
    Spacer(Modifier.height(8.dp))
    SectionTitle(uiText(vm.appLanguage, "Upcoming line styling", "Itsura ng susunod na linya"))
    LyricsTextColorRow(vm.appLanguage, "Upcoming text color", "Kulay ng susunod na lyrics", vm.upcomingLyricsTextColor) { vm.chooseUpcomingLyricsTextColor(it) }
    HexColorField(uiText(vm.appLanguage, "Custom upcoming-line HEX", "Sariling HEX ng susunod na linya"), vm.customUpcomingHex, vm.appLanguage, { vm.updateCustomUpcomingHex(it) })
    Text(uiText(vm.appLanguage, "Upcoming line size: ${String.format(java.util.Locale.US, "%.0f", vm.upcomingLyricsScale * 100)}%", "Laki ng susunod na linya: ${String.format(java.util.Locale.US, "%.0f", vm.upcomingLyricsScale * 100)}%"), color = KColors.Cream, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
    Slider(value = vm.upcomingLyricsScale, onValueChange = { vm.changeUpcomingLyricsScale(it) }, valueRange = 0.3f..1.2f, colors = sliderColors())
    Text(uiText(vm.appLanguage, "Upcoming line opacity: ${String.format(java.util.Locale.US, "%.0f", vm.upcomingLyricsOpacity * 100)}%", "Opacity ng susunod na linya: ${String.format(java.util.Locale.US, "%.0f", vm.upcomingLyricsOpacity * 100)}%"), color = KColors.Cream, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
    Slider(value = vm.upcomingLyricsOpacity, onValueChange = { vm.changeUpcomingLyricsOpacity(it) }, valueRange = 0.2f..1f, colors = sliderColors())
    Spacer(Modifier.height(8.dp))

    ChoiceRow(
        title = uiText(vm.appLanguage, "Text case", "Uri ng titik"),
        options = listOf(
            LyricsCase.ORIGINAL to uiText(vm.appLanguage, "Original", "Original"),
            LyricsCase.UPPERCASE to "ABC",
            LyricsCase.TITLE to "Abc"
        ),
        selected = vm.lyricsCase,
        onSelect = { vm.chooseLyricsCase(it) }
    )
    Hint(uiText(vm.appLanguage, "ABC: all uppercase. Abc: normal title case.", "ABC: lahat uppercase. Abc: normal capitalization."))
    Spacer(Modifier.height(8.dp))

    ChoiceRow(
        title = uiText(vm.appLanguage, "Text outline", "Outline ng letra"),
        options = listOf(
            LyricsStroke.OFF to uiText(vm.appLanguage, "Off", "Wala"),
            LyricsStroke.THIN to uiText(vm.appLanguage, "Thin", "Manipis"),
            LyricsStroke.MEDIUM to uiText(vm.appLanguage, "Medium", "Katamtaman"),
            LyricsStroke.THICK to uiText(vm.appLanguage, "Thick", "Makapal")
        ),
        selected = vm.lyricsStroke,
        onSelect = { vm.chooseLyricsStroke(it) }
    )
    if (vm.lyricsStroke != LyricsStroke.OFF) {
        Spacer(Modifier.height(8.dp))
        LyricsTextColorRow(vm.appLanguage, "Outline color", "Kulay ng outline", vm.lyricsStrokeColor) { vm.chooseLyricsStrokeColor(it) }
        HexColorField(uiText(vm.appLanguage, "Custom outline HEX", "Sariling HEX ng outline"), vm.customStrokeHex, vm.appLanguage, { vm.updateCustomStrokeHex(it) })
    }
    Spacer(Modifier.height(12.dp))

    ChoiceRow(
        title = uiText(vm.appLanguage, "Text shadow", "Anino ng letra"),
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
    Spacer(Modifier.height(16.dp))
    LyricsTextColorRow(vm.appLanguage, "Shadow color", "Kulay ng shadow", vm.lyricsShadowColor) { vm.chooseLyricsShadowColor(it) }
    HexColorField(uiText(vm.appLanguage, "Custom shadow HEX", "Sariling HEX ng shadow"), vm.customShadowHex, vm.appLanguage, { vm.updateCustomShadowHex(it) })
    Hint(uiText(vm.appLanguage, "The selected color applies to the text shadow above.", "Para sa anino ng letra sa itaas ang napiling kulay."))
    Spacer(Modifier.height(12.dp))
    MoreSwitch(
        uiText(vm.appLanguage, "Extra lyric glow", "Dagdag na lyric glow"),
        uiText(vm.appLanguage, "Adds an optional stronger glow to the currently sung word. Off by default; existing effects remain unchanged.", "Nagdaragdag ng mas matinding glow sa kasalukuyang binibigkas na salita. Naka-off bilang default; hindi binabago ang dating effects."),
        vm.lyricsGlowEnabled
    ) { vm.toggleLyricsGlow() }
    Text(uiText(vm.appLanguage, "Glow intensity: ${vm.lyricsGlowIntensity.roundToInt()}", "Lakas ng glow: ${vm.lyricsGlowIntensity.roundToInt()}"), color = KColors.Cream, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
    Slider(value = vm.lyricsGlowIntensity, onValueChange = { vm.changeLyricsGlowIntensity(it) }, valueRange = 0f..48f, enabled = vm.lyricsGlowEnabled, colors = sliderColors())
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
}

@Composable
private fun AudioSettings(vm: KaraokeViewModel) {
    SectionTitle(uiText(vm.appLanguage, "SoundFont", "SoundFont na gagamitin"))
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
    SectionTitle(uiText(vm.appLanguage, "Volume and performance", "Lakas at performance"))
    Spacer(Modifier.height(8.dp))
    Text(uiText(vm.appLanguage, "Output gain: ${"%.1f".format(vm.masterGainDb)} dB", "Lakas ng tunog (gain): ${"%.1f".format(vm.masterGainDb)} dB"), color = KColors.Cream, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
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
    Hint(uiText(vm.appLanguage, "Default is -4.0 dB. Increase if too quiet; decrease if the audio clips or distorts.", "Default ay -4.0 dB. Taasan kung mahina; babaan kung nagdi-distort o napuputol ang audio."))
    Spacer(Modifier.height(16.dp))

    ChoiceRow(
        title = uiText(vm.appLanguage, "Performance mode", "Performance mode"),
        options = listOf(
            PerformanceMode.HIGH to uiText(vm.appLanguage, "High", "High"),
            PerformanceMode.MEDIUM to uiText(vm.appLanguage, "Balanced", "Balanse"),
            PerformanceMode.ECONOMY to uiText(vm.appLanguage, "Economy", "Matipid")
        ),
        selected = vm.performanceMode,
        onSelect = { vm.choosePerformanceMode(it) }
    )
    Hint(
        uiText(vm.appLanguage, "High: up to 64 simultaneous notes. Balanced: 40. Economy: 24 and disables background video. Choose Economy if audio stutters.", "High: hanggang 64 notes sabay-sabay. Balanced: 40. Economy: 24 at naka-off ang background video. Piliin ang Economy kung nauutal ang audio.")
    )
    Spacer(Modifier.height(12.dp))

    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            IconText(uiText(vm.appLanguage, "Mute melody by default", "I-mute ang melody by default"), color = KColors.Cream, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
            Hint(uiText(vm.appLanguage, "Applies to songs without saved settings. You can still change it per song.", "Para sa songs na walang saved settings. Puwede pa ring baguhin per song."))
        }
        Switch(checked = vm.muteMelodyDefault, onCheckedChange = { vm.toggleMuteMelodyDefault() })
    }
    Spacer(Modifier.height(16.dp))

    MicPanel(vm)
}

@Composable
private fun PlaybackSettings(vm: KaraokeViewModel) {
    SectionTitle(uiText(vm.appLanguage, "Queue", "Queue"))
    Spacer(Modifier.height(8.dp))
    ChoiceRow(
        title = uiText(vm.appLanguage, "Repeat", "Repeat"),
        options = listOf(
            RepeatMode.OFF to uiText(vm.appLanguage, "Off", "Off"),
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
    Spacer(Modifier.height(8.dp))
    MoreSwitch(
        uiText(vm.appLanguage, "Score after each song", "Score pagkatapos ng kanta"),
        uiText(vm.appLanguage, "For fun only: the score is random.", "Pang-aliw lang: random ang score."),
        vm.showScore
    ) { vm.toggleShowScore() }
    if (vm.showScore) ScoreSoundRow(vm)
    Spacer(Modifier.height(16.dp))

    SectionTitle(uiText(vm.appLanguage, "Keypad", "Keypad"))
    Spacer(Modifier.height(8.dp))
    ChoiceRow(
        title = uiText(vm.appLanguage, "Auto-add to queue after", "Auto-add sa queue pagkatapos ng"),
        options = listOf(0 to "Off", 4 to "4 digit", 5 to "5 digit", 6 to "6 digit"),
        selected = vm.keypadAutoDigits,
        onSelect = { vm.chooseKeypadAutoDigits(it) }
    )
    Spacer(Modifier.height(8.dp))
    MoreSwitch(uiText(vm.appLanguage, "Keypad vibration", "Vibration sa keypad"), null, vm.keypadHaptics) { vm.toggleKeypadHaptics() }
    Spacer(Modifier.height(8.dp))
}

@Composable
private fun ControllerSettings(vm: KaraokeViewModel) {
    SectionTitle(uiText(vm.appLanguage, "Floating bubble", "Floating bubble"))
    Spacer(Modifier.height(8.dp))
    ChoiceRow(
        title = uiText(vm.appLanguage, "Size", "Laki"),
        options = listOf(
            BubbleSize.SMALL to uiText(vm.appLanguage, "Small", "Maliit"),
            BubbleSize.MEDIUM to uiText(vm.appLanguage, "Medium", "Katamtaman"),
            BubbleSize.LARGE to uiText(vm.appLanguage, "Large", "Malaki")
        ),
        selected = vm.bubbleSize,
        onSelect = { vm.chooseBubbleSize(it) }
    )
    Spacer(Modifier.height(8.dp))

    Text(uiText(vm.appLanguage, "Opacity: ${vm.bubbleOpacityPercent}%", "Linaw: ${vm.bubbleOpacityPercent}%"), color = KColors.Cream, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
    Slider(
        value = vm.bubbleOpacityPercent.toFloat(),
        onValueChange = { vm.changeBubbleOpacity(it.roundToInt()) },
        valueRange = 30f..100f,
        colors = sliderColors()
    )
    ChoiceRow(
        title = uiText(vm.appLanguage, "Position", "Puwesto"),
        options = listOf(
            BubbleSide.RIGHT to uiText(vm.appLanguage, "Right", "Kanan"),
            BubbleSide.LEFT to uiText(vm.appLanguage, "Left", "Kaliwa")
        ),
        selected = vm.bubbleSide,
        onSelect = { vm.chooseBubbleSide(it) }
    )
    Hint(uiText(vm.appLanguage, "Drag the bubble to move it anywhere. Opacity applies when the bubble is collapsed.", "I-drag ang bubble para ilipat kahit saan. Ang opacity ay para sa saradong bubble."))
    Spacer(Modifier.height(16.dp))

    ChoiceRow(
        title = uiText(vm.appLanguage, "Fade bubble when idle", "I-fade ang bubble kapag idle"),
        options = listOf(0 to "Off", 5 to "5 s", 10 to "10 s", 20 to "20 s"),
        selected = vm.bubbleFadeSeconds,
        onSelect = { vm.chooseBubbleFadeSeconds(it) }
    )
    Hint(uiText(vm.appLanguage, "The collapsed bubble becomes translucent but remains tappable.", "Magiging translucent ang closed bubble pero puwede pa ring i-tap."))
    Spacer(Modifier.height(16.dp))

    SectionTitle(uiText(vm.appLanguage, "Compact floating controller", "Compact floating controller"))
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(
                uiText(vm.appLanguage, "Use side-by-side controller layout", "Gamitin ang magkatabing controller layout"),
                color = KColors.Cream,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleSmall
            )
            Hint(uiText(vm.appLanguage, "Adds Number, Search, and Controls tabs in a wider panel. Search includes its own on-screen QWERTY keyboard.", "Nagdadagdag ng Number, Search, at Controls tabs sa mas malapad na panel. May sariling QWERTY keyboard ang Search."))
        }
        Switch(checked = vm.compactControllerEnabled, onCheckedChange = { vm.toggleCompactController() })
    }
    Spacer(Modifier.height(8.dp))
    Text(
        uiText(vm.appLanguage, "Panel background opacity: ${vm.compactControllerOpacityPercent}%", "Opacity ng background ng panel: ${vm.compactControllerOpacityPercent}%"),
        color = KColors.Cream,
        fontWeight = FontWeight.Bold,
        style = MaterialTheme.typography.titleSmall
    )
    Slider(
        value = vm.compactControllerOpacityPercent.toFloat(),
        onValueChange = { vm.changeCompactControllerOpacity(it.roundToInt()) },
        valueRange = 30f..100f,
        colors = sliderColors()
    )
    Hint(uiText(vm.appLanguage, "This affects only the expanded compact panel. Drag its header to move it and pull the bottom-right corner to resize it; the size is saved automatically.", "Ang maaapektuhan lang nito ay background ng expanded compact panel. I-drag ang header para ilipat at hilahin ang kanang-ibabang sulok para baguhin ang laki; awtomatikong sine-save ang sukat."))
    Spacer(Modifier.height(16.dp))

}

@Composable
private fun SectionTitle(text: String) {
    Text(text, color = KColors.Gold, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
}

@Composable
private fun Hint(text: String) {
    Text(text, color = KColors.CreamDim, style = MaterialTheme.typography.bodySmall)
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
        Text(label, color = KColors.Cream, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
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
        IconText(if (selected) "◉" else "○", color = KColors.Gold)
        Text("  $name", color = if (selected) KColors.Cream else KColors.CreamDim)
    }
}

@Composable
internal fun <T> ChoiceRow(title: String, options: List<Pair<T, String>>, selected: T, onSelect: (T) -> Unit) {
    Text(title, color = KColors.Cream, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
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
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelLarge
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
    style: KaraokeStyle,
    height: Dp = 150.dp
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
            .height(height)
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.verticalGradient(listOf(KColors.Navy, KColors.NavyLight)))
            .padding(12.dp),
        contentAlignment = if (position == LyricsPosition.BOTTOM) Alignment.BottomCenter else Alignment.Center
    ) {
        KaraokeLyrics(sample, 700L, layout, alignment, fontScale = 0.45f, style = style)
    }
}

@Composable
private fun sliderColors() = SliderDefaults.colors(
    thumbColor = KColors.Gold,
    activeTrackColor = KColors.Gold,
    inactiveTrackColor = KColors.NavyLight
)

@Composable
private fun ScoreSoundRow(vm: KaraokeViewModel) {
    var failed by remember { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) failed = !vm.importScoreSound(uri)
    }
    Hint(
        uiText(vm.appLanguage, "Score sound: ", "Tunog ng score: ") +
            vm.scoreSoundName.ifEmpty { uiText(vm.appLanguage, "Built-in fanfare", "Built-in na fanfare") }
    )
    Button(onClick = { failed = false; runCatching { picker.launch(arrayOf("audio/*")) }.onFailure { failed = true } }) {
        Text(uiText(vm.appLanguage, "Import score sound", "Mag-import ng tunog"))
    }
    if (vm.scoreSoundName.isNotEmpty()) {
        OutlinedButton(onClick = { vm.removeScoreSound() }) {
            Text(uiText(vm.appLanguage, "Use built-in fanfare", "Gamitin ang built-in"))
        }
    }
    if (failed) Hint(uiText(vm.appLanguage, "Could not import. Choose a playable audio file up to 10 MB.", "Hindi ma-import. Pumili ng audio na hanggang 10 MB."))
}

@Composable
private fun ImportFontRow(vm: KaraokeViewModel) {
    var failed by remember { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) failed = !vm.importLyricsFont(uri)
    }
    val name = vm.customFontName
    if (name != null && CustomLyricsFont.family != null) {
        val active = vm.lyricsFont == LyricsFont.CUSTOM
        OutlinedButton(onClick = { vm.chooseLyricsFont(LyricsFont.CUSTOM) }, modifier = Modifier.fillMaxWidth()) {
            Text((if (active) uiText(vm.appLanguage, "In use: ", "Gamit: ") else uiText(vm.appLanguage, "Use: ", "Gamitin: ")) + name)
        }
    }
    Button(onClick = { runCatching { picker.launch(arrayOf("*/*")) }.onFailure { failed = true } }) {
        Text(uiText(vm.appLanguage, "Import font (.ttf / .otf)", "Mag-import ng font (.ttf / .otf)"))
    }
    if (failed) Hint(uiText(vm.appLanguage, "Could not import that file. Choose a valid TTF or OTF font.", "Hindi ma-import. Pumili ng valid na TTF o OTF font."))
}

@Composable
private fun HexColorField(title: String, value: String, language: String, onChange: (String) -> Unit) {
    val digits = value.removePrefix("#")
    val valid = (digits.length == 6 || digits.length == 8) && digits.all { it.digitToIntOrNull(16) != null }
    OutlinedTextField(
        value = value,
        onValueChange = { onChange(it.trim().take(9)) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        isError = value.isNotEmpty() && !valid,
        label = { Text(title) },
        placeholder = { Text("#RRGGBB") },
        colors = fieldColors()
    )
    Hint(
        when {
            value.isEmpty() -> uiText(language, "#RRGGBB or #AARRGGBB (AA = opacity). Blank uses the preset.", "#RRGGBB o #AARRGGBB (AA = opacity). Blanko = preset.")
            valid -> uiText(language, "Custom color in use; it overrides the preset.", "Gamit ang sariling kulay sa halip na preset.")
            else -> uiText(language, "Not a complete HEX yet; the preset is used.", "Hindi pa kumpletong HEX; preset muna ang gamit.")
        }
    )
}

@Composable
private fun LyricsTextColorRow(language: String, englishTitle: String, taglishTitle: String, selected: LyricsTextColor, onSelect: (LyricsTextColor) -> Unit) {
    Text(uiText(language, englishTitle, taglishTitle), color = KColors.Cream, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        for (choice in LyricsTextColor.values()) {
            val color = choice.toLyricsColor()
            val picked = choice == selected
            Box(Modifier.weight(1f).height(38.dp)
                .border(if (picked) 3.dp else 0.dp, if (picked) Color.White else Color.Transparent, RoundedCornerShape(11.dp))
                .clickable { onSelect(choice) }
                .padding(if (picked) 5.dp else 2.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(color)
                .border(1.dp, KColors.CreamDim, RoundedCornerShape(7.dp)))
        }
    }
    Text(uiText(language, "White · Warm · Cyan · Pink · Green · Gold · Black", "Puti · Warm · Cyan · Pink · Berde · Ginto · Itim"), color = KColors.CreamDim, style = MaterialTheme.typography.bodySmall)
}

/** Mga button na may mismong kulay ng highlight; ang napili ay may puting gilid. */
@Composable
private fun ColorChoiceRow(language: String, selected: HighlightColor, onSelect: (HighlightColor) -> Unit) {
    Text(uiText(language, "Highlight color", "Kulay ng highlight"), color = KColors.Cream, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
    Spacer(Modifier.height(4.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        for (color in HighlightColor.values()) {
            val isSelected = color == selected
            Box(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(color.toColor())
                    .then(
                        if (isSelected) Modifier.border(3.dp, Color.White, RoundedCornerShape(12.dp)) else Modifier
                    )
                    .clickable { onSelect(color) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                val colorName = when (color) {
                    HighlightColor.GOLD -> uiText(language, "Gold", "Ginto")
                    HighlightColor.CYAN -> "Cyan"
                    HighlightColor.PINK -> uiText(language, "Pink", "Pink")
                    HighlightColor.GREEN -> uiText(language, "Green", "Berde")
                }
                Text(colorName, color = KColors.Navy, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
    Spacer(Modifier.height(4.dp))
}

@Composable
private fun MoreSwitch(title: String, description: String?, checked: Boolean, onToggle: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, color = KColors.Cream, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
            if (description != null) Hint(description)
        }
        Switch(checked = checked, onCheckedChange = { onToggle() })
    }
}
