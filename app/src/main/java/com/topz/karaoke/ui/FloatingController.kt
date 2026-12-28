package com.topz.karaoke.ui

import kotlinx.coroutines.delay
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.topz.karaoke.audio.PlayerStatus
import kotlin.math.roundToInt

/**
 * Floating controller: bilog na gintong button na puwedeng hilahin kahit saan.
 * Pindutin para bumuka ang panel na may keypad (numero ng kanta) at paghahanap.
 * Nasa ibabaw ito ng lahat ng screen, kaya magagamit habang kumakanta.
 */
@Composable
fun FloatingController(vm: KaraokeViewModel, modifier: Modifier = Modifier) {
    var expanded by remember { mutableStateOf(false) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    // Kusang pagdilim ng saradong bubble kapag walang gumagalaw (tappable pa rin)
    var idle by remember { mutableStateOf(false) }
    LaunchedEffect(expanded, offset, vm.bubbleFadeSeconds) {
        idle = false
        if (!expanded && vm.bubbleFadeSeconds > 0) {
            delay(vm.bubbleFadeSeconds * 1000L)
            idle = true
        }
    }
    val baseAlpha = vm.bubbleOpacityPercent / 100f
    val bubbleAlpha by animateFloatAsState(
        targetValue = if (idle) minOf(baseAlpha, 0.15f) else baseAlpha,
        label = "bubbleAlpha"
    )

    Box(modifier.offset { IntOffset(offset.x.roundToInt(), offset.y.roundToInt()) }) {
        if (!expanded) {
            Box(
                Modifier
                    .size(vm.bubbleSize.dpSize())
                    .alpha(bubbleAlpha)
                    .clip(CircleShape)
                    .background(KColors.Gold)
                    .pointerInput(Unit) {
                        detectDragGestures { change, drag ->
                            change.consume()
                            offset = offset + drag
                        }
                    }
                    .clickable { expanded = true },
                contentAlignment = Alignment.Center
            ) {
                Text("123", color = KColors.Navy, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
        } else {
            if (vm.compactControllerEnabled) {
                CompactControllerPanel(
                    vm = vm,
                    onDrag = { offset = offset + it },
                    onClose = { expanded = false }
                )
            } else {
                ControllerPanel(
                    vm = vm,
                    onDrag = { offset = offset + it },
                    onClose = { expanded = false }
                )
            }
        }
    }
}

@Composable
private fun ControllerPanel(vm: KaraokeViewModel, onDrag: (Offset) -> Unit, onClose: () -> Unit) {
    var mode by remember { mutableStateOf(0) } // 0 = numero, 1 = hanapin
    var digits by remember { mutableStateOf("") }
    var query by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }
    val haptic = LocalHapticFeedback.current

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = KColors.NavySurface,
        border = BorderStroke(1.5.dp, KColors.Gold),
        shadowElevation = 12.dp,
        modifier = Modifier.width(272.dp)
    ) {
        Column(Modifier.padding(12.dp)) {
            // Hawakan: hilahin dito para ilipat ang panel.
            Row(
                Modifier
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        detectDragGestures { change, drag ->
                            change.consume()
                            onDrag(drag)
                        }
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "☰  ${uiText(vm.appLanguage, "Controller (drag)", "Controller (hilahin)")}",
                    color = KColors.Gold,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f).padding(vertical = 6.dp)
                )
                TextButton(onClick = onClose) { Text("✕") }
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ModeChip(uiText(vm.appLanguage, "Number", "Numero"), mode == 0, Modifier.weight(1f)) { mode = 0 }
                ModeChip(uiText(vm.appLanguage, "Search", "Hanapin"), mode == 1, Modifier.weight(1f)) { mode = 1 }
                ModeChip(uiText(vm.appLanguage, "Controls", "Kontrol"), mode == 2, Modifier.weight(1f)) { mode = 2 }
            }
            Spacer(Modifier.height(10.dp))

            if (mode == 0) {
                val match = digits.toIntOrNull()?.let { vm.findByNumber(it) }

                Text(
                    text = if (digits.isEmpty()) "- - -" else digits,
                    color = KColors.Gold,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = when {
                        digits.isEmpty() -> uiText(vm.appLanguage, "Enter a song number", "I-type ang numero ng kanta")
                        match != null -> match.title + (match.artist?.let { " — $it" } ?: "")
                        else -> uiText(vm.appLanguage, "No song found with number $digits", "Walang kantang may numerong $digits")
                    },
                    color = if (match != null) KColors.Cream else KColors.CreamDim,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth().height(36.dp)
                )

                val rows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("⌫", "0", "OK")
                )
                for (row in rows) {
                    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (key in row) {
                            KeyButton(key, accent = key == "OK", modifier = Modifier.weight(1f)) {
                                if (vm.keypadHaptics) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                when (key) {
                                    "⌫" -> {
                                        digits = digits.dropLast(1)
                                        message = null
                                    }
                                    "OK" -> {
                                        if (match != null) {
                                            vm.enqueue(match)
                                            message = uiText(vm.appLanguage, "Added: ${match.title}", "Naidagdag: ${match.title}")
                                            digits = ""
                                        } else {
                                            message = uiText(vm.appLanguage, "No song found with that number", "Walang kantang may ganyang numero")
                                        }
                                    }
                                    else -> {
                                        if (digits.length < 6) digits += key
                                        message = null
                                        val autoDigits = vm.keypadAutoDigits
                                        if (autoDigits > 0 && digits.length == autoDigits) {
                                            val found = digits.toIntOrNull()?.let { vm.findByNumber(it) }
                                            if (found != null) {
                                                vm.enqueue(found)
                                                message = uiText(vm.appLanguage, "Added: ${found.title}", "Naidagdag: ${found.title}")
                                                digits = ""
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else if (mode == 1) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text(uiText(vm.appLanguage, "Title, artist, or number", "Pamagat, artist, o numero")) },
                    colors = fieldColors()
                )
                Spacer(Modifier.height(6.dp))
                val results = remember(vm.songs, query) {
                    if (query.isBlank()) emptyList() else vm.search(query, 20)
                }
                LazyColumn(Modifier.fillMaxWidth().height(220.dp)) {
                    items(results, key = { it.key }) { song ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(song.title, color = KColors.Cream, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    listOfNotNull(song.number?.let { SongNumberFormat.format(it) }, song.artist).joinToString(" • "),
                                    color = KColors.CreamDim,
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Button(
                                onClick = {
                                    vm.enqueue(song)
                                    message = uiText(vm.appLanguage, "Added: ${song.title}", "Naidagdag: ${song.title}")
                                },
                                contentPadding = PaddingValues(horizontal = 10.dp)
                            ) { Text("+") }
                        }
                    }
                }
            } else {
                ControlTab(vm)
            }

            val msg = message
            if (msg != null) {
                Spacer(Modifier.height(6.dp))
                Text(
                    msg,
                    color = KColors.Gold,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                uiText(vm.appLanguage, "Queue: ${vm.queue.size}", "Pila: ${vm.queue.size}"),
                color = KColors.CreamDim,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}


/**
 * Optional wide layout. It deliberately keeps the original ControllerPanel untouched:
 * disabling the preference returns to the original panel without changing its behavior.
 */
@Composable
private fun CompactControllerPanel(vm: KaraokeViewModel, onDrag: (Offset) -> Unit, onClose: () -> Unit) {
    var mode by remember { mutableStateOf(0) } // 0 = number, 1 = search, 2 = controls
    var digits by remember { mutableStateOf("") }
    var query by remember { mutableStateOf("") }
    var keyboardNumeric by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    val haptic = LocalHapticFeedback.current

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = KColors.NavySurface.copy(alpha = vm.compactControllerOpacityPercent / 100f),
        border = BorderStroke(1.5.dp, KColors.Gold.copy(alpha = 0.9f)),
        shadowElevation = 12.dp,
        modifier = Modifier.width(560.dp)
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        detectDragGestures { change, drag ->
                            change.consume()
                            onDrag(drag)
                        }
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "☰  ${uiText(vm.appLanguage, "Compact Controller (drag)", "Compact Controller (hilahin)")}",
                    color = KColors.Gold,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f).padding(vertical = 6.dp)
                )
                TextButton(onClick = onClose) { Text("✕") }
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ModeChip(uiText(vm.appLanguage, "Number", "Numero"), mode == 0, Modifier.weight(1f)) { mode = 0 }
                        ModeChip(uiText(vm.appLanguage, "Search", "Hanapin"), mode == 1, Modifier.weight(1f)) { mode = 1 }
                        ModeChip(uiText(vm.appLanguage, "Controls", "Kontrol"), mode == 2, Modifier.weight(1f)) { mode = 2 }
                    }
                    Spacer(Modifier.height(10.dp))
                    when (mode) {
                        0 -> {
                            val match = digits.toIntOrNull()?.let { vm.findByNumber(it) }
                            Text(
                                if (digits.isEmpty()) "- - -" else digits,
                                color = KColors.Gold,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                when {
                                    digits.isEmpty() -> uiText(vm.appLanguage, "Enter a song number", "I-type ang numero ng kanta")
                                    match != null -> match.title + (match.artist?.let { " — $it" } ?: "")
                                    else -> uiText(vm.appLanguage, "No song found with number $digits", "Walang kantang may numerong $digits")
                                },
                                color = if (match != null) KColors.Cream else KColors.CreamDim,
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth().height(52.dp)
                            )
                        }
                        1 -> {
                            OutlinedTextField(
                                value = query,
                                onValueChange = { query = it },
                                readOnly = true,
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                placeholder = { Text(uiText(vm.appLanguage, "Title, artist, or number", "Pamagat, artist, o numero")) },
                                colors = fieldColors()
                            )
                            Spacer(Modifier.height(6.dp))
                            val results = remember(vm.songs, query) {
                                if (query.isBlank()) emptyList() else vm.search(query, 30)
                            }
                            LazyColumn(Modifier.fillMaxWidth().height(214.dp)) {
                                items(results, key = { it.key }) { song ->
                                    Row(
                                        Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(Modifier.weight(1f)) {
                                            Text(song.title, color = KColors.Cream, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(
                                                listOfNotNull(song.number?.let { SongNumberFormat.format(it) }, song.artist).joinToString(" • "),
                                                color = KColors.CreamDim,
                                                style = MaterialTheme.typography.bodySmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        TextButton(onClick = {
                                            vm.enqueue(song)
                                            message = uiText(vm.appLanguage, "Added: ${song.title}", "Naidagdag: ${song.title}")
                                        }) { Text("+") }
                                    }
                                }
                            }
                        }
                        else -> {
                            val player = vm.player
                            Text(
                                player.song?.title ?: uiText(vm.appLanguage, "Nothing playing", "Walang tumutugtog"),
                                color = KColors.Cream,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                when (player.status) {
                                    PlayerStatus.LOADING -> uiText(vm.appLanguage, "Loading...", "Nilo-load...")
                                    PlayerStatus.PLAYING -> uiText(vm.appLanguage, "Playing • ${formatMs(player.positionMs)}", "Tumutugtog • ${formatMs(player.positionMs)}")
                                    PlayerStatus.PAUSED -> uiText(vm.appLanguage, "Paused • ${formatMs(player.positionMs)}", "Naka-pause • ${formatMs(player.positionMs)}")
                                    PlayerStatus.ERROR -> uiText(vm.appLanguage, "Playback error", "May error")
                                    PlayerStatus.IDLE -> ""
                                },
                                color = KColors.CreamDim,
                                style = MaterialTheme.typography.bodySmall
                            )
                            Spacer(Modifier.height(14.dp))
                            ModeChip(
                                if (vm.karaokeMode) uiText(vm.appLanguage, "Show UI", "Ipakita ang UI") else uiText(vm.appLanguage, "Hide UI (Karaoke Mode)", "Itago ang UI (Karaoke Mode)"),
                                false,
                                Modifier.fillMaxWidth()
                            ) { vm.toggleKaraokeMode() }
                        }
                    }
                }

                Column(Modifier.width(270.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    when (mode) {
                        0 -> {
                            val rows = listOf(
                                listOf("1", "2", "3"),
                                listOf("4", "5", "6"),
                                listOf("7", "8", "9"),
                                listOf("⌫", "0", "OK")
                            )
                            Spacer(Modifier.height(38.dp))
                            for (row in rows) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    for (key in row) {
                                        KeyButton(key, accent = key == "OK", modifier = Modifier.weight(1f)) {
                                            if (vm.keypadHaptics) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            when (key) {
                                                "⌫" -> digits = digits.dropLast(1)
                                                "OK" -> {
                                                    val found = digits.toIntOrNull()?.let { vm.findByNumber(it) }
                                                    if (found != null) {
                                                        vm.enqueue(found)
                                                        message = uiText(vm.appLanguage, "Added: ${found.title}", "Naidagdag: ${found.title}")
                                                        digits = ""
                                                    } else {
                                                        message = uiText(vm.appLanguage, "No song found with that number", "Walang kantang may ganyang numero")
                                                    }
                                                }
                                                else -> {
                                                    if (digits.length < 6) digits += key
                                                    val autoDigits = vm.keypadAutoDigits
                                                    if (autoDigits > 0 && digits.length == autoDigits) {
                                                        val found = digits.toIntOrNull()?.let { vm.findByNumber(it) }
                                                        if (found != null) {
                                                            vm.enqueue(found)
                                                            message = uiText(vm.appLanguage, "Added: ${found.title}", "Naidagdag: ${found.title}")
                                                            digits = ""
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        1 -> {
                            val keyboardRows = if (keyboardNumeric) {
                                listOf("1234567890", "@#\$%&-+()".padEnd(10, ' '), "*/:;!?.,")
                            } else {
                                listOf("QWERTYUIOP", "ASDFGHJKL ", "ZXCVBNM   ")
                            }
                            Spacer(Modifier.height(2.dp))
                            for (row in keyboardRows) {
                                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                    for (key in row) {
                                        if (key != ' ') {
                                            CompactKey(key.toString(), Modifier.weight(1f)) { query += key }
                                        } else {
                                            Spacer(Modifier.weight(1f).height(40.dp))
                                        }
                                    }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                CompactKey("⌫", Modifier.weight(1f)) { query = query.dropLast(1) }
                                CompactKey("SPACE", Modifier.weight(2f)) { query += " " }
                                CompactKey("CLEAR", Modifier.weight(2f)) { query = "" }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                CompactKey(if (keyboardNumeric) "ABC" else "123", Modifier.weight(1f)) { keyboardNumeric = !keyboardNumeric }
                                CompactKey("↵", Modifier.weight(1f), accent = true) { /* results update as you type */ }
                            }
                        }
                        else -> {
                            val player = vm.player
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                KeyButton(if (player.status == PlayerStatus.PLAYING) "⏸" else "▶", true, Modifier.weight(1f)) {
                                    player.togglePlayPause()
                                }
                                KeyButton("⏭", false, Modifier.weight(1f)) { vm.skip() }
                                KeyButton("⏹", false, Modifier.weight(1f)) { player.stop() }
                            }
                            Text(
                                uiText(vm.appLanguage, "Playback controls", "Playback controls"),
                                color = KColors.CreamDim,
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            val msg = message
            if (msg != null) {
                Spacer(Modifier.height(6.dp))
                Text(msg, color = KColors.Gold, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            Text(
                uiText(vm.appLanguage, "Queue: ${vm.queue.size}", "Pila: ${vm.queue.size}"),
                color = KColors.CreamDim,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun CompactKey(label: String, modifier: Modifier, accent: Boolean = false, onClick: () -> Unit) {
    Box(
        modifier
            .height(40.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (accent) KColors.Gold else KColors.NavyLight)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = if (accent) KColors.Navy else KColors.Cream,
            fontSize = if (label.length > 1) 11.sp else 15.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun ModeChip(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) KColors.Gold else KColors.NavyLight)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = if (selected) KColors.Navy else KColors.Cream,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun KeyButton(label: String, accent: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (accent) KColors.Gold else KColors.NavyLight)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = if (accent) KColors.Navy else KColors.Cream,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

/** Kontrol ng pagtugtog sa loob ng bubble: pause/resume, susunod, stop, at Hide/Show UI. */
@Composable
private fun ControlTab(vm: KaraokeViewModel) {
    val player = vm.player
    val song = player.song

    Text(
        song?.title ?: uiText(vm.appLanguage, "Nothing playing", "Walang tumutugtog"),
        color = KColors.Cream,
        fontWeight = FontWeight.Bold,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.fillMaxWidth()
    )
    Text(
        when (player.status) {
            PlayerStatus.LOADING -> uiText(vm.appLanguage, "Loading...", "Nilo-load...")
            PlayerStatus.PLAYING -> uiText(vm.appLanguage, "Playing • ${formatMs(player.positionMs)}", "Tumutugtog • ${formatMs(player.positionMs)}")
            PlayerStatus.PAUSED -> uiText(vm.appLanguage, "Paused • ${formatMs(player.positionMs)}", "Naka-pause • ${formatMs(player.positionMs)}")
            PlayerStatus.ERROR -> uiText(vm.appLanguage, "Playback error", "May error")
            PlayerStatus.IDLE -> ""
        },
        color = KColors.CreamDim,
        style = MaterialTheme.typography.bodySmall
    )
    Spacer(Modifier.height(8.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        KeyButton(if (player.status == PlayerStatus.PLAYING) "⏸" else "▶", accent = true, modifier = Modifier.weight(1f)) {
            player.togglePlayPause()
        }
        KeyButton("⏭", accent = false, modifier = Modifier.weight(1f)) { vm.skip() }
        KeyButton("⏹", accent = false, modifier = Modifier.weight(1f)) { player.stop() }
    }
    Spacer(Modifier.height(8.dp))
    ModeChip(
        if (vm.karaokeMode) uiText(vm.appLanguage, "Show UI", "Ipakita ang UI") else uiText(vm.appLanguage, "Hide UI (Karaoke Mode)", "Itago ang UI (Karaoke Mode)"),
        false,
        Modifier.fillMaxWidth()
    ) { vm.toggleKaraokeMode() }
}
