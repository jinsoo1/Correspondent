package com.jsworld.android.correspondent.presentation.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.jsworld.android.correspondent.BuildConfig
import com.jsworld.android.correspondent.core.AdConfig
import com.jsworld.android.correspondent.domain.ComfortIndexCalculator
import com.jsworld.android.correspondent.domain.model.CharacterType
import com.jsworld.android.correspondent.domain.model.HourlyWeatherInfo
import com.jsworld.android.correspondent.domain.model.KmaApiErrorInfo
import com.jsworld.android.correspondent.domain.model.PrecipitationType
import com.jsworld.android.correspondent.domain.model.RegionInfo
import com.jsworld.android.correspondent.domain.model.WeatherCharacterState
import com.jsworld.android.correspondent.presentation.component.AppBadge
import com.jsworld.android.correspondent.presentation.component.AppCard
import com.jsworld.android.correspondent.presentation.component.AppFilterChip
import com.jsworld.android.correspondent.presentation.component.AppSectionCard
import com.jsworld.android.correspondent.presentation.component.ChipEmphasis
import com.jsworld.android.correspondent.presentation.component.BubbleTail
import com.jsworld.android.correspondent.presentation.component.SpeechBubbleShape
import com.jsworld.android.correspondent.presentation.component.WeatherCharacterImage
import com.jsworld.android.correspondent.presentation.component.WeatherIcon
import com.jsworld.android.correspondent.presentation.model.CommuteComparison
import com.jsworld.android.correspondent.presentation.model.CommuteRegionWeather
import com.jsworld.android.correspondent.presentation.model.DayTempUiModel
import com.jsworld.android.correspondent.presentation.model.HomeRecommendationUiModel
import com.jsworld.android.correspondent.presentation.model.HomeUiState
import com.jsworld.android.correspondent.presentation.model.HomeWeatherUiModel
import com.jsworld.android.correspondent.presentation.model.OutfitTimeSlot
import com.jsworld.android.correspondent.presentation.model.TimeOutfitRecommendationUiModel
import com.jsworld.android.correspondent.presentation.theme.AppTextStyle
import com.jsworld.android.correspondent.presentation.theme.LocalWeatherPalette
import com.jsworld.android.correspondent.presentation.theme.Radius
import com.jsworld.android.correspondent.presentation.theme.Sizes
import com.jsworld.android.correspondent.presentation.theme.Spacing
import com.jsworld.android.correspondent.presentation.theme.WeatherSkin
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onRetryClick: () -> Unit,
    onClickSettings: () -> Unit,
    onClickRegionSelect: () -> Unit,
    onSelectRegion: (String) -> Unit,
    onKeepCommuteToday: () -> Unit,
    onPauseCommuteToday: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            HomeTopBar(
                regionName = uiState.regionName,
                onClickSettings = onClickSettings,
                onClickRegionSelect = onClickRegionSelect
            )
        },
        bottomBar = {
            AdBanner(productionAdUnitId = AdConfig.PROD_MAIN_BANNER)
        }
    ) { innerPadding ->
        when {
            uiState.regionName.isBlank() -> HomeRegionEmptyContent(
                selectedCharacter = uiState.selectedCharacter,
                onClickRegionSelect = onClickRegionSelect,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )

            uiState.isLoading -> HomeLoadingContent(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )

            uiState.errorInfo != null -> HomeErrorContent(
                errorInfo = uiState.errorInfo,
                onRetryClick = onRetryClick,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )

            uiState.weather != null && uiState.recommendation != null -> HomeSuccessContent(
                weather = uiState.weather,
                recommendation = uiState.recommendation,
                selectedCharacter = uiState.selectedCharacter,
                hourlyForecasts = uiState.hourlyForecasts,
                favoriteRegions = uiState.favoriteRegions,
                selectedRegionId = uiState.selectedRegionId,
                onSelectRegion = onSelectRegion,
                commuteComparison = uiState.commuteComparison,
                contentPadding = innerPadding
            )

            else -> HomeRegionEmptyContent(
                selectedCharacter = uiState.selectedCharacter,
                onClickRegionSelect = onClickRegionSelect,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
        }

        if (uiState.showWeekendCommuteDialog) {
            WeekendCommuteDialog(
                onKeep = onKeepCommuteToday,
                onPauseToday = onPauseCommuteToday
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeTopBar(
    regionName: String,
    onClickSettings: () -> Unit,
    onClickRegionSelect: () -> Unit
) {
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
        ),
        title = {
            RegionSelectorButton(
                regionName = regionName,
                onClick = onClickRegionSelect
            )
        },
        actions = {
            IconButton(onClick = onClickSettings) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "설정",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    )
}

@Composable
private fun RegionSelectorButton(
    regionName: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(Radius.pill),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier.padding(
                start = Spacing.md,
                end = Spacing.sm,
                top = Spacing.sm,
                bottom = Spacing.sm
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
        ) {
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = null,
                modifier = Modifier.size(Sizes.iconMd),
                tint = MaterialTheme.colorScheme.primary
            )

            Text(
                text = regionName.ifBlank { "지역 선택" },
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Icon(
                imageVector = Icons.Default.ExpandMore,
                contentDescription = null,
                modifier = Modifier.size(Sizes.iconMd),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun HomeSuccessContent(
    weather: HomeWeatherUiModel,
    recommendation: HomeRecommendationUiModel,
    hourlyForecasts: List<HourlyWeatherInfo>,
    selectedCharacter: CharacterType,
    favoriteRegions: List<RegionInfo>,
    selectedRegionId: String?,
    onSelectRegion: (String) -> Unit,
    commuteComparison: CommuteComparison?,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = Spacing.screenHorizontal,
            top = contentPadding.calculateTopPadding() + Spacing.sm,
            end = Spacing.screenHorizontal,
            bottom = contentPadding.calculateBottomPadding() + Spacing.xxl
        ),
        verticalArrangement = Arrangement.spacedBy(Spacing.betweenCards)
    ) {
        if (favoriteRegions.size >= 2) {
            item {
                RegionQuickSwitchChips(
                    regions = favoriteRegions,
                    selectedRegionId = selectedRegionId,
                    onSelectRegion = onSelectRegion
                )
            }
        }

        item {
            WeatherHeroCard(
                weather = weather,
                recommendation = recommendation,
                selectedCharacter = selectedCharacter
            )
        }

        if (commuteComparison != null) {
            item {
                CommuteComparisonCard(comparison = commuteComparison)
            }
        }

        item {
            TodayFlowCard(
                dayTemps = weather.dayTemps,
                highTempText = weather.highTempText,
                lowTempText = weather.lowTempText,
                hourlyForecasts = hourlyForecasts
            )
        }

        item {
            OutfitCard(
                recommendation = recommendation
            )
        }

        if (recommendation.reasons.isNotEmpty()) {
            item {
                RecommendationReasonCard(reasons = recommendation.reasons)
            }
        }

        item {
            WeatherSourceSection(sourceText = weather.sourceText)
        }
    }
}

// ─────────────────────────────────────────────────────────────
// 히어로 — 캐릭터가 주인공. 날씨는 배경 그라데이션과 큰 기온으로 받쳐준다.
// ─────────────────────────────────────────────────────────────

@Composable
private fun WeatherHeroCard(
    weather: HomeWeatherUiModel,
    recommendation: HomeRecommendationUiModel,
    selectedCharacter: CharacterType,
    modifier: Modifier = Modifier
) {
    val skin = LocalWeatherPalette.current.of(weather.characterState)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Radius.xl),
        color = Color.Transparent
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        listOf(skin.heroTop, skin.heroBottom)
                    )
                )
                .padding(Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg)
        ) {
            if (recommendation.timeBasedNotice.isNotBlank()) {
                AppBadge(
                    text = recommendation.timeBasedNotice,
                    containerColor = skin.onHero.copy(alpha = 0.08f),
                    contentColor = skin.onHero
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                HeroTemperatureBlock(
                    weather = weather,
                    skin = skin,
                    modifier = Modifier.weight(1f)
                )

                WeatherCharacterImage(
                    characterType = selectedCharacter,
                    weatherState = weather.characterState,
                    modifier = Modifier
                        .weight(1.1f)
                        .heightIn(max = Sizes.heroCharacter)
                        .aspectRatio(1f)
                )
            }

            HeroSpeechBubble(
                headline = recommendation.headline,
                subMessage = recommendation.subMessage
            )
        }
    }
}

@Composable
private fun HeroTemperatureBlock(
    weather: HomeWeatherUiModel,
    skin: WeatherSkin,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Spacing.xs)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = weather.temperatureText,
                style = AppTextStyle.heroTemperature,
                color = skin.onHero
            )

            Spacer(Modifier.width(Spacing.sm))

            WeatherIcon(
                precipitationType = weather.precipitationType,
                skyStatus = weather.skyStatus,
                size = Sizes.iconXl,
                tint = skin.accent
            )
        }

        Text(
            text = "${weather.weatherText} · 체감 ${weather.feelsLikeText}",
            style = MaterialTheme.typography.titleSmall,
            color = skin.onHero
        )

        Text(
            text = "최고 ${weather.highTempText} · 최저 ${weather.lowTempText}",
            style = MaterialTheme.typography.bodySmall,
            color = skin.onHeroMuted
        )
    }
}

@Composable
private fun HeroSpeechBubble(
    headline: String,
    subMessage: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        // 꼬리가 위(오른쪽 캐릭터 아래)를 향한다. 0.74 는 캐릭터 가로 중심.
        shape = SpeechBubbleShape(
            tail = BubbleTail.TOP,
            tailPositionRatio = 0.74f
        ),
        color = MaterialTheme.colorScheme.surface,
        // 다크에서 surface 와 히어로 그라데이션 아래쪽 색이 거의 같아 말풍선 경계가
        // 사라진다. 테두리로 윤곽을 남긴다.
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(
                start = Spacing.lg,
                top = Spacing.lg + Spacing.xs,
                end = Spacing.lg,
                bottom = Spacing.lg
            ),
            verticalArrangement = Arrangement.spacedBy(Spacing.xs)
        ) {
            Text(
                text = headline,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (subMessage.isNotBlank()) {
                Text(
                    text = subMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// 지역 빠른 전환
// ─────────────────────────────────────────────────────────────

@Composable
private fun RegionQuickSwitchChips(
    regions: List<RegionInfo>,
    selectedRegionId: String?,
    onSelectRegion: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        items(regions, key = { it.id }) { region ->
            val selected = region.id == selectedRegionId

            AppFilterChip(
                text = region.level2.ifBlank { region.displayName },
                selected = selected,
                onClick = { if (!selected) onSelectRegion(region.id) },
                emphasis = ChipEmphasis.Strong
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────
// 출퇴근 비교
// ─────────────────────────────────────────────────────────────

@Composable
private fun CommuteComparisonCard(
    comparison: CommuteComparison,
    modifier: Modifier = Modifier
) {
    AppSectionCard(
        title = "출퇴근 날씨",
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            CommuteRegionColumn(
                data = comparison.departure,
                highlighted = !comparison.focusIsArrival,
                modifier = Modifier.weight(1f)
            )

            CommuteRegionColumn(
                data = comparison.arrival,
                highlighted = comparison.focusIsArrival,
                modifier = Modifier.weight(1f)
            )
        }

        Text(
            text = comparison.message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun CommuteRegionColumn(
    data: CommuteRegionWeather,
    highlighted: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(Radius.md))
            .background(
                if (highlighted) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceVariant
                }
            )
            .padding(Spacing.md),
        verticalArrangement = Arrangement.spacedBy(Spacing.xxs)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
        ) {
            Text(
                text = data.label,
                style = MaterialTheme.typography.labelLarge,
                color = if (highlighted) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )

            if (highlighted) {
                AppBadge(
                    text = "지금",
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            }
        }

        Text(
            text = data.regionName,
            style = MaterialTheme.typography.bodySmall,
            color = if (highlighted) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
        )

        Spacer(Modifier.height(Spacing.xxs))

        Text(
            text = data.temperatureText,
            style = MaterialTheme.typography.titleMedium,
            color = if (highlighted) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onSurface
            }
        )

        Text(
            text = data.weatherText,
            style = MaterialTheme.typography.bodySmall,
            color = if (highlighted) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
    }
}

// ─────────────────────────────────────────────────────────────
// 오늘 날씨 흐름 — 아침·낮·저녁 + 시간별 그래프
// ─────────────────────────────────────────────────────────────

@Composable
private fun TodayFlowCard(
    dayTemps: List<DayTempUiModel>,
    highTempText: String,
    lowTempText: String,
    hourlyForecasts: List<HourlyWeatherInfo>,
    modifier: Modifier = Modifier
) {
    AppSectionCard(
        title = "오늘 날씨 흐름",
        subtitle = "최고 $highTempText · 최저 $lowTempText",
        modifier = modifier
    ) {
        if (dayTemps.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                dayTemps.forEach { point ->
                    DayTempTile(
                        point = point,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (hourlyForecasts.isNotEmpty()) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            HourlyForecastRow(hourlyForecasts = hourlyForecasts)
        }
    }
}

@Composable
private fun DayTempTile(
    point: DayTempUiModel,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(Radius.md))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(vertical = Spacing.md),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.xxs)
    ) {
        Text(
            text = point.label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = point.valueText,
            style = AppTextStyle.metricValue,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun HourlyForecastRow(
    hourlyForecasts: List<HourlyWeatherInfo>,
    modifier: Modifier = Modifier
) {
    val temps = hourlyForecasts.map { it.temp }
    val minTemp = temps.min()
    val maxTemp = temps.max()

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        itemsIndexed(
            items = hourlyForecasts,
            key = { _, item -> item.dateTime.toString() }
        ) { index, item ->
            HourlyForecastColumn(
                item = item,
                previousTemp = hourlyForecasts.getOrNull(index - 1)?.temp,
                nextTemp = hourlyForecasts.getOrNull(index + 1)?.temp,
                minTemp = minTemp,
                maxTemp = maxTemp
            )
        }
    }
}

@Composable
private fun HourlyForecastColumn(
    item: HourlyWeatherInfo,
    previousTemp: Int?,
    nextTemp: Int?,
    minTemp: Int,
    maxTemp: Int,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.width(Sizes.hourlyColumn),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        Text(
            text = item.displayTime,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )

        WeatherIcon(
            precipitationType = item.precipitationType,
            skyStatus = item.skyStatus,
            size = Sizes.iconLg
        )

        HourlyTempSpark(
            previousTemp = previousTemp,
            temp = item.temp,
            nextTemp = nextTemp,
            minTemp = minTemp,
            maxTemp = maxTemp,
            lineColor = MaterialTheme.colorScheme.outline,
            dotColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .fillMaxWidth()
                .height(Sizes.hourlyChart)
        )

        Text(
            text = "${item.temp}°",
            style = AppTextStyle.hourlyTemperature,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )

        Text(
            text = item.toHourlyLabel(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

/**
 * 시간별 기온 꺾은선의 한 칸.
 *
 * 칸마다 앞·뒤 절반씩만 그려서 이어 붙인다. 이렇게 하면 LazyRow 로 가로 스크롤을
 * 그대로 쓰면서도 선이 끊기지 않는다.
 */
@Composable
private fun HourlyTempSpark(
    previousTemp: Int?,
    temp: Int,
    nextTemp: Int?,
    minTemp: Int,
    maxTemp: Int,
    lineColor: Color,
    dotColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val verticalInset = 6.dp.toPx()

        fun yOf(value: Int): Float {
            // 하루 기온이 전부 같으면 비율을 낼 수 없으니 가운데로 둔다.
            if (maxTemp <= minTemp) return size.height / 2f
            val ratio = (value - minTemp).toFloat() / (maxTemp - minTemp)
            val usable = size.height - verticalInset * 2
            return size.height - verticalInset - usable * ratio
        }

        val centerX = size.width / 2f
        val centerY = yOf(temp)
        val strokeWidth = 2.dp.toPx()

        if (previousTemp != null) {
            drawLine(
                color = lineColor,
                start = Offset(0f, (yOf(previousTemp) + centerY) / 2f),
                end = Offset(centerX, centerY),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
        }

        if (nextTemp != null) {
            drawLine(
                color = lineColor,
                start = Offset(centerX, centerY),
                end = Offset(size.width, (yOf(nextTemp) + centerY) / 2f),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
        }

        drawCircle(
            color = dotColor,
            radius = 3.5.dp.toPx(),
            center = Offset(centerX, centerY)
        )
    }
}

/** 시간별 체감온도(습도·바람 반영). */
private fun HourlyWeatherInfo.feelsLike(): Int =
    ComfortIndexCalculator.apparentTemperature(temp, humidity, windSpeed).roundToInt()

private fun HourlyWeatherInfo.toHourlyLabel(): String {
    val feels = feelsLike()
    return when {
        precipitationType == PrecipitationType.RAIN -> "비"
        precipitationType == PrecipitationType.SHOWER -> "소나기"
        precipitationType == PrecipitationType.SNOW -> "눈"
        precipitationType == PrecipitationType.RAIN_SNOW -> "눈비"
        windSpeed >= ComfortIndexCalculator.WIND_STRONG -> "바람"
        feels >= 28 -> "더움"
        feels >= 25 -> "따뜻"
        feels >= 23 -> "포근"
        feels >= 20 -> "선선"
        feels >= 12 -> "겉옷"
        feels >= 5 -> "쌀쌀"
        else -> "추움"
    }
}

// ─────────────────────────────────────────────────────────────
// 오늘 뭐 입을까
// ─────────────────────────────────────────────────────────────

@Composable
private fun OutfitCard(
    recommendation: HomeRecommendationUiModel,
    modifier: Modifier = Modifier
) {
    val slots = recommendation.timeRecommendations

    var selectedSlot by rememberSaveable(slots.firstOrNull()?.timeSlot) {
        mutableStateOf(slots.firstOrNull()?.timeSlot ?: OutfitTimeSlot.NOW)
    }

    val selected = slots.firstOrNull { it.timeSlot == selectedSlot } ?: slots.firstOrNull()

    AppSectionCard(
        title = "오늘 뭐 입을까",
        modifier = modifier
    ) {
        if (slots.size > 1) {
            TimeSlotChips(
                recommendations = slots,
                selectedSlot = selectedSlot,
                onSelectSlot = { selectedSlot = it }
            )
        }

        if (selected != null) {
            OutfitDetail(
                title = selected.title,
                temperatureText = selected.temperatureText,
                top = selected.top,
                bottom = selected.bottom,
                outer = selected.outer,
                accessories = selected.accessories,
                note = selected.reasons.firstOrNull()
            )
        } else {
            OutfitDetail(
                title = "지금 외출",
                temperatureText = null,
                top = recommendation.top,
                bottom = recommendation.bottom,
                outer = recommendation.outer,
                accessories = recommendation.accessories,
                note = null
            )
        }
    }
}

@Composable
private fun OutfitDetail(
    title: String,
    temperatureText: String?,
    top: String,
    bottom: String,
    outer: String?,
    accessories: List<String>,
    note: String?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )

        if (!temperatureText.isNullOrBlank()) {
            Text(
                text = temperatureText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(Radius.md))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            OutfitRow(label = "상의", value = top)
            OutfitRow(label = "하의", value = bottom)
            OutfitRow(label = "아우터", value = outer ?: "필요 없어요")
            OutfitRow(
                label = "액세서리",
                value = accessories
                    .ifEmpty { listOf("필요 없어요") }
                    .joinToString(" · ")
            )
        }

        if (!note.isNullOrBlank()) {
            Text(
                text = note,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun OutfitRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        Text(
            text = label,
            modifier = Modifier.width(56.dp),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = value,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun TimeSlotChips(
    recommendations: List<TimeOutfitRecommendationUiModel>,
    selectedSlot: OutfitTimeSlot,
    onSelectSlot: (OutfitTimeSlot) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        recommendations.forEach { recommendation ->
            AppFilterChip(
                text = recommendation.timeSlot.label,
                selected = recommendation.timeSlot == selectedSlot,
                onClick = { onSelectSlot(recommendation.timeSlot) },
                emphasis = ChipEmphasis.Soft
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────
// 추천 이유 · 출처 · 상태 화면
// ─────────────────────────────────────────────────────────────

@Composable
private fun RecommendationReasonCard(
    reasons: List<String>,
    modifier: Modifier = Modifier
) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    AppSectionCard(
        title = "추천 이유",
        subtitle = "현재뿐 아니라 오늘 시간대별 예보를 함께 반영했어요",
        modifier = modifier,
        trailing = {
            IconButton(onClick = { expanded = !expanded }) {
                Icon(
                    imageVector = if (expanded) {
                        Icons.Default.KeyboardArrowUp
                    } else {
                        Icons.Default.KeyboardArrowDown
                    },
                    contentDescription = if (expanded) "추천 이유 접기" else "추천 이유 펼치기",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    ) {
        val visibleReasons = if (expanded) reasons else reasons.take(1)

        visibleReasons.forEach { reason ->
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                Box(
                    modifier = Modifier
                        .padding(top = 7.dp)
                        .size(5.dp)
                        .clip(RoundedCornerShape(Radius.pill))
                        .background(MaterialTheme.colorScheme.primary)
                )

                Text(
                    text = reason,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        if (!expanded && reasons.size > 1) {
            Text(
                text = "이유 ${reasons.size - 1}개 더 보기",
                modifier = Modifier
                    .clip(RoundedCornerShape(Radius.sm))
                    .clickable { expanded = true }
                    .padding(vertical = Spacing.xs),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun WeatherSourceSection(
    sourceText: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = "$sourceText\n예보 데이터는 실제 관측과 차이가 있을 수 있어요",
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.xs),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun HomeRegionEmptyContent(
    selectedCharacter: CharacterType,
    onClickRegionSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = Spacing.xxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        WeatherCharacterImage(
            characterType = selectedCharacter,
            weatherState = WeatherCharacterState.SUNNY,
            modifier = Modifier
                .heightIn(max = Sizes.heroCharacter)
                .aspectRatio(1f)
        )

        Spacer(Modifier.height(Spacing.lg))

        Text(
            text = "오늘 뭐 입을지 알려드릴게요",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(Spacing.sm))

        Text(
            text = "먼저 날씨를 확인할 지역을 선택해주세요.\n위치 권한 없이 직접 고른 지역으로 추천해드려요.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(Spacing.xxl))

        Button(
            onClick = onClickRegionSelect,
            modifier = Modifier
                .fillMaxWidth()
                .height(Sizes.minTouchTarget + Spacing.xs),
            shape = RoundedCornerShape(Radius.md)
        ) {
            Text(
                text = "지역 선택하기",
                style = MaterialTheme.typography.titleSmall
            )
        }
    }
}

@Composable
private fun HomeLoadingContent(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
private fun HomeErrorContent(
    errorInfo: KmaApiErrorInfo,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.padding(Spacing.xxl),
        contentAlignment = Alignment.Center
    ) {
        AppCard(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            borderColor = MaterialTheme.colorScheme.errorContainer
        ) {
            Text(
                text = errorInfo.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onErrorContainer
            )

            Text(
                text = errorInfo.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer
            )

            Text(
                text = errorInfo.actionMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer
            )

            if (BuildConfig.DEBUG && !errorInfo.rawMessage.isNullOrBlank()) {
                Text(
                    text = "원문 오류: ${errorInfo.rawMessage}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }

            Button(
                onClick = onRetryClick,
                modifier = Modifier.align(Alignment.End),
                shape = RoundedCornerShape(Radius.md)
            ) {
                Text("다시 시도")
            }
        }
    }
}

@Composable
private fun WeekendCommuteDialog(
    onKeep: () -> Unit,
    onPauseToday: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onKeep,
        shape = RoundedCornerShape(Radius.lg),
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("주말이에요") },
        text = { Text("출퇴근 모드가 켜져 있어요. 오늘도 집·회사 날씨를 함께 볼까요?") },
        confirmButton = {
            TextButton(onClick = onKeep) { Text("출퇴근 모드로 보기") }
        },
        dismissButton = {
            TextButton(onClick = onPauseToday) { Text("오늘은 단일 지역으로") }
        }
    )
}
