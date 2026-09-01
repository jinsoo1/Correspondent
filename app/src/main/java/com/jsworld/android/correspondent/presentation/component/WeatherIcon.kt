package com.jsworld.android.correspondent.presentation.component

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.FilterDrama
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import com.jsworld.android.correspondent.domain.model.PrecipitationType
import com.jsworld.android.correspondent.domain.model.SkyStatus
import com.jsworld.android.correspondent.presentation.theme.Apricot400
import com.jsworld.android.correspondent.presentation.theme.Sizes
import com.jsworld.android.correspondent.presentation.theme.Sky300
import com.jsworld.android.correspondent.presentation.theme.Sky400
import com.jsworld.android.correspondent.presentation.theme.Sky500

/**
 * 날씨 아이콘.
 *
 * 이모지(☀️⛅☔)를 쓰던 자리를 벡터 아이콘으로 바꿨다. 이모지는 기기·OS 폰트마다
 * 모양과 크기가 달라져서 정렬이 흔들리고, 캐릭터 일러스트 톤과도 맞지 않는다.
 */
fun weatherIconOf(
    precipitationType: PrecipitationType,
    skyStatus: SkyStatus
): ImageVector = when (precipitationType) {
    PrecipitationType.RAIN,
    PrecipitationType.SHOWER -> Icons.Default.WaterDrop

    PrecipitationType.SNOW -> Icons.Default.AcUnit

    PrecipitationType.RAIN_SNOW -> Icons.Default.Grain

    PrecipitationType.NONE,
    PrecipitationType.UNKNOWN -> skyStatus.toIcon()
}

private fun SkyStatus.toIcon(): ImageVector = when (this) {
    SkyStatus.SUNNY -> Icons.Default.WbSunny
    SkyStatus.CLOUDY -> Icons.Default.FilterDrama
    SkyStatus.OVERCAST -> Icons.Default.Cloud
    SkyStatus.RAIN -> Icons.Default.WaterDrop
    SkyStatus.SNOW -> Icons.Default.AcUnit
    SkyStatus.SLEET -> Icons.Default.Grain
    SkyStatus.UNKNOWN -> Icons.Default.Thermostat
}

/** 아이콘 색. 비는 파랑, 눈은 옅은 파랑, 맑음은 살구 — 한눈에 구분되도록. */
fun weatherIconTintOf(
    precipitationType: PrecipitationType,
    skyStatus: SkyStatus,
    fallback: Color
): Color = when (precipitationType) {
    PrecipitationType.RAIN,
    PrecipitationType.SHOWER -> Sky500

    PrecipitationType.SNOW -> Sky300

    PrecipitationType.RAIN_SNOW -> Sky400

    PrecipitationType.NONE,
    PrecipitationType.UNKNOWN -> when (skyStatus) {
        SkyStatus.SUNNY -> Apricot400
        SkyStatus.RAIN -> Sky500
        SkyStatus.SNOW -> Sky300
        SkyStatus.SLEET -> Sky400
        else -> fallback
    }
}

@Composable
fun WeatherIcon(
    precipitationType: PrecipitationType,
    skyStatus: SkyStatus,
    modifier: Modifier = Modifier,
    size: Dp = Sizes.iconLg,
    tint: Color = weatherIconTintOf(
        precipitationType = precipitationType,
        skyStatus = skyStatus,
        fallback = MaterialTheme.colorScheme.outline
    )
) {
    Icon(
        imageVector = weatherIconOf(precipitationType, skyStatus),
        contentDescription = null,
        modifier = modifier.size(size),
        tint = tint
    )
}
