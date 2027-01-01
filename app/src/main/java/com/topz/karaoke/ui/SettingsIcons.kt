package com.topz.karaoke.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/** Minimal na line icon (24x24). Ang kulay ay galing sa tint ng Icon. */
internal fun lineIcon(path: String, filled: Boolean = false): ImageVector =
    ImageVector.Builder(defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
        .addPath(
            pathData = addPathNodes(path),
            fill = if (filled) SolidColor(Color.Black) else null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.8f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()

/** Kasunod ng ayos ng mga kategorya sa Settings. */
internal val SettingsCategoryIcons: List<ImageVector> = listOf(
    // General: mga slider
    lineIcon("M4 7H14 M18 7H20 M16 5V9 M4 17H6 M10 17H20 M8 15V19"),
    // Library & Storage: folder
    lineIcon("M3 6H9L11 8H21V19H3Z"),
    // Karaoke Display: screen
    lineIcon("M3 5H21V17H3Z M8 21H16 M12 17V21"),
    // Lyrics Appearance: letrang T
    lineIcon("M5 7V5H19V7 M12 5V19 M9 19H15"),
    // Audio: speaker
    lineIcon("M4 9H8L13 5V19L8 15H4Z M16.5 9C18 10.5 18 13.5 16.5 15 M19 6.5C22 9.5 22 14.5 19 17.5"),
    // Playback: play at listahan
    lineIcon("M4 5L11 9L4 13Z M14 7H20 M14 12H20 M4 18H20"),
    // Floating Controller & Bubble: bilog na may keypad
    lineIcon("M12 3C17 3 21 7 21 12C21 17 17 21 12 21C7 21 3 17 3 12C3 7 7 3 12 3Z M9 10H9.01 M12 10H12.01 M15 10H15.01 M9 14H9.01 M12 14H12.01 M15 14H15.01")
)
