package com.topz.karaoke.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.topz.karaoke.audio.PlayerStatus
import com.topz.karaoke.data.KaraokeLayout
import com.topz.karaoke.data.LyricsAlignment
import com.topz.karaoke.data.LyricsPosition
import com.topz.karaoke.data.Song
import com.topz.karaoke.midi.LyricLine
import com.topz.karaoke.midi.Lyrics

/**
 * Karaoke Mode: full-screen na display na parang tunay na karaoke machine.
 * Background video, buong linya ng lyrics (naka-highlight ang kasalukuyang salita), susunod na linya
 * sa ibaba, at ang QUEUE indicator. Ang floating bubble ay nasa ibabaw nito (mula sa KaraokeRoot).
 */
@Composable
fun KaraokeScreen(vm: KaraokeViewModel) {
    val player = vm.player
    val song = player.song
    val lyrics = player.lyrics
    val position = (player.positionMs - vm.lyricsOffsetMs).coerceAtLeast(0L)
    var showQueue by remember { mutableStateOf(false) }

    val showVideo = vm.videoActive && vm.videoFiles.isNotEmpty() && song != null &&
        player.status != PlayerStatus.ERROR

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(KColors.Navy, KColors.NavyLight)))
    ) {
        if (showVideo) {
            VideoBackground(vm.videoFiles, Modifier.fillMaxSize())
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = vm.videoDimPercent / 100f)))
        }

        Box(
            Modifier.fillMaxSize().padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            if (song == null) {
                CenterMessage("🎤 OpenKaraoke", uiText(vm.appLanguage, "Tap the bubble (123) and enter the song number.", "I-tap ang bubble (123) at ilagay ang numero ng kanta."))
            } else if (player.status == PlayerStatus.ERROR) {
                CenterMessage(uiText(vm.appLanguage, "Playback error", "May error sa playback"), player.errorMessage ?: "")
            } else if (player.introActive) {
                IntroCard(song)
            } else if (lyrics == null) {
                CenterMessage(song.title, uiText(vm.appLanguage, "Loading...", "Nilo-load..."))
            } else if (lyrics.lines.isEmpty()) {
                CenterMessage(song.title, uiText(vm.appLanguage, "No lyrics available for this song.", "Walang lyrics ang kantang ito."))
            } else {
                // Position: Center (default) o Bottom
                val atBottom = vm.lyricsPosition == LyricsPosition.BOTTOM
                // Sabay na itinataas o ibinababa ang mga linya ng lyrics.
                val shift = vm.lyricsVerticalOffset
                Box(
                    Modifier.fillMaxSize()
                        .padding(bottom = if (atBottom) (64 - shift).coerceAtLeast(0).dp else 0.dp)
                        .offset(y = if (atBottom) 0.dp else shift.dp),
                    contentAlignment = if (atBottom) Alignment.BottomCenter else Alignment.Center
                ) {
                    KaraokeLyrics(lyrics, position, vm.karaokeLayout, vm.lyricsAlignment, style = vm.karaokeStyle)
                }
            }
        }

        // Countdown bago magsimula ang kanta: hiwalay na layer sa ibaba, kaya hindi nito naaapektuhan ang title card.
        if (vm.countdownDots && player.introActive && song != null) {
            Box(
                Modifier.fillMaxSize().padding(bottom = 96.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                CountdownDots(player.introRemainingMs, vm.karaokeStyle.highlight)
            }
        }

        Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OverlayChip("☰ UI", gold = false) { vm.exitKaraokeMode() }
            // Maliit na pamagat ng kasalukuyang kanta (nakatago habang ipinapakita ang malaking pamagat sa intro)
            Box(Modifier.weight(1f).padding(horizontal = 8.dp), contentAlignment = Alignment.Center) {
                if (song != null && !player.introActive && vm.showTopTitle) {
                    Text(
                        topTitleText(song, vm.topTitleNumber),
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            shadow = Shadow(Color.Black, Offset(1f, 1f), 4f)
                        )
                    )
                }
            }
            if (vm.showQueueIndicator) {
                OverlayChip("QUEUE: %02d".format(vm.queue.size), gold = true) { showQueue = true }
            }
        }
    }

    if (showQueue) QueuePeekDialog(vm) { showQueue = false }
}

@Composable
internal fun KaraokeLyrics(
    lyrics: Lyrics,
    position: Long,
    layout: KaraokeLayout,
    alignment: LyricsAlignment,
    fontScale: Float = 1f,
    style: KaraokeStyle = KaraokeStyle()
) {
    val current = lyrics.lineIndexAt(position)
    val opposing = alignment == LyricsAlignment.OPPOSING
    val firstAlign = if (opposing) TextAlign.Start else TextAlign.Center
    val secondAlign = if (opposing) TextAlign.End else TextAlign.Center

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        if (layout == KaraokeLayout.TWO_LINE) {
            // Dalawang linya ang nakikita; nagpapalitan ang itaas at ibaba habang tumutugtog.
            val plan = KaraokeLines.twoLine(current, lyrics.lines.size)
            // Relatibo sa default (60%), kaya magkasinlaki ang dalawang linya hangga't hindi ginagalaw.
            val otherScale = style.upcomingScale / 0.6f
            plan.topIndex?.let { i ->
                KaraokeLine(lyrics.lines[i], position, if (i == current) style.currentScale else otherScale, highlight = i == current, align = firstAlign, fontScale = fontScale, style = style)
            }
            Spacer(Modifier.height(((20 + style.lineSpacingDp) * fontScale).dp))
            plan.bottomIndex?.let { i ->
                KaraokeLine(lyrics.lines[i], position, if (i == current) style.currentScale else otherScale, highlight = i == current, align = secondAlign, fontScale = fontScale, style = style)
            }
        } else {
            // Default: kasalukuyang linya, at ang susunod na mas maliit sa ibaba.
            // Bago magsimula, ipinapakita na ang unang linya para makapaghanda ang kumakanta.
            val index = maxOf(current, 0)
            KaraokeLine(lyrics.lines[index], position, style.currentScale, highlight = current >= 0, align = firstAlign, fontScale = fontScale, style = style)
            Spacer(Modifier.height(((28 + style.lineSpacingDp) * fontScale).dp))
            lyrics.lines.getOrNull(index + 1)?.let {
                KaraokeLine(it, position, style.upcomingScale, highlight = false, align = secondAlign, fontScale = fontScale, style = style)
            }
        }
    }
}

/** Buong linya na laging nakikita. Ang mga salitang nakanta na ay ginto; ang iba ay puti. */
@Composable
private fun KaraokeLine(
    line: LyricLine,
    position: Long,
    scale: Float,
    highlight: Boolean,
    align: TextAlign = TextAlign.Center,
    fontScale: Float = 1f,
    style: KaraokeStyle = KaraokeStyle()
) {
    val chars = line.text.length
    val baseSize = when {
        chars <= 24 -> 40f
        chars <= 40 -> 32f
        else -> 26f
    }
    var wordStart = true
    // Kapag kapareho ng highlight ang kulay ng hindi pa nakakanta, hindi makikita ang pag-usad
    // bawat salita (buong linya ang magmumukhang naka-highlight), kaya puti ang gagamitin.
    val unsung = if (style.currentTextColor == style.highlight) Color.White else style.currentTextColor
    val waiting = if (style.upcomingTextColor == style.highlight) Color.White else style.upcomingTextColor
    val text = buildAnnotatedString {
        for (w in line.words) {
            val color = when {
                !highlight -> waiting.copy(alpha = style.upcomingOpacity)
                position >= w.timeMs -> style.highlight
                else -> unsung
            }
            val shown = LyricText.format(w.text, style.caseMode, wordStart)
            wordStart = w.text.isEmpty() || w.text.last().isWhitespace()
            withStyle(SpanStyle(color = color)) { append(shown) }
        }
    }
    Text(
        text = text,
        style = TextStyle(
            fontSize = (baseSize * scale * fontScale * style.sizeScale).sp,
            fontWeight = FontWeight.Bold,
            fontFamily = style.font.toFontFamily(),
            letterSpacing = style.letterSpacingSp.sp,
            textAlign = align,
            shadow = style.outline.shadow(style.shadowColor)
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun CenterMessage(title: String, subtitle: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconText(
            title,
            color = Color.White,
            fontSize = 34.sp,
            style = TextStyle(
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                shadow = Shadow(Color.Black, Offset(2f, 2f), 6f)
            )
        )
        if (subtitle.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(subtitle, color = KColors.CreamDim, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun OverlayChip(text: String, gold: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.Black.copy(alpha = 0.45f))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        IconText(
            text,
            color = if (gold) KColors.Gold else KColors.Cream,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
    }
}

/** Listahan ng susunod na kanta; puwedeng ilipat sa itaas o alisin. */
@Composable
private fun QueuePeekDialog(vm: KaraokeViewModel, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = KColors.NavySurface,
            border = BorderStroke(1.dp, KColors.GoldDim)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text(
                    uiText(vm.appLanguage, "Up next (${vm.queue.size})", "Susunod na kanta (${vm.queue.size})"),
                    color = KColors.Gold,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
                if (vm.queue.isEmpty()) {
                    Text(uiText(vm.appLanguage, "The queue is empty.", "Walang nakapila."), color = KColors.CreamDim, modifier = Modifier.padding(vertical = 12.dp))
                }
                LazyColumn(Modifier.fillMaxWidth().heightIn(max = 320.dp)) {
                    itemsIndexed(vm.queue) { index, song ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text("${index + 1}.", color = KColors.Gold, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(8.dp))
                            Column(Modifier.weight(1f)) {
                                Text(song.title, color = KColors.Cream, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                val sub = listOfNotNull(song.number?.let { SongNumberFormat.format(it) }, song.artist)
                                    .joinToString(" • ")
                                if (sub.isNotEmpty()) {
                                    Text(sub, color = KColors.CreamDim, style = MaterialTheme.typography.bodySmall, maxLines = 1)
                                }
                            }
                            if (index > 0) {
                                TextButton(onClick = { vm.moveToTop(index) }) { IconText("▲") }
                            }
                            TextButton(onClick = { vm.removeFromQueue(index) }) { IconText("✕") }
                        }
                    }
                }
                TextButton(onClick = onDismiss) { Text(uiText(vm.appLanguage, "Close", "Isara")) }
            }
        }
    }
}

/** Ipinapakita habang naghihintay bago magsimula ang kanta: pamagat (pinakamalaki), artist, tapos numero. */
@Composable
private fun IntroCard(song: Song) {
    val shadow = Shadow(Color.Black, Offset(2f, 2f), 6f)
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            song.title,
            color = Color.White,
            style = TextStyle(fontSize = 46.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, shadow = shadow)
        )
        if (song.artist != null) {
            Spacer(Modifier.height(12.dp))
            Text(
                song.artist,
                color = KColors.Cream,
                style = TextStyle(fontSize = 28.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center, shadow = shadow)
            )
        }
        if (song.number != null) {
            Spacer(Modifier.height(8.dp))
            Text(
                "No. " + SongNumberFormat.formatOrEmpty(song.number),
                color = KColors.CreamDim,
                style = TextStyle(fontSize = 20.sp, textAlign = TextAlign.Center, shadow = shadow)
            )
        }
    }
}

private fun topTitleText(song: Song, withNumber: Boolean): String =
    if (withNumber && song.number != null) SongNumberFormat.format(song.number) + " · " + song.title else song.title

/** ● ● ● na nababawasan bawat segundo habang naghihintay bago magsimula ang kanta. */
@Composable
private fun CountdownDots(remainingMs: Long, color: Color) {
    val seconds = ((remainingMs + 999L) / 1000L).toInt().coerceIn(0, 8)
    Box(Modifier.height(40.dp), contentAlignment = Alignment.Center) {
        if (seconds > 0) {
            Text(
                "● ".repeat(seconds).trim(),
                color = color,
                style = TextStyle(
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    shadow = Shadow(Color.Black, Offset(2f, 2f), 6f)
                )
            )
        }
    }
}
