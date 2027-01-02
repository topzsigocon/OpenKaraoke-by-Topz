package com.topz.karaoke.ui

import com.topz.karaoke.data.RepeatMode
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeJoin
import com.topz.karaoke.midi.mergeShortLines
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.draw.drawWithContent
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
    val merge = vm.mergeShortLines
    val lyrics = remember(player.lyrics, merge) {
        if (merge) player.lyrics?.mergeShortLines() else player.lyrics
    }
    val position = (player.positionMs - vm.lyricsOffsetMs).coerceAtLeast(0L)
    var showQueue by remember { mutableStateOf(false) }

    // Tuloy ang video habang nakalabas ang score.
    val showVideo = vm.videoActive && vm.videoFiles.isNotEmpty() && (song != null || vm.scoreResult != null) &&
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
                if (vm.scoreResult == null) {
                    CenterMessage("🎤 OpenKaraoke", uiText(vm.appLanguage, "Tap the bubble (123) and enter the song number.", "I-tap ang bubble (123) at ilagay ang numero ng kanta."))
                }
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

    // "Susunod" sa huling 15 segundo ng kanta.
    // Isa pang layer sa loob ng parehong screen.
    val upNext = vm.queue.firstOrNull()
    val remaining = player.durationMs - player.positionMs
    if (upNext != null && song != null && vm.repeatMode != RepeatMode.ONE &&
        player.status == PlayerStatus.PLAYING && player.durationMs > 0L && remaining <= 15_000L
    ) {
        Box(Modifier.fillMaxSize().statusBarsPadding().padding(top = 64.dp), contentAlignment = Alignment.TopCenter) {
            Text(
                uiText(vm.appLanguage, "Up next: ${upNext.title}", "Susunod: ${upNext.title}"),
                color = KColors.Gold,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            )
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
    fun lineEnd(i: Int): Long? = lyrics.lines.getOrNull(i + 1)?.startMs
    // 0..1: gaano na kalapit ang turn ng susunod na linya (huling 1.5 segundo).
    fun approach(i: Int): Float =
        if (!style.smooth || i != current + 1) 0f
        else (1f - (lyrics.lines[i].startMs - position) / 1500f).coerceIn(0f, 1f)

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        if (layout == KaraokeLayout.TWO_LINE) {
            // Dalawang linya ang nakikita; nagpapalitan ang itaas at ibaba habang tumutugtog.
            val plan = KaraokeLines.twoLine(current, lyrics.lines.size)
            // Relatibo sa default (60%), kaya magkasinlaki ang dalawang linya hangga't hindi ginagalaw.
            val otherScale = style.upcomingScale / 0.6f
            plan.topIndex?.let { i ->
                KaraokeLine(lyrics.lines[i], position, if (i == current) style.currentScale else otherScale, highlight = i == current, endMs = lineEnd(i), approach = approach(i), grow = style.currentScale / otherScale, align = firstAlign, fontScale = fontScale, style = style)
            }
            Spacer(Modifier.height(((20 + style.lineSpacingDp) * fontScale).dp))
            plan.bottomIndex?.let { i ->
                KaraokeLine(lyrics.lines[i], position, if (i == current) style.currentScale else otherScale, highlight = i == current, endMs = lineEnd(i), approach = approach(i), grow = style.currentScale / otherScale, align = secondAlign, fontScale = fontScale, style = style)
            }
        } else {
            // Default: kasalukuyang linya, at ang susunod na mas maliit sa ibaba.
            // Bago magsimula, ipinapakita na ang unang linya para makapaghanda ang kumakanta.
            val index = maxOf(current, 0)
            KaraokeLine(lyrics.lines[index], position, style.currentScale, highlight = current >= 0, endMs = lineEnd(index), approach = approach(index), grow = style.currentScale / style.upcomingScale, align = firstAlign, fontScale = fontScale, style = style)
            Spacer(Modifier.height(((28 + style.lineSpacingDp) * fontScale).dp))
            lyrics.lines.getOrNull(index + 1)?.let {
                KaraokeLine(it, position, style.upcomingScale, highlight = false, approach = approach(index + 1), grow = style.currentScale / style.upcomingScale, align = secondAlign, fontScale = fontScale, style = style)
            }
        }
    }
}

/**
 * Buong linya na laging nakikita. Kapag naka-on ang smooth effects, napupuno ang bawat salita
 * mula kaliwa pakanan, at dahan-dahang lumilinaw at lumalaki ang susunod na linya.
 */
@Composable
private fun KaraokeLine(
    line: LyricLine,
    position: Long,
    scale: Float,
    highlight: Boolean,
    align: TextAlign = TextAlign.Center,
    fontScale: Float = 1f,
    style: KaraokeStyle = KaraokeStyle(),
    endMs: Long? = null,
    approach: Float = 0f,
    grow: Float = 1f
) {
    val chars = line.text.length
    val baseSize = when {
        chars <= 24 -> 40f
        chars <= 40 -> 32f
        else -> 26f
    }
    var wordStart = true
    // Kapag kapareho ng highlight ang kulay ng hindi pa nakakanta, puti ang gagamitin.
    // Ihambing ang RGB lang. Kung puti mismo ang highlight, abo ang pamalit para kita pa rin ang pag-usad.
    fun visible(c: Color): Color =
        if (c.copy(alpha = 1f) != style.highlight.copy(alpha = 1f)) c
        else if (style.highlight.copy(alpha = 1f) == Color.White) Color(0xFF9E9E9E)
        else Color.White
    val unsung = visible(style.currentTextColor)
    val waiting = visible(style.upcomingTextColor)
    val waitingAlpha = style.upcomingOpacity + (1f - style.upcomingOpacity) * approach
    val glow = if (style.shadowColor == Color.Black) style.highlight else style.shadowColor
    // Bilang ng karakter na napuno na (may bahagi para sa salitang kinakanta).
    var filled = 0f
    // Saklaw ng salitang kinakanta ngayon (para sa extra glow).
    var activeStart = 0
    var activeEnd = 0
    val text = buildAnnotatedString {
        line.words.forEachIndexed { i, w ->
            val shown = LyricText.format(w.text, style.caseMode, wordStart)
            wordStart = w.text.isEmpty() || w.text.last().isWhitespace()
            // Tantiya ng haba ng salita: hanggang sa susunod na salita, hindi lalampas sa 3 segundo.
            val end = minOf(line.words.getOrNull(i + 1)?.timeMs ?: endMs ?: (w.timeMs + 1000L), w.timeMs + 3000L)
            val progress = when {
                !highlight || position < w.timeMs -> 0f
                end <= w.timeMs -> 1f
                else -> ((position - w.timeMs).toFloat() / (end - w.timeMs)).coerceIn(0f, 1f)
            }
            if (highlight && position >= w.timeMs && position < end) {
                activeStart = length
                activeEnd = length + shown.trimEnd().length
            }
            if (progress > 0f) filled = length + shown.trimEnd().length * progress
            val singing = style.smooth && progress > 0f && progress < 1f
            val color = when {
                !highlight -> waiting.copy(alpha = waiting.alpha * waitingAlpha)
                !style.smooth && position >= w.timeMs -> style.highlight
                else -> unsung
            }
            withStyle(SpanStyle(color = color, shadow = if (singing) Shadow(glow, Offset.Zero, 28f) else null)) {
                append(shown)
            }
        }
    }
    val textStyle = TextStyle(
        fontSize = (baseSize * scale * fontScale * style.sizeScale).sp,
        fontWeight = FontWeight.Bold,
        fontFamily = style.font.toFontFamily(),
        letterSpacing = style.letterSpacingSp.sp,
        textAlign = align,
        shadow = style.outline.shadow(style.shadowColor)
    )
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
    Box(
        Modifier.fillMaxWidth().graphicsLayer {
            val l = layout
            if (approach > 0f && l != null && l.lineCount > 0) {
                val widest = (0 until l.lineCount).maxOf { l.getLineRight(it) - l.getLineLeft(it) }
                // Huwag lalampas sa lapad ng screen, at hanggang 35% lang ang paglaki.
                val max = minOf(grow, 1.35f, size.width / widest.coerceAtLeast(1f)).coerceAtLeast(1f)
                val s = 1f + (max - 1f) * approach
                scaleX = s
                scaleY = s
                transformOrigin = TransformOrigin(
                    when (align) { TextAlign.Start -> 0f; TextAlign.End -> 1f; else -> 0.5f }, 0f
                )
            }
        }
    ) {
        if (style.glowEnabled && style.glowIntensity > 0f && activeEnd > activeStart) {
            // Nasa likod ng lyrics: ang salitang kinakanta lang ang nakikita. Mas mataas = mas malapad at mas makapal.
            val strength = style.glowIntensity / 48f
            val halo = buildAnnotatedString {
                append(text.text)
                addStyle(SpanStyle(color = Color.Transparent), 0, text.text.length)
                addStyle(SpanStyle(color = glow, shadow = Shadow(glow, Offset.Zero, 12f + 24f * strength)), activeStart, activeEnd)
            }
            repeat(1 + (strength * 3f).toInt()) {
                Text(
                    text = halo,
                    style = textStyle.copy(shadow = null),
                    modifier = Modifier.fillMaxWidth().clearAndSetSemantics { }
                )
            }
        }
        val outlined = style.strokeWidthDp > 0f
        if (outlined) {
            // Nasa likod ng letra ang guhit, kaya ang labas na kalahati lang ang kita. Dito na rin ang anino.
            val widthPx = with(LocalDensity.current) { (style.strokeWidthDp * fontScale).dp.toPx() }
            val fade = if (highlight) 1f else waitingAlpha
            Text(
                text = text.text,
                style = textStyle.copy(
                    color = style.strokeColor.copy(alpha = style.strokeColor.alpha * fade),
                    drawStyle = Stroke(width = widthPx, join = StrokeJoin.Round)
                ),
                modifier = Modifier.fillMaxWidth().clearAndSetSemantics { }
            )
        }
        Text(
            text = text,
            style = if (outlined) textStyle.copy(shadow = null) else textStyle,
            modifier = Modifier.fillMaxWidth(),
            onTextLayout = { layout = it }
        )
        if (style.smooth && filled > 0f) {
            // Kopya sa kulay ng highlight, ipinapakita lang hanggang sa napuno na.
            Text(
                text = text.text,
                style = textStyle.copy(color = style.highlight, shadow = null),
                modifier = Modifier
                    .fillMaxWidth()
                    .clearAndSetSemantics { }
                    .drawWithContent {
                        val l = layout ?: return@drawWithContent
                        val length = l.layoutInput.text.length
                        val full = filled.toInt().coerceIn(0, length)
                        val path = if (full > 0) l.getPathForRange(0, full) else Path()
                        val part = filled - full
                        if (part > 0f && full < length) {
                            val box = l.getBoundingBox(full)
                            path.addRect(Rect(box.left, box.top, box.left + box.width * part, box.bottom))
                        }
                        clipPath(path) { this@drawWithContent.drawContent() }
                    }
            )
        }
    }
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
