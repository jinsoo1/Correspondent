package com.jsworld.android.correspondent.presentation.theme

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

private val LightColorScheme = lightColorScheme(
    primary = SkyBlue,
    onPrimary = Color.White,
    primaryContainer = SkyBlueLight,
    onPrimaryContainer = SkyBlueDark,

    secondary = SoftGreen,
    onSecondary = Color.White,
    secondaryContainer = SoftGreenLight,
    onSecondaryContainer = TextDark,

    tertiary = WarmYellow,
    onTertiary = TextDark,
    tertiaryContainer = WarmYellowLight,
    onTertiaryContainer = TextDark,

    background = Color(0xFFFAFCFF),
    onBackground = TextDark,

    surface = Color.White,
    onSurface = TextDark,

    surfaceVariant = CloudGray,
    onSurfaceVariant = TextGray,

    error = ErrorRed,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF90CAF9),
    onPrimary = Color(0xFF00344F),
    primaryContainer = Color(0xFF0B4F8A),
    onPrimaryContainer = Color(0xFFE3F2FF),

    secondary = Color(0xFFA5D6A7),
    onSecondary = Color(0xFF123414),
    secondaryContainer = Color(0xFF245127),
    onSecondaryContainer = Color(0xFFEAF9E3),

    tertiary = Color(0xFFFFD980),
    onTertiary = Color(0xFF3A2A00),
    tertiaryContainer = Color(0xFF5C4300),
    onTertiaryContainer = Color(0xFFFFF3D6),

    background = Color(0xFF101820),
    onBackground = Color(0xFFEAF0F6),

    surface = Color(0xFF182430),
    onSurface = Color(0xFFEAF0F6),

    surfaceVariant = Color(0xFF263544),
    onSurfaceVariant = Color(0xFFB8C4D0),

    error = Color(0xFFFF8A80),
    onError = Color(0xFF3A0000)
)

@Composable
fun CorrespondentTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context)
            else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}