package com.topz.karaoke.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.topz.karaoke.R

/** Welcome screen. Ang START na nakaguhit sa larawan ang mismong pindutan. */
@Composable
fun StartScreen(onStart: () -> Unit) {
    Box(
        Modifier.fillMaxSize().background(Color(0xFF011650)).systemBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        // Kapareho ng sukat ng larawan (941x1671), kaya tugma ang pindutan sa kahit anong screen.
        BoxWithConstraints(Modifier.aspectRatio(941f / 1671f)) {
            Image(
                painter = painterResource(R.drawable.start_screen),
                contentDescription = "Welcome to OpenKaraoke. Developed by Topz Sigocon",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                Modifier
                    .offset(x = maxWidth * 0.159f, y = maxHeight * 0.723f)
                    .size(width = maxWidth * 0.689f, height = maxHeight * 0.099f)
                    .clip(RoundedCornerShape(50))
                    .clickable(role = Role.Button, onClick = onStart)
                    .semantics { contentDescription = "Start" }
            )
        }
    }
}
