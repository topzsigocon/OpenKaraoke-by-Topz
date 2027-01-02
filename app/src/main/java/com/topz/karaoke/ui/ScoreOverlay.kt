package com.topz.karaoke.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.platform.LocalContext
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.sin

/** Pang-aliw na score pagkatapos ng kanta. Random ito; hindi sinusukat ang boses. */
data class ScoreResult(val title: String, val score: Int)

@Composable
fun ScoreOverlay(vm: KaraokeViewModel) {
    val result = vm.scoreResult ?: return
    BackHandler { vm.dismissScore() }
    var target by remember(result) { mutableStateOf(0) }
    val shown by animateIntAsState(target, tween(1500), label = "score")
    LaunchedEffect(result) { target = result.score }
    val context = LocalContext.current
    DisposableEffect(result) {
        // Sariling tunog kung may na-import; kung wala o pumalya, ang built-in na fanfare.
        val custom = ScoreSound.play(context)
        val track = if (custom == null) runCatching { playFanfare() }.getOrNull() else null
        onDispose {
            runCatching { custom?.release() }
            runCatching { track?.release() }
        }
    }
    // Nababasa kahit nasa ibabaw ng gumagalaw na video.
    val textShadow = TextStyle(shadow = Shadow(Color.Black, Offset(2f, 3f), 14f))

    Column(
        Modifier
            .fillMaxSize()
            // Sa Karaoke Mode, manipis na tabing lang para tuloy ang kita sa video.
            .background(if (vm.karaokeMode) Color.Black.copy(alpha = 0.35f) else KColors.Navy.copy(alpha = 0.94f))
            // Sinasalo ang lahat ng pindot; i-tap para magpatuloy agad.
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { vm.dismissScore() }
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(result.title, color = KColors.Cream, fontSize = 20.sp, style = textShadow, textAlign = TextAlign.Center, maxLines = 2)
        Text("$shown", color = KColors.Gold, fontSize = 120.sp, fontWeight = FontWeight.Black, style = textShadow)
        val comment = when {
            result.score >= 95 -> uiText(vm.appLanguage, "Superstar!", "Pang-concert!")
            result.score >= 88 -> uiText(vm.appLanguage, "Excellent!", "Ang galing!")
            result.score >= 80 -> uiText(vm.appLanguage, "Great job!", "Mahusay!")
            else -> uiText(vm.appLanguage, "Nice try!", "Kaya pa 'yan!")
        }
        Text(comment, color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold, style = textShadow)
        Text(
            uiText(vm.appLanguage, "Tap to continue", "I-tap para magpatuloy"),
            color = KColors.Cream,
            style = textShadow,
            modifier = Modifier.padding(top = 24.dp)
        )
    }
}

/** Maikling "ta-ra-ra-raaa" na ginagawa sa code, kaya walang kailangang sound file. */
private fun playFanfare(): AudioTrack {
    val rate = 22050
    val notes = listOf(523.25 to 0.14, 659.25 to 0.14, 783.99 to 0.14, 1046.5 to 0.7)
    val samples = ShortArray(notes.sumOf { (it.second * rate).toInt() })
    var at = 0
    for ((frequency, seconds) in notes) {
        val count = (seconds * rate).toInt()
        for (i in 0 until count) {
            // Mabilis na pasok at dahan-dahang paghina para walang "click".
            val envelope = minOf(1.0, i / 200.0) * (1.0 - i.toDouble() / count)
            val wave = sin(2 * PI * frequency * i / rate) + 0.3 * sin(4 * PI * frequency * i / rate)
            samples[at++] = (wave * envelope * 9000).toInt().toShort()
        }
    }
    val track = AudioTrack.Builder()
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()
        )
        .setAudioFormat(
            AudioFormat.Builder()
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setSampleRate(rate)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build()
        )
        .setTransferMode(AudioTrack.MODE_STATIC)
        .setBufferSizeInBytes(samples.size * 2)
        .build()
    track.write(samples, 0, samples.size)
    track.play()
    return track
}
