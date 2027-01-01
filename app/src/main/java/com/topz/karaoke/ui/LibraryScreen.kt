package com.topz.karaoke.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.topz.karaoke.data.Song

private enum class LibraryFilter { ALL, FAVORITES, HISTORY }

@Composable
fun LibraryScreen(
    vm: KaraokeViewModel,
    onRequestAccess: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSong: (Song) -> Unit
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(LibraryFilter.ALL) }
    val source = when (filter) {
        LibraryFilter.ALL -> vm.songs
        LibraryFilter.FAVORITES -> vm.favorites
        LibraryFilter.HISTORY -> vm.history
    }
    val results = remember(source, query) { vm.search(query, 300, source) }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(12.dp))

        if (!vm.hasAccess) {
            NoticeCard(
                message = uiText(vm.appLanguage, "Storage access is required to read songs from the SD card.", "Kailangan ng storage access para mabasa ang songs sa SD card."),
                buttonText = uiText(vm.appLanguage, "Grant access", "Bigyan ng access"),
                onClick = onRequestAccess
            )
            return@Column
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChipButton(uiText(vm.appLanguage, "All", "Lahat"), filter == LibraryFilter.ALL, Modifier.weight(1f)) { filter = LibraryFilter.ALL }
            FilterChipButton(uiText(vm.appLanguage, "★ Favorites", "★ Paborito"), filter == LibraryFilter.FAVORITES, Modifier.weight(1f)) {
                filter = LibraryFilter.FAVORITES
            }
            FilterChipButton(uiText(vm.appLanguage, "🕘 Recent", "🕘 Kamakailan"), filter == LibraryFilter.HISTORY, Modifier.weight(1f)) {
                filter = LibraryFilter.HISTORY
            }
        }
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text(uiText(vm.appLanguage, "Search: number, title, artist", "Maghanap: numero, pamagat, artist")) },
            colors = fieldColors()
        )
        Spacer(Modifier.height(8.dp))

        val zipNote = if (vm.zipSongCount > 0) " (${vm.zipSongCount} mula sa ZIP)" else ""
        val status = when {
            filter == LibraryFilter.FAVORITES -> uiText(vm.appLanguage, "${results.size} favorites", "${results.size} paborito")
            filter == LibraryFilter.HISTORY -> uiText(vm.appLanguage, "${results.size} recently played", "${results.size} kamakailang na-play")
            vm.scanning -> uiText(vm.appLanguage, "Scanning... ${vm.scanProgress} found", "Nag-s-scan... ${vm.scanProgress} nahanap")
            query.isBlank() ->
                uiText(vm.appLanguage, "${vm.songs.size} songs$zipNote", "${vm.songs.size} kanta$zipNote") +
                    (if (vm.songs.size > results.size) uiText(vm.appLanguage, " • showing first ${results.size}; search to find more", " • unang ${results.size} ang ipinapakita; maghanap para makita ang iba") else "")
            else -> uiText(vm.appLanguage, "${results.size} matches in ${vm.songs.size} songs", "${results.size} tugma sa ${vm.songs.size} kanta")
        }
        Text(status, color = KColors.CreamDim, style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(8.dp))

        if (!vm.scanning && vm.songs.isEmpty()) {
            NoticeCard(
                message = uiText(
                    vm.appLanguage,
                    "No songs found. Put .mid / .kar files (or a zip containing MIDI files) in OpenKaraoke/songs, or choose your own folder.",
                    "Walang nahanap na kanta. Ilagay ang .mid / .kar (o zip na may MIDI) sa OpenKaraoke/songs, o pumili ng sariling folder."
                ),
                buttonText = uiText(vm.appLanguage, "Choose folder", "Pumili ng folder"),
                onClick = onOpenSettings
            )
            return@Column
        }

        if (filter == LibraryFilter.HISTORY && vm.history.isNotEmpty()) {
            TextButton(onClick = { vm.clearHistory() }) { Text(uiText(vm.appLanguage, "Clear history", "Burahin ang history")) }
        }
        if (filter != LibraryFilter.ALL && results.isEmpty()) {
            IconText(
                if (filter == LibraryFilter.FAVORITES) {
                    uiText(vm.appLanguage, "No favorites yet. Tap ☆ on a song to add it here.", "Wala pang favorites. I-tap ang ☆ sa song para idagdag dito.")
                } else {
                    uiText(vm.appLanguage, "No listening history yet. Played songs will appear here.", "Wala pang history. Dito lalabas ang mga kantang pinatugtog mo.")
                },
                color = KColors.CreamDim
            )
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 96.dp)
        ) {
            items(results, key = { it.key }) { song ->
                SongRow(
                    song,
                    language = vm.appLanguage,
                    favorite = vm.isFavorite(song),
                    onToggleFavorite = { vm.toggleFavorite(song) },
                    onOpen = { onOpenSong(song) }
                ) {
                    vm.enqueue(song)
                    Toast.makeText(context, uiText(vm.appLanguage, "Added: ${song.title}", "Naidagdag: ${song.title}"), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}

@Composable
private fun SongRow(
    song: Song,
    language: String,
    favorite: Boolean,
    onToggleFavorite: () -> Unit,
    onOpen: () -> Unit,
    onAdd: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(KColors.NavySurface)
            .clickable(onClick = onOpen)
            .padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = song.number?.let { SongNumberFormat.format(it) } ?: "-----",
            color = KColors.Gold,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(song.title, color = KColors.Cream, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (song.artist != null) {
                Text(
                    song.artist,
                    color = KColors.CreamDim,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Box(
            Modifier.size(36.dp).clip(CircleShape).clickable(onClick = onToggleFavorite),
            contentAlignment = Alignment.Center
        ) {
            IconText(if (favorite) "★" else "☆", color = KColors.Gold, fontSize = 22.sp)
        }
        Button(onClick = onAdd, contentPadding = PaddingValues(horizontal = 10.dp)) {
            Text(uiText(language, "+ Queue", "+ Idagdag sa pila"))
        }
    }
}

@Composable
fun NoticeCard(message: String, buttonText: String, onClick: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(KColors.NavySurface)
            .padding(16.dp)
    ) {
        Text(message, color = KColors.Cream)
        Spacer(Modifier.height(12.dp))
        Button(onClick = onClick) { Text(buttonText) }
    }
}

@Composable
private fun FilterChipButton(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) KColors.Gold else KColors.NavyLight)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        IconText(
            label,
            color = if (selected) KColors.Navy else KColors.Cream,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
