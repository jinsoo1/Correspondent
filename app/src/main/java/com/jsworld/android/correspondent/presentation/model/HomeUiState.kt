package com.jsworld.android.correspondent.presentation.model

import com.jsworld.android.correspondent.domain.model.CharacterType
import com.jsworld.android.correspondent.domain.model.HourlyWeatherInfo
import com.jsworld.android.correspondent.domain.model.KmaApiErrorInfo
import com.jsworld.android.correspondent.domain.model.RegionInfo
import com.jsworld.android.correspondent.domain.model.WeatherCondition
import com.jsworld.android.correspondent.domain.model.WeatherCharacterState
import com.jsworld.android.correspondent.domain.model.PrecipitationType
import com.jsworld.android.correspondent.domain.model.SkyStatus


data class HomeUiState(
    val isLoading: Boolean = false,
    val weather: HomeWeatherUiModel? = null,
    val recommendation: HomeRecommendationUiModel? = null,
    val selectedCharacter: CharacterType = CharacterType.MALE,
    val hourlyForecasts: List<HourlyWeatherInfo> = emptyList(),
    val errorInfo: KmaApiErrorInfo? = null,
    val regionName: String = "",
    val favoriteRegions: List<RegionInfo> = emptyList(),
    val selectedRegionId: String? = null,
    val commuteComparison: CommuteComparison? = null,
    val showWeekendCommuteDialog: Boolean = false
)

data class CommuteComparison(
    val departure: CommuteRegionWeather,   // 집 (아침)
    val arrival: CommuteRegionWeather,     // 회사·학교 (낮·저녁)
    val message: String,
    val focusIsArrival: Boolean            // 현재 시각 기준 강조 대상(true=회사)
)

data class CommuteRegionWeather(
    val label: String,
    val regionName: String,
    val temperatureText: String,
    val weatherText: String
)

data class HomeWeatherUiModel(
    val regionName: String,
    val temperatureText: String,
    val weatherText: String,
    val feelsLikeText: String,
    val highTempText: String,
    val lowTempText: String,
    /** 아침 · 낮 · 저녁 대표 기온. */
    val dayTemps: List<DayTempUiModel>,
    val sourceText: String,
    val weatherCondition: WeatherCondition,
    val characterState: WeatherCharacterState,
    val skyStatus: SkyStatus,
    val precipitationType: PrecipitationType
)

/**
 * 라벨과 값을 나눠서 들고 있는다.
 * "아침 23°" 한 덩어리로 넘기면 화면에서 라벨 위·값 아래로 못 쌓는다.
 */
data class DayTempUiModel(
    val label: String,
    val valueText: String
)

data class HomeRecommendationUiModel(
    val headline: String,
    val subMessage: String,

    val top: String,
    val bottom: String,
    val outer: String?,
    val accessories: List<String>,

    val reasons: List<String>,
    val timeBasedNotice: String,

    val timeRecommendations: List<TimeOutfitRecommendationUiModel>
)

data class TimeOutfitRecommendationUiModel(
    val timeSlot: OutfitTimeSlot,
    val title: String,
    val temperatureText: String,
    val top: String,
    val bottom: String,
    val outer: String?,
    val accessories: List<String>,
    val reasons: List<String>
)

enum class OutfitTimeSlot(
    val label: String
) {
    NOW("지금"),
    MORNING("아침"),
    AFTERNOON("낮"),
    EVENING("저녁")
}

data class TimeWeatherSummaryUiModel(
    val slot: OutfitTimeSlot,
    val label: String,
    val temperature: Int,
    val precipitationType: PrecipitationType,
    val windSpeed: Float
)