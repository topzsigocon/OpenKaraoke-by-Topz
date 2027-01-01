package com.topz.karaoke.ui

import kotlinx.coroutines.delay
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.topz.karaoke.audio.PlayerStatus
import com.topz.karaoke.data.BubbleSide
import kotlin.math.roundToInt

/**
 * Floating controller: bilog na gintong button na puwedeng hilahin kahit saan.
 * Pindutin para bumuka ang panel na may keypad (numero ng kanta) at paghahanap.
 * Nasa ibabaw ito ng lahat ng screen, kaya magagamit habang kumakanta.
 */
@Composable
fun FloatingController(vm: KaraokeViewModel, modifier: Modifier = Modifier) {
    var expanded by remember { mutableStateOf(false) }
    val density = LocalDensity.current
    // Sukat ng puwedeng galawan at ng bubble/panel mismo (px), sinusukat sa halip na hinuhulaan.
    var areaSize by remember { mutableStateOf(IntSize.Zero) }
    var contentSize by remember { mutableStateOf(IntSize.Zero) }

    // Posisyon mula sa kaliwang-itaas. Negatibo ang naka-save = hindi pa nahihila,
    // kaya sa ibabang sulok ayon sa napiling side. Ang clamp ay para sa display lang,
    // para hindi mabago ang naka-save kapag lumiit ang area (hal. lumabas ang keyboard).
    fun position(): Offset {
        val maxX = (areaSize.width - contentSize.width).coerceAtLeast(0).toFloat()
        val maxY = (areaSize.height - contentSize.height).coerceAtLeast(0).toFloat()
        // Magkahiwalay ang naka-save na puwesto ng bubble at ng panel.
        val savedX = if (expanded) vm.floatingPanelXdp else vm.floatingControllerXdp
        val savedY = if (expanded) vm.floatingPanelYdp else vm.floatingControllerYdp
        val x = if (savedX < 0f) {
            if (vm.bubbleSide == BubbleSide.LEFT) 0f else maxX
        } else with(density) { savedX.dp.toPx() }
        val y = if (savedY < 0f) maxY else with(density) { savedY.dp.toPx() }
        return Offset(x.coerceIn(0f, maxX), y.coerceIn(0f, maxY))
    }
    fun moveControllerBy(delta: Offset) {
        val next = position() + delta
        val maxX = (areaSize.width - contentSize.width).coerceAtLeast(0).toFloat()
        val maxY = (areaSize.height - contentSize.height).coerceAtLeast(0).toFloat()
        val xDp = with(density) { next.x.coerceIn(0f, maxX).toDp().value }
        val yDp = with(density) { next.y.coerceIn(0f, maxY).toDp().value }
        if (expanded) vm.saveFloatingPanelPosition(xDp, yDp) else vm.saveFloatingControllerPosition(xDp, yDp)
    }

    // Kusang pagdilim ng saradong bubble kapag walang gumagalaw (tappable pa rin)
    var idle by remember { mutableStateOf(false) }
    LaunchedEffect(expanded, position(), vm.bubbleFadeSeconds) {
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

    // Buong area ang lalagyan para kaliwang-itaas ang (0, 0).
    Box(modifier.statusBarsPadding().fillMaxSize().onSizeChanged { areaSize = it }) {
        Box(
            Modifier
                .align(Alignment.TopStart)
                .offset {
                    val p = position()
                    IntOffset(p.x.roundToInt(), p.y.roundToInt())
                }
                .onSizeChanged { contentSize = it }
        ) {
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
                                moveControllerBy(drag)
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
                        onDrag = { moveControllerBy(it) },
                        onClose = { expanded = false }
                    )
                } else {
                    ControllerPanel(
                        vm = vm,
                        onDrag = { moveControllerBy(it) },
                        onClose = { expanded = false }
                    )
                }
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
                IconText(
                    "☰  ${uiText(vm.appLanguage, "Controller (drag)", "Controller (hilahin)")}",
                    color = KColors.Gold,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f).padding(vertical = 6.dp)
                )
                TextButton(onClick = onClose) { IconText("✕") }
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
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current

    // Keep one outer frame for every mode. The stored dimensions are clamped to
    // the current display so a previously large panel cannot overflow a smaller screen.
    val maxWidthDp = (configuration.screenWidthDp * 0.94f).coerceAtLeast(280f)
    val maxHeightDp = (configuration.screenHeightDp * 0.88f).coerceAtLeast(220f)
    val panelWidth = vm.compactControllerWidthDp.toFloat().coerceIn(280f, minOf(620f, maxWidthDp))
    val panelHeight = vm.compactControllerHeightDp.toFloat().coerceIn(220f, minOf(460f, maxHeightDp))

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = KColors.NavySurface.copy(alpha = vm.compactControllerOpacityPercent / 100f),
        border = BorderStroke(1.5.dp, KColors.Gold.copy(alpha = 0.9f)),
        shadowElevation = 10.dp,
        modifier = Modifier.width(panelWidth.dp).height(panelHeight.dp)
    ) {
        Column(Modifier.fillMaxSize().padding(9.dp)) {
            // The header is the only move handle. Resizing is handled separately at the corner.
            // Keep the title readable over moving lyrics/video even when the panel
            // transparency is reduced. This strip remains inside the same outer panel.
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(KColors.NavySurface.copy(alpha = 0.97f))
                    .pointerInput(Unit) {
                        detectDragGestures { change, drag ->
                            change.consume()
                            onDrag(drag)
                        }
                    }
                    .padding(horizontal = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconText(
                    "☰  ${uiText(vm.appLanguage, "Compact Controller", "Compact Controller")}",
                    color = KColors.Gold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onClose, contentPadding = PaddingValues(horizontal = 5.dp, vertical = 0.dp)) {
                    IconText("✕", color = KColors.Gold)
                }
            }

            Row(
                Modifier.fillMaxWidth().height(34.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ModeChip(uiText(vm.appLanguage, "Number", "Numero"), mode == 0, Modifier.weight(1f)) { mode = 0 }
                ModeChip(uiText(vm.appLanguage, "Search", "Hanapin"), mode == 1, Modifier.weight(1f)) { mode = 1 }
                ModeChip(uiText(vm.appLanguage, "Controls", "Kontrol"), mode == 2, Modifier.weight(1f)) { mode = 2 }
            }

            // Fixed content viewport: switching modes never changes the panel's outer size.
            Box(Modifier.fillMaxWidth().weight(1f).padding(top = 6.dp, bottom = 3.dp)) {
                when (mode) {
                    0 -> {
                        val match = digits.toIntOrNull()?.let { vm.findByNumber(it) }
                        Row(
                            Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                Modifier.weight(0.9f).fillMaxHeight(),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    if (digits.isEmpty()) "---" else digits,
                                    color = KColors.Gold,
                                    fontSize = 29.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1
                                )
                                Text(
                                    when {
                                        digits.isEmpty() -> uiText(vm.appLanguage, "Enter a song number", "I-type ang numero ng kanta")
                                        match != null -> match.title + (match.artist?.let { " — $it" } ?: "")
                                        else -> uiText(vm.appLanguage, "No song found", "Walang kantang nakita")
                                    },
                                    color = if (match != null) KColors.Cream else KColors.CreamDim,
                                    style = MaterialTheme.typography.bodySmall,
                                    textAlign = TextAlign.Center,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Column(
                                Modifier.weight(1.15f).fillMaxHeight()
                            ) {
                                val rows = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"), listOf("⌫", "0", "OK"))
                                // Let the keypad occupy the complete available content height.
                                // Weighted rows distribute the space evenly instead of clustering
                                // near the top and leaving an unused strip below the last row.
                                Column(
                                    Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    for (row in rows) {
                                        Row(
                                            Modifier.fillMaxWidth().weight(1f),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                        for (key in row) {
                                            CompactKey(key, Modifier.weight(1f).fillMaxHeight(), accent = key == "OK") {
                                                if (vm.keypadHaptics) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                when (key) {
                                                    "⌫" -> { digits = digits.dropLast(1); message = null }
                                                    "OK" -> {
                                                        if (match != null) {
                                                            vm.enqueue(match)
                                                            message = uiText(vm.appLanguage, "Added: ${match.title}", "Naidagdag: ${match.title}")
                                                            digits = ""
                                                        } else message = uiText(vm.appLanguage, "No song found with that number", "Walang kantang may ganyang numero")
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
                                }
                            }
                        }
                    }
                    1 -> {
                        Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            Column(Modifier.weight(1f).fillMaxHeight()) {
                                OutlinedTextField(
                                    value = query,
                                    onValueChange = { query = it },
                                    readOnly = true,
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                    singleLine = true,
                                    placeholder = { Text(uiText(vm.appLanguage, "Title, artist, or number", "Pamagat, artist, o numero"), fontSize = 11.sp) },
                                    colors = fieldColors()
                                )
                                val results = remember(vm.songs, query) {
                                    if (query.isBlank()) emptyList() else vm.search(query, 30)
                                }
                                LazyColumn(Modifier.fillMaxWidth().weight(1f)) {
                                    items(results, key = { it.key }) { song ->
                                        Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Column(Modifier.weight(1f)) {
                                                Text(song.title, color = KColors.Cream, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Text(
                                                    listOfNotNull(song.number?.let { SongNumberFormat.format(it) }, song.artist).joinToString(" • "),
                                                    color = KColors.CreamDim,
                                                    fontSize = 9.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            TextButton(onClick = {
                                                vm.enqueue(song)
                                                message = uiText(vm.appLanguage, "Added: ${song.title}", "Naidagdag: ${song.title}")
                                            }, contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)) { Text("+", color = KColors.Gold) }
                                        }
                                    }
                                }
                            }
                            Column(
                                Modifier.weight(1.05f).fillMaxHeight(),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                // Three character rows plus one utility row keep keys
                                // taller and easier to tap in the fixed-size panel.
                                val keyboardRows = if (keyboardNumeric) {
                                    listOf("1234567890", "@#\$%&-+()", "*/:;!?.,'")
                                } else {
                                    listOf("QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM")
                                }
                                for ((rowIndex, row) in keyboardRows.withIndex()) {
                                    Row(
                                        Modifier.fillMaxWidth().weight(1f),
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        for (key in row) {
                                            CompactKey(
                                                key.toString(),
                                                Modifier.weight(1f).fillMaxHeight()
                                            ) { query += key }
                                        }
                                    }
                                }
                                Row(
                                    Modifier.fillMaxWidth().weight(1.05f),
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    CompactKey(if (keyboardNumeric) "ABC" else "123", Modifier.weight(0.9f).fillMaxHeight()) {
                                        keyboardNumeric = !keyboardNumeric
                                    }
                                    CompactKey("⌫", Modifier.weight(0.8f).fillMaxHeight()) { query = query.dropLast(1) }
                                    CompactKey("SPACE", Modifier.weight(1.35f).fillMaxHeight()) { query += " " }
                                    CompactKey("CLR", Modifier.weight(0.9f).fillMaxHeight()) { query = "" }
                                    CompactKey("↵", Modifier.weight(0.8f).fillMaxHeight(), accent = true) { }
                                }
                            }
                        }
                    }
                    else -> {
                        val player = vm.player
                        Column(
                            Modifier.fillMaxSize().padding(horizontal = 8.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                player.song?.title ?: uiText(vm.appLanguage, "Nothing playing", "Walang tumutugtog"),
                                color = KColors.Cream,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                maxLines = 1,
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
                            Spacer(Modifier.height(8.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                KeyButton(if (player.status == PlayerStatus.PLAYING) "⏸" else "▶", true, Modifier.weight(1f)) { player.togglePlayPause() }
                                KeyButton("⏭", false, Modifier.weight(1f)) { vm.skip() }
                                KeyButton("⏹", false, Modifier.weight(1f)) { player.stop() }
                            }
                            Spacer(Modifier.height(6.dp))
                            ModeChip(
                                if (vm.karaokeMode) uiText(vm.appLanguage, "Show UI", "Ipakita ang UI") else uiText(vm.appLanguage, "Hide UI (Karaoke Mode)", "Itago ang UI (Karaoke Mode)"),
                                false,
                                Modifier.fillMaxWidth()
                            ) { vm.toggleKaraokeMode() }
                        }
                    }
                }
            }

            // Stable footer height across modes prevents any vertical jump.
            Row(Modifier.fillMaxWidth().height(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    message ?: "",
                    color = KColors.Gold,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    uiText(vm.appLanguage, "Queue: ${vm.queue.size}", "Pila: ${vm.queue.size}"),
                    color = KColors.CreamDim,
                    style = MaterialTheme.typography.labelSmall
                )
            }
            Row(Modifier.fillMaxWidth().height(22.dp), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(22.dp)
                        .pointerInput(Unit) {
                            detectDragGestures { change, drag ->
                                change.consume()
                                val dx = with(density) { drag.x.toDp().value.roundToInt() }
                                val dy = with(density) { drag.y.toDp().value.roundToInt() }
                                vm.changeCompactControllerSize(
                                    (vm.compactControllerWidthDp + dx).coerceIn(280, minOf(620, maxWidthDp.toInt())),
                                    (vm.compactControllerHeightDp + dy).coerceIn(220, minOf(460, maxHeightDp.toInt()))
                                )
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    IconText("◢", color = KColors.Gold, fontSize = 18.sp)
                }
            }
        }
    }
}

@Composable
private fun CompactKey(label: String, modifier: Modifier, accent: Boolean = false, onClick: () -> Unit) {
    Box(
        modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (accent) KColors.Gold else KColors.NavyLight)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        IconText(
            label,
            color = if (accent) KColors.Navy else KColors.Cream,
            fontSize = when { label == "SPACE" -> 9.sp; label.length > 1 -> 11.sp; else -> 15.sp },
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
        IconText(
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
