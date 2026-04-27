package com.elysium369.payasaarco.core.ui.effects

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.elysium369.payasaarco.core.ui.theme.PayasaColors

@Composable
fun BeastModeOverlay(enabled: Boolean) {
    if (!enabled) return

    val infiniteTransition = rememberInfiniteTransition(label = "beast")
    
    val color1 by infiniteTransition.animateColor(
        initialValue = PayasaColors.NeonPurple,
        targetValue = PayasaColors.NeonTurquoise,
        animationSpec = infiniteRepeatable(tween(1000), RepeatMode.Reverse),
        label = "c1"
    )
    
    val color2 by infiniteTransition.animateColor(
        initialValue = PayasaColors.NeonPink,
        targetValue = PayasaColors.ElectricYellow,
        animationSpec = infiniteRepeatable(tween(1200), RepeatMode.Reverse),
        label = "c2"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(color1.copy(alpha = 0.2f), Color.Transparent),
                    radius = 1000f
                )
            )
    )
}

@Composable
fun ScanLineOverlay() {
    val infiniteTransition = rememberInfiniteTransition(label = "scanline")
    val offset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(tween(5000, easing = LinearEasing)),
        label = "offset"
    )

    // Simplified scanline effect using a repeating gradient
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    0.0f to Color.Transparent,
                    0.05f to Color.White.copy(alpha = 0.05f),
                    0.1f to Color.Transparent,
                    startY = offset,
                    endY = offset + 100f,
                    tileMode = androidx.compose.ui.graphics.TileMode.Repeated
                )
            )
    )
}
