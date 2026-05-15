package com.kavyakanaja.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = KanajaRuby,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFD9DE),
    onPrimaryContainer = Color(0xFF3E0712),
    secondary = KanajaLeaf,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCFEBDD),
    onSecondaryContainer = Color(0xFF082019),
    tertiary = KanajaGold,
    onTertiary = Color(0xFF2D2100),
    tertiaryContainer = Color(0xFFFFE4AA),
    onTertiaryContainer = Color(0xFF2D2100),
    background = KanajaPaper,
    onBackground = KanajaInk,
    surface = Color(0xFFFFFFFF),
    onSurface = KanajaInk,
    surfaceVariant = Color(0xFFF0E4D7),
    onSurfaceVariant = KanajaClay,
    outline = Color(0xFF86736A)
)

@Composable
fun KavyaKanajaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = KanajaTypography,
        content = content
    )
}
