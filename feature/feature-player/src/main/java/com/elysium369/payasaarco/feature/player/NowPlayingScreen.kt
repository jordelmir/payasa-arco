package com.elysium369.payasaarco.feature.player

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.elysium369.payasaarco.core.domain.model.Song
import com.elysium369.payasaarco.core.ui.theme.PayasaColors
import com.elysium369.payasaarco.core.ui.effects.BeastModeOverlay
import com.elysium369.payasaarco.core.ui.effects.ScanLineOverlay
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NowPlayingScreen(
    song: Song?,
    isPlaying: Boolean,
    position: Long = 0,
    duration: Long = 0,
    shuffleEnabled: Boolean = false,
    repeatMode: Int = 0,
    queue: List<Song> = emptyList(),
    isBeastMode: Boolean = false,
    onTogglePlay: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSeek: (Long) -> Unit = {},
    onToggleShuffle: () -> Unit = {},
    onToggleRepeat: () -> Unit = {},
    onOpenEqualizer: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showQueueSheet by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        ScanLineOverlay()
        BeastModeOverlay(enabled = isBeastMode)

        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "AHORA REPRODUCIENDO",
                style = MaterialTheme.typography.labelSmall,
                color = PayasaColors.NeonTurquoise,
                letterSpacing = 4.sp,
                fontWeight = FontWeight.Bold
            )

            VinylArtwork(
                artworkUri = song?.uri,
                isPlaying = isPlaying,
                isBeastMode = isBeastMode
            )

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = song?.title ?: "Sin selección",
                    style = MaterialTheme.typography.titleLarge,
                    color = PayasaColors.ChaosWhite,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = song?.artist ?: "Artista Desconocido",
                    style = MaterialTheme.typography.bodyLarge,
                    color = PayasaColors.NeonPurple
                )
            }

            Column {
                Slider(
                    value = if (duration > 0) position.toFloat() / duration.toFloat() else 0f,
                    onValueChange = { onSeek((it * duration).toLong()) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = SliderDefaults.colors(
                        thumbColor = PayasaColors.NeonTurquoise,
                        activeTrackColor = PayasaColors.NeonTurquoise,
                        inactiveTrackColor = PayasaColors.MatrixBlack
                    )
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = formatTime(position),
                        style = MaterialTheme.typography.labelSmall,
                        color = PayasaColors.NeonTurquoise.copy(alpha = 0.7f)
                    )
                    Text(
                        text = formatTime(duration),
                        style = MaterialTheme.typography.labelSmall,
                        color = PayasaColors.NeonTurquoise.copy(alpha = 0.7f)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onPrevious) {
                    Icon(
                        Icons.Default.SkipPrevious,
                        contentDescription = "Anterior",
                        tint = PayasaColors.ChaosWhite,
                        modifier = Modifier.size(48.dp)
                    )
                }
                
                FloatingActionButton(
                    onClick = onTogglePlay,
                    containerColor = if (isBeastMode) PayasaColors.NeonPink else PayasaColors.NeonPurple,
                    contentColor = Color.White,
                    shape = CircleShape,
                    modifier = Modifier.size(72.dp)
                ) {
                    Icon(
                        if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = "Play/Pause",
                        modifier = Modifier.size(40.dp)
                    )
                }

                IconButton(onClick = onNext) {
                    Icon(
                        Icons.Default.SkipNext,
                        contentDescription = "Siguiente",
                        tint = PayasaColors.ChaosWhite,
                        modifier = Modifier.size(48.dp)
                    )
                }
            }
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onToggleShuffle) { 
                    Icon(
                        Icons.Default.Shuffle, 
                        "", 
                        tint = if (shuffleEnabled) PayasaColors.NeonTurquoise else PayasaColors.ChaosWhite.copy(alpha = 0.3f)
                    ) 
                }
                IconButton(onClick = onToggleRepeat) { 
                    Icon(
                        if (repeatMode == 1) Icons.Default.RepeatOne else Icons.Default.Repeat, 
                        "", 
                        tint = if (repeatMode > 0) PayasaColors.NeonTurquoise else PayasaColors.ChaosWhite.copy(alpha = 0.3f)
                    ) 
                }
                IconButton(onClick = { showQueueSheet = true }) { 
                    Icon(Icons.AutoMirrored.Filled.QueueMusic, "", tint = PayasaColors.NeonTurquoise) 
                }
                IconButton(onClick = onOpenEqualizer) { 
                    Icon(Icons.Default.Equalizer, "", tint = PayasaColors.NeonTurquoise) 
                }
            }
        }

        if (showQueueSheet) {
            ModalBottomSheet(
                onDismissRequest = { showQueueSheet = false },
                containerColor = PayasaColors.DeepVoid,
                contentColor = Color.White
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "COLA DE REPRODUCCIÓN", 
                        style = MaterialTheme.typography.titleLarge, 
                        color = PayasaColors.NeonTurquoise,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(16.dp))
                    LazyColumn {
                        items(queue) { qSong ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val isCurrent = qSong.id == song?.id
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(PayasaColors.MatrixBlack)
                                ) {
                                    if (isCurrent) {
                                        Icon(Icons.Default.PlayArrow, null, tint = PayasaColors.NeonTurquoise, modifier = Modifier.align(Alignment.Center))
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(qSong.title, color = if (isCurrent) PayasaColors.NeonTurquoise else Color.White)
                                    Text(qSong.artist, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(32.dp))
                }
            }
        }
    }
}

private fun formatTime(ms: Long): String {
    val totalSeconds = ms / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format("%02d:%02d", minutes, seconds)
}

@Composable
fun VinylArtwork(
    artworkUri: String?,
    isPlaying: Boolean,
    isBeastMode: Boolean = false
) {
    val infiniteTransition = rememberInfiniteTransition(label = "vinyl")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    val rainbowColors = listOf(
        Color.Red, Color.Yellow, Color.Green, Color.Cyan, Color.Blue, Color.Magenta, Color.Red
    )

    Box(
        modifier = Modifier
            .size(320.dp)
            .graphicsLayer {
                if (isPlaying) rotationZ = rotation
            },
        contentAlignment = Alignment.Center
    ) {
        // Rainbow Glow Border
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    drawCircle(
                        brush = Brush.sweepGradient(
                            colors = if (isBeastMode) listOf(PayasaColors.NeonPink, Color.Red, PayasaColors.NeonPink) else rainbowColors,
                            center = center
                        ),
                        radius = size.minDimension / 2,
                        alpha = 0.4f
                    )
                }
        )

        // Vinyl Disc
        Surface(
            modifier = Modifier.size(300.dp),
            shape = CircleShape,
            color = PayasaColors.MatrixBlack,
            shadowElevation = 12.dp,
            border = androidx.compose.foundation.BorderStroke(2.dp, PayasaColors.NeonTurquoise.copy(alpha = 0.5f))
        ) {
            // Grooves effect
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2, size.height / 2)
                for (i in 1..10) {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.05f),
                        radius = (size.width / 2) * (i.toFloat() / 10f),
                        center = center,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1f)
                    )
                }
            }
        }

        // Thematic Confetti/Stars (moving subtly)
        repeat(8) { i ->
            val angle = (i * 45f) + (if (isPlaying) rotation else 0f)
            val rad = Math.toRadians(angle.toDouble())
            val x = (140 * cos(rad)).toFloat()
            val y = (140 * sin(rad)).toFloat()
            
            Box(
                modifier = Modifier
                    .offset(x = x.dp, y = y.dp)
                    .size(8.dp)
                    .background(rainbowColors[i % rainbowColors.size], CircleShape)
            )
        }

        // Album Art
        AsyncImage(
            model = artworkUri,
            contentDescription = "Album Art",
            modifier = Modifier
                .size(160.dp)
                .clip(CircleShape)
                .background(PayasaColors.DeepVoid),
            contentScale = ContentScale.Crop
        )
        
        // Center "Clown Nose" / Hole
        Surface(
            modifier = Modifier.size(24.dp),
            shape = CircleShape,
            color = PayasaColors.NeonPink, // Red clown nose center
            border = androidx.compose.foundation.BorderStroke(2.dp, Color.White.copy(alpha = 0.5f))
        ) {}
    }
}
