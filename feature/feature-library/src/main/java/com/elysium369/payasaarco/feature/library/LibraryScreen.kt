package com.elysium369.payasaarco.feature.library

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.elysium369.payasaarco.core.domain.model.Album
import com.elysium369.payasaarco.core.domain.model.Artist
import com.elysium369.payasaarco.core.domain.model.Playlist
import com.elysium369.payasaarco.core.domain.model.Song
import com.elysium369.payasaarco.core.ui.theme.PayasaColors

@Composable
fun LibraryScreen(
    songs: List<Song>,
    albums: List<Album>,
    artists: List<Artist>,
    playlists: List<Playlist>,
    favoriteSongs: List<Song>,
    onSongClick: (Song, List<Song>) -> Unit,
    onToggleFavorite: (Song) -> Unit,
    onCreatePlaylist: (String) -> Unit,
    onAddSongToPlaylist: (Song, Playlist) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("SONGS", "ALBUMS", "ARTISTS", "PLAYLISTS", "FAVORITES")
    
    var detailTitle by remember { mutableStateOf<String?>(null) }
    var detailSongs by remember { mutableStateOf<List<Song>?>(null) }
    
    var showPlaylistDialog by remember { mutableStateOf(false) }
    var newPlaylistName by remember { mutableStateOf("") }
    
    var showAddToPlaylistDialog by remember { mutableStateOf<Song?>(null) }

    if (detailTitle != null && detailSongs != null) {
        Column(modifier = modifier.fillMaxSize()) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(16.dp)) {
                IconButton(onClick = { detailTitle = null; detailSongs = null }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = PayasaColors.NeonTurquoise)
                }
                Text(detailTitle!!, color = PayasaColors.ChaosWhite, style = MaterialTheme.typography.headlineSmall)
            }
            SongList(
                songs = detailSongs!!, 
                onSongClick = { onSongClick(it, detailSongs!!) }, 
                onToggleFavorite = onToggleFavorite,
                onAddClick = { showAddToPlaylistDialog = it }
            )
        }
    } else {
        Column(modifier = modifier.fillMaxSize()) {
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                contentColor = PayasaColors.NeonTurquoise,
                edgePadding = 16.dp,
                divider = {},
                indicator = { tabPositions ->
                    if (selectedTab < tabPositions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = PayasaColors.NeonTurquoise
                        )
                    }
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

            Spacer(modifier = Modifier.height(16.dp))

            when (selectedTab) {
                0 -> SongList(songs = songs, onSongClick = { onSongClick(it, songs) }, onToggleFavorite = onToggleFavorite, onAddClick = { showAddToPlaylistDialog = it })
                1 -> AlbumList(albums = albums, onAlbumClick = { detailTitle = it.name; detailSongs = it.songs })
                2 -> ArtistList(artists = artists, onArtistClick = { detailTitle = it.name; detailSongs = it.songs })
                3 -> {
                    Column {
                        Button(
                            onClick = { showPlaylistDialog = true },
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PayasaColors.NeonPurple.copy(alpha = 0.5f))
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("NUEVA PLAYLIST")
                        }
                        PlaylistList(playlists = playlists, onPlaylistClick = { detailTitle = it.name; detailSongs = it.songs })
                    }
                }
                4 -> SongList(songs = favoriteSongs, onSongClick = { onSongClick(it, favoriteSongs) }, onToggleFavorite = onToggleFavorite, onAddClick = { showAddToPlaylistDialog = it })
            }
        }
    }

    // Dialogs
    if (showPlaylistDialog) {
        AlertDialog(
            onDismissRequest = { showPlaylistDialog = false },
            title = { Text("Nueva Playlist") },
            text = {
                TextField(
                    value = newPlaylistName,
                    onValueChange = { newPlaylistName = it },
                    label = { Text("Nombre") }
                )
            },
            confirmButton = {
                TextButton(onClick = { 
                    if (newPlaylistName.isNotBlank()) onCreatePlaylist(newPlaylistName)
                    showPlaylistDialog = false
                    newPlaylistName = ""
                }) {
                    Text("CREAR")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPlaylistDialog = false }) {
                    Text("CANCELAR")
                }
            }
        )
    }

    if (showAddToPlaylistDialog != null) {
        AlertDialog(
            onDismissRequest = { showAddToPlaylistDialog = null },
            title = { Text("Agregar a Playlist") },
            text = {
                LazyColumn(modifier = Modifier.heightIn(max = 300.dp)) {
                    items(playlists) { playlist ->
                        TextButton(
                            onClick = { 
                                onAddSongToPlaylist(showAddToPlaylistDialog!!, playlist)
                                showAddToPlaylistDialog = null
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(playlist.name, modifier = Modifier.fillMaxWidth(), color = PayasaColors.ChaosWhite)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAddToPlaylistDialog = null }) {
                    Text("CERRAR")
                }
            }
        )
    }
}

@Composable
fun SongList(
    songs: List<Song>, 
    onSongClick: (Song) -> Unit,
    onToggleFavorite: (Song) -> Unit,
    onAddClick: (Song) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(songs) { song ->
            SongItem(
                song = song, 
                onClick = { onSongClick(song) },
                onToggleFavorite = { onToggleFavorite(song) },
                onAddClick = { onAddClick(song) }
            )
        }
    }
}

@Composable
fun SongItem(
    song: Song, 
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = PayasaColors.MatrixBlack.copy(alpha = 0.5f),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
        border = androidx.compose.foundation.BorderStroke(0.5.dp, PayasaColors.NeonPurple.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(PayasaColors.PurpleAbyss, RoundedCornerShape(8.dp))
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(song.title, color = PayasaColors.ChaosWhite, style = MaterialTheme.typography.bodyLarge, maxLines = 1)
                Text(song.artist, color = PayasaColors.NeonTurquoise.copy(alpha = 0.7f), style = MaterialTheme.typography.bodySmall, maxLines = 1)
            }

            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (song.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (song.isFavorite) PayasaColors.NeonPink else PayasaColors.NeonTurquoise.copy(alpha = 0.5f)
                )
            }
            
            IconButton(onClick = onAddClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.PlaylistAdd, 
                    contentDescription = "Add to Playlist", 
                    tint = PayasaColors.NeonTurquoise.copy(alpha = 0.5f)
                )
            }
        }
    }
}

@Composable
fun AlbumList(albums: List<Album>, onAlbumClick: (Album) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(albums) { album ->
            SimpleItem(title = album.name, subtitle = album.artist, onClick = { onAlbumClick(album) })
        }
    }
}

@Composable
fun ArtistList(artists: List<Artist>, onArtistClick: (Artist) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(artists) { artist ->
            SimpleItem(title = artist.name, subtitle = "${artist.albumCount} Albums", onClick = { onArtistClick(artist) })
        }
    }
}

@Composable
fun PlaylistList(playlists: List<Playlist>, onPlaylistClick: (Playlist) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(playlists) { playlist ->
            SimpleItem(title = playlist.name, subtitle = "${playlist.songs.size} Songs", onClick = { onPlaylistClick(playlist) })
        }
    }
}

@Composable
fun SimpleItem(title: String, subtitle: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = PayasaColors.MatrixBlack.copy(alpha = 0.5f),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
        border = androidx.compose.foundation.BorderStroke(0.5.dp, PayasaColors.NeonPurple.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(PayasaColors.DeepVoid, CircleShape)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(title, color = PayasaColors.ChaosWhite, style = MaterialTheme.typography.bodyLarge)
                Text(subtitle, color = PayasaColors.NeonTurquoise.copy(alpha = 0.7f), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
