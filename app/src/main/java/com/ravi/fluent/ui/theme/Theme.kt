package com.ravi.fluent.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val FluentBlue = Color(0xFF2457A6)
private val FluentBlueDark = Color(0xFF9DBEFF)

private val LightColors = lightColorScheme(
    primary = FluentBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE5EDFA),
    onPrimaryContainer = Color(0xFF17345F),
    secondary = Color(0xFF52657F),
    secondaryContainer = Color(0xFFE8EEF7),
    onSecondaryContainer = Color(0xFF24364F),
    background = Color(0xFFF7F8FA),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFEDF0F4),
    onBackground = Color(0xFF182230),
    onSurface = Color(0xFF182230),
    onSurfaceVariant = Color(0xFF647184),
    outline = Color(0xFFB8C1CE)
)

private val DarkColors = darkColorScheme(
    primary = FluentBlueDark,
    onPrimary = Color(0xFF10284C),
    primaryContainer = Color(0xFF234779),
    onPrimaryContainer = Color(0xFFE0EAFF),
    secondary = Color(0xFFB8C7DD),
    secondaryContainer = Color(0xFF293A52),
    onSecondaryContainer = Color(0xFFDCE6F5),
    background = Color(0xFF111820),
    surface = Color(0xFF19232E),
    surfaceVariant = Color(0xFF293541),
    onBackground = Color(0xFFEAF0F6),
    onSurface = Color(0xFFEAF0F6),
    onSurfaceVariant = Color(0xFFB3C0CE),
    outline = Color(0xFF596777)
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
