package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = WhatsAppGreenAccent,
    onPrimary = Color.Black,
    primaryContainer = WhatsAppTealDark,
    onPrimaryContainer = Color.White,
    secondary = WhatsAppTealLight,
    onSecondary = Color.White,
    background = WhatsAppSurfaceDark,
    onBackground = Color.White,
    surface = WhatsAppHeaderDark,
    onSurface = Color.White,
    surfaceVariant = WhatsAppReceivedBubbleDark,
    onSurfaceVariant = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = WhatsAppTealDark,
    onPrimary = Color.White,
    primaryContainer = WhatsAppTealLight,
    onPrimaryContainer = Color.White,
    secondary = WhatsAppGreenAccent,
    onSecondary = Color.Black,
    background = Color(0xFFF0F2F5),
    onBackground = Color(0xFF111B21),
    surface = Color.White,
    onSurface = Color(0xFF111B21),
    surfaceVariant = Color(0xFFF7F8FA),
    onSurfaceVariant = Color(0xFF111B21)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Use our brand WhatsApp colors consistently
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
