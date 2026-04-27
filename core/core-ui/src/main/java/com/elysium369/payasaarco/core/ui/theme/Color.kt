package com.elysium369.payasaarco.core.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset

object PayasaColors {

    // PRIMARIOS NEÓN
    val NeonPurple       = Color(0xFFBF00FF)   // Morado eléctrico
    val NeonPurpleGlow   = Color(0xFF9900CC)   // Morado profundo
    val NeonTurquoise    = Color(0xFF00FFEF)   // Turquesa fosforescente
    val TurquoiseGlow    = Color(0xFF00CCBE)   // Turquesa saturado

    // FONDOS
    val DeepVoid         = Color(0xFF020012)   // Negro cosmos
    val MatrixBlack      = Color(0xFF000808)   // Negro con tinte turquesa
    val PurpleAbyss      = Color(0xFF0A0015)   // Abismo morado

    // ACENTOS
    val ChaosWhite       = Color(0xFFE8FFFD)   // Blanco con tinte turquesa
    val NeonPink         = Color(0xFFFF00C8)   // Magenta neón (acento secundario)
    val ElectricYellow   = Color(0xFFFFFF00)   // Amarillo eléctrico (alertas)

    // GRADIENTES CLAVE
    val GradientMain     = Brush.linearGradient(
        colors = listOf(NeonPurple, NeonTurquoise),
        start = Offset(0f, 0f), end = Offset(1f, 1f)
    )
    val GradientCard     = Brush.linearGradient(
        colors = listOf(Color(0x33BF00FF), Color(0x2200FFEF))
    )
    val GradientGlow     = Brush.radialGradient(
        colors = listOf(Color(0x88BF00FF), Color(0x0000FFEF), Color.Transparent)
    )
}
