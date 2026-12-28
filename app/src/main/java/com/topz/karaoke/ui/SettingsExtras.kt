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

/**
 * Mga dagdag na setting: itsura ng lyrics, performance, bubble, at encoding.
 * Ang lahat ng default ay ang kasalukuyang ayos ng app.
 */
@Composable
fun ExtraSettings(vm: KaraokeViewModel) {
    // ---------- Itsura ng lyrics ----------
    SectionTitle(uiText(vm.appLanguage, "Lyrics appearance (Karaoke Mode)", "Itsura ng lyrics (Karaoke Mode)"))
    Hint(uiText(vm.appLanguage, "Defaults keep the current appearance. Changes are shown in the preview above.", "Default ang current appearance. Makikita ang changes sa preview sa itaas."))
    Spacer(Modifier.height(8.dp))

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

    ColorChoiceRow(vm.appLanguage, vm.highlightColor) { vm.chooseHighlightColor(it) }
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

    Text(uiText(vm.appLanguage, "Video dim: ${vm.videoDimPercent}%", "Dilim ng video: ${vm.videoDimPercent}%"), color = KColors.Cream, fontWeight = FontWeight.Bold)
    Slider(
        value = vm.videoDimPercent.toFloat(),
        onValueChange = { vm.changeVideoDim(it.roundToInt()) },
        valueRange = 0f..80f,
        colors = sliderColors()
    )
    Spacer(Modifier.height(16.dp))

    // ---------- Tunog at performance ----------
    SectionTitle(uiText(vm.appLanguage, "Audio and performance", "Tunog at performance"))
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
            Text(uiText(vm.appLanguage, "Mute melody by default", "I-mute ang melody by default"), color = KColors.Cream, fontWeight = FontWeight.Bold)
            Hint(uiText(vm.appLanguage, "Applies to songs without saved settings. You can still change it per song.", "Para sa songs na walang saved settings. Puwede pa ring baguhin per song."))
        }
        Switch(checked = vm.muteMelodyDefault, onCheckedChange = { vm.toggleMuteMelodyDefault() })
    }
    Spacer(Modifier.height(16.dp))

    // ---------- Floating bubble ----------
    SectionTitle(uiText(vm.appLanguage, "Floating bubble", "Floating bubble"))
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

    Text(uiText(vm.appLanguage, "Opacity: ${vm.bubbleOpacityPercent}%", "Linaw: ${vm.bubbleOpacityPercent}%"), color = KColors.Cream, fontWeight = FontWeight.Bold)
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

    // ---------- Optional compact floating controller ----------
    SectionTitle(uiText(vm.appLanguage, "Compact floating controller", "Compact floating controller"))
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(
                uiText(vm.appLanguage, "Use side-by-side controller layout", "Gamitin ang magkatabing controller layout"),
                color = KColors.Cream,
                fontWeight = FontWeight.Bold
            )
            Hint(uiText(vm.appLanguage, "Adds Number, Search, and Controls tabs in a wider panel. Search includes its own on-screen QWERTY keyboard.", "Nagdadagdag ng Number, Search, at Controls tabs sa mas malapad na panel. May sariling QWERTY keyboard ang Search."))
        }
        Switch(checked = vm.compactControllerEnabled, onCheckedChange = { vm.toggleCompactController() })
    }
    Spacer(Modifier.height(8.dp))
    Text(
        uiText(vm.appLanguage, "Panel background opacity: ${vm.compactControllerOpacityPercent}%", "Opacity ng background ng panel: ${vm.compactControllerOpacityPercent}%"),
        color = KColors.Cream,
        fontWeight = FontWeight.Bold
    )
    Slider(
        value = vm.compactControllerOpacityPercent.toFloat(),
        onValueChange = { vm.changeCompactControllerOpacity(it.roundToInt()) },
        valueRange = 30f..100f,
        colors = sliderColors()
    )
    Hint(uiText(vm.appLanguage, "This affects only the expanded compact panel. Drag its header to move it and pull the bottom-right corner to resize it; the size is saved automatically.", "Ang maaapektuhan lang nito ay background ng expanded compact panel. I-drag ang header para ilipat at hilahin ang kanang-ibabang sulok para baguhin ang laki; awtomatikong sine-save ang sukat."))
    Spacer(Modifier.height(16.dp))

    // ---------- Encoding ng lyrics ----------
    SectionTitle(uiText(vm.appLanguage, "Lyrics encoding", "Encoding ng lyrics"))
    Hint(
        uiText(vm.appLanguage, "Choose another encoding if lyric characters look incorrect (for example, Thai, Japanese, Chinese, or Korean songs). Applies to the next song you open.", "Pumili ng ibang encoding kung garbled ang lyrics (hal. Thai, Japanese, Chinese, Korean). Sa next song na bubuksan ito mag-a-apply.")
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
private fun ColorChoiceRow(language: String, selected: HighlightColor, onSelect: (HighlightColor) -> Unit) {
    Text(uiText(language, "Highlight color", "Kulay ng highlight"), color = KColors.Cream, fontWeight = FontWeight.Bold)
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
                Text(colorName, color = KColors.Navy, fontWeight = FontWeight.Bold)
            }
        }
    }
    Spacer(Modifier.height(4.dp))
}
