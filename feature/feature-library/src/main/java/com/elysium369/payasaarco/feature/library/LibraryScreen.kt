package com.elysium369.payasaarco.feature.library

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.elysium369.payasaarco.core.domain.model.Song
import com.elysium369.payasaarco.core.ui.theme.PayasaColors

@Composable
fun LibraryScreen(
    songs: List<Song>,
    onSongClick: (Song) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("SONGS", "ALBUMS", "ARTISTS", "PLAYLISTS")

    Column(modifier = modifier.fillMaxSize()) {
        // Futuristic Tabs
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.Transparent,
            contentColor = PayasaColors.NeonTurquoise,
            edgePadding = 16.dp,
            divider = {},
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = PayasaColors.NeonTurquoise
                )
            }
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelSmall,
                            letterSpacing = 2.sp
                        )
                    }
                )
            }
        }

        // List Content
        when (selectedTab) {
            0 -> SongList(songs = songs, onSongClick = onSongClick)
            else -> PlaceholderList(title = tabs[selectedTab])
        }
    }
}

@Composable
fun SongList(songs: List<Song>, onSongClick: (Song) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(songs) { song ->
            SongItem(song = song, onClick = { onSongClick(song) })
        }
    }
}

@Composable
fun SongItem(song: Song, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = PayasaColors.MatrixBlack.copy(alpha = 0.5f),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth(),
        border = androidx.compose.foundation.BorderStroke(0.5.dp, PayasaColors.NeonPurple.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            // Tiny Artwork Placeholder
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(PayasaColors.PurpleAbyss, CircleShape)
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column {
                Text(song.title, color = PayasaColors.ChaosWhite, style = MaterialTheme.typography.bodyLarge)
                Text(song.artist, color = PayasaColors.NeonTurquoise, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun PlaceholderList(title: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
        Text("Coming soon: $title", color = PayasaColors.NeonPink)
    }
}
