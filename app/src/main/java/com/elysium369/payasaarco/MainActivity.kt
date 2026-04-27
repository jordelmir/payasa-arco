package com.elysium369.payasaarco

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.elysium369.payasaarco.core.ui.components.MatrixRainView
import com.elysium369.payasaarco.core.ui.theme.PayasaArcoTheme
import dagger.hilt.android.AndroidEntryPoint

import androidx.compose.runtime.*
import com.elysium369.payasaarco.core.ui.effects.ScanLineOverlay

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var clickCount by remember { mutableIntStateOf(0) }
            var isBeastMode by remember { mutableStateOf(false) }

            PayasaArcoTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                        // Matrix Rain Background
                        AndroidView(
                            factory = { context ->
                                MatrixRainView(context).apply {
                                    startAnimation()
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                        
                        ScanLineOverlay()

                        // App Content
                        Box(modifier = Modifier.fillMaxSize()) {
                            MainScreen(
                                isBeastMode = isBeastMode,
                                onIconClick = {
                                    clickCount++
                                    if (clickCount >= 10) {
                                        isBeastMode = true
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MainScreen(isBeastMode: Boolean, onIconClick: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
    ) {
        // App Icon Placeholder for clicks
        Surface(
            onClick = onIconClick,
            color = Color.Transparent,
            modifier = Modifier.size(100.dp)
        ) {
            Text("🤡", fontSize = 64.sp)
        }
        
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = if (isBeastMode) "¡MODO BESTIA ACTIVADO! 🤡" else "PAYASA ARCO",
            style = MaterialTheme.typography.headlineLarge,
            color = if (isBeastMode) PayasaColors.NeonPink else MaterialTheme.colorScheme.primary
        )
    }
}
