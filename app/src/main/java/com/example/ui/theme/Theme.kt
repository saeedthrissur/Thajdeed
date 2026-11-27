package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

fun parseHexToColor(hex: String, defaultColor: Color): Color {
    return try {
        val cleanHex = hex.trim().replace("#", "")
        if (cleanHex.length == 6) {
            Color(android.graphics.Color.parseColor("#$cleanHex"))
        } else if (cleanHex.length == 8) {
            Color(android.graphics.Color.parseColor("#$cleanHex"))
        } else {
            defaultColor
        }
    } catch (e: Exception) {
        defaultColor
    }
}

@Composable
fun MahalluTheme(
    themeMode: String = "device", // "light", "dark", "amoled", "device"
    primaryColorHex: String = "#006644",
    secondaryColorHex: String = "#D4A373",
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        "light" -> false
        "dark" -> true
        "amoled" -> true
        else -> isSystemInDarkTheme()
    }

    val primaryColor = parseHexToColor(primaryColorHex, Color(0xFF006644))
    val secondaryColor = parseHexToColor(secondaryColorHex, Color(0xFFD4A373))
    val tertiaryColor = primaryColor.copy(alpha = 0.8f)

    val colors = if (darkTheme) {
        val isAmoled = themeMode == "amoled"
        darkColorScheme(
            primary = primaryColor,
            secondary = secondaryColor,
            tertiary = tertiaryColor,
            background = if (isAmoled) Color(0xFF000000) else Color(0xFF121A16),
            surface = if (isAmoled) Color(0xFF0C1310) else Color(0xFF1B2620),
            onBackground = Color(0xFFE2E3DF),
            onSurface = Color(0xFFE2E3DF),
            surfaceVariant = if (isAmoled) Color(0xFF141D1A) else Color(0xFF27352F),
            onSurfaceVariant = Color(0xFFC0C9C3),
            primaryContainer = primaryColor.copy(alpha = 0.3f),
            onPrimaryContainer = Color(0xFFECEFF1),
            error = Color(0xFFBA1A1A)
        )
    } else {
        lightColorScheme(
            primary = primaryColor,
            secondary = secondaryColor,
            tertiary = tertiaryColor,
            background = Color(0xFFF4F7F5),
            surface = Color(0xFFFFFFFF),
            onBackground = Color(0xFF191C1B),
            onSurface = Color(0xFF191C1B),
            surfaceVariant = Color(0xFFE5EBE6),
            onSurfaceVariant = Color(0xFF404944),
            primaryContainer = primaryColor.copy(alpha = 0.15f),
            onPrimaryContainer = primaryColor,
            error = Color(0xFFBA1A1A)
        )
    }

    MaterialTheme(
        colorScheme = colors,
        typography = Typography,
        content = content
    )
}

