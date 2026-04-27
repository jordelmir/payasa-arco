package com.elysium369.payasaarco.feature.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.elysium369.payasaarco.core.ui.theme.PayasaColors

@Composable
fun StatsScreen(
    totalTimeListened: String,
    totalPlays: Int,
    mostPlayedArtist: String,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item {
            Text(
                text = "PAYASA INSIGHTS",
                style = MaterialTheme.typography.labelSmall,
                color = PayasaColors.NeonTurquoise,
                letterSpacing = 4.sp
            )
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                StatCard(
                    label = "TOTAL TIME",
                    value = totalTimeListened,
                    icon = Icons.Default.Timer,
                    color = PayasaColors.NeonPurple,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = "TOTAL PLAYS",
                    value = "$totalPlays",
                    icon = Icons.Default.BarChart,
                    color = PayasaColors.NeonTurquoise,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            StatCard(
                label = "MOST PLAYED ARTIST",
                value = mostPlayedArtist,
                icon = Icons.Default.History,
                color = PayasaColors.NeonPink,
                modifier = Modifier.fillMaxWidth()
            )
        }
        
        item {
            // Visual Heatmap Placeholder
            Text("WEEKLY ACTIVITY", color = PayasaColors.ChaosWhite, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(16.dp))
            ActivityHeatmap()
        }
    }
}

@Composable
fun StatCard(
    label: String,
    value: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = PayasaColors.MatrixBlack,
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text(label, color = color, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text(value, color = PayasaColors.ChaosWhite, fontSize = 20.sp, fontWeight = FontWeight.Black)
        }
    }
}

@Composable
fun ActivityHeatmap() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        repeat(7) { day ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(
                        brush = Brush.verticalGradient(
                            listOf(
                                PayasaColors.NeonTurquoise.copy(alpha = (0.2f + (day * 0.1f))),
                                Color.Transparent
                            )
                        ),
                        shape = RoundedCornerShape(4.dp)
                    )
            )
        }
    }
}
