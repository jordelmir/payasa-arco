package com.elysium369.payasaarco.feature.lyrics

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.elysium369.payasaarco.core.ui.theme.PayasaColors
import kotlinx.coroutines.launch

data class LyricLine(
    val timestamp: Long,
    val text: String
)

@Composable
fun LyricsScreen(
    lyrics: List<LyricLine>,
    currentPosition: Long,
    onLineClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    
    // Find active line
    val activeIndex = lyrics.indexOfLast { it.timestamp <= currentPosition }
        .coerceAtLeast(0)

    LaunchedEffect(activeIndex) {
        if (activeIndex >= 0) {
            coroutineScope.launch {
                listState.animateScrollToItem(activeIndex)
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = 300.dp), // Center effect
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            itemsIndexed(lyrics) { index, line ->
                val isActive = index == activeIndex
                val color by animateColorAsState(
                    targetValue = if (isActive) PayasaColors.NeonTurquoise else PayasaColors.ChaosWhite.copy(alpha = 0.4f),
                    label = "color"
                )
                val fontSize = if (isActive) 28.sp else 20.sp
                val fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal

                Text(
                    text = line.text,
                    color = color,
                    fontSize = fontSize,
                    fontWeight = fontWeight,
                    fontStyle = FontStyle.Italic,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp, horizontal = 24.dp)
                )
            }
        }
    }
}
