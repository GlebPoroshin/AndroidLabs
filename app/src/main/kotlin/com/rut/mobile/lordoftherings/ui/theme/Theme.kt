package com.rut.mobile.lordoftherings.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.isSpecified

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
    fontScale: Float = 1f,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val scaledTypography = if (fontScale == 1f) Typography else Typography.scaled(fontScale)

    MaterialTheme(
        colorScheme = colorScheme,
        typography = scaledTypography,
        content = content,
    )
}

private fun Typography.scaled(scale: Float): Typography {
    fun TextStyle.scale(): TextStyle =
        copy(
            fontSize = fontSize.scale(scale),
            lineHeight = lineHeight.scale(scale),
        )

    return copy(
        displayLarge = displayLarge.scale(),
        displayMedium = displayMedium.scale(),
        displaySmall = displaySmall.scale(),
        headlineLarge = headlineLarge.scale(),
        headlineMedium = headlineMedium.scale(),
        headlineSmall = headlineSmall.scale(),
        titleLarge = titleLarge.scale(),
        titleMedium = titleMedium.scale(),
        titleSmall = titleSmall.scale(),
        bodyLarge = bodyLarge.scale(),
        bodyMedium = bodyMedium.scale(),
        bodySmall = bodySmall.scale(),
        labelLarge = labelLarge.scale(),
        labelMedium = labelMedium.scale(),
        labelSmall = labelSmall.scale(),
    )
}

private fun TextUnit.scale(factor: Float): TextUnit = if (isSpecified) this * factor else this
