package com.topz.karaoke.ui

import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRail
import com.topz.karaoke.data.OrientationLock
import android.content.pm.ActivityInfo
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.topz.karaoke.audio.PlayerStatus
import com.topz.karaoke.data.Song

@Composable
fun KaraokeRoot(vm: KaraokeViewModel, onRequestAccess: () -> Unit) {
    var tab by remember { mutableStateOf(0) }
    var openSong by remember { mutableStateOf<Song?>(null) }
    val player = vm.player

    // Back button: isara muna ang lyrics screen bago lumabas ng app.
    BackHandler(enabled = openSong != null) { openSong = null }
    // Sa Karaoke Mode, ang Back ay nagbabalik lang ng normal na UI (hindi lumalabas ng app).
    BackHandler(enabled = vm.karaokeMode) { vm.exitKaraokeMode() }

    // Huwag patayin ang screen habang tumutugtog.
    val view = LocalView.current
    val playing = player.status == PlayerStatus.PLAYING
    DisposableEffect(playing) {
        view.keepScreenOn = playing
        onDispose { view.keepScreenOn = false }
    }

    // Sa Karaoke Mode, itago pati ang status bar at navigation bar ng phone (swipe para ipakita).
    DisposableEffect(vm.karaokeMode) {
        val window = view.context.findActivity()?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        if (vm.karaokeMode) {
            controller?.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller?.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controller?.show(WindowInsetsCompat.Type.systemBars())
        }
        onDispose { controller?.show(WindowInsetsCompat.Type.systemBars()) }
    }

    // Sa Karaoke Mode lang: i-lock ang orientation ayon sa napili sa Settings
    DisposableEffect(vm.karaokeMode, vm.orientationLock) {
        val activity = view.context.findActivity()
        activity?.requestedOrientation = if (vm.karaokeMode) {
            when (vm.orientationLock) {
                OrientationLock.AUTO -> ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                OrientationLock.LANDSCAPE -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                OrientationLock.PORTRAIT -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            }
        } else {
            ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
        onDispose { }
    }

    val barVisible = player.song != null && player.status != PlayerStatus.IDLE

    if (vm.karaokeMode) {
        Box(Modifier.fillMaxSize()) {
            KaraokeScreen(vm)
            FloatingController(
                vm = vm,
                modifier = Modifier
                    .align(vm.bubbleSide.alignment())
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(start = 16.dp, end = 16.dp, bottom = 24.dp)
            )
        }
        return
    }

    // Sa landscape: walang header, at nasa kaliwa ang navigation para mas mataas ang laman.
    val configuration = LocalConfiguration.current
    val landscape = configuration.screenWidthDp > configuration.screenHeightDp
    val items = listOf(
        "🎵" to uiText(vm.appLanguage, "Library", "Mga Kanta"),
        "📋" to uiText(vm.appLanguage, "Queue (${vm.queue.size})", "Queue (${vm.queue.size})"),
        "⚙️" to uiText(vm.appLanguage, "Settings", "Mga Setting")
    )

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = { if (!landscape) AppHeader() },
            bottomBar = {
                Column {
                    NowPlayingBar(vm) { player.song?.let { openSong = it } }
                    if (!landscape) NavigationBar(containerColor = KColors.NavySurface) {
                        items.forEachIndexed { i, item ->
                            NavigationBarItem(
                                selected = tab == i,
                                onClick = {
                                    tab = i
                                    openSong = null
                                },
                                icon = { IconText(item.first) },
                                label = { Text(item.second) }
                            )
                        }
                    }
                }
            }
        ) { inner ->
            Row(Modifier.padding(inner).fillMaxSize()) {
            if (landscape) {
                NavigationRail(containerColor = KColors.NavySurface, windowInsets = WindowInsets(0, 0, 0, 0)) {
                    items.forEachIndexed { i, item ->
                        NavigationRailItem(
                            selected = tab == i,
                            onClick = {
                                tab = i
                                openSong = null
                            },
                            icon = { IconText(item.first) },
                            label = { Text(item.second) }
                        )
                    }
                }
            }
            Box(Modifier.weight(1f).fillMaxHeight()) {
                val opened = openSong
                if (opened != null) {
                    LyricsScreen(song = opened, vm = vm, onBack = { openSong = null })
                } else {
                    when (tab) {
                        0 -> LibraryScreen(
                            vm = vm,
                            onRequestAccess = onRequestAccess,
                            onOpenSettings = { tab = 2 },
                            onOpenSong = { openSong = it }
                        )
                        1 -> QueueScreen(vm)
                        else -> SettingsScreen(vm, onRequestAccess)
                    }
                }
            }
            }
        }

        // Floating controller: nasa ibabaw ng lahat ng screen, puwedeng hilahin.
        FloatingController(
            vm = vm,
            modifier = Modifier
                .align(vm.bubbleSide.alignment())
                .navigationBarsPadding()
                .imePadding()
                .padding(start = 16.dp, end = 16.dp, bottom = (if (barVisible) 76.dp else 16.dp) + (if (landscape) 0.dp else 80.dp))
        )
    }
}

/** Maliit na player bar na laging nakikita habang may kanta; pindutin para buksan ang lyrics. */
@Composable
private fun NowPlayingBar(vm: KaraokeViewModel, onOpen: () -> Unit) {
    val player = vm.player
    val song = player.song
    if (song == null || player.status == PlayerStatus.IDLE) return

    val statusText = when (player.status) {
        PlayerStatus.LOADING -> uiText(vm.appLanguage, "Loading...", "Nilo-load...")
        PlayerStatus.PLAYING -> uiText(vm.appLanguage, "Playing • ${formatMs(player.positionMs)} / ${formatMs(player.durationMs)}", "Tumutugtog • ${formatMs(player.positionMs)} / ${formatMs(player.durationMs)}")
        PlayerStatus.PAUSED -> uiText(vm.appLanguage, "Paused • ${formatMs(player.positionMs)} / ${formatMs(player.durationMs)}", "Naka-pause • ${formatMs(player.positionMs)} / ${formatMs(player.durationMs)}")
        PlayerStatus.ERROR -> uiText(vm.appLanguage, "Playback error — tap to view", "May error — i-tap para makita")
        PlayerStatus.IDLE -> ""
    }

    Row(
        Modifier
            .fillMaxWidth()
            .background(KColors.NavyLight)
            .clickable(onClick = onOpen)
            .padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                song.title,
                color = KColors.Gold,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(statusText, color = KColors.CreamDim, style = MaterialTheme.typography.bodySmall, maxLines = 1)
        }
        TextButton(onClick = { vm.enterKaraokeMode() }) { IconText("📺", fontSize = 22.sp) }
        TextButton(
            onClick = { player.togglePlayPause() },
            enabled = player.status == PlayerStatus.PLAYING || player.status == PlayerStatus.PAUSED
        ) { IconText(if (player.status == PlayerStatus.PLAYING) "⏸" else "▶", fontSize = 22.sp) }
        TextButton(onClick = { vm.skip() }) { IconText("⏭", fontSize = 22.sp) }
    }
}

@Composable
private fun AppHeader() {
    Row(
        Modifier
            .fillMaxWidth()
            .background(KColors.NavySurface)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconText("🎤", color = KColors.Gold, fontSize = 22.sp)
        Text(
            text = "  OpenKaraoke",
            color = KColors.Gold,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

private fun Context.findActivity(): Activity? {
    var ctx: Context = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}
