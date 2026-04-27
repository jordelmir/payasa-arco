package com.elysium369.payasaarco.feature.player

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.elysium369.payasaarco.core.domain.model.Song
import com.elysium369.payasaarco.core.ui.theme.PayasaColors
import com.elysium369.payasaarco.core.ui.effects.BeastModeOverlay
import com.elysium369.payasaarco.core.ui.effects.ScanLineOverlay

@Composable
fun NowPlayingScreen(
    song: Song?,
    isPlaying: Boolean,
    isBeastMode: Boolean = false,
    onTogglePlay: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Effects
        ScanLineOverlay()
        BeastModeOverlay(enabled = isBeastMode)

        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header
            Text(
                text = "NOW PLAYING",
                style = MaterialTheme.typography.labelSmall,
                color = PayasaColors.NeonTurquoise,
                letterSpacing = 4.sp
            )

            // Vinyl Artwork
            VinylArtwork(
                artworkUri = song?.uri,
                isPlaying = isPlaying
            )

            // Info
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = song?.title ?: "No Song Selected",
                    style = MaterialTheme.typography.titleLarge,
                    color = PayasaColors.ChaosWhite,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = song?.artist ?: "Unknown Artist",
                    style = MaterialTheme.typography.bodyLarge,
                    color = PayasaColors.NeonPurple
                )
            }

            // Seekbar Placeholder
            Slider(
                value = 0.5f,
                onValueChange = {},
                modifier = Modifier.fillMaxWidth(),
                colors = SliderDefaults.colors(
                    thumbColor = PayasaColors.NeonTurquoise,
                    activeTrackColor = PayasaColors.NeonTurquoise,
                    inactiveTrackColor = PayasaColors.MatrixBlack
                )
            )

            // Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onPrevious) {
                    Icon(
                        Icons.Default.SkipPrevious,
                        contentDescription = "Previous",
                        tint = PayasaColors.ChaosWhite,
                        modifier = Modifier.size(48.dp)
                    )
                }
                
                FloatingActionButton(
                    onClick = onTogglePlay,
                    containerColor = PayasaColors.NeonPurple,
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
                        contentDescription = "Next",
                        tint = PayasaColors.ChaosWhite,
                        modifier = Modifier.size(48.dp)
                    )
                }
            }
            
            // Footer Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = {}) { Icon(Icons.Default.Shuffle, "", tint = PayasaColors.NeonTurquoise) }
                IconButton(onClick = {}) { Icon(Icons.Default.Repeat, "", tint = PayasaColors.NeonTurquoise) }
                IconButton(onClick = {}) { Icon(Icons.Default.QueueMusic, "", tint = PayasaColors.NeonTurquoise) }
                IconButton(onClick = {}) { Icon(Icons.Default.Equalizer, "", tint = PayasaColors.NeonTurquoise) }
            }
        }
    }
}

@Composable
fun VinylArtwork(
    artworkUri: String?,
    isPlaying: Boolean
) {
    val infiniteTransition = rememberInfiniteTransition(label = "vinyl")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    Box(
        modifier = Modifier
            .size(320.dp)
            .graphicsLayer {
                if (isPlaying) rotationZ = rotation
            },
        contentAlignment = Alignment.Center
    ) {
        // Vinyl Background
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = CircleShape,
            color = Color.Black,
            shadowElevation = 8.dp,
            border = androidx.compose.foundation.BorderStroke(1.dp, PayasaColors.NeonTurquoise)
        ) {
        }

        // Artwork
        AsyncImage(
            model = artworkUri,
            contentDescription = "Album Art",
            modifier = Modifier
                .size(160.dp)
                .clip(CircleShape),
            contentScale = ContentScale.Crop
        )
        
        // Center Hole
        Surface(
            modifier = Modifier.size(20.dp),
            shape = CircleShape,
            color = PayasaColors.DeepVoid
        ) {}
    }
}
