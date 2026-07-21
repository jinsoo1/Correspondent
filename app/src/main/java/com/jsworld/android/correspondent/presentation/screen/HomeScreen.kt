package com.jsworld.android.correspondent.presentation.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.TextButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.jsworld.android.correspondent.domain.model.CharacterType
import com.jsworld.android.correspondent.presentation.model.HomeRecommendationUiModel
import com.jsworld.android.correspondent.presentation.model.CommuteComparison
import com.jsworld.android.correspondent.presentation.model.CommuteRegionWeather
import com.jsworld.android.correspondent.presentation.model.HomeUiState
import com.jsworld.android.correspondent.presentation.model.HomeWeatherUiModel
import com.jsworld.android.correspondent.presentation.component.SpeechBubbleShape
import com.google.android.gms.ads.*
import androidx.compose.ui.viewinterop.AndroidView
import com.jsworld.android.correspondent.BuildConfig
import com.jsworld.android.correspondent.domain.model.HourlyWeatherInfo
import com.jsworld.android.correspondent.domain.model.KmaApiErrorInfo
import com.jsworld.android.correspondent.domain.model.RegionInfo
import com.jsworld.android.correspondent.presentation.model.OutfitTimeSlot
import com.jsworld.android.correspondent.domain.model.PrecipitationType
import com.jsworld.android.correspondent.domain.model.SkyStatus
import com.jsworld.android.correspondent.presentation.model.TimeOutfitRecommendationUiModel
import com.jsworld.android.correspondent.domain.ComfortIndexCalculator
import com.jsworld.android.correspondent.domain.model.WeatherCharacterState
import kotlin.math.roundToInt
import com.jsworld.android.correspondent.presentation.component.getWeatherCharacterImageRes
import com.jsworld.android.correspondent.core.AdConfig
import kotlinx.coroutines.delay
import java.time.LocalTime
import kotlin.collections.firstOrNull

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
        modifier = modifier.fillMaxSize().navigationBarsPadding(),
        topBar = {
            HomeTopBar(
                regionName = uiState.regionName,
                onClickSettings = onClickSettings,
                onClickRegionSelect = onClickRegionSelect
            )
        },
        bottomBar = {
            AdBanner(
                productionAdUnitId = AdConfig.PROD_MAIN_BANNER
            )
        }
    ) { innerPadding ->
        when {
            uiState.regionName.isBlank() -> {
                HomeRegionEmptyContent(
                    selectedCharacter = uiState.selectedCharacter,
                    onClickRegionSelect = onClickRegionSelect,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }

            uiState.isLoading -> {
                HomeLoadingContent(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }

            uiState.errorInfo != null -> {
                HomeErrorContent(
                    errorInfo = uiState.errorInfo,
                    onRetryClick = onRetryClick,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }

            uiState.weather != null && uiState.recommendation != null -> {
                HomeSuccessContent(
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
            }

            else -> {
                HomeRegionEmptyContent(
                    selectedCharacter = uiState.selectedCharacter,
                    onClickRegionSelect = onClickRegionSelect,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }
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
                    contentDescription = "설정"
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
        shape = RoundedCornerShape(999.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = MaterialTheme.colorScheme.primary
            )

            Column {
                Text(
                    text = regionName.ifBlank { "지역 선택" },
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "오늘 날씨 기준",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun HomeRegionEmptyContent(
    selectedCharacter: CharacterType,
    onClickRegionSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 24.dp,
            top = 32.dp,
            end = 24.dp,
            bottom = 24.dp
        ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 190.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RecommendationBubble(
                        headline = "오늘 뭐 입을지 알려드릴게요!",
                        subMessage = "먼저 날씨를 확인할 지역을 선택해주세요.",
                        modifier = Modifier.weight(3f)
                    )

                    CharacterImage(
                        selectedCharacter = selectedCharacter,
                        modifier = Modifier.weight(2f)
                    )
                }

                Button(
                    onClick = onClickRegionSelect,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("지역 선택하기")
                }

                Text(
                    text = "위치 권한 없이 직접 선택한 지역의 날씨로 추천해드려요.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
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
            start = 16.dp,
            top = contentPadding.calculateTopPadding() + 16.dp,
            end = 16.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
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

        if (commuteComparison != null) {
            item {
                CommuteComparisonCard(comparison = commuteComparison)
            }
        }

        item {
            WeatherSummaryCard(weather = weather)
        }

        item {
            HeroRecommendationSection(
                headline = recommendation.headline,
                subMessage = recommendation.subMessage,
                timeBasedNotice = recommendation.timeBasedNotice,
                selectedCharacter = selectedCharacter,
                weatherState = weather.characterState
            )
        }

        item {
            HourlyWeatherSection(
                hourlyForecasts = hourlyForecasts
            )
        }


        item {
            if (recommendation.timeRecommendations.isNotEmpty()) {
                TodayOutfitCard(
                    recommendations = recommendation.timeRecommendations
                )
            } else {
                SimpleTodayOutfitCard(
                    top = recommendation.top,
                    bottom = recommendation.bottom,
                    outer = recommendation.outer,
                    accessories = recommendation.accessories
                )
            }
        }

        item {
            RecommendationReasonCard(
                reasons = recommendation.reasons
            )
        }

        item {
            ExtraWeatherInfoCard(
                rainInfo = recommendation.rainInfo,
                windInfo = recommendation.windInfo,
                dailyRangeInfo = recommendation.dailyRangeInfo
            )
        }

        item {
            WeatherSourceSection(
                sourceText = weather.sourceText
            )
        }
    }
}

@Composable
private fun RegionQuickSwitchChips(
    regions: List<RegionInfo>,
    selectedRegionId: String?,
    onSelectRegion: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(regions, key = { it.id }) { region ->
            val selected = region.id == selectedRegionId
            FilterChip(
                selected = selected,
                onClick = { if (!selected) onSelectRegion(region.id) },
                label = {
                    Text(region.level2.ifBlank { region.displayName })
                }
            )
        }
    }
}

@Composable
private fun CommuteComparisonCard(
    comparison: CommuteComparison,
    modifier: Modifier = Modifier
) {
    ElevatedCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "출퇴근 날씨",
                style = MaterialTheme.typography.titleMedium
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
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
}

@Composable
private fun CommuteRegionColumn(
    data: CommuteRegionWeather,
    highlighted: Boolean,
    modifier: Modifier = Modifier
) {
    val container = if (highlighted) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(container)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = data.label,
                style = MaterialTheme.typography.labelLarge
            )
            if (highlighted) {
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "지금",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        Text(
            text = data.regionName,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = data.temperatureText,
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = data.weatherText,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun WeekendCommuteDialog(
    onKeep: () -> Unit,
    onPauseToday: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onKeep,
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

@Composable
private fun HeroRecommendationSection(
    headline: String,
    subMessage: String,
    timeBasedNotice: String,
    selectedCharacter: CharacterType,
    weatherState: WeatherCharacterState,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = timeBasedNotice,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 180.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RecommendationBubble(
                headline = headline,
                subMessage = subMessage,
                modifier = Modifier.weight(3f)
            )

            CharacterImage(
                selectedCharacter = selectedCharacter,
                weatherState = weatherState,
                modifier = Modifier.weight(2f)
            )
        }
    }
}

@Composable
fun HourlyWeatherSection(
    hourlyForecasts: List<HourlyWeatherInfo>,
    modifier: Modifier = Modifier
) {
    if (hourlyForecasts.isEmpty()) return
    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.elevatedCardElevation(
            defaultElevation = 4.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "시간별 날씨 예상",
                style = MaterialTheme.typography.titleMedium
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(
                    items = hourlyForecasts,
                    key = { it.dateTime.toString() }
                ) { item ->
                    HourlyWeatherItem(item)
                }
            }
        }
    }
}

private fun HourlyWeatherInfo.toWeatherEmoji(): String {
    return when (precipitationType) {
        PrecipitationType.RAIN,
        PrecipitationType.SHOWER -> "☔"

        PrecipitationType.SNOW -> "❄️"

        PrecipitationType.RAIN_SNOW -> "🌨️"

        PrecipitationType.NONE,
        PrecipitationType.UNKNOWN -> skyStatus.toWeatherEmoji()
    }
}

private fun SkyStatus.toWeatherEmoji(): String {
    return when (this) {
        SkyStatus.SUNNY -> "☀️"
        SkyStatus.CLOUDY -> "⛅"
        SkyStatus.OVERCAST -> "☁️"
        SkyStatus.RAIN -> "☔"
        SkyStatus.SNOW -> "❄️"
        SkyStatus.SLEET -> "🌨️"
        SkyStatus.UNKNOWN -> "🌡️"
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

@Composable
fun HourlyWeatherItem(
    item: HourlyWeatherInfo,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.width(52.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier.padding(
                vertical = 12.dp,
                horizontal = 8.dp
            ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = item.displayTime,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = item.toWeatherEmoji(),
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "${item.temp}°",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = item.toHourlyLabel(),
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun WeatherSummaryCard(
    weather: HomeWeatherUiModel,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.elevatedCardElevation(
            defaultElevation = 4.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = weather.forecastNotice,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = weather.temperatureText,
                style = MaterialTheme.typography.headlineMedium
            )

            Text(
                text = weather.weatherText,
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = "예보 체감 ${weather.feelsLikeText}",
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = "오늘 예보 ${weather.highLowText}",
                style = MaterialTheme.typography.bodyMedium
            )

            TimeBasedForecastRow(
                morningText = weather.morningTempText,
                afternoonText = weather.afternoonTempText,
                eveningText = weather.eveningTempText
            )
        }
    }
}

@Composable
private fun TimeBasedForecastRow(
    morningText: String,
    afternoonText: String,
    eveningText: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ForecastChip(
            text = morningText,
            modifier = Modifier.weight(1f)
        )
        ForecastChip(
            text = afternoonText,
            modifier = Modifier.weight(1f)
        )
        ForecastChip(
            text = eveningText,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ForecastChip(
    text: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TodayOutfitCard(
    recommendations: List<TimeOutfitRecommendationUiModel>,
    modifier: Modifier = Modifier
) {
    if (recommendations.isEmpty()) return

    var selectedSlot by rememberSaveable {
        mutableStateOf(recommendations.first().timeSlot)
    }

    val selectedRecommendation = recommendations.firstOrNull {
        it.timeSlot == selectedSlot
    } ?: recommendations.first()

    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.elevatedCardElevation(
            defaultElevation = 4.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "오늘 추천 옷",
                style = MaterialTheme.typography.titleMedium
            )

            TimeSlotChips(
                recommendations = recommendations,
                selectedSlot = selectedSlot,
                onSelectSlot = { selectedSlot = it }
            )

            Text(
                text = selectedRecommendation.title,
                style = MaterialTheme.typography.titleSmall
            )

            Text(
                text = selectedRecommendation.temperatureText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutfitRow(
                label = "상의",
                value = selectedRecommendation.top
            )

            OutfitRow(
                label = "하의",
                value = selectedRecommendation.bottom
            )

            OutfitRow(
                label = "아우터",
                value = selectedRecommendation.outer ?: "없음"
            )

            OutfitRow(
                label = "액세서리",
                value = selectedRecommendation.accessories
                    .ifEmpty { listOf("없음") }
                    .joinToString()
            )

            selectedRecommendation.reasons.firstOrNull()?.let { reason ->
                Text(
                    text = reason,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SimpleTodayOutfitCard(
    top: String,
    bottom: String,
    outer: String?,
    accessories: List<String>,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.elevatedCardElevation(
            defaultElevation = 4.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "오늘 추천 옷",
                style = MaterialTheme.typography.titleMedium
            )

            OutfitRow(label = "상의", value = top)
            OutfitRow(label = "하의", value = bottom)
            OutfitRow(label = "아우터", value = outer ?: "없음")
            OutfitRow(
                label = "액세서리",
                value = accessories.ifEmpty { listOf("없음") }.joinToString()
            )
        }
    }
}

@Composable
private fun TimeSlotChips(
    recommendations: List<TimeOutfitRecommendationUiModel>,
    selectedSlot: OutfitTimeSlot,
    onSelectSlot: (OutfitTimeSlot) -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        recommendations.forEach { recommendation ->
            FilterChip(
                selected = recommendation.timeSlot == selectedSlot,
                onClick = {
                    onSelectSlot(recommendation.timeSlot)
                },
                label = {
                    Text(recommendation.timeSlot.label)
                }
            )
        }
    }
}

@Composable
private fun OutfitRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium
        )

        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

@Composable
private fun RecommendationReasonCard(
    reasons: List<String>,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.elevatedCardElevation(
            defaultElevation = 4.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "추천 이유",
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = "현재뿐 아니라 오늘 시간대별 예보를 함께 반영했어요",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            reasons.forEach { reason ->
                Text(
                    text = "• $reason",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun ExtraWeatherInfoCard(
    rainInfo: String?,
    windInfo: String?,
    dailyRangeInfo: String?,
    modifier: Modifier = Modifier
) {
    val items = listOfNotNull(
        rainInfo?.let { "강수: $it" },
        windInfo?.let { "바람: $it" },
        dailyRangeInfo?.let { "일교차: $it" }
    )

    if (items.isEmpty()) return

    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.elevatedCardElevation(
            defaultElevation = 4.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "추가 날씨 정보",
                style = MaterialTheme.typography.titleMedium
            )

            items.forEach { item ->
                Text(
                    text = item,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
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
        CircularProgressIndicator()
    }
}

@Composable
private fun HomeErrorContent(
    errorInfo: KmaApiErrorInfo,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.errorContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = errorInfo.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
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
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("다시 시도")
                }
            }
        }
    }
}

@Composable
fun RecommendationBubble(
    headline: String,
    subMessage: String,
    modifier: Modifier = Modifier
) {
    val bubbleColor = MaterialTheme.colorScheme.surface

    Surface(
        modifier = modifier,
        shape = SpeechBubbleShape(pointerCenterYRatio = 0.38f),
        color = bubbleColor,
        tonalElevation = 2.dp,
        shadowElevation = 3.dp
    ) {
        Column(
            modifier = Modifier
                .padding(
                    start = 16.dp,
                    top = 18.dp,
                    end = 32.dp, // 꼬리 영역 때문에 오른쪽 여백 추가
                    bottom = 18.dp
                ),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = headline,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = subMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun CharacterImage(
    selectedCharacter: CharacterType,
    weatherState: WeatherCharacterState = WeatherCharacterState.SUNNY,
    modifier: Modifier = Modifier
) {
    val imageRes = getWeatherCharacterImageRes(
        characterType = selectedCharacter,
        weatherState = weatherState
    )

    Image(
        painter = painterResource(id = imageRes),
        contentDescription = "추천 캐릭터",
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f),
        contentScale = ContentScale.Fit
    )
}

@Composable
private fun WeatherSourceSection(
    sourceText: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = "$sourceText\n예보 데이터는 실제 관측과 차이가 있을 수 있어요",
        modifier = modifier.fillMaxWidth(),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

private fun getDefaultTimeSlot(now: LocalTime): OutfitTimeSlot {
    return when (now.hour) {
        in 5..10 -> OutfitTimeSlot.MORNING
        in 11..16 -> OutfitTimeSlot.AFTERNOON
        in 17..22 -> OutfitTimeSlot.EVENING
        else -> OutfitTimeSlot.NOW
    }
}