package com.oyu.ioslauncher.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val LauncherColorScheme = darkColorScheme(
    primary = AccentBlue,
    background = WallpaperTop,
    surface = DrawerBackground,
    onBackground = TextPrimary,
    onSurface = TextPrimary
)

@Composable
fun IOSLauncherTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LauncherColorScheme,
        typography = LauncherTypography,
        content = content
    )
}
