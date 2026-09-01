package com.jsworld.android.correspondent.presentation.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.jsworld.android.correspondent.domain.model.WeatherCharacterState

/**
 * 캐릭터가 올라가는 히어로 영역의 날씨별 배경/전경 색.
 *
 * 캐릭터 일러스트가 주인공이라 배경은 채도를 낮춘 그라데이션으로만 날씨를 암시한다.
 * colorScheme 으로 표현하기 어려운(날씨 상태에 따라 바뀌는) 색이라 별도 팔레트로 둔다.
 */
@Immutable
data class WeatherSkin(
    val heroTop: Color,
    val heroBottom: Color,
    val onHero: Color,
    val onHeroMuted: Color,
    val accent: Color
)

@Immutable
data class WeatherPalette(
    val sunny: WeatherSkin,
    val cloudy: WeatherSkin,
    val rainy: WeatherSkin,
    val snowy: WeatherSkin,
    val hot: WeatherSkin,
    val cold: WeatherSkin
) {
    fun of(state: WeatherCharacterState): WeatherSkin = when (state) {
        WeatherCharacterState.SUNNY -> sunny
        WeatherCharacterState.CLOUDY -> cloudy
        WeatherCharacterState.RAINY -> rainy
        WeatherCharacterState.SNOWY -> snowy
        WeatherCharacterState.HOT -> hot
        WeatherCharacterState.COLD -> cold
    }
}

private val LightWeatherPalette = WeatherPalette(
    sunny = WeatherSkin(
        heroTop = Color(0xFFBFE3FF),
        heroBottom = Color(0xFFEDF7FF),
        onHero = Sky900,
        onHeroMuted = Sky700,
        accent = Apricot400
    ),
    cloudy = WeatherSkin(
        heroTop = Color(0xFFD6E0EC),
        heroBottom = Color(0xFFF2F5FA),
        onHero = Neutral800,
        onHeroMuted = Neutral600,
        accent = Neutral500
    ),
    rainy = WeatherSkin(
        heroTop = Color(0xFFC2D3ED),
        heroBottom = Color(0xFFEBF1F9),
        onHero = Sky900,
        onHeroMuted = Sky700,
        accent = Sky500
    ),
    snowy = WeatherSkin(
        heroTop = Color(0xFFDBEBF8),
        heroBottom = Color(0xFFF6FBFF),
        onHero = Sky800,
        onHeroMuted = Sky700,
        accent = Sky400
    ),
    hot = WeatherSkin(
        heroTop = Color(0xFFFFDBBE),
        heroBottom = Color(0xFFFFF5EA),
        onHero = Apricot900,
        onHeroMuted = Apricot700,
        accent = Apricot400
    ),
    cold = WeatherSkin(
        heroTop = Color(0xFFCEE1F5),
        heroBottom = Color(0xFFEFF6FD),
        onHero = Sky900,
        onHeroMuted = Sky700,
        accent = Sky400
    )
)

private val DarkWeatherPalette = WeatherPalette(
    sunny = WeatherSkin(
        heroTop = Color(0xFF1D3A5C),
        heroBottom = Color(0xFF13212E),
        onHero = Neutral100,
        onHeroMuted = Neutral300,
        accent = Apricot300
    ),
    cloudy = WeatherSkin(
        heroTop = Color(0xFF2A3440),
        heroBottom = Color(0xFF161D26),
        onHero = Neutral100,
        onHeroMuted = Neutral300,
        accent = Neutral300
    ),
    rainy = WeatherSkin(
        heroTop = Color(0xFF1B2E47),
        heroBottom = Color(0xFF121A24),
        onHero = Neutral100,
        onHeroMuted = Neutral300,
        accent = Sky300
    ),
    snowy = WeatherSkin(
        heroTop = Color(0xFF223546),
        heroBottom = Color(0xFF141C25),
        onHero = Neutral100,
        onHeroMuted = Neutral300,
        accent = Sky200
    ),
    hot = WeatherSkin(
        heroTop = Color(0xFF43301D),
        heroBottom = Color(0xFF1F1811),
        onHero = Neutral100,
        onHeroMuted = Apricot200,
        accent = Apricot300
    ),
    cold = WeatherSkin(
        heroTop = Color(0xFF1C3247),
        heroBottom = Color(0xFF111A24),
        onHero = Neutral100,
        onHeroMuted = Neutral300,
        accent = Sky300
    )
)

internal fun weatherPalette(darkTheme: Boolean): WeatherPalette =
    if (darkTheme) DarkWeatherPalette else LightWeatherPalette

val LocalWeatherPalette = staticCompositionLocalOf { LightWeatherPalette }
