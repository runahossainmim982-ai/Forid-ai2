package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = LightMintPrimary,
    secondary = SoftGreenSecondary,
    tertiary = DarkMintTertiary,
    background = DarkBackground,
    surface = DarkSurface,
    onPrimary = TextDarkGreen,
    onSecondary = TextDarkGreen,
    onTertiary = TextWhite,
    onBackground = TextWhite,
    onSurface = TextWhite,
    error = ErrorRed
)

private val LightColorScheme = lightColorScheme(
    primary = ForestGreenPrimary,
    secondary = EmeraldGreenSecondary,
    tertiary = SoftMintTertiary,
    background = OrganicBackground,
    surface = OrganicSurface,
    onPrimary = TextWhite,
    onSecondary = TextWhite,
    onTertiary = TextDarkGreen,
    onBackground = TextDarkGreen,
    onSurface = TextDarkGreen,
    error = ErrorRed
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Keep dynamicColor false by default to respect user's requested green theme branding
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
