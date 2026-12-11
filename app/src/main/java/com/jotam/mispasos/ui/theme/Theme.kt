package com.jotam.mispasos.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// FORJA: fragua oscura con acentos de brasa (naranja), ámbar y verde forja
private val ForgeDark = darkColorScheme(
    primary = Color(0xFFFF5C1F),          // brasa
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF3A1503),
    onPrimaryContainer = Color(0xFFFFD3BC),
    secondary = Color(0xFFE8A23C),        // ámbar
    onSecondary = Color(0xFF2C1D00),
    secondaryContainer = Color(0xFF3B2A08),
    onSecondaryContainer = Color(0xFFFFDFAB),
    tertiary = Color(0xFF2FA97C),         // verde forja
    onTertiary = Color(0xFF00291A),
    tertiaryContainer = Color(0xFF0B3A29),
    onTertiaryContainer = Color(0xFFA8EFD0),
    background = Color(0xFF0E0F12),
    onBackground = Color(0xFFECEDEF),
    surface = Color(0xFF0E0F12),
    onSurface = Color(0xFFECEDEF),
    surfaceVariant = Color(0xFF23262E),
    onSurfaceVariant = Color(0xFF9AA0AC),
    outline = Color(0xFF2F333C),
    surfaceContainerLowest = Color(0xFF121317),
    surfaceContainerLow = Color(0xFF16181E),   // tarjetas
    surfaceContainer = Color(0xFF14161B),      // barra de navegación
    surfaceContainerHigh = Color(0xFF1C1F26),
    surfaceContainerHighest = Color(0xFF23262E)
)

// Versión clara: taller iluminado, mismos acentos
private val ForgeLight = lightColorScheme(
    primary = Color(0xFFC94A0D),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFDBCB),
    onPrimaryContainer = Color(0xFF3A1503),
    secondary = Color(0xFF9A6A1B),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFE9C6),
    onSecondaryContainer = Color(0xFF2C1D00),
    tertiary = Color(0xFF1D7A57),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFBDEED8),
    onTertiaryContainer = Color(0xFF00291A),
    background = Color(0xFFFAF7F5),
    onBackground = Color(0xFF1C1B1A),
    surface = Color(0xFFFAF7F5),
    onSurface = Color(0xFF1C1B1A),
    surfaceVariant = Color(0xFFEEE8E4),
    onSurfaceVariant = Color(0xFF6B6660),
    outline = Color(0xFFD5CEC8),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFF3EEEA),
    surfaceContainerHigh = Color(0xFFEDE7E2),
    surfaceContainerHighest = Color(0xFFEEE8E4)
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun MisPasosTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) ForgeDark else ForgeLight,
        shapes = AppShapes,
        content = content
    )
}
