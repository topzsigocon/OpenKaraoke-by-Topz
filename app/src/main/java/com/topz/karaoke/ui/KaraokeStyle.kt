package com.topz.karaoke.ui

import com.topz.karaoke.data.LyricsStroke
import com.topz.karaoke.data.LyricsOutline
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.topz.karaoke.data.BubbleSide
import com.topz.karaoke.data.BubbleSize
import com.topz.karaoke.data.HighlightColor
import com.topz.karaoke.data.LyricsCase
import com.topz.karaoke.data.LyricsSize
import com.topz.karaoke.data.LyricsFont
import com.topz.karaoke.data.LyricsTextColor
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.topz.karaoke.R

/** Itsura ng lyrics sa Karaoke Mode. Ang mga default ay ang kasalukuyang itsura. */
data class KaraokeStyle(
    val sizeScale: Float = 1f,
    val highlight: Color = KColors.Gold,
    val caseMode: LyricsCase = LyricsCase.ORIGINAL,
    val outline: LyricsOutline = LyricsOutline.MEDIUM,
    val font: LyricsFont = LyricsFont.DEFAULT,
    val letterSpacingSp: Float = 0f,
    val lineSpacingDp: Int = 0,
    val currentTextColor: Color = Color.White,
    val upcomingTextColor: Color = Color(0xFFBFC7D5),
    val currentScale: Float = 1f,
    val upcomingScale: Float = 0.6f,
    val upcomingOpacity: Float = 0.75f,
    val shadowColor: Color = Color.Black,
    val smooth: Boolean = true,
    val glowEnabled: Boolean = false,
    val glowIntensity: Float = 16f,
    val strokeWidthDp: Float = 0f,
    val strokeColor: Color = Color.Black
)

fun LyricsStroke.widthDp(): Float = when (this) {
    LyricsStroke.OFF -> 0f
    LyricsStroke.THIN -> 2f
    LyricsStroke.MEDIUM -> 3.5f
    LyricsStroke.THICK -> 5f
}

fun LyricsSize.scale(): Float = when (this) {
    LyricsSize.SMALL -> 0.8f
    LyricsSize.MEDIUM -> 1f
    LyricsSize.LARGE -> 1.25f
    LyricsSize.XLARGE -> 1.5f
}

fun HighlightColor.toColor(): Color = when (this) {
    HighlightColor.GOLD -> KColors.Gold
    HighlightColor.CYAN -> Color(0xFF4DD8FF)
    HighlightColor.PINK -> Color(0xFFFF6EB4)
    HighlightColor.GREEN -> Color(0xFF7CFF6B)
}

fun HighlightColor.label(): String = when (this) {
    HighlightColor.GOLD -> "Ginto"
    HighlightColor.CYAN -> "Cyan"
    HighlightColor.PINK -> "Pink"
    HighlightColor.GREEN -> "Berde"
}

fun BubbleSize.dpSize(): Dp = when (this) {
    BubbleSize.SMALL -> 48.dp
    BubbleSize.MEDIUM -> 60.dp
    BubbleSize.LARGE -> 76.dp
}

fun BubbleSide.alignment(): Alignment = when (this) {
    BubbleSide.RIGHT -> Alignment.BottomEnd
    BubbleSide.LEFT -> Alignment.BottomStart
}

/** Anino/outline ng lyrics. MEDIUM = kasalukuyang itsura. */
fun LyricsOutline.shadow(color: Color = Color.Black): Shadow? = when (this) {
    LyricsOutline.NONE -> null
    LyricsOutline.THIN -> Shadow(color, Offset(1f, 1f), 3f)
    LyricsOutline.MEDIUM -> Shadow(color, Offset(2f, 2f), 6f)
    LyricsOutline.THICK -> Shadow(color, Offset(3f, 3f), 10f)
}

fun LyricsFont.toFontFamily(): FontFamily = when (this) {
    LyricsFont.DEFAULT -> FontFamily.Default
    // Sariling font ng app para hindi mapalitan ng system font ng phone.
    LyricsFont.SANS_SERIF -> FontFamily(Font(R.font.poppins_bold, FontWeight.Bold))
    LyricsFont.SERIF -> FontFamily(Font(R.font.crimson_bold, FontWeight.Bold))
    LyricsFont.CUSTOM -> CustomLyricsFont.family ?: FontFamily.Default
    LyricsFont.MONOSPACE -> FontFamily(Font(R.font.liberation_mono_bold, FontWeight.Bold))
}

fun LyricsTextColor.toLyricsColor(): Color = when (this) {
    LyricsTextColor.WHITE -> Color.White
    LyricsTextColor.WARM_WHITE -> Color(0xFFFFF1D6)
    LyricsTextColor.CYAN -> Color(0xFF4DD8FF)
    LyricsTextColor.PINK -> Color(0xFFFF6EB4)
    LyricsTextColor.GREEN -> Color(0xFF7CFF6B)
    LyricsTextColor.GOLD -> KColors.Gold
    LyricsTextColor.BLACK -> Color.Black
}
