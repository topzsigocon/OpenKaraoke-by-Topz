package com.topz.karaoke.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.sp
import com.topz.karaoke.R

private val Backdrop = Color(0xFF011650)

/** Welcome screen: larawang pumupuno sa screen, at totoong START button sa ibabaw. */
@Composable
fun StartScreen(onStart: () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize().background(Backdrop).clipToBounds()) {
        // Ang larawan ay 941x2200; ang orihinal na disenyo ay mula y=260 hanggang 1931.
        val portrait = maxHeight > maxWidth
        // Isang unit = isang pixel ng larawan. Portrait: punuin ang screen. Landscape: kasya ang disenyo.
        val unit = if (portrait) max(maxWidth / 941f, maxHeight / 2200f) else maxHeight / 1671f
        val left = (maxWidth - unit * 941f) / 2f
        val top = if (portrait) (maxHeight - unit * 2200f) / 2f else unit * -260f

        Image(
            painter = painterResource(R.drawable.start_screen),
            contentDescription = "Welcome to OpenKaraoke. Developed by Topz Sigocon",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .wrapContentSize(Alignment.TopStart, unbounded = true)
                .offset(x = left, y = top)
                .size(unit * 941f, unit * 2200f)
                .drawWithContent {
                    drawContent()
                    // Sa landscape, palambutin ang kaliwa at kanang gilid para walang matalim na hangganan.
                    if (!portrait) {
                        drawRect(
                            Brush.horizontalGradient(
                                0f to Backdrop, 0.07f to Color.Transparent,
                                0.93f to Color.Transparent, 1f to Backdrop
                            )
                        )
                    }
                }
        )

        // Nasa dating puwesto ng nakaguhit na button; hindi bababa sa 48dp ang taas.
        val height = max(unit * 160f, 48.dp)
        val width = max(unit * 640f, 200.dp)
        val shape = RoundedCornerShape(50)
        Surface(
            color = Color.Transparent,
            shape = shape,
            border = BorderStroke(3.dp, KColors.Gold),
            shadowElevation = 10.dp,
            modifier = Modifier
                .offset(x = (maxWidth - width) / 2f, y = top + unit * 1551f - height / 2f)
                .size(width, height)
        ) {
            Box(
                Modifier
                    .clip(shape)
                    .background(Brush.verticalGradient(listOf(Color(0xFF1565E0), Color(0xFF052A80))))
                    .clickable(role = Role.Button, onClick = onStart),
                contentAlignment = Alignment.Center
            ) {
                IconText("▶ START", color = Color.White, fontSize = if (portrait) 30.sp else 20.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
