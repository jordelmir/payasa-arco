package com.elysium369.payasaarco

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.elysium369.payasaarco.core.domain.model.Song
import com.elysium369.payasaarco.core.ui.components.MatrixRainView
import com.elysium369.payasaarco.core.ui.effects.BeastModeOverlay
import com.elysium369.payasaarco.core.ui.effects.ScanLineOverlay
import com.elysium369.payasaarco.core.ui.theme.PayasaArcoTheme
import com.elysium369.payasaarco.core.ui.theme.PayasaColors
import com.elysium369.payasaarco.feature.library.LibraryScreen
import com.elysium369.payasaarco.feature.player.NowPlayingScreen
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import dagger.hilt.android.AndroidEntryPoint

private const val TAB_LIBRARY = 0
private const val TAB_PLAYER = 1
private const val TAB_EVENTS = 2

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PayasaArcoTheme {
                PayasaApp()
            }
        }
    }
}

@Composable
private fun PayasaApp(viewModel: MainViewModel = hiltViewModel()) {
    val context = LocalContext.current

    var clickCount by remember { mutableIntStateOf(0) }
    var isBeastMode by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableIntStateOf(TAB_LIBRARY) }
    var hasMediaPermission by remember { mutableStateOf(hasMediaPermission(context)) }
    
    val songs by viewModel.songs.collectAsState()
    val currentSong by viewModel.currentSong.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val isSyncing by viewModel.isSyncing.collectAsState()
    val syncError by viewModel.syncError.collectAsState()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasMediaPermission = granted
        if (granted) {
            viewModel.syncLibrary()
        }
    }

    LaunchedEffect(hasMediaPermission) {
        if (hasMediaPermission) {
            viewModel.syncLibrary()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            factory = { viewContext ->
                MatrixRainView(viewContext).apply { startAnimation() }
            },
            modifier = Modifier.fillMaxSize()
        )

        ScanLineOverlay()
        BeastModeOverlay(enabled = isBeastMode)

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Header(
                    isBeastMode = isBeastMode,
                    onClownTap = {
                        clickCount += 1
                        if (clickCount >= 10) {
                            isBeastMode = true
                        }
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                when {
                    !hasMediaPermission -> PermissionGate(
                        onGrantPermission = {
                            permissionLauncher.launch(requiredMediaPermission())
                        }
                    )

                    isSyncing && songs.isEmpty() -> LoadingGate()

                    else -> {
                        TabRow(
                            selectedTabIndex = selectedTab,
                            containerColor = Color.Transparent,
                            contentColor = PayasaColors.NeonTurquoise
                        ) {
                            Tab(
                                selected = selectedTab == TAB_LIBRARY,
                                onClick = { selectedTab = TAB_LIBRARY },
                                text = { Text("LIBRARY") }
                            )
                            Tab(
                                selected = selectedTab == TAB_PLAYER,
                                onClick = { selectedTab = TAB_PLAYER },
                                text = { Text("PLAYER") }
                            )
                            Tab(
                                selected = selectedTab == TAB_EVENTS,
                                onClick = { selectedTab = TAB_EVENTS },
                                text = { Text("EVENTS") }
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        when (selectedTab) {
                            TAB_EVENTS -> {
                                val events by viewModel.events.collectAsState()
                                com.elysium369.payasaarco.feature.library.EventsScreen(
                                    events = events,
                                    onAddEvent = { viewModel.addEvent(it) },
                                    onUpdateStatus = { id, status -> viewModel.updateEventStatus(id, status) },
                                    onDeleteEvent = { viewModel.deleteEvent(it) },
                                    modifier = Modifier.fillMaxSize()
                                )
                            }

                            TAB_LIBRARY -> {
                                if (songs.isEmpty()) {
                                    EmptyLibraryState(
                                        syncError = syncError,
                                        onRetry = {
                                            if (hasMediaPermission) {
                                                viewModel.syncLibrary()
                                            } else {
                                                permissionLauncher.launch(requiredMediaPermission())
                                            }
                                        }
                                    )
                                } else {
                                    val albums by viewModel.albums.collectAsState()
                                    val artists by viewModel.artists.collectAsState()
                                    val playlists by viewModel.playlists.collectAsState()
                                    val favorites by viewModel.favoriteSongs.collectAsState()

                                    LibraryScreen(
                                        songs = songs,
                                        albums = albums,
                                        artists = artists,
                                        playlists = playlists,
                                        favoriteSongs = favorites,
                                        onSongClick = { song, playlist ->
                                            viewModel.playSong(song, playlist)
                                            selectedTab = TAB_PLAYER
                                        },
                                        onToggleFavorite = { viewModel.toggleFavorite(it) },
                                        onCreatePlaylist = { viewModel.createPlaylist(it) },
                                        onAddSongToPlaylist = { song, playlist -> viewModel.addSongToPlaylist(song, playlist) },
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }

                            else -> {
                                val position by viewModel.currentPosition.collectAsState()
                                val duration by viewModel.duration.collectAsState()
                                val shuffleEnabled by viewModel.shuffleModeEnabled.collectAsState()
                                val repeatMode by viewModel.repeatMode.collectAsState()
                                val queue by viewModel.queue.collectAsState()
                                
                                NowPlayingScreen(
                                    song = currentSong,
                                    isPlaying = isPlaying,
                                    position = position,
                                    duration = duration,
                                    shuffleEnabled = shuffleEnabled,
                                    repeatMode = repeatMode,
                                    queue = queue,
                                    isBeastMode = isBeastMode,
                                    onTogglePlay = { viewModel.togglePlay() },
                                    onPrevious = { viewModel.previous() },
                                    onNext = { viewModel.next() },
                                    onSeek = { viewModel.seekTo(it) },
                                    onToggleShuffle = { viewModel.toggleShuffle() },
                                    onToggleRepeat = { viewModel.toggleRepeatMode() },
                                    onOpenEqualizer = { viewModel.openEqualizer(context) },
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Header(
    isBeastMode: Boolean,
    onClownTap: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "PAYASA ARCO",
                style = MaterialTheme.typography.headlineSmall,
                color = PayasaColors.ChaosWhite,
                fontWeight = FontWeight.Black
            )
            Text(
                text = if (isBeastMode) "Modo Bestia activo" else "Portal sonoro neon",
                style = MaterialTheme.typography.bodyMedium,
                color = if (isBeastMode) PayasaColors.NeonPink else PayasaColors.NeonTurquoise
            )
        }

        Surface(
            color = Color.Transparent,
            modifier = Modifier
                .size(64.dp)
                .clickable(onClick = onClownTap)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Image(
                    painter = painterResource(id = R.drawable.app_logo),
                    contentDescription = "Payasa Arco Logo",
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
private fun PermissionGate(onGrantPermission: () -> Unit) {
    GateSurface {
        Text(
            text = "Necesitamos acceso a tu musica",
            style = MaterialTheme.typography.headlineSmall,
            color = PayasaColors.ChaosWhite,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Concede permiso de audio para cargar la biblioteca y salir de la pantalla inicial.",
            color = PayasaColors.NeonTurquoise
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = onGrantPermission) {
            Text("Dar permiso")
        }
    }
}

@Composable
private fun LoadingGate() {
    GateSurface {
        CircularProgressIndicator(color = PayasaColors.NeonTurquoise)
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "Sincronizando tu biblioteca...",
            color = PayasaColors.ChaosWhite,
            style = MaterialTheme.typography.titleMedium
        )
    }
}

@Composable
private fun EmptyLibraryState(
    syncError: String?,
    onRetry: () -> Unit
) {
    GateSurface {
        Text(
            text = "No encontramos canciones todavia",
            style = MaterialTheme.typography.headlineSmall,
            color = PayasaColors.ChaosWhite,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = syncError ?: "Verifica el permiso de audio o que existan archivos de musica en el dispositivo.",
            color = PayasaColors.NeonTurquoise
        )
        Spacer(modifier = Modifier.height(20.dp))
        TextButton(onClick = onRetry) {
            Text("Reintentar")
        }
    }
}

@Composable
private fun GateSurface(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = PayasaColors.DeepVoid.copy(alpha = 0.72f),
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(28.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
            content = content
        )
    }
}

private fun hasMediaPermission(context: Context): Boolean {
    return ContextCompat.checkSelfPermission(
        context,
        requiredMediaPermission()
    ) == PackageManager.PERMISSION_GRANTED
}

private fun requiredMediaPermission(): String {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }
}

private fun Int.floorMod(size: Int): Int {
    if (size == 0) return 0
    val mod = this % size
    return if (mod >= 0) mod else mod + size
}
