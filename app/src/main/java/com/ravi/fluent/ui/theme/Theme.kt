package com.ravi.fluent.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val FluentBlue = Color(0xFF2457C5)
private val FluentBlueDark = Color(0xFF9DB8FF)

private val LightColors = lightColorScheme(
    primary = FluentBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE4ECFF),
    onPrimaryContainer = Color(0xFF102D68),
    secondary = Color(0xFF52627D),
    background = Color(0xFFF5F7FB),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFE9EDF5),
    onBackground = Color(0xFF172033),
    onSurface = Color(0xFF172033),
    onSurfaceVariant = Color(0xFF68748A)
)

private val DarkColors = darkColorScheme(
    primary = FluentBlueDark,
    onPrimary = Color(0xFF08245C),
    primaryContainer = Color(0xFF193A78),
    onPrimaryContainer = Color(0xFFDCE6FF),
    secondary = Color(0xFFB7C5E1),
    background = Color(0xFF101522),
    surface = Color(0xFF192131),
    surfaceVariant = Color(0xFF293449),
    onBackground = Color(0xFFE8EDF7),
    onSurface = Color(0xFFE8EDF7),
    onSurfaceVariant = Color(0xFFB0BCD0)
)

@Composable
fun FluentTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
