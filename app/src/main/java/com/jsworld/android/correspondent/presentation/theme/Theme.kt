package com.jsworld.android.correspondent.presentation.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

/**
 * M3 색 역할을 **전부** 지정한다.
 *
 * 일부만 지정하면 나머지는 M3 기본 보라 팔레트로 폴백해서, `colors`를 넘기지 않은
 * 카드가 연분홍(surfaceContainerLow 기본값)으로 뜨거나 테두리가 보라끼 도는 회색
 * (outline 기본값)이 되는 문제가 생긴다. 새 역할을 쓰기 전에 여기 값이 있는지 확인할 것.
 */
private val LightColorScheme = lightColorScheme(
    primary = Sky600,
    onPrimary = Neutral0,
    primaryContainer = Sky100,
    onPrimaryContainer = Sky800,
    inversePrimary = Sky300,

    secondary = Apricot600,
    onSecondary = Neutral0,
    secondaryContainer = Apricot100,
    onSecondaryContainer = Apricot800,

    tertiary = Mint600,
    onTertiary = Neutral0,
    tertiaryContainer = Mint100,
    onTertiaryContainer = Mint800,

    background = Neutral50,
    onBackground = Neutral800,

    surface = Neutral0,
    onSurface = Neutral800,
    surfaceVariant = Neutral100,
    onSurfaceVariant = Neutral600,
    surfaceTint = Sky500,

    surfaceBright = Neutral0,
    surfaceDim = Neutral200,
    surfaceContainerLowest = Neutral0,
    surfaceContainerLow = Neutral25,
    surfaceContainer = Neutral50,
    surfaceContainerHigh = Neutral100,
    surfaceContainerHighest = Neutral200,

    inverseSurface = Neutral800,
    inverseOnSurface = Neutral50,

    error = Coral500,
    onError = Neutral0,
    errorContainer = Coral100,
    onErrorContainer = Coral700,

    outline = Neutral400,
    outlineVariant = Neutral200,
    scrim = Color.Black
)

private val DarkColorScheme = darkColorScheme(
    primary = Sky300,
    onPrimary = Sky900,
    primaryContainer = Sky800,
    onPrimaryContainer = Sky100,
    inversePrimary = Sky600,

    secondary = Apricot300,
    onSecondary = Apricot900,
    secondaryContainer = Apricot800,
    onSecondaryContainer = Apricot100,

    tertiary = Mint300,
    onTertiary = Mint900,
    tertiaryContainer = Mint800,
    onTertiaryContainer = Mint100,

    background = Neutral900,
    onBackground = Neutral100,

    surface = Neutral850,
    onSurface = Neutral100,
    surfaceVariant = Neutral750,
    onSurfaceVariant = Neutral300,
    surfaceTint = Sky300,

    surfaceBright = Neutral700,
    surfaceDim = Neutral900,
    surfaceContainerLowest = Neutral900,
    surfaceContainerLow = Neutral850,
    surfaceContainer = Neutral800,
    surfaceContainerHigh = Neutral750,
    surfaceContainerHighest = Neutral700,

    inverseSurface = Neutral100,
    inverseOnSurface = Neutral800,

    error = Coral300,
    onError = Coral900,
    errorContainer = Coral700,
    onErrorContainer = Coral100,

    outline = Neutral500,
    outlineVariant = Neutral700,
    scrim = Color.Black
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

    CompositionLocalProvider(
        LocalWeatherPalette provides weatherPalette(darkTheme)
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            content = content
        )
    }
}
