package com.topz.karaoke.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified

private const val STAR = "M12 3L14.7 8.8L21 9.6L16.4 14L17.6 20.3L12 17.2L6.4 20.3L7.6 14L3 9.6L9.3 8.8Z"
private const val CIRCLE = "M12 4C16.4 4 20 7.6 20 12C20 16.4 16.4 20 12 20C7.6 20 4 16.4 4 12C4 7.6 7.6 4 12 4Z"
private const val MIC = "M12 3C10.3 3 9 4.3 9 6V11C9 12.7 10.3 14 12 14C13.7 14 15 12.7 15 11V6C15 4.3 13.7 3 12 3Z M6 11C6 14.5 8.5 17 12 17C15.5 17 18 14.5 18 11 M12 17V21 M9 21H15"

/** Simbolong nasa teksto -> line icon at pangalan nito (para sa screen reader). */
private val GLYPHS = mapOf(
    "🎵" to (lineIcon("M9 18V5L19 3V16 M9 18A3 2.5 0 1 1 3 18A3 2.5 0 1 1 9 18 M19 16A3 2.5 0 1 1 13 16A3 2.5 0 1 1 19 16") to "Library"),
    "📋" to (lineIcon("M9 6H20 M9 12H20 M9 18H20 M4 6H4.01 M4 12H4.01 M4 18H4.01") to "Queue"),
    "⚙️" to (SettingsCategoryIcons[0] to "Settings"),
    "🎤" to (lineIcon(MIC) to "Microphone"),
    "🎙" to (lineIcon(MIC) to "Microphone"),
    "📺" to (SettingsCategoryIcons[2] to "Karaoke"),
    "▶" to (lineIcon("M7 4L20 12L7 20Z") to "Play"),
    "⏸" to (lineIcon("M8 5V19 M16 5V19") to "Pause"),
    "⏹" to (lineIcon("M6 6H18V18H6Z") to "Stop"),
    "⏭" to (lineIcon("M5 5L15 12L5 19Z M19 5V19") to "Next"),
    "🔀" to (lineIcon("M3 7H7L15 17H20 M3 17H7L15 7H20 M17 4L20 7L17 10 M17 14L20 17L17 20") to "Shuffle"),
    "▲" to (lineIcon("M6 15L12 9L18 15") to "Up"),
    "▼" to (lineIcon("M6 9L12 15L18 9") to "Down"),
    "✕" to (lineIcon("M6 6L18 18 M18 6L6 18") to "Close"),
    "☰" to (lineIcon("M4 7H20 M4 12H20 M4 17H20") to "Menu"),
    "⌫" to (lineIcon("M8 5H21V19H8L2 12Z M11 9L17 15 M17 9L11 15") to "Backspace"),
    "↵" to (lineIcon("M19 5V13H5 M9 9L5 13L9 17") to "Enter"),
    "◢" to (lineIcon("M20 8L8 20 M20 14L14 20") to "Resize"),
    "★" to (lineIcon(STAR, filled = true) to "Favorite"),
    "☆" to (lineIcon(STAR) to "Not favorite"),
    "🕘" to (lineIcon("$CIRCLE M12 8V12L15 14") to "Recent"),
    "📱" to (lineIcon("M7 3H17V21H7Z M11 18H13") to "Phone"),
    "💾" to (lineIcon("M6 3H18V21H6Z M9 3V7 M12 3V7 M15 3V7") to "SD card"),
    "📁" to (SettingsCategoryIcons[1] to "Folder"),
    "⬆" to (lineIcon("M12 20V5 M6 11L12 5L18 11") to "Up"),
    "🔇" to (lineIcon("M4 9H8L13 5V19L8 15H4Z M17 9L22 15 M22 9L17 15") to "Muted"),
    "◉" to (lineIcon("$CIRCLE M12 10A2 2 0 1 1 11.9 10Z") to "Selected"),
    "○" to (lineIcon(CIRCLE) to "Not selected"),
    "←" to (lineIcon("M19 12H5 M11 6L5 12L11 18") to "Back"),
    "‹" to (lineIcon("M15 6L9 12L15 18") to "Back")
)

/** Gaya ng Text, pero ang simbolo sa unahan o dulo ay iginuguhit bilang line icon. */
@Composable
fun IconText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontWeight: FontWeight? = null,
    style: TextStyle = LocalTextStyle.current,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    textAlign: TextAlign? = null,
    fontFamily: FontFamily? = null
) {
    val trimmed = text.trim()
    val lead = GLYPHS.keys.firstOrNull { trimmed.startsWith(it) }
    val trail = GLYPHS.keys.firstOrNull { trimmed != lead && trimmed.endsWith(it) }
    val label = trimmed.removePrefix(lead ?: "").removeSuffix(trail ?: "").trim()
    val tint = color.takeOrElse { LocalContentColor.current }
    val size = if (fontSize.isSpecified) (fontSize.value * 1.1f).dp else 20.dp

    @Composable
    fun glyph(key: String) {
        val (icon, name) = GLYPHS.getValue(key)
        Icon(icon, contentDescription = if (label.isEmpty()) name else null, tint = tint, modifier = Modifier.size(size))
    }

    if (lead == null && trail == null) {
        Text(text, modifier, color = color, fontSize = fontSize, fontWeight = fontWeight, style = style, maxLines = maxLines, overflow = overflow, textAlign = textAlign, fontFamily = fontFamily)
        return
    }
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        if (lead != null) glyph(lead)
        if (label.isNotEmpty()) {
            Text(label, Modifier.weight(1f, fill = false), color = color, fontSize = fontSize, fontWeight = fontWeight, style = style, maxLines = maxLines, overflow = overflow, textAlign = textAlign, fontFamily = fontFamily)
        }
        if (trail != null) glyph(trail)
    }
}
