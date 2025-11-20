package com.rut.mobile.lordoftherings.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme =
    darkColorScheme(
        primary = DeepForest,
        onPrimary = Color.White,
        secondary = GoldenUmber,
        onSecondary = Color.Black,
        tertiary = DarkMossTertiary,
        background = SurfaceDark,
        onBackground = Color(0xFFECECEC),
        surface = SurfaceDark,
        onSurface = Color(0xFFECECEC),
        surfaceVariant = Charcoal,
        onSurfaceVariant = SlateGray,
        outline = OutlineDark,
    )

private val LightColorScheme =
    lightColorScheme(
        primary = MeadowDeepGreen,
        onPrimary = Color.White,
        secondary = GoldenAmber,
        onSecondary = Color.Black,
        tertiary = MossTertiary,
        background = SurfaceLight,
        onBackground = Color(0xFF1D1B16),
        surface = OffWhite,
        onSurface = Color(0xFF1D1B16),
        surfaceVariant = StoneGray,
        onSurfaceVariant = Color(0xFF2F2F2F),
        outline = OutlineLight,
    )

@Composable
fun LordOfTheRingsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}
