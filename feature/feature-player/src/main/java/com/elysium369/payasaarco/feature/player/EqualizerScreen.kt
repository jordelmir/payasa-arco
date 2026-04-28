package com.elysium369.payasaarco.feature.player

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.elysium369.payasaarco.core.ui.theme.PayasaColors

@Composable
fun EqualizerScreen(
    bands: List<Int>, // Center frequencies
    levels: List<Short>, // Current levels
    onLevelChange: (Int, Short) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "EQUALIZER",
            style = MaterialTheme.typography.labelSmall,
            color = PayasaColors.NeonPurple,
            letterSpacing = 4.sp
        )
        
        Spacer(modifier = Modifier.height(32.dp))

        // EQ Bands
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            itemsIndexed(bands) { index, freq ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    Text(
                        text = if (freq >= 1000) "${freq / 1000}k" else "$freq",
                        color = PayasaColors.ChaosWhite,
                        fontSize = 10.sp,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Vertical Slider (simplified with a box/slider combo)
                    Slider(
                        value = levels[index].toFloat(),
                        onValueChange = { onLevelChange(index, it.toInt().toShort()) },
                        valueRange = -1500f..1500f,
                        modifier = Modifier
                            .weight(1f)
                            .width(40.dp)
                            .graphicsLayer {
                                rotationZ = -90f
                            },
                        colors = SliderDefaults.colors(
                            thumbColor = PayasaColors.NeonPurple,
                            activeTrackColor = PayasaColors.NeonPurple,
                            inactiveTrackColor = PayasaColors.MatrixBlack
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Extra Effects
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            EffectSlider(label = "BASS BOOST", value = 0.5f, color = PayasaColors.NeonTurquoise)
            EffectSlider(label = "VIRTUALIZER", value = 0.3f, color = PayasaColors.NeonPink)
        }
    }
}

@Composable
fun EffectSlider(label: String, value: Float, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(150.dp)) {
        Text(label, color = color, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Slider(
            value = value,
            onValueChange = {},
            colors = SliderDefaults.colors(thumbColor = color, activeTrackColor = color)
        )
    }
}
