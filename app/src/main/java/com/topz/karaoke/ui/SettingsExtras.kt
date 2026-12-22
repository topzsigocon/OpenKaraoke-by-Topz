package com.topz.karaoke.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.topz.karaoke.data.BubbleSide
import com.topz.karaoke.data.BubbleSize
import com.topz.karaoke.data.HighlightColor
import com.topz.karaoke.data.LyricsCase
import com.topz.karaoke.data.LyricsSize
import com.topz.karaoke.data.PerformanceMode
import kotlin.math.roundToInt

/** (code ng charset, paliwanag). "AUTO" = UTF-8; kung hindi valid, Windows-1252. */
private val ENCODINGS = listOf(
    "AUTO" to "Auto (UTF-8; otherwise Windows-1252)",
    "UTF-8" to "UTF-8",
    "windows-1252" to "Windows-1252 (Western, Tagalog)",
    "windows-874" to "Thai (Windows-874)",
    "Shift_JIS" to "Japanese (Shift_JIS)",
    "GBK" to "Chinese, simplified (GBK)",
    "Big5" to "Chinese, traditional (Big5)",
    "EUC-KR" to "Korean (EUC-KR)",
    "windows-1251" to "Cyrillic (Windows-1251)"
)

/**
 * Mga dagdag na setting: itsura ng lyrics, performance, bubble, at encoding.
 * Ang lahat ng default ay ang kasalukuyang ayos ng app.
 */
@Composable
fun ExtraSettings(vm: KaraokeViewModel) {
    // ---------- Itsura ng lyrics ----------
    SectionTitle("Lyrics appearance (Karaoke Mode)")
    Hint("Defaults match the current look. Changes show in the preview above.")
    Spacer(Modifier.height(8.dp))

    ChoiceRow(
        title = "Text size",
        options = listOf(
            LyricsSize.SMALL to "Small",
            LyricsSize.MEDIUM to "Medium",
            LyricsSize.LARGE to "Large",
            LyricsSize.XLARGE to "XL"
        ),
        selected = vm.lyricsSize,
        onSelect = { vm.chooseLyricsSize(it) }
    )
    Spacer(Modifier.height(8.dp))

    ColorChoiceRow(vm.highlightColor) { vm.chooseHighlightColor(it) }
    Spacer(Modifier.height(8.dp))

    ChoiceRow(
        title = "Letter case",
        options = listOf(
            LyricsCase.ORIGINAL to "Original",
            LyricsCase.UPPERCASE to "ABC",
            LyricsCase.TITLE to "Abc"
        ),
        selected = vm.lyricsCase,
        onSelect = { vm.chooseLyricsCase(it) }
    )
    Hint("ABC: all capitals. Abc: normal (only the first letter of each word is capital).")
    Spacer(Modifier.height(8.dp))

    Spacer(Modifier.height(8.dp))

    // ---------- Tunog at performance ----------
    SectionTitle("Sound and performance")
    ChoiceRow(
        title = "Performance mode",
        options = listOf(
            PerformanceMode.HIGH to "High",
            PerformanceMode.MEDIUM to "Medium",
            PerformanceMode.ECONOMY to "Economy"
        ),
        selected = vm.performanceMode,
        onSelect = { vm.choosePerformanceMode(it) }
    )
    Hint(
        "High: up to 64 simultaneous notes. Medium: 40. Economy: 24. " +
            "Choose Economy if the sound stutters."
    )
    Spacer(Modifier.height(12.dp))

    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("Mute melody by default", color = KColors.Cream, fontWeight = FontWeight.Bold)
            Hint("For songs without saved settings. You can still change it per song.")
        }
        Switch(checked = vm.muteMelodyDefault, onCheckedChange = { vm.toggleMuteMelodyDefault() })
    }
    Spacer(Modifier.height(16.dp))

    // ---------- Floating bubble ----------
    SectionTitle("Floating bubble")
    ChoiceRow(
        title = "Size",
        options = listOf(
            BubbleSize.SMALL to "Small",
            BubbleSize.MEDIUM to "Medium",
            BubbleSize.LARGE to "Large"
        ),
        selected = vm.bubbleSize,
        onSelect = { vm.chooseBubbleSize(it) }
    )
    Spacer(Modifier.height(8.dp))

    Text("Opacity: ${vm.bubbleOpacityPercent}%", color = KColors.Cream, fontWeight = FontWeight.Bold)
    Slider(
        value = vm.bubbleOpacityPercent.toFloat(),
        onValueChange = { vm.changeBubbleOpacity(it.roundToInt()) },
        valueRange = 30f..100f,
        colors = sliderColors()
    )
    ChoiceRow(
        title = "Starting side",
        options = listOf(BubbleSide.RIGHT to "Right", BubbleSide.LEFT to "Left"),
        selected = vm.bubbleSide,
        onSelect = { vm.chooseBubbleSide(it) }
    )
    Hint("Drag the bubble to move it anywhere. Opacity applies to the closed bubble.")
    Spacer(Modifier.height(16.dp))

    // ---------- Encoding ng lyrics ----------
    SectionTitle("Lyrics encoding")
    Hint(
        "Choose another if lyrics look garbled (e.g. Thai, Japanese, Chinese or Korean songs). " +
            "Applies to the next song you open."
    )
    for ((code, label) in ENCODINGS) {
        SoundFontRow(
            name = label,
            selected = vm.lyricsEncoding == code,
            onClick = { vm.chooseLyricsEncoding(code) }
        )
    }
    Spacer(Modifier.height(20.dp))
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
private fun sliderColors() = SliderDefaults.colors(
    thumbColor = KColors.Gold,
    activeTrackColor = KColors.Gold,
    inactiveTrackColor = KColors.NavyLight
)

/** Mga button na may mismong kulay ng highlight; ang napili ay may puting gilid. */
@Composable
private fun ColorChoiceRow(selected: HighlightColor, onSelect: (HighlightColor) -> Unit) {
    Text("Highlight color", color = KColors.Cream, fontWeight = FontWeight.Bold)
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
                Text(color.label(), color = KColors.Navy, fontWeight = FontWeight.Bold)
            }
        }
    }
    Spacer(Modifier.height(4.dp))
}
