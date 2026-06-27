package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = BrandPurpleDark,
    onPrimary = Color(0xFF381E72),
    primaryContainer = BrandPurpleContainerDark,
    onPrimaryContainer = BrandOnPurpleContainerDark,
    secondary = BrandOrangeDark,
    onSecondary = Color(0xFF451E00),
    tertiary = GoldDark,
    onTertiary = Color(0xFF332500),
    background = BrandBackgroundDark,
    onBackground = BrandOnSurfaceDark,
    surface = BrandSurfaceDark,
    onSurface = BrandOnSurfaceDark,
    surfaceVariant = BrandPurpleContainerDark,
    onSurfaceVariant = BrandOnSurfaceVariantDark,
    outline = BrandOutlineDark
)

private val LightColorScheme = lightColorScheme(
    primary = BrandPurpleLight,
    onPrimary = Color.White,
    primaryContainer = BrandPurpleContainerLight,
    onPrimaryContainer = BrandOnPurpleContainerLight,
    secondary = BrandOrangeLight,
    onSecondary = Color.White,
    tertiary = GoldLight,
    onTertiary = Color(0xFF261A00),
    background = BrandBackgroundLight,
    onBackground = BrandOnSurfaceLight,
    surface = BrandSurfaceLight,
    onSurface = BrandOnSurfaceLight,
    surfaceVariant = BrandSurfaceLight,
    onSurfaceVariant = BrandOnSurfaceVariantLight,
    outline = BrandOutlineLight
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // We set dynamicColor to false by default to keep the official council branding colors
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
