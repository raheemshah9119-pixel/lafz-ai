package com.lafzai.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val PureWhite = Color(0xFFFFFFFF)
val SkyBlue = Color(0xFF38BDF8)
val DeepTechBlue = Color(0xFF1677D2)
val SoftIceBlue = Color(0xFFF0F9FF)
val SurfaceBorder = Color(0xFFE0F2FE)
val InkPrimary = Color(0xFF0F172A)
val InkSecondary = Color(0xFF475569)

private val LafzLightColors = lightColorScheme(
    primary = DeepTechBlue,
    onPrimary = PureWhite,
    secondary = SkyBlue,
    onSecondary = InkPrimary,
    background = PureWhite,
    onBackground = InkPrimary,
    surface = PureWhite,
    onSurface = InkPrimary,
    surfaceVariant = SoftIceBlue,
    onSurfaceVariant = InkSecondary
)

@Composable
fun LafzTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LafzLightColors,
        content = content
    )
}
